package com.example.ui.viewmodel

import android.content.Context
import com.example.data.model.AvatarCatalogEntry
import com.example.data.model.AvatarInventoryItem
import com.example.data.model.CreateAccountDraft
import com.example.data.model.FriendLink
import com.example.data.model.MomentClip
import com.example.data.model.RegionalChatMessage
import com.example.data.model.RegionalExperience
import com.example.data.model.RegionalServer
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface RobloxMeSession {
    val selectedChatChannel: StateFlow<String>
    val activeLobbyExperience: StateFlow<RegionalExperience?>
    val notifiedExperienceIds: StateFlow<Set<String>>
    val toastEvents: SharedFlow<String>

    val userProfile: StateFlow<UiState<UserProfile?>>
    val friends: StateFlow<UiState<List<FriendLink>>>
    val inventory: StateFlow<UiState<List<AvatarInventoryItem>>>
    val experiences: StateFlow<UiState<List<RegionalExperience>>>
    val moments: StateFlow<UiState<List<MomentClip>>>
    val chatMessages: StateFlow<UiState<List<RegionalChatMessage>>>

    fun selectChatChannel(channelId: String)
    fun toggleNotifyExperience(experienceId: String)
    fun selectRegion(region: RegionalServer)
    fun updateLocalizationMode(modeCode: String)
    fun updateParentalSettings(
        contentFilterLevel: String,
        chatFreedomEnabled: Boolean,
        voiceChatEnabled: Boolean,
        dailySpendLimit: Long,
    )
    fun addFriend(name: String, handle: String, regionId: String)
    fun toggleFriendTrusted(friend: FriendLink)
    fun buyOrEquipAvatarItem(entry: AvatarCatalogEntry, ownedKeys: Set<String>, currentCoins: Long)
    fun createRegionalExperience(
        ownerName: String,
        title: String,
        description: String,
        category: String,
        regionId: String,
        voiceEnabled: Boolean,
        unfilteredChat: Boolean,
        onCreated: () -> Unit,
    )
    fun launchExperienceLobby(experience: RegionalExperience)
    fun leaveLobby()
    fun postMoment(
        authorName: String,
        caption: String,
        speechBubble: String,
        experience: RegionalExperience?,
        regionId: String,
        onDone: () -> Unit,
    )
    fun likeMoment(moment: MomentClip)
    fun sendChatMessage(
        senderName: String,
        channelId: String,
        regionId: String,
        text: String,
        onSent: () -> Unit,
    )
}

/**
 * On-device session for Anonymous (No User Mode) and non-Google local Create Account flows.
 * Runs locally without unauthenticated Firestore requests.
 */
class GuestMeSession(
    context: Context,
    draft: CreateAccountDraft?,
    val isAnonymousNoUser: Boolean,
    initialDialectCode: String,
) : RobloxMeSession {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val sessionId = if (isAnonymousNoUser) "anonymous_guest" else "local_user"

    private val _selectedChatChannel = MutableStateFlow("me_${RegionalServer.RIYADH.id}")
    override val selectedChatChannel: StateFlow<String> = _selectedChatChannel.asStateFlow()

    private val _activeLobbyExperience = MutableStateFlow<RegionalExperience?>(null)
    override val activeLobbyExperience: StateFlow<RegionalExperience?> = _activeLobbyExperience.asStateFlow()

    private val _notifiedExperienceIds = MutableStateFlow<Set<String>>(emptySet())
    override val notifiedExperienceIds: StateFlow<Set<String>> = _notifiedExperienceIds.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    override val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val initialProfile: UserProfile = run {
        val safeDialect = initialDialectCode.takeIf { it in listOf("ar_msa", "ar_gulf", "ar_egypt", "en") } ?: "ar_msa"
        if (isAnonymousNoUser) {
            UserProfile(
                id = sessionId,
                userId = sessionId,
                displayName = if (safeDialect == "en") "Anonymous Guest" else "زائر مجهول",
                handle = "@anonymous",
                preferredRegion = RegionalServer.RIYADH.id,
                localizationMode = safeDialect,
                contentFilterLevel = "unrestricted",
                chatFreedomEnabled = true,
                voiceChatEnabled = true,
                dailySpendLimit = 500L,
                meCoins = 2400L,
                equippedAccessory = "none",
            )
        } else {
            val savedName = draft?.username?.trim()?.takeIf { it.isNotBlank() }
                ?: prefs.getString(KEY_USERNAME, null)?.takeIf { it.isNotBlank() }
                ?: if (safeDialect == "en") "ME Player" else "لاعب الشرق الأوسط"
            val savedDate = draft?.birthDate?.trim()?.takeIf { it.isNotBlank() }
                ?: prefs.getString(KEY_BIRTH_DATE, "").orEmpty()
            val savedGender = draft?.gender?.takeIf { it in listOf("male", "female", "unspecified") }
                ?: prefs.getString(KEY_GENDER, "unspecified").orEmpty()
            val cleanHandle = "@" + savedName.lowercase().replace(Regex("[^a-z0-9_]"), "")
                .ifBlank { "player_me" }.take(24)

            prefs.edit()
                .putString(KEY_USERNAME, savedName)
                .putString(KEY_BIRTH_DATE, savedDate)
                .putString(KEY_GENDER, savedGender)
                .putString(KEY_DIALECT, safeDialect)
                .apply()

            UserProfile(
                id = sessionId,
                userId = sessionId,
                displayName = savedName.take(36),
                handle = cleanHandle,
                preferredRegion = prefs.getString(KEY_REGION, RegionalServer.RIYADH.id) ?: RegionalServer.RIYADH.id,
                localizationMode = safeDialect,
                contentFilterLevel = "unrestricted",
                chatFreedomEnabled = true,
                voiceChatEnabled = true,
                dailySpendLimit = 500L,
                meCoins = 2400L,
                equippedAccessory = "none",
                birthDate = savedDate,
                gender = savedGender,
            )
        }
    }

    private val _userProfile = MutableStateFlow<UiState<UserProfile?>>(UiState.Success(initialProfile))
    override val userProfile: StateFlow<UiState<UserProfile?>> = _userProfile.asStateFlow()

    private val _friends = MutableStateFlow<UiState<List<FriendLink>>>(
        UiState.Success(
            listOf(
                FriendLink("friend_lesley", sessionId, "@laterSk8r1", "Lesley", "playing", "Grow a Garden", "riyadh", true, "emerald"),
                FriendLink("friend_legend", sessionId, "@CptClutch555", "TheLegend5", "playing", "Meep city", "dubai", true, "gold"),
                FriendLink("friend_lily", sessionId, "@lily_me", "Lily", "playing", "Riot Racing", "doha", false, "violet"),
                FriendLink("friend_casey", sessionId, "@casey_dxb", "Casey", "playing", "Rain of Shrapnel", "cairo", false, "blue"),
                FriendLink("friend_mekuh", sessionId, "@mistermekuh", "Mekuh", "online", "Online", "amman", false, "rose"),
                FriendLink("friend_annie", sessionId, "@LaterAnnie11", "Annie", "offline", "غير متصل", "riyadh", false, "cyan"),
            )
        )
    )
    override val friends: StateFlow<UiState<List<FriendLink>>> = _friends.asStateFlow()

    private val _inventory = MutableStateFlow<UiState<List<AvatarInventoryItem>>>(
        UiState.Success(
            listOf(
                AvatarInventoryItem("tiger_hat", sessionId, "tiger_hat", "قبعة النمر الأبله", 100L, false)
            )
        )
    )
    override val inventory: StateFlow<UiState<List<AvatarInventoryItem>>> = _inventory.asStateFlow()

    private val _experiences = MutableStateFlow<UiState<List<RegionalExperience>>>(
        UiState.Success(
            listOf(
                RegionalExperience(
                    id = "exp_rivals_me",
                    ownerId = "system_me",
                    ownerName = "Nosniy Games",
                    title = "RIVALS",
                    description = "مرحبًا بك في لعبة \"RIVALS\"، أكثر ألعاب إطلاق النار من منظور الشخص الأول إثارةً على منصة Roblox الشرق الأوسط! خُض غمار التحديات في مواجهات FPS من 1 ضد 1 وحتى 5 ضد 5.",
                    category = "FPS",
                    serverRegion = "riyadh",
                    ratingLabel = "محتوى: ذات مستوى بسيط • +5",
                    likePercent = 93L,
                    activePlayers = 111500L,
                    visitsCount = 2700000L,
                    voiceEnabled = true,
                    unfilteredChat = true,
                    featured = true,
                    bannerKey = "rivals",
                ),
                RegionalExperience(
                    id = "exp_ecos_labrea",
                    ownerId = "system_me",
                    ownerName = "Ecos Studio ME",
                    title = "Ecos La Brea",
                    description = "استكشف عالم البقاء المفتوح مع أصدقائك على سيرفر دبي السريع مع دردشة صوتية ونصية حرة.",
                    category = "Survival",
                    serverRegion = "dubai",
                    likePercent = 90L,
                    activePlayers = 45000L,
                    visitsCount = 1200000L,
                    featured = true,
                    bannerKey = "ecos",
                ),
                RegionalExperience(
                    id = "exp_pixel_quest",
                    ownerId = "system_me",
                    ownerName = "Gulf Riders",
                    title = "Pixel Quest",
                    description = "سباقات الصحراء والمدن الحديثة بأعلى سرعة وأقل بنج على خوادم الرياض والدوحة.",
                    category = "Racing",
                    serverRegion = "doha",
                    likePercent = 90L,
                    activePlayers = 45000L,
                    visitsCount = 890000L,
                    bannerKey = "racing",
                ),
                RegionalExperience(
                    id = "exp_ttk_arena",
                    ownerId = "system_me",
                    ownerName = "Cairo Tactical",
                    title = "TTK",
                    description = "خرائط قتال تكتيكية مفتوحة ودردشة عربية فورية على سيرفر القاهرة.",
                    category = "Action",
                    serverRegion = "cairo",
                    likePercent = 90L,
                    activePlayers = 45000L,
                    visitsCount = 740000L,
                    bannerKey = "ttk",
                ),
                RegionalExperience(
                    id = "exp_conquer_world",
                    ownerId = "system_me",
                    ownerName = "MENA Strategy",
                    title = "اغزُ العالم",
                    description = "تحالفات استراتيجية وبناء إمبراطوريات بدون قيود مع مجتمع اللاعبين العرب.",
                    category = "Strategy",
                    serverRegion = "riyadh",
                    likePercent = 90L,
                    activePlayers = 45000L,
                    visitsCount = 980000L,
                    bannerKey = "conquer",
                ),
                RegionalExperience(
                    id = "exp_kpop_hunters",
                    ownerId = "system_me",
                    ownerName = "Netflix x Twin Atlas",
                    title = "KPop Demon Hunters",
                    description = "مغامرات موسيقية وأزياء حصرية للأفاتار على سيرفرات الشرق الأوسط.",
                    category = "Adventure",
                    serverRegion = "dubai",
                    likePercent = 94L,
                    activePlayers = 62000L,
                    visitsCount = 1540000L,
                    featured = true,
                    bannerKey = "kpop",
                ),
            )
        )
    )
    override val experiences: StateFlow<UiState<List<RegionalExperience>>> = _experiences.asStateFlow()

    private val _moments = MutableStateFlow<UiState<List<MomentClip>>>(
        UiState.Success(
            listOf(
                MomentClip(
                    id = "moment_campfire_1",
                    authorId = "system_creator",
                    authorName = "QuizzicalNemesis",
                    verifiedAuthor = true,
                    caption = "قضاء الوقت برفقة الأصدقاء المقرّبين",
                    speechBubble = "إنه أمر رائع!",
                    experienceId = "exp_rivals_me",
                    experienceTitle = "[القوارب] Backpacking",
                    serverRegion = "riyadh",
                    likesCount = 1200L,
                    commentsCount = 345L,
                    sharesCount = 56L,
                    sceneTheme = "campfire",
                ),
                MomentClip(
                    id = "moment_desert_2",
                    authorId = "system_creator",
                    authorName = "Fahad_RUH",
                    verifiedAuthor = true,
                    caption = "فوز سريع 5 ضد 5 على سيرفر الرياض بنج 16ms!",
                    speechBubble = "كفو يا شباب!",
                    experienceId = "exp_rivals_me",
                    experienceTitle = "RIVALS",
                    serverRegion = "riyadh",
                    likesCount = 890L,
                    commentsCount = 112L,
                    sharesCount = 24L,
                    sceneTheme = "neon",
                ),
            )
        )
    )
    override val moments: StateFlow<UiState<List<MomentClip>>> = _moments.asStateFlow()

    private val allChatMessages = MutableStateFlow(
        RegionalServer.entries.flatMap { server ->
            listOf(
                RegionalChatMessage(
                    id = "seed_chat_${server.id}_1",
                    senderId = "system_host_${server.id}",
                    senderName = "مضيف ${server.nameAr}",
                    channelId = "me_${server.id}",
                    scope = "regional",
                    serverRegion = server.id,
                    text = "أهلاً بكم في غرفة ${server.nameAr} المباشرة (${server.pingMs}ms) — الدردشة الحرة مفعّلة!",
                    createdAt = Timestamp.now(),
                ),
                RegionalChatMessage(
                    id = "seed_chat_${server.id}_2",
                    senderId = "player_${server.id}",
                    senderName = "Saad_ME",
                    channelId = "me_${server.id}",
                    scope = "regional",
                    serverRegion = server.id,
                    text = "مين يدخل معنا RIVALS سيرفر ${server.nameAr}؟",
                    createdAt = Timestamp.now(),
                ),
            )
        }
    )

    private val _chatMessages = MutableStateFlow<UiState<List<RegionalChatMessage>>>(
        UiState.Success(allChatMessages.value.filter { it.channelId == _selectedChatChannel.value })
    )
    override val chatMessages: StateFlow<UiState<List<RegionalChatMessage>>> = _chatMessages.asStateFlow()

    private fun currentProfile(): UserProfile =
        (_userProfile.value as? UiState.Success)?.data ?: initialProfile

    private fun refreshChatSlice() {
        val ch = _selectedChatChannel.value
        _chatMessages.value = UiState.Success(allChatMessages.value.filter { it.channelId == ch })
    }

    override fun selectChatChannel(channelId: String) {
        _selectedChatChannel.value = channelId
        refreshChatSlice()
    }

    override fun toggleNotifyExperience(experienceId: String) {
        val current = _notifiedExperienceIds.value
        _notifiedExperienceIds.value = if (experienceId in current) current - experienceId else current + experienceId
    }

    override fun selectRegion(region: RegionalServer) {
        _userProfile.value = UiState.Success(currentProfile().copy(preferredRegion = region.id))
        if (!isAnonymousNoUser) {
            prefs.edit().putString(KEY_REGION, region.id).apply()
        }
        _selectedChatChannel.value = "me_${region.id}"
        refreshChatSlice()
        _toastEvents.tryEmit("${region.nameAr} (${region.pingMs}ms)")
    }

    override fun updateLocalizationMode(modeCode: String) {
        _userProfile.value = UiState.Success(currentProfile().copy(localizationMode = modeCode))
        if (!isAnonymousNoUser) {
            prefs.edit().putString(KEY_DIALECT, modeCode).apply()
        }
    }

    override fun updateParentalSettings(
        contentFilterLevel: String,
        chatFreedomEnabled: Boolean,
        voiceChatEnabled: Boolean,
        dailySpendLimit: Long,
    ) {
        _userProfile.value = UiState.Success(
            currentProfile().copy(
                contentFilterLevel = contentFilterLevel,
                chatFreedomEnabled = chatFreedomEnabled,
                voiceChatEnabled = voiceChatEnabled,
                dailySpendLimit = dailySpendLimit,
            )
        )
    }

    override fun addFriend(name: String, handle: String, regionId: String) {
        val current = (_friends.value as? UiState.Success)?.data.orEmpty()
        val formattedHandle = if (handle.startsWith("@")) handle else "@$handle"
        val newFriend = FriendLink(
            id = "guest_friend_${UUID.randomUUID()}",
            userId = sessionId,
            friendHandle = formattedHandle,
            displayName = name,
            presenceStatus = "online",
            currentExperience = "Online",
            serverRegion = regionId,
            trusted = false,
            avatarTheme = "blue",
        )
        _friends.value = UiState.Success(listOf(newFriend) + current)
        _toastEvents.tryEmit("تمت إضافة $name")
    }

    override fun toggleFriendTrusted(friend: FriendLink) {
        val current = (_friends.value as? UiState.Success)?.data.orEmpty()
        _friends.value = UiState.Success(
            current.map { if (it.id == friend.id) it.copy(trusted = !it.trusted) else it }
        )
    }

    override fun buyOrEquipAvatarItem(entry: AvatarCatalogEntry, ownedKeys: Set<String>, currentCoins: Long) {
        val alreadyOwned = entry.itemKey in ownedKeys
        if (!alreadyOwned && currentCoins < entry.priceCoins) {
            _toastEvents.tryEmit("رصيد ME Coins غير كافٍ")
            return
        }
        val currentInv = (_inventory.value as? UiState.Success)?.data.orEmpty()
        val updatedInv = if (alreadyOwned) {
            currentInv.map { it.copy(equipped = it.itemKey == entry.itemKey) }
        } else {
            currentInv.map { it.copy(equipped = false) } + AvatarInventoryItem(
                id = entry.itemKey,
                userId = sessionId,
                itemKey = entry.itemKey,
                titleAr = entry.titleAr,
                priceCoins = entry.priceCoins,
                equipped = true,
            )
        }
        _inventory.value = UiState.Success(updatedInv)
        val newCoins = if (alreadyOwned) currentCoins else (currentCoins - entry.priceCoins)
        _userProfile.value = UiState.Success(
            currentProfile().copy(meCoins = newCoins, equippedAccessory = entry.itemKey)
        )
        _toastEvents.tryEmit(entry.titleAr)
    }

    override fun createRegionalExperience(
        ownerName: String,
        title: String,
        description: String,
        category: String,
        regionId: String,
        voiceEnabled: Boolean,
        unfilteredChat: Boolean,
        onCreated: () -> Unit,
    ) {
        val current = (_experiences.value as? UiState.Success)?.data.orEmpty()
        val newExp = RegionalExperience(
            id = "guest_exp_${UUID.randomUUID()}",
            ownerId = sessionId,
            ownerName = ownerName,
            title = title,
            description = description,
            category = category,
            serverRegion = regionId,
            voiceEnabled = voiceEnabled,
            unfilteredChat = unfilteredChat,
            featured = true,
            activePlayers = 1L,
            visitsCount = 1L,
            bannerKey = "rivals",
        )
        _experiences.value = UiState.Success(listOf(newExp) + current)
        _toastEvents.tryEmit(title)
        onCreated()
    }

    override fun launchExperienceLobby(experience: RegionalExperience) {
        _activeLobbyExperience.value = experience
        val current = (_experiences.value as? UiState.Success)?.data.orEmpty()
        _experiences.value = UiState.Success(
            current.map {
                if (it.id == experience.id) {
                    it.copy(activePlayers = it.activePlayers + 1, visitsCount = it.visitsCount + 1)
                } else it
            }
        )
    }

    override fun leaveLobby() {
        _activeLobbyExperience.value = null
    }

    override fun postMoment(
        authorName: String,
        caption: String,
        speechBubble: String,
        experience: RegionalExperience?,
        regionId: String,
        onDone: () -> Unit,
    ) {
        val current = (_moments.value as? UiState.Success)?.data.orEmpty()
        val newClip = MomentClip(
            id = "guest_moment_${UUID.randomUUID()}",
            authorId = sessionId,
            authorName = authorName,
            caption = caption,
            speechBubble = speechBubble,
            experienceId = experience?.id ?: "exp_rivals_me",
            experienceTitle = experience?.title ?: "RIVALS",
            serverRegion = regionId,
            likesCount = 1L,
            sceneTheme = "campfire",
        )
        _moments.value = UiState.Success(listOf(newClip) + current)
        onDone()
    }

    override fun likeMoment(moment: MomentClip) {
        val current = (_moments.value as? UiState.Success)?.data.orEmpty()
        _moments.value = UiState.Success(
            current.map { if (it.id == moment.id) it.copy(likesCount = it.likesCount + 1) else it }
        )
    }

    override fun sendChatMessage(
        senderName: String,
        channelId: String,
        regionId: String,
        text: String,
        onSent: () -> Unit,
    ) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return
        val newMsg = RegionalChatMessage(
            id = "guest_msg_${UUID.randomUUID()}",
            senderId = sessionId,
            senderName = senderName,
            channelId = channelId,
            scope = "regional",
            serverRegion = regionId,
            text = cleanText,
            createdAt = Timestamp.now(),
        )
        allChatMessages.value = allChatMessages.value + newMsg
        refreshChatSlice()
        onSent()
    }

    private companion object {
        const val PREFS_NAME = "roblox_me_local_account"
        const val KEY_USERNAME = "username"
        const val KEY_BIRTH_DATE = "birth_date"
        const val KEY_GENDER = "gender"
        const val KEY_DIALECT = "dialect"
        const val KEY_REGION = "region"
    }
}
