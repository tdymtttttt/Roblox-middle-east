package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.FriendLink
import com.example.data.model.RegionalServer
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.auth.signOut
import com.example.ui.components.AvatarCircle
import com.example.ui.components.RegionalServerBadge
import com.example.ui.components.ScreenTimeBarChart
import com.example.ui.localization.LocalMeStrings
import com.example.ui.localization.LocalizationMode
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.MeGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeAndControlsScreen(
    profile: UserProfile?,
    friendsState: UiState<List<FriendLink>>,
    activeRegion: RegionalServer,
    selectedDialect: LocalizationMode,
    isRtl: Boolean,
    guestModeLabel: String? = null,
    onSwitchToGoogleSignIn: (() -> Unit)? = null,
    onSelectDialect: (LocalizationMode) -> Unit,
    onOpenRegionPicker: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenMore: () -> Unit,
    onSaveParentalSettings: (
        contentFilterLevel: String,
        chatFreedomEnabled: Boolean,
        voiceChatEnabled: Boolean,
        dailySpendLimit: Long,
    ) -> Unit,
    onSignedOut: () -> Unit,
) {
    val strings = LocalMeStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val friendsList = (friendsState as? UiState.Success)?.data.orEmpty()
    var activeModal by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Profile Header
        item {
            Surface(
                color = CharcoalSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AvatarCircle(
                        name = profile?.displayName ?: "ME",
                        themeKey = "blue",
                        size = 66.dp,
                        online = true,
                        accessoryKey = profile?.equippedAccessory ?: "none",
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = profile?.displayName ?: "لاعب الشرق الأوسط",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = profile?.handle ?: "@player_me",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        if (guestModeLabel != null) {
                            Surface(
                                color = MeElectricBlue.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MeElectricBlue.copy(alpha = 0.5f)),
                            ) {
                                Text(
                                    text = guestModeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RegionalServerBadge(server = activeRegion, isRtl = isRtl, onClick = onOpenRegionPicker)
                            Surface(color = SlateCard, shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Toll, contentDescription = null, tint = MeGold, modifier = Modifier.size(14.dp))
                                    Text("${profile?.meCoins ?: 2400}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom Arabic Localization Selector
        item {
            Surface(
                color = CharcoalSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MeElectricBlue)
                        Text(strings.localizationSetting, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LocalizationMode.entries.forEach { mode ->
                            FilterChip(
                                selected = mode == selectedDialect,
                                onClick = { onSelectDialect(mode) },
                                label = { Text(mode.nativeLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MeElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = SlateCard,
                                    labelColor = TextSecondary,
                                ),
                                modifier = Modifier.testTag("dialect_chip_${mode.code}"),
                            )
                        }
                    }
                }
            }
        }

        // Parental Controls & Screen Time (Matches screenshot 7: أدوات رقابة الوالدين)
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = Color.White)
                Text(strings.parentalTitle, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.screenTimeTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = strings.manageLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MeElectricBlue,
                        modifier = Modifier.clickable { activeModal = "content" },
                    )
                }

                Surface(
                    color = CharcoalSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isRtl) "1س و36د" else "1h 36m",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(strings.avg7Days, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        ScreenTimeBarChart()
                    }
                }
            }
        }

        // Friends Quick Strip ("الأصدقاء (N)")
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${strings.friendsCountLabel} (${friendsList.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Text(
                        text = strings.manageLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MeElectricBlue,
                        modifier = Modifier.clickable(onClick = onOpenFriends),
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(friendsList, key = { "me_${it.id}" }) { friend ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(onClick = onOpenFriends),
                        ) {
                            AvatarCircle(
                                name = friend.displayName,
                                themeKey = friend.avatarTheme,
                                size = 58.dp,
                                online = friend.presenceStatus != "offline",
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(friend.displayName, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }

        // Managed Settings Rows ("الإعدادات التي تديرها" matching screenshot 7)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.managedSettingsTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)

                SettingArrowRow(
                    title = strings.contentRestrictions,
                    subtitle = profile?.contentFilterLevel ?: "unrestricted",
                    onClick = { activeModal = "content" },
                )
                SettingArrowRow(
                    title = strings.communicationSetting,
                    subtitle = if (profile?.chatFreedomEnabled != false) strings.voiceEnabledValue else "Limited",
                    onClick = { activeModal = "comms" },
                )
                SettingArrowRow(
                    title = strings.spendLimits,
                    subtitle = "${profile?.dailySpendLimit ?: 500} ME Coins",
                    onClick = { activeModal = "spend" },
                )
                SettingArrowRow(
                    title = strings.regionalServersTitle,
                    subtitle = if (isRtl) "${activeRegion.nameAr} • ${activeRegion.pingMs}ms" else "${activeRegion.nameEn} • ${activeRegion.pingMs}ms",
                    onClick = onOpenRegionPicker,
                )
            }
        }

        // Settings -> More (Anonymous Mode, Anonymous Tip, Exit App)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.settingsSectionTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                SettingArrowRow(
                    title = strings.moreButtonLabel,
                    subtitle = strings.moreButtonSubtitle,
                    onClick = onOpenMore,
                    modifier = Modifier.testTag("settings_more_button"),
                )
            }
        }

        // Optional Google Sign-In upgrade when in Anonymous / Local mode
        if (guestModeLabel != null && onSwitchToGoogleSignIn != null) {
            item {
                Button(
                    onClick = onSwitchToGoogleSignIn,
                    colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("link_google_button"),
                ) {
                    Text(strings.linkGoogleSignInButton, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sign Out / Exit Mode
        item {
            Button(
                onClick = {
                    if (guestModeLabel != null) {
                        onSignedOut()
                    } else {
                        signOut(credentialManager, scope, onSignedOut)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color(0xFFFCA5A5))
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (guestModeLabel != null) strings.exitGuestModeButton else strings.signOutButton,
                    color = Color(0xFFFCA5A5),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    if (activeModal != null) {
        var level by remember(profile) { mutableStateOf(profile?.contentFilterLevel ?: "unrestricted") }
        var chatFreedom by remember(profile) { mutableStateOf(profile?.chatFreedomEnabled ?: true) }
        var voiceChat by remember(profile) { mutableStateOf(profile?.voiceChatEnabled ?: true) }
        var spendLimit by remember(profile) { mutableFloatStateOf((profile?.dailySpendLimit ?: 500L).toFloat()) }

        AlertDialog(
            onDismissRequest = { activeModal = null },
            containerColor = CharcoalSurface,
            title = { Text(strings.managedSettingsTitle, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(strings.contentRestrictions, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("unrestricted" to "مفتوح (حرية كاملة)", "teen" to "+13", "family" to "عائلي").forEach { (key, label) ->
                            FilterChip(
                                selected = level == key,
                                onClick = { level = key },
                                label = { Text(label) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.chatFeatureLabel, color = Color.White, modifier = Modifier.weight(1f))
                        Switch(
                            checked = chatFreedom,
                            onCheckedChange = { chatFreedom = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = OnlineGreen),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.voiceEnabledValue, color = Color.White, modifier = Modifier.weight(1f))
                        Switch(
                            checked = voiceChat,
                            onCheckedChange = { voiceChat = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = MeElectricBlue),
                        )
                    }

                    Text("${strings.spendLimits}: ${spendLimit.toInt()} ME Coins", color = Color.White)
                    Slider(
                        value = spendLimit,
                        onValueChange = { spendLimit = it },
                        valueRange = 0f..5000f,
                        colors = SliderDefaults.colors(thumbColor = MeElectricBlue, activeTrackColor = MeElectricBlue),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveParentalSettings(level, chatFreedom, voiceChat, spendLimit.toLong())
                        activeModal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                ) {
                    Text("حفظ", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeModal = null }) {
                    Text("إلغاء", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingArrowRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = CharcoalSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardOutline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }
    }
}
