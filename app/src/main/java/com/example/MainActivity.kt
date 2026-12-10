package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.NetworkConnectivityMonitor
import com.example.data.firebase.RobloxMeRepository
import com.example.data.model.CreateAccountDraft
import com.example.data.model.RegionalExperience
import com.example.data.model.RegionalServer
import com.example.data.model.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOut
import com.example.ui.localization.LocalMeStrings
import com.example.ui.localization.LocalizationMode
import com.example.ui.localization.stringsFor
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateServerScreen
import com.example.ui.screens.DiscoverCatalogScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveServerLobbyScreen
import com.example.ui.screens.MeAndControlsScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.SettingsMoreScreen
import kotlinx.coroutines.launch
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.RobloxMeTheme
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GuestMeSession
import com.example.ui.viewmodel.RobloxMeSession
import com.example.ui.viewmodel.RobloxMeViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val testTagName: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("nav_home", Icons.Rounded.Home, Icons.Outlined.Home),
    MOMENTS("nav_moments", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
    CREATE("nav_create", Icons.Rounded.Explore, Icons.Outlined.Explore),
    CHAT("nav_chat", Icons.AutoMirrored.Rounded.Chat, Icons.AutoMirrored.Outlined.Chat),
    ME("nav_me", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle),
}

private sealed interface SubDestination {
    data object None : SubDestination
    data object SearchCatalog : SubDestination
    data object Friends : SubDestination
    data object SettingsMore : SubDestination
    data class GameDetail(val experience: RegionalExperience) : SubDestination
}

private sealed interface LocalSessionMode {
    data object None : LocalSessionMode
    data class LocalAccount(val draft: CreateAccountDraft) : LocalSessionMode
    data object AnonymousNoUser : LocalSessionMode
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        applyImmersiveFullscreen()
        setContent {
            RobloxMeTheme {
                RobloxMeRoot()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyImmersiveFullscreen()
        }
    }

    private fun applyImmersiveFullscreen() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun RobloxMeRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val connectivityMonitor = remember(context) { NetworkConnectivityMonitor(context) }
    DisposableEffect(connectivityMonitor) {
        onDispose { connectivityMonitor.unregister() }
    }
    val isOnline by connectivityMonitor.online.collectAsStateWithLifecycle()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    var preAuthDialect by remember { mutableStateOf(LocalizationMode.AR_MSA) }
    val preAuthStrings = remember(preAuthDialect) { stringsFor(preAuthDialect) }
    var pendingCreateDraft by remember { mutableStateOf<CreateAccountDraft?>(null) }
    var localSessionMode by remember { mutableStateOf<LocalSessionMode>(LocalSessionMode.None) }

    Box(modifier = Modifier.fillMaxSize()) {
        val user = currentUser
        if (user != null) {
            val uid = user.uid
            key(uid) {
                val vm: RobloxMeViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            RobloxMeViewModel(
                                repository = RobloxMeRepository(db),
                                currentUserId = uid,
                                displayNameHint = user.displayName,
                                accountDraft = pendingCreateDraft,
                                initialDialectCode = preAuthDialect.code,
                            )
                        }
                    },
                )
                RobloxMeAuthenticatedShell(
                    currentUserId = uid,
                    viewModel = vm,
                    initialDialect = preAuthDialect,
                    localSessionMode = LocalSessionMode.None,
                    onSwitchToGoogleSignIn = null,
                    onSwitchToAnonymousMode = {
                        signOut(credentialManager, scope) {
                            pendingCreateDraft = null
                            localSessionMode = LocalSessionMode.AnonymousNoUser
                            currentUser = null
                        }
                    },
                    onSignedOut = {
                        pendingCreateDraft = null
                        localSessionMode = LocalSessionMode.None
                        currentUser = null
                    },
                )
            }
        } else if (localSessionMode != LocalSessionMode.None) {
            val mode = localSessionMode
            key(mode) {
                val guestSession = remember(mode, preAuthDialect) {
                    GuestMeSession(
                        context = context,
                        draft = (mode as? LocalSessionMode.LocalAccount)?.draft,
                        isAnonymousNoUser = mode is LocalSessionMode.AnonymousNoUser,
                        initialDialectCode = preAuthDialect.code,
                    )
                }
                RobloxMeAuthenticatedShell(
                    currentUserId = if (mode is LocalSessionMode.AnonymousNoUser) "anonymous_guest" else "local_user",
                    viewModel = guestSession,
                    initialDialect = preAuthDialect,
                    localSessionMode = mode,
                    onSwitchToGoogleSignIn = {
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                localSessionMode = LocalSessionMode.None
                                currentUser = Firebase.auth.currentUser
                            },
                            onAuthError = {},
                            scope = scope,
                        )
                    },
                    onSwitchToAnonymousMode = {
                        pendingCreateDraft = null
                        localSessionMode = LocalSessionMode.AnonymousNoUser
                    },
                    onSignedOut = {
                        pendingCreateDraft = null
                        localSessionMode = LocalSessionMode.None
                    },
                )
            }
        } else {
            CompositionLocalProvider(
                LocalLayoutDirection provides preAuthStrings.layoutDirection,
                LocalMeStrings provides preAuthStrings,
            ) {
                AuthScreen(
                    isOnline = isOnline,
                    selectedDialect = preAuthDialect,
                    onSelectDialect = { preAuthDialect = it },
                    onCreateLocalAccount = { draft ->
                        pendingCreateDraft = draft
                        localSessionMode = LocalSessionMode.LocalAccount(draft)
                    },
                    onEnterAnonymousMode = {
                        pendingCreateDraft = null
                        localSessionMode = LocalSessionMode.AnonymousNoUser
                    },
                    onAuthSuccess = {
                        localSessionMode = LocalSessionMode.None
                        currentUser = Firebase.auth.currentUser
                    },
                )
            }
        }

        // Strict ONLY ONLINE gate: overlays non-bypassable prompt whenever offline
        if (!isOnline) {
            CompositionLocalProvider(
                LocalLayoutDirection provides preAuthStrings.layoutDirection,
                LocalMeStrings provides preAuthStrings,
            ) {
                OfflineOnlineOnlyOverlay(
                    onRetry = { connectivityMonitor.recheck() },
                )
            }
        }
    }
}

@Composable
private fun RobloxMeAuthenticatedShell(
    currentUserId: String,
    viewModel: RobloxMeSession,
    initialDialect: LocalizationMode,
    localSessionMode: LocalSessionMode,
    onSwitchToGoogleSignIn: (() -> Unit)?,
    onSwitchToAnonymousMode: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val shellScope = rememberCoroutineScope()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val friendsState by viewModel.friends.collectAsStateWithLifecycle()
    val inventoryState by viewModel.inventory.collectAsStateWithLifecycle()
    val experiencesState by viewModel.experiences.collectAsStateWithLifecycle()
    val momentsState by viewModel.moments.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.chatMessages.collectAsStateWithLifecycle()
    val selectedChatChannel by viewModel.selectedChatChannel.collectAsStateWithLifecycle()
    val activeLobby by viewModel.activeLobbyExperience.collectAsStateWithLifecycle()
    val notifiedIds by viewModel.notifiedExperienceIds.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val activeDialect = remember(profile?.localizationMode, initialDialect) {
        profile?.localizationMode?.let { LocalizationMode.fromCode(it) } ?: initialDialect
    }
    val activeStrings = remember(activeDialect) { stringsFor(activeDialect) }
    val activeRegion = remember(profile?.preferredRegion) {
        RegionalServer.fromId(profile?.preferredRegion ?: RegionalServer.RIYADH.id)
    }
    val isRtl = activeDialect.isRtl

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var subDestination by remember { mutableStateOf<SubDestination>(SubDestination.None) }
    var showRegionDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val experiencesList = (experiencesState as? UiState.Success)?.data.orEmpty()
    val inventoryList = (inventoryState as? UiState.Success)?.data.orEmpty()
    val ownedItemKeys = remember(inventoryList) { inventoryList.map { it.itemKey }.toSet() }
    val chatMessages = (chatMessagesState as? UiState.Success)?.data.orEmpty()

    val guestModeBadge = when (localSessionMode) {
        LocalSessionMode.None -> null
        LocalSessionMode.AnonymousNoUser -> activeStrings.anonymousBadge
        is LocalSessionMode.LocalAccount -> activeStrings.localAccountBadge
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides activeStrings.layoutDirection,
        LocalMeStrings provides activeStrings,
    ) {
        val currentLobby = activeLobby
        BackHandler(enabled = currentLobby != null || subDestination != SubDestination.None) {
            if (currentLobby != null) {
                viewModel.leaveLobby()
            } else {
                subDestination = SubDestination.None
            }
        }
        if (currentLobby != null) {
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { inner ->
                Box(modifier = Modifier.padding(inner)) {
                    LiveServerLobbyScreen(
                        experience = currentLobby,
                        activeRegion = activeRegion,
                        messages = chatMessages,
                        isRtl = isRtl,
                        onLeave = { viewModel.leaveLobby() },
                        onOpenChat = {
                            viewModel.leaveLobby()
                            subDestination = SubDestination.None
                            activeTab = MainTab.CHAT
                        },
                    )
                }
            }
        } else {
            when (val dest = subDestination) {
                SubDestination.SearchCatalog -> {
                    Scaffold(
                        containerColor = ObsidianBg,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                    ) { inner ->
                        Box(modifier = Modifier.padding(inner)) {
                            DiscoverCatalogScreen(
                                experiences = experiencesList,
                                ownedItemKeys = ownedItemKeys,
                                equippedKey = profile?.equippedAccessory ?: "none",
                                meCoins = profile?.meCoins ?: 2400L,
                                isRtl = isRtl,
                                onBack = { subDestination = SubDestination.None },
                                onOpenExperience = { subDestination = SubDestination.GameDetail(it) },
                                onBuyOrEquip = { entry ->
                                    viewModel.buyOrEquipAvatarItem(
                                        entry = entry,
                                        ownedKeys = ownedItemKeys,
                                        currentCoins = profile?.meCoins ?: 2400L,
                                    )
                                },
                            )
                        }
                    }
                }

                SubDestination.Friends -> {
                    Scaffold(
                        containerColor = ObsidianBg,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                    ) { inner ->
                        Box(modifier = Modifier.padding(inner)) {
                            FriendsScreen(
                                friendsState = friendsState,
                                activeRegion = activeRegion,
                                onBack = { subDestination = SubDestination.None },
                                onAddFriend = { name, handle, regionId ->
                                    viewModel.addFriend(name, handle, regionId)
                                },
                                onToggleTrusted = { friend -> viewModel.toggleFriendTrusted(friend) },
                                onJoinFriend = { friend ->
                                    val matchingExp = experiencesList.firstOrNull {
                                        it.title.contains(friend.currentExperience, ignoreCase = true)
                                    } ?: experiencesList.firstOrNull()
                                    if (matchingExp != null) {
                                        viewModel.launchExperienceLobby(matchingExp)
                                    }
                                },
                            )
                        }
                    }
                }

                SubDestination.SettingsMore -> {
                    Scaffold(
                        containerColor = ObsidianBg,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                    ) { inner ->
                        Box(modifier = Modifier.padding(inner)) {
                            SettingsMoreScreen(
                                isAnonymousModeActive = localSessionMode == LocalSessionMode.AnonymousNoUser,
                                onBack = { subDestination = SubDestination.None },
                                onSwitchToAnonymousMode = {
                                    subDestination = SubDestination.None
                                    onSwitchToAnonymousMode()
                                },
                                onAnonymousTipSent = { toastMsg ->
                                    shellScope.launch { snackbarHostState.showSnackbar(toastMsg) }
                                },
                            )
                        }
                    }
                }

                is SubDestination.GameDetail -> {
                    GameDetailScreen(
                        experience = dest.experience,
                        isNotified = dest.experience.id in notifiedIds,
                        isRtl = isRtl,
                        onClose = { subDestination = SubDestination.None },
                        onToggleNotify = { viewModel.toggleNotifyExperience(dest.experience.id) },
                        onPlayNow = { viewModel.launchExperienceLobby(dest.experience) },
                        onOpenRegionPicker = { showRegionDialog = true },
                    )
                }

                SubDestination.None -> {
                    Scaffold(
                        containerColor = ObsidianBg,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = CharcoalSurface,
                                tonalElevation = 0.dp,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val label = when (tab) {
                                        MainTab.HOME -> activeStrings.navHome
                                        MainTab.MOMENTS -> activeStrings.navMoments
                                        MainTab.CREATE -> activeStrings.navCreate
                                        MainTab.CHAT -> activeStrings.navChat
                                        MainTab.ME -> activeStrings.navMe
                                    }
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = Color.White,
                                            indicatorColor = MeElectricBlue.copy(alpha = 0.28f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary,
                                        ),
                                        modifier = Modifier.testTag(tab.testTagName),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            when (activeTab) {
                                MainTab.HOME -> HomeScreen(
                                    profile = profile,
                                    friendsState = friendsState,
                                    experiencesState = experiencesState,
                                    activeRegion = activeRegion,
                                    isRtl = isRtl,
                                    onOpenMenu = { activeTab = MainTab.ME },
                                    onOpenSearch = { subDestination = SubDestination.SearchCatalog },
                                    onOpenRegionPicker = { showRegionDialog = true },
                                    onOpenFriends = { subDestination = SubDestination.Friends },
                                    onOpenExperience = { subDestination = SubDestination.GameDetail(it) },
                                )

                                MainTab.MOMENTS -> MomentsScreen(
                                    momentsState = momentsState,
                                    experiences = experiencesList,
                                    authorName = profile?.displayName ?: "لاعب الشرق الأوسط",
                                    activeRegion = activeRegion,
                                    isRtl = isRtl,
                                    onLikeMoment = { viewModel.likeMoment(it) },
                                    onPlayExperience = { viewModel.launchExperienceLobby(it) },
                                    onPostMoment = { caption, bubble, exp, onDone ->
                                        viewModel.postMoment(
                                            authorName = profile?.displayName ?: "لاعب الشرق الأوسط",
                                            caption = caption,
                                            speechBubble = bubble,
                                            experience = exp,
                                            regionId = activeRegion.id,
                                            onDone = onDone,
                                        )
                                    },
                                )

                                MainTab.CREATE -> CreateServerScreen(
                                    activeRegion = activeRegion,
                                    isRtl = isRtl,
                                    onSelectRegion = { viewModel.selectRegion(it) },
                                    onPublishExperience = { title, desc, cat, regId, voice, chat, onDone ->
                                        viewModel.createRegionalExperience(
                                            ownerName = profile?.displayName ?: "MENA Creator",
                                            title = title,
                                            description = desc,
                                            category = cat,
                                            regionId = regId,
                                            voiceEnabled = voice,
                                            unfilteredChat = chat,
                                            onCreated = {
                                                onDone()
                                                activeTab = MainTab.HOME
                                            },
                                        )
                                    },
                                )

                                MainTab.CHAT -> ChatScreen(
                                    currentUserId = currentUserId,
                                    selectedChannelId = selectedChatChannel,
                                    messagesState = chatMessagesState,
                                    isRtl = isRtl,
                                    onSelectChannel = { channel, server ->
                                        viewModel.selectChatChannel(channel)
                                        viewModel.selectRegion(server)
                                    },
                                    onSendMessage = { channelId, regId, text, onDone ->
                                        viewModel.sendChatMessage(
                                            senderName = profile?.displayName ?: "لاعب",
                                            channelId = channelId,
                                            regionId = regId,
                                            text = text,
                                            onSent = onDone,
                                        )
                                    },
                                )

                                MainTab.ME -> MeAndControlsScreen(
                                    profile = profile,
                                    friendsState = friendsState,
                                    activeRegion = activeRegion,
                                    selectedDialect = activeDialect,
                                    isRtl = isRtl,
                                    guestModeLabel = guestModeBadge,
                                    onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                                    onSelectDialect = { viewModel.updateLocalizationMode(it.code) },
                                    onOpenRegionPicker = { showRegionDialog = true },
                                    onOpenFriends = { subDestination = SubDestination.Friends },
                                    onOpenMore = { subDestination = SubDestination.SettingsMore },
                                    onSaveParentalSettings = { level, chat, voice, limit ->
                                        viewModel.updateParentalSettings(level, chat, voice, limit)
                                    },
                                    onSignedOut = onSignedOut,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showRegionDialog) {
            AlertDialog(
                onDismissRequest = { showRegionDialog = false },
                containerColor = CharcoalSurface,
                title = { Text(activeStrings.regionalServersTitle, color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RegionalServer.entries.forEach { server ->
                            val selected = server == activeRegion
                            Surface(
                                onClick = {
                                    viewModel.selectRegion(server)
                                    showRegionDialog = false
                                },
                                color = if (selected) MeElectricBlue.copy(alpha = 0.25f) else SlateCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) MeElectricBlue else CardOutline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(OnlineGreen))
                                        Column {
                                            Text(
                                                text = if (isRtl) server.nameAr else server.nameEn,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = server.nodeCode,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text("${server.pingMs}ms", color = OnlineGreen, style = MaterialTheme.typography.labelLarge)
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MeElectricBlue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showRegionDialog = false }) {
                        Text("إغلاق", color = Color.White)
                    }
                },
            )
        }
    }
}

@Composable
private fun OfflineOnlineOnlyOverlay(
    onRetry: () -> Unit,
) {
    val strings = LocalMeStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = CharcoalSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, CardOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = strings.offlineTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = strings.offlineBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("retry_online_button"),
                ) {
                    Text(strings.retryConnection, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
