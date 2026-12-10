package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FriendLink
import com.example.data.model.RegionalExperience
import com.example.data.model.RegionalServer
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.AvatarCircle
import com.example.ui.components.ExperienceArtworkBanner
import com.example.ui.components.RegionalServerBadge
import com.example.ui.components.RobloxMeWordmark
import com.example.ui.components.formatCompactCount
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.MeGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    profile: UserProfile?,
    friendsState: UiState<List<FriendLink>>,
    experiencesState: UiState<List<RegionalExperience>>,
    activeRegion: RegionalServer,
    isRtl: Boolean,
    onOpenMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenRegionPicker: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenExperience: (RegionalExperience) -> Unit,
) {
    val strings = LocalMeStrings.current
    val friendsList = (friendsState as? UiState.Success)?.data.orEmpty()
    val experiencesList = (experiencesState as? UiState.Success)?.data.orEmpty()
    val featured = experiencesList.filter { it.featured }.ifEmpty { experiencesList }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Top Roblox ME Header Bar (Matches screenshot 5)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("home_menu_button"),
                        ) {
                            Icon(Icons.Rounded.Menu, contentDescription = strings.parentalTitle, tint = Color.White)
                        }
                        RobloxMeWordmark()
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button"),
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = strings.searchPlaceholder, tint = Color.White)
                        }
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardOutline),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.Toll, contentDescription = null, tint = MeGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${profile?.meCoins ?: 2400}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                        Box(contentAlignment = Alignment.TopEnd) {
                            IconButton(onClick = onOpenRegionPicker) {
                                Icon(Icons.Rounded.Notifications, contentDescription = strings.notifyMe, tint = Color.White)
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(MeElectricBlue),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("9", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }

                // Live Middle East Regional Server Ping Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RegionalServerBadge(
                        server = activeRegion,
                        isRtl = isRtl,
                        onClick = onOpenRegionPicker,
                    )
                    Text(
                        text = strings.onlineOnlyBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        // Friends Horizontal Strip (Matches screenshot 5)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable(onClick = onOpenFriends)
                            .testTag("home_add_friends_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(SlateCard)
                                .border(1.dp, CardOutline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.addFriends, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.addFriends,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                items(friendsList, key = { it.id }) { friend ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(74.dp)
                            .clickable(onClick = onOpenFriends),
                    ) {
                        AvatarCircle(
                            name = friend.displayName,
                            themeKey = friend.avatarTheme,
                            size = 64.dp,
                            online = friend.presenceStatus != "offline",
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = friend.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = friend.currentExperience,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Featured Games Section (ألعاب متميزة >)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSearch),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.featuredGames,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
                Text(
                    text = strings.featuredSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        item {
            when (experiencesState) {
                UiState.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = MeElectricBlue) }

                is UiState.Error -> Text(
                    text = experiencesState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )

                is UiState.Success -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(featured, key = { it.id }) { exp ->
                            val region = RegionalServer.fromId(exp.serverRegion)
                            Column(
                                modifier = Modifier
                                    .width(270.dp)
                                    .clickable { onOpenExperience(exp) }
                                    .testTag("featured_experience_${exp.id}"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(152.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, CardOutline, RoundedCornerShape(16.dp)),
                                ) {
                                    ExperienceArtworkBanner(
                                        bannerKey = exp.bannerKey,
                                        title = exp.title,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp),
                                    ) {
                                        Text(
                                            text = if (isRtl) "${region.nameAr} • ${region.pingMs}ms" else "${region.nameEn} • ${region.pingMs}ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = exp.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                    Text("${exp.likePercent}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Icon(Icons.Rounded.Group, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                    Text(formatCompactCount(exp.activePlayers, isRtl), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Continue Playing Section (متابعة >)
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenSearch),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.continuePlaying,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(experiencesList, key = { "cont_${it.id}" }) { exp ->
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .clickable { onOpenExperience(exp) },
                    ) {
                        ExperienceArtworkBanner(
                            bannerKey = exp.bannerKey,
                            title = exp.title,
                            modifier = Modifier
                                .size(126.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, CardOutline, RoundedCornerShape(16.dp)),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = exp.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                            Text("${exp.likePercent}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                            Text(formatCompactCount(exp.activePlayers, isRtl), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
