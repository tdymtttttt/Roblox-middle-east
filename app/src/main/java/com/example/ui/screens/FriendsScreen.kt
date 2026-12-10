package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FriendLink
import com.example.data.model.RegionalServer
import com.example.data.model.UiState
import com.example.ui.components.AvatarCircle
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun FriendsScreen(
    friendsState: UiState<List<FriendLink>>,
    activeRegion: RegionalServer,
    onBack: () -> Unit,
    onAddFriend: (name: String, handle: String, regionId: String) -> Unit,
    onToggleTrusted: (FriendLink) -> Unit,
    onJoinFriend: (FriendLink) -> Unit,
) {
    BackHandler(onBack = onBack)

    val strings = LocalMeStrings.current
    var search by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Friends, 1 = Add Friends
    var filterMode by remember { mutableStateOf("all") } // all, online, trusted

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        // Search Header (Matches screenshot 6)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CharcoalSurface)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("friends_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(strings.searchPeoplePlaceholder, color = TextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedBorderColor = MeElectricBlue,
                    unfocusedBorderColor = CardOutline,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
                modifier = Modifier.weight(1f),
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CharcoalSurface,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = Color.White,
                )
            },
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.friendsTab, fontWeight = FontWeight.Bold) },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.addFriendsTab, fontWeight = FontWeight.Bold) },
            )
        }

        if (selectedTab == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "all" to strings.filterAll,
                    "online" to strings.filterOnline,
                    "trusted" to strings.filterTrusted,
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filterMode == key,
                        onClick = { filterMode = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.White,
                            selectedLabelColor = Color.Black,
                            containerColor = SlateCard,
                            labelColor = Color.White,
                        ),
                    )
                }
            }

            when (friendsState) {
                UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MeElectricBlue)
                }

                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(friendsState.message, color = MaterialTheme.colorScheme.error)
                }

                is UiState.Success -> {
                    val filtered = remember(friendsState.data, search, filterMode) {
                        friendsState.data.filter { f ->
                            val matchesSearch = search.isBlank() ||
                                f.displayName.contains(search, ignoreCase = true) ||
                                f.friendHandle.contains(search, ignoreCase = true)
                            val matchesFilter = when (filterMode) {
                                "online" -> f.presenceStatus != "offline"
                                "trusted" -> f.trusted
                                else -> true
                            }
                            matchesSearch && matchesFilter
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(filtered, key = { it.id }) { friend ->
                            val isPlaying = friend.presenceStatus == "playing"
                            val isOnline = friend.presenceStatus != "offline"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    AvatarCircle(
                                        name = friend.displayName,
                                        themeKey = friend.avatarTheme,
                                        size = 54.dp,
                                        online = isOnline,
                                    )
                                    Column {
                                        Text(
                                            text = friend.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = friend.friendHandle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                        )
                                        Text(
                                            text = if (friend.presenceStatus == "offline") strings.offlineStatus else friend.currentExperience,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPlaying) OnlineGreen else TextSecondary,
                                        )
                                    }
                                }

                                if (isPlaying) {
                                    // Blue Play/Join button matching screenshot 6
                                    Button(
                                        onClick = { onJoinFriend(friend) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("join_friend_${friend.id}"),
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = strings.joinAction, tint = Color.White)
                                    }
                                } else {
                                    IconButton(
                                        onClick = { onToggleTrusted(friend) },
                                        modifier = Modifier
                                            .size(width = 56.dp, height = 40.dp)
                                            .background(SlateCard, RoundedCornerShape(10.dp)),
                                    ) {
                                        Icon(
                                            imageVector = if (friend.trusted) Icons.Rounded.VerifiedUser else Icons.Rounded.PersonAdd,
                                            contentDescription = strings.filterTrusted,
                                            tint = if (friend.trusted) OnlineGreen else Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Add Friend Tab
            var newName by remember { mutableStateOf("") }
            var newHandle by remember { mutableStateOf("") }
            Surface(
                color = CharcoalSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(strings.addFriendsTab, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("الاسم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = newHandle,
                        onValueChange = { newHandle = it },
                        label = { Text("@username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            if (newName.isNotBlank() && newHandle.isNotBlank()) {
                                onAddFriend(newName, newHandle, activeRegion.id)
                                newName = ""
                                newHandle = ""
                                selectedTab = 0
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_add_friend_button"),
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.addFriends, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
