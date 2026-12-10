package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AvatarCatalogEntry
import com.example.data.model.AvatarInventoryItem
import com.example.data.model.FriendLink
import com.example.data.model.MomentClip
import com.example.data.model.RegionalChatMessage
import com.example.data.model.RegionalExperience
import com.example.data.model.RegionalServer
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class RobloxMeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile listen." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendLink>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user friends listen." }
        val path = "users/$uid/friends"
        emitAll(
            db.collection("users").document(uid).collection("friends")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FriendLink::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { if (it.presenceStatus == "offline") 1 else 0 }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeInventory(userId: String): Flow<List<AvatarInventoryItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user inventory listen." }
        val path = "users/$uid/inventory"
        emitAll(
            db.collection("users").document(uid).collection("inventory")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AvatarInventoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePublicExperiences(): Flow<List<RegionalExperience>> = flow {
        val uid = requireUserId()
        val path = "experiences"
        emitAll(
            db.collection("experiences")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegionalExperience::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.activePlayers }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePublicMoments(): Flow<List<MomentClip>> = flow {
        val uid = requireUserId()
        val path = "moments"
        emitAll(
            db.collection("moments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MomentClip::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.likesCount }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRegionalChat(channelId: String): Flow<List<RegionalChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chat_messages"
        emitAll(
            db.collection("chat_messages")
                .whereEqualTo("scope", "regional")
                .whereEqualTo("channelId", channelId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegionalChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun bootstrapOnlineWorldIfNeeded(
        displayNameHint: String?,
        accountDraft: com.example.data.model.CreateAccountDraft? = null,
        initialDialectCode: String = "ar_msa",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Unauthenticated"))
        return try {
            val draftName = accountDraft?.username?.trim()?.takeIf { it.isNotBlank() }
            val cleanName = (draftName ?: displayNameHint?.takeIf { it.isNotBlank() } ?: "لاعب الشرق الأوسط").take(36)
            val handleClean = "@" + cleanName.lowercase().replace(Regex("[^a-z0-9_]"), "").ifBlank { "player_me" }.take(24)
            val birthDateClean = accountDraft?.birthDate?.trim()?.take(24)
            val genderClean = accountDraft?.gender?.takeIf { it in listOf("male", "female", "unspecified") }
            val safeDialect = initialDialectCode.takeIf { it in listOf("ar_msa", "ar_gulf", "ar_egypt", "en") } ?: "ar_msa"

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "handle" to handleClean,
                    "preferredRegion" to RegionalServer.RIYADH.id,
                    "localizationMode" to safeDialect,
                    "contentFilterLevel" to "unrestricted",
                    "chatFreedomEnabled" to true,
                    "voiceChatEnabled" to true,
                    "dailySpendLimit" to 500L,
                    "meCoins" to 2400L,
                    "equippedAccessory" to "none",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!birthDateClean.isNullOrBlank()) payload["birthDate"] = birthDateClean
                if (genderClean != null) payload["gender"] = genderClean
                userRef.set(payload).await()
            } else if (accountDraft != null &&
                (draftName != null || !birthDateClean.isNullOrBlank() || (genderClean != null && genderClean != "unspecified"))
            ) {
                val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                if (draftName != null) {
                    updates["displayName"] = cleanName
                    updates["handle"] = handleClean
                }
                if (!birthDateClean.isNullOrBlank()) updates["birthDate"] = birthDateClean
                if (genderClean != null) updates["gender"] = genderClean
                userRef.update(updates).await()
            }

            val friendsSnap = userRef.collection("friends").limit(1).get().await()
            if (friendsSnap.isEmpty) {
                val seedFriends = listOf(
                    Triple("friend_lesley", "Lesley", "@laterSk8r1") to Triple("playing", "Grow a Garden", true),
                    Triple("friend_legend", "TheLegend5", "@CptClutch555") to Triple("playing", "Meep city", true),
                    Triple("friend_lily", "Lily", "@lily_me") to Triple("playing", "Riot Racing", false),
                    Triple("friend_casey", "Casey", "@casey_dxb") to Triple("playing", "Rain of Shrapnel", false),
                    Triple("friend_mekuh", "Mekuh", "@mistermekuh") to Triple("online", "Online", false),
                    Triple("friend_annie", "Annie", "@LaterAnnie11") to Triple("offline", "غير متصل", false),
                )
                val regions = listOf("riyadh", "dubai", "doha", "cairo", "amman", "riyadh")
                val themes = listOf("emerald", "gold", "violet", "blue", "rose", "cyan")
                seedFriends.forEachIndexed { idx, (idNameHandle, statusInfo) ->
                    val (docId, fName, fHandle) = idNameHandle
                    val (presence, exp, trusted) = statusInfo
                    userRef.collection("friends").document(docId).set(
                        mapOf(
                            "userId" to uid,
                            "friendHandle" to fHandle,
                            "displayName" to fName,
                            "presenceStatus" to presence,
                            "currentExperience" to exp,
                            "serverRegion" to regions[idx % regions.size],
                            "trusted" to trusted,
                            "avatarTheme" to themes[idx % themes.size],
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            val expSnap = db.collection("experiences").whereEqualTo("visibility", "public").limit(1).get().await()
            if (expSnap.isEmpty) {
                val seedExperiences = listOf(
                    mapOf(
                        "docId" to "exp_rivals_me",
                        "title" to "RIVALS",
                        "ownerName" to "Nosniy Games",
                        "description" to "مرحبًا بك في لعبة \"RIVALS\"، أكثر ألعاب إطلاق النار من منظور الشخص الأول إثارةً على منصة Roblox الشرق الأوسط! خُض غمار التحديات ضد لاعبين آخرين في مواجهات FPS من 1 ضد 1 وحتى 5 ضد 5 على خوادم الرياض ودبي المباشرة.",
                        "category" to "FPS",
                        "serverRegion" to "riyadh",
                        "ratingLabel" to "محتوى: ذات مستوى بسيط • للأعمار من 5 سنوات فما فوق",
                        "likePercent" to 93L,
                        "activePlayers" to 111500L,
                        "visitsCount" to 2700000L,
                        "featured" to true,
                        "bannerKey" to "rivals",
                    ),
                    mapOf(
                        "docId" to "exp_ecos_labrea",
                        "title" to "Ecos La Brea",
                        "ownerName" to "Ecos Studio ME",
                        "description" to "استكشف عالم البقاء المفتوح مع أصدقائك على سيرفر دبي السريع مع دردشة صوتية ونصية حرة بالكامل.",
                        "category" to "Survival",
                        "serverRegion" to "dubai",
                        "ratingLabel" to "محتوى مفتوح • خادم دبي المباشر",
                        "likePercent" to 90L,
                        "activePlayers" to 64200L,
                        "visitsCount" to 1450000L,
                        "featured" to true,
                        "bannerKey" to "ecos",
                    ),
                    mapOf(
                        "docId" to "exp_conquer_world",
                        "title" to "اغزُ العالم",
                        "ownerName" to "Arabia Devs",
                        "description" to "لعبة استراتيجية وحروب تكتيكية عربية بالكامل مع خوادم القاهرة والرياض والتحالفات الجماعية المباشرة.",
                        "category" to "Strategy",
                        "serverRegion" to "cairo",
                        "ratingLabel" to "دردشة عربية حرة • +9",
                        "likePercent" to 92L,
                        "activePlayers" to 45800L,
                        "visitsCount" to 980000L,
                        "featured" to false,
                        "bannerKey" to "conquer",
                    ),
                    mapOf(
                        "docId" to "exp_pixel_quest",
                        "title" to "Pixel Quest",
                        "ownerName" to "Turbo Gulf",
                        "description" to "سباقات سيارات ومغامرات سريعة في حلبات الشرق الأوسط بسرعة استجابة منخفضة للغاية.",
                        "category" to "Racing",
                        "serverRegion" to "doha",
                        "ratingLabel" to "جميع الأعمار • خادم الدوحة",
                        "likePercent" to 90L,
                        "activePlayers" to 45000L,
                        "visitsCount" to 810000L,
                        "featured" to false,
                        "bannerKey" to "pixel_quest",
                    ),
                    mapOf(
                        "docId" to "exp_ttk",
                        "title" to "TTK",
                        "ownerName" to "Levant Tactical",
                        "description" to "مواجهات تكتيكية واقعية على خادم عمّان والرياض مع صوت مكاني ودردشة حرة.",
                        "category" to "FPS",
                        "serverRegion" to "amman",
                        "ratingLabel" to "حرية كاملة • +13",
                        "likePercent" to 90L,
                        "activePlayers" to 45000L,
                        "visitsCount" to 620000L,
                        "featured" to false,
                        "bannerKey" to "ttk",
                    ),
                    mapOf(
                        "docId" to "exp_backpacking",
                        "title" to "[القوارب] Backpacking",
                        "ownerName" to "أبراكادابرا",
                        "description" to "تخييم، قوارب، وجلسات سمر مع الأصدقاء حول النار في خرائط الصحراء والجبال العربية.",
                        "category" to "Hangout",
                        "serverRegion" to "riyadh",
                        "ratingLabel" to "جلسة سمر • صوت ودردشة",
                        "likePercent" to 94L,
                        "activePlayers" to 38400L,
                        "visitsCount" to 1200000L,
                        "featured" to true,
                        "bannerKey" to "backpacking",
                    ),
                )
                seedExperiences.forEach { item ->
                    val docId = item["docId"] as String
                    db.collection("experiences").document(docId).set(
                        mapOf(
                            "ownerId" to uid,
                            "ownerName" to item["ownerName"],
                            "title" to item["title"],
                            "description" to item["description"],
                            "category" to item["category"],
                            "serverRegion" to item["serverRegion"],
                            "visibility" to "public",
                            "ratingLabel" to item["ratingLabel"],
                            "likePercent" to item["likePercent"],
                            "activePlayers" to item["activePlayers"],
                            "visitsCount" to item["visitsCount"],
                            "voiceEnabled" to true,
                            "unfilteredChat" to true,
                            "featured" to item["featured"],
                            "bannerKey" to item["bannerKey"],
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            val momentsSnap = db.collection("moments").whereEqualTo("visibility", "public").limit(1).get().await()
            if (momentsSnap.isEmpty) {
                val seedMoments = listOf(
                    mapOf(
                        "docId" to "moment_campfire",
                        "authorName" to "QuizzicalNemesis",
                        "verifiedAuthor" to true,
                        "caption" to "قضاء الوقت برفقة الأصدقاء المقرّبين",
                        "speechBubble" to "إنه أمر رائع!",
                        "experienceId" to "exp_backpacking",
                        "experienceTitle" to "[القوارب] Backpacking",
                        "serverRegion" to "riyadh",
                        "likesCount" to 1200L,
                        "commentsCount" to 345L,
                        "sharesCount" to 56L,
                        "sceneTheme" to "campfire",
                    ),
                    mapOf(
                        "docId" to "moment_rivals",
                        "authorName" to "Tariq_FPS",
                        "verifiedAuthor" to true,
                        "caption" to "أسرع جولة 1 ضد 1 على سيرفر الرياض — بنج 16ms!",
                        "speechBubble" to "فوز ساحق!",
                        "experienceId" to "exp_rivals_me",
                        "experienceTitle" to "RIVALS",
                        "serverRegion" to "riyadh",
                        "likesCount" to 2450L,
                        "commentsCount" to 512L,
                        "sharesCount" to 118L,
                        "sceneTheme" to "arena",
                    ),
                )
                seedMoments.forEach { m ->
                    val docId = m["docId"] as String
                    db.collection("moments").document(docId).set(
                        mapOf(
                            "authorId" to uid,
                            "authorName" to m["authorName"],
                            "verifiedAuthor" to m["verifiedAuthor"],
                            "caption" to m["caption"],
                            "speechBubble" to m["speechBubble"],
                            "experienceId" to m["experienceId"],
                            "experienceTitle" to m["experienceTitle"],
                            "serverRegion" to m["serverRegion"],
                            "visibility" to "public",
                            "likesCount" to m["likesCount"],
                            "commentsCount" to m["commentsCount"],
                            "sharesCount" to m["sharesCount"],
                            "sceneTheme" to m["sceneTheme"],
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            val chatSnap = db.collection("chat_messages")
                .whereEqualTo("scope", "regional")
                .whereEqualTo("channelId", "me_riyadh")
                .limit(1)
                .get()
                .await()
            if (chatSnap.isEmpty) {
                val seedChats = listOf(
                    Triple("msg_seed_ruh", "me_riyadh", "riyadh") to "أهلاً بكم في غرفة الرياض المباشرة! أي أحد جاهز لـ RIVALS؟",
                    Triple("msg_seed_dxb", "me_dubai", "dubai") to "حياكم في سيرفر دبي — البنج ممتاز 21ms والدردشة مفتوحة.",
                    Triple("msg_seed_cai", "me_cairo", "cairo") to "مين هيدخل جولة اغزُ العالم على سيرفر القاهرة دلوقتي؟",
                )
                seedChats.forEach { (meta, text) ->
                    val (docId, channel, region) = meta
                    db.collection("chat_messages").document(docId).set(
                        mapOf(
                            "senderId" to uid,
                            "senderName" to cleanName,
                            "channelId" to channel,
                            "scope" to "regional",
                            "serverRegion" to region,
                            "text" to text,
                            "participantUids" to emptyList<String>(),
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "bootstrap/$uid")
            Result.failure(e)
        }
    }

    suspend fun updatePreferredRegion(regionId: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            require(RegionalServer.entries.any { it.id == regionId }) { "Unsupported region" }
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredRegion" to regionId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLocalizationMode(modeCode: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            require(modeCode in listOf("ar_msa", "ar_gulf", "ar_egypt", "en")) { "Unsupported dialect" }
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "localizationMode" to modeCode,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateParentalSettings(
        contentFilterLevel: String,
        chatFreedomEnabled: Boolean,
        voiceChatEnabled: Boolean,
        dailySpendLimit: Long,
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            require(contentFilterLevel in listOf("unrestricted", "teen", "family"))
            require(dailySpendLimit in 0L..100000L)
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "contentFilterLevel" to contentFilterLevel,
                    "chatFreedomEnabled" to chatFreedomEnabled,
                    "voiceChatEnabled" to voiceChatEnabled,
                    "dailySpendLimit" to dailySpendLimit,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addFriend(displayName: String, handleInput: String, regionId: String): Result<Unit> {
        var path = "users/unknown/friends"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(40)
            require(cleanName.isNotEmpty()) { "Name required" }
            val cleanHandle = handleInput.trim().let { if (it.startsWith("@")) it else "@$it" }.take(32)
            require(cleanHandle.length >= 2) { "Handle too short" }
            val docRef = db.collection("users").document(uid).collection("friends").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "friendHandle" to cleanHandle,
                    "displayName" to cleanName,
                    "presenceStatus" to "online",
                    "currentExperience" to "Online",
                    "serverRegion" to regionId,
                    "trusted" to false,
                    "avatarTheme" to "blue",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFriendTrusted(friendId: String, currentlyTrusted: Boolean): Result<Unit> {
        var path = "users/unknown/friends/$friendId"
        return try {
            val uid = requireUserId()
            require(friendId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("friends").document(friendId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "trusted" to !currentlyTrusted,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyOrEquipAvatarItem(entry: AvatarCatalogEntry, currentCoins: Long, alreadyOwned: Boolean): Result<Unit> {
        var path = "users/unknown/inventory"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val itemRef = userRef.collection("inventory").document("item_${entry.itemKey}")
            path = itemRef.path

            if (!alreadyOwned) {
                require(currentCoins >= entry.priceCoins) { "Not enough ME Coins" }
                itemRef.set(
                    mapOf(
                        "userId" to uid,
                        "itemKey" to entry.itemKey,
                        "titleAr" to entry.titleAr,
                        "priceCoins" to entry.priceCoins,
                        "equipped" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                userRef.update(
                    mapOf(
                        "meCoins" to (currentCoins - entry.priceCoins).coerceAtLeast(0L),
                        "equippedAccessory" to entry.itemKey,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                itemRef.update(
                    mapOf(
                        "equipped" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                userRef.update(
                    mapOf(
                        "equippedAccessory" to entry.itemKey,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createRegionalExperience(
        ownerName: String,
        title: String,
        description: String,
        category: String,
        serverRegion: String,
        voiceEnabled: Boolean,
        unfilteredChat: Boolean,
    ): Result<String> {
        var path = "experiences"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(60)
            val cleanDesc = description.trim().take(600)
            require(cleanTitle.length >= 2) { "Title must be at least 2 characters" }
            require(cleanDesc.length >= 2) { "Description must be at least 2 characters" }
            val docRef = db.collection("experiences").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "ownerId" to uid,
                    "ownerName" to ownerName.trim().ifBlank { "MENA Creator" }.take(40),
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "category" to category.take(32),
                    "serverRegion" to serverRegion,
                    "visibility" to "public",
                    "ratingLabel" to if (unfilteredChat) "حرية الشرق الأوسط • صوت ودردشة" else "محتوى عام • خادم إقليمي",
                    "likePercent" to 96L,
                    "activePlayers" to 1L,
                    "visitsCount" to 1L,
                    "voiceEnabled" to voiceEnabled,
                    "unfilteredChat" to unfilteredChat,
                    "featured" to true,
                    "bannerKey" to "custom",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinExperienceSession(experience: RegionalExperience): Result<Unit> {
        var path = "experiences/${experience.id}"
        return try {
            requireUserId()
            require(experience.id.isNotBlank())
            val docRef = db.collection("experiences").document(experience.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "activePlayers" to (experience.activePlayers + 1L),
                    "visitsCount" to (experience.visitsCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun postMoment(
        authorName: String,
        caption: String,
        speechBubble: String,
        experienceId: String,
        experienceTitle: String,
        serverRegion: String,
    ): Result<Unit> {
        var path = "moments"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(240)
            require(cleanCaption.isNotEmpty()) { "Caption required" }
            val docRef = db.collection("moments").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "MENA Player" }.take(40),
                    "verifiedAuthor" to true,
                    "caption" to cleanCaption,
                    "speechBubble" to speechBubble.trim().take(80),
                    "experienceId" to experienceId.ifBlank { "exp_rivals_me" },
                    "experienceTitle" to experienceTitle.ifBlank { "RIVALS" }.take(60),
                    "serverRegion" to serverRegion,
                    "visibility" to "public",
                    "likesCount" to 1L,
                    "commentsCount" to 0L,
                    "sharesCount" to 0L,
                    "sceneTheme" to "arena",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeMoment(moment: MomentClip): Result<Unit> {
        var path = "moments/${moment.id}"
        return try {
            requireUserId()
            require(moment.id.isNotBlank())
            val docRef = db.collection("moments").document(moment.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "likesCount" to (moment.likesCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRegionalChatMessage(
        senderName: String,
        channelId: String,
        serverRegion: String,
        text: String,
    ): Result<Unit> {
        var path = "chat_messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            val docRef = db.collection("chat_messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "لاعب" }.take(40),
                    "channelId" to channelId.take(80),
                    "scope" to "regional",
                    "serverRegion" to serverRegion,
                    "text" to cleanText,
                    "participantUids" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
