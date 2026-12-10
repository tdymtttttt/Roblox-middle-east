package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RegionalChatMessage
import com.example.data.model.RegionalExperience
import com.example.data.model.RegionalServer
import com.example.ui.components.ExperienceArtworkBanner
import com.example.ui.components.formatCompactCount
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun GameDetailScreen(
    experience: RegionalExperience,
    isNotified: Boolean,
    isRtl: Boolean,
    onClose: () -> Unit,
    onToggleNotify: () -> Unit,
    onPlayNow: () -> Unit,
    onOpenRegionPicker: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val strings = LocalMeStrings.current
    val server = RegionalServer.fromId(experience.serverRegion)

    Scaffold(
        containerColor = ObsidianBg,
        bottomBar = {
            // Sticky Bottom Play Action Bar (Matches screenshots 1 & 4)
            Surface(
                color = CharcoalSurface,
                tonalElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = onOpenRegionPicker,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SlateCard),
                    ) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = Color.White)
                    }
                    IconButton(
                        onClick = onOpenRegionPicker,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SlateCard),
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = Color.White)
                    }

                    Button(
                        onClick = onPlayNow,
                        colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("game_detail_play_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.playNow, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = onOpenRegionPicker,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MeElectricBlue),
                    ) {
                        Icon(Icons.Rounded.Hub, contentDescription = strings.regionalServersTitle, tint = Color.White)
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("game_detail_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Header with thumbnail, title, verified creator
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ExperienceArtworkBanner(
                        bannerKey = experience.bannerKey,
                        title = "",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(experience.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(experience.ownerName, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = MeElectricBlue, modifier = Modifier.size(16.dp))
                        }
                        Text(experience.ratingLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            // Media Preview Banner + Carousel Dots
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ExperienceArtworkBanner(
                        bannerKey = experience.bannerKey,
                        title = experience.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, CardOutline, RoundedCornerShape(18.dp)),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(24.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.White))
                        repeat(3) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(TextSecondary))
                        }
                    }
                }
            }

            // Quick Stats Pills (93% 👍 | 111.5 ألف نشط | إشعاري)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${experience.likePercent}%", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }

                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1.2f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${formatCompactCount(experience.activePlayers, isRtl)} ${strings.activeLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleNotify,
                        color = if (isNotified) MeElectricBlue else SlateCard,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isNotified) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isNotified) strings.notifiedOn else strings.notifyMe,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // Description Section ("الوصف")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.descriptionTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(experience.description, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                }
            }

            // Info Table ("المعلومات" — Matches yellow underlined sections in screenshot 1 & 4)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.infoTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    HorizontalDivider(color = CardOutline)
                    InfoMetricRow(label = strings.visitsLabel, value = formatCompactCount(experience.visitsCount, isRtl))
                    HorizontalDivider(color = CardOutline)
                    InfoMetricRow(label = strings.activeLabel, value = formatCompactCount(experience.activePlayers, isRtl))
                    HorizontalDivider(color = CardOutline)
                    InfoMetricRow(
                        label = strings.regionalServerLabel,
                        value = if (isRtl) "${server.nameAr} (${server.nodeCode}) • ${server.pingMs}ms" else "${server.nameEn} (${server.nodeCode}) • ${server.pingMs}ms",
                    )
                    HorizontalDivider(color = CardOutline)
                    InfoMetricRow(
                        label = strings.chatFeatureLabel,
                        value = if (experience.unfilteredChat) strings.voiceEnabledValue else "Standard",
                    )
                    HorizontalDivider(color = CardOutline)
                }
            }
        }
    }
}

@Composable
private fun InfoMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LiveServerLobbyScreen(
    experience: RegionalExperience,
    activeRegion: RegionalServer,
    messages: List<RegionalChatMessage>,
    isRtl: Boolean,
    onLeave: () -> Unit,
    onOpenChat: () -> Unit,
) {
    BackHandler(onBack = onLeave)
    val strings = LocalMeStrings.current
    val server = RegionalServer.fromId(experience.serverRegion)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(OnlineGreen))
                Text(strings.liveLobbyTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            Button(
                onClick = onLeave,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("leave_lobby_button"),
            ) {
                Text(strings.leaveLobby, color = Color.White)
            }
        }

        ExperienceArtworkBanner(
            bannerKey = experience.bannerKey,
            title = experience.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, MeElectricBlue, RoundedCornerShape(20.dp)),
        )

        Surface(
            color = CharcoalSurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = OnlineGreen)
                    Text(
                        text = if (isRtl) "متصل بخادم ${server.nameAr} (${server.nodeCode}) • ${server.pingMs}ms"
                        else "Connected to ${server.nameEn} (${server.nodeCode}) • ${server.pingMs}ms",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
                Text(
                    text = "${strings.activeLabel}: ${formatCompactCount(experience.activePlayers, isRtl)} • ${strings.voiceEnabledValue}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(strings.chatRoomsTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Button(onClick = onOpenChat, colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue)) {
                Text(strings.navChat, color = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CharcoalSurface)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages.takeLast(12), key = { it.id }) { msg ->
                Surface(color = SlateCard, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = MeElectricBlue)
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
        }
    }
}
