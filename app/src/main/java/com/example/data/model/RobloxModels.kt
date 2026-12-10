package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class RegionalServer(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val nodeCode: String,
    val pingMs: Int,
    val activeNodes: Int,
) {
    RIYADH("riyadh", "الرياض", "Riyadh", "ME-RUH-01", 16, 48),
    DUBAI("dubai", "دبي", "Dubai", "ME-DXB-02", 21, 56),
    DOHA("doha", "الدوحة", "Doha", "ME-DOH-01", 24, 29),
    CAIRO("cairo", "القاهرة", "Cairo", "ME-CAI-03", 31, 64),
    AMMAN("amman", "عمّان", "Amman", "ME-AMM-01", 35, 22),
    CASABLANCA("casablanca", "الدار البيضاء", "Casablanca", "ME-CMN-01", 46, 34);

    companion object {
        fun fromId(id: String): RegionalServer =
            entries.firstOrNull { it.id == id } ?: RIYADH
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val preferredRegion: String = RegionalServer.RIYADH.id,
    val localizationMode: String = "ar_msa",
    val contentFilterLevel: String = "unrestricted",
    val chatFreedomEnabled: Boolean = true,
    val voiceChatEnabled: Boolean = true,
    val dailySpendLimit: Long = 500L,
    val meCoins: Long = 2400L,
    val equippedAccessory: String = "none",
    val birthDate: String = "",
    val gender: String = "unspecified",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class CreateAccountDraft(
    val birthDate: String = "",
    val username: String = "",
    val password: String = "",
    val gender: String = "unspecified",
)

@Keep
@IgnoreExtraProperties
data class FriendLink(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendHandle: String = "",
    val displayName: String = "",
    val presenceStatus: String = "online",
    val currentExperience: String = "Online",
    val serverRegion: String = RegionalServer.RIYADH.id,
    val trusted: Boolean = false,
    val avatarTheme: String = "blue",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AvatarInventoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemKey: String = "",
    val titleAr: String = "",
    val priceCoins: Long = 0L,
    val equipped: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RegionalExperience(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Action",
    val serverRegion: String = RegionalServer.RIYADH.id,
    val visibility: String = "public",
    val ratingLabel: String = "محتوى: ذات مستوى بسيط • +5",
    val likePercent: Long = 90L,
    val activePlayers: Long = 1000L,
    val visitsCount: Long = 50000L,
    val voiceEnabled: Boolean = true,
    val unfilteredChat: Boolean = true,
    val featured: Boolean = false,
    val bannerKey: String = "rivals",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MomentClip(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val verifiedAuthor: Boolean = false,
    val caption: String = "",
    val speechBubble: String = "",
    val experienceId: String = "",
    val experienceTitle: String = "",
    val serverRegion: String = RegionalServer.RIYADH.id,
    val visibility: String = "public",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    val sceneTheme: String = "campfire",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RegionalChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val channelId: String = "me_riyadh",
    val scope: String = "regional",
    val serverRegion: String = RegionalServer.RIYADH.id,
    val text: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class AvatarCatalogEntry(
    val itemKey: String,
    val titleAr: String,
    val titleEn: String,
    val creator: String,
    val priceCoins: Long,
    val themeColorHex: Long,
    val category: String,
)

object CatalogPresets {
    val avatarItems = listOf(
        AvatarCatalogEntry("tiger_hat", "قبعة النمر الأبله", "Goofy Tiger Hat", "المصمم", 100L, 0xFF3B82F6, "tops"),
        AvatarCatalogEntry("zoey_heart", "قلب زوي للخصر", "Zoey Waist Heart", "Creator", 100L, 0xFFEC4899, "tops"),
        AvatarCatalogEntry("rumi_head", "رأس رومي", "Rumi Head", "Creator", 100L, 0xFFA855F7, "tops"),
        AvatarCatalogEntry("shemagh_royal", "شماغ وعقال ملكي", "Royal Shemagh", "ME Studio", 150L, 0xFFEF4444, "tops"),
        AvatarCatalogEntry("desert_cloak", "بشت الصحراء الذهبي", "Desert Cloak", "Riyadh Crafts", 220L, 0xFFF59E0B, "tops"),
        AvatarCatalogEntry("neon_visor", "نظارة النيون العربية", "Neon Visor", "Dubai Lab", 120L, 0xFF06B6D4, "tops"),
    )
}
