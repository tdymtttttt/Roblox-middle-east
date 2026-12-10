package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.RobloxMeRepository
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
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RobloxMeViewModel(
    private val repository: RobloxMeRepository,
    private val currentUserId: String,
    private val displayNameHint: String?,
    private val accountDraft: CreateAccountDraft? = null,
    private val initialDialectCode: String = "ar_msa",
) : ViewModel(), RobloxMeSession {

    private val _selectedChatChannel = MutableStateFlow("me_${RegionalServer.RIYADH.id}")
    override val selectedChatChannel: StateFlow<String> = _selectedChatChannel.asStateFlow()

    private val _activeLobbyExperience = MutableStateFlow<RegionalExperience?>(null)
    override val activeLobbyExperience: StateFlow<RegionalExperience?> = _activeLobbyExperience.asStateFlow()

    private val _notifiedExperienceIds = MutableStateFlow<Set<String>>(emptySet())
    override val notifiedExperienceIds: StateFlow<Set<String>> = _notifiedExperienceIds.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    override val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    override val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("userProfile")

    override val friends: StateFlow<UiState<List<FriendLink>>> =
        repository.observeFriends(currentUserId)
            .toUiStateFlow("friends")

    override val inventory: StateFlow<UiState<List<AvatarInventoryItem>>> =
        repository.observeInventory(currentUserId)
            .toUiStateFlow("inventory")

    override val experiences: StateFlow<UiState<List<RegionalExperience>>> =
        repository.observePublicExperiences()
            .toUiStateFlow("experiences")

    override val moments: StateFlow<UiState<List<MomentClip>>> =
        repository.observePublicMoments()
            .toUiStateFlow("moments")

    override val chatMessages: StateFlow<UiState<List<RegionalChatMessage>>> =
        _selectedChatChannel
            .flatMapLatest { channel -> repository.observeRegionalChat(channel) }
            .toUiStateFlow("chatMessages")

    init {
        viewModelScope.launch {
            repository.bootstrapOnlineWorldIfNeeded(displayNameHint, accountDraft, initialDialectCode)
                .onFailure { err ->
                    Log.w(TAG, "Bootstrap warning: ${err.message}")
                }
        }
    }

    override fun selectChatChannel(channelId: String) {
        _selectedChatChannel.value = channelId
    }

    override fun toggleNotifyExperience(experienceId: String) {
        val current = _notifiedExperienceIds.value
        _notifiedExperienceIds.value = if (experienceId in current) current - experienceId else current + experienceId
    }

    override fun selectRegion(region: RegionalServer) {
        viewModelScope.launch {
            repository.updatePreferredRegion(region.id)
                .onSuccess {
                    _selectedChatChannel.value = "me_${region.id}"
                    _toastEvents.tryEmit("${region.nameAr} (${region.pingMs}ms)")
                }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to switch server") }
        }
    }

    override fun updateLocalizationMode(modeCode: String) {
        viewModelScope.launch {
            repository.updateLocalizationMode(modeCode)
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to update language") }
        }
    }

    override fun updateParentalSettings(
        contentFilterLevel: String,
        chatFreedomEnabled: Boolean,
        voiceChatEnabled: Boolean,
        dailySpendLimit: Long,
    ) {
        viewModelScope.launch {
            repository.updateParentalSettings(
                contentFilterLevel = contentFilterLevel,
                chatFreedomEnabled = chatFreedomEnabled,
                voiceChatEnabled = voiceChatEnabled,
                dailySpendLimit = dailySpendLimit,
            ).onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to update settings") }
        }
    }

    override fun addFriend(name: String, handle: String, regionId: String) {
        viewModelScope.launch {
            repository.addFriend(name, handle, regionId)
                .onSuccess { _toastEvents.tryEmit("تمت إضافة $name") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to add friend") }
        }
    }

    override fun toggleFriendTrusted(friend: FriendLink) {
        viewModelScope.launch {
            repository.toggleFriendTrusted(friend.id, friend.trusted)
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to update trust") }
        }
    }

    override fun buyOrEquipAvatarItem(entry: AvatarCatalogEntry, ownedKeys: Set<String>, currentCoins: Long) {
        viewModelScope.launch {
            val alreadyOwned = entry.itemKey in ownedKeys
            repository.buyOrEquipAvatarItem(entry, currentCoins, alreadyOwned)
                .onSuccess { _toastEvents.tryEmit(entry.titleAr) }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Insufficient coins or network error") }
        }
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
        viewModelScope.launch {
            repository.createRegionalExperience(
                ownerName = ownerName,
                title = title,
                description = description,
                category = category,
                serverRegion = regionId,
                voiceEnabled = voiceEnabled,
                unfilteredChat = unfilteredChat,
            ).onSuccess {
                _toastEvents.tryEmit(title)
                onCreated()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "Failed to publish server")
            }
        }
    }

    override fun launchExperienceLobby(experience: RegionalExperience) {
        _activeLobbyExperience.value = experience
        viewModelScope.launch {
            repository.joinExperienceSession(experience)
                .onFailure { Log.w(TAG, "Join increment failed: ${it.message}") }
        }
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
        viewModelScope.launch {
            repository.postMoment(
                authorName = authorName,
                caption = caption,
                speechBubble = speechBubble,
                experienceId = experience?.id ?: "exp_rivals_me",
                experienceTitle = experience?.title ?: "RIVALS",
                serverRegion = regionId,
            ).onSuccess {
                onDone()
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "Failed to post moment")
            }
        }
    }

    override fun likeMoment(moment: MomentClip) {
        viewModelScope.launch {
            repository.likeMoment(moment)
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to like moment") }
        }
    }

    override fun sendChatMessage(
        senderName: String,
        channelId: String,
        regionId: String,
        text: String,
        onSent: () -> Unit,
    ) {
        viewModelScope.launch {
            repository.sendRegionalChatMessage(senderName, channelId, regionId, text)
                .onSuccess { onSent() }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to send message") }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to observe $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private companion object {
        const val TAG = "RobloxMeVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
