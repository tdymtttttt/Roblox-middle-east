package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RegionalServer
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateServerScreen(
    activeRegion: RegionalServer,
    isRtl: Boolean,
    onSelectRegion: (RegionalServer) -> Unit,
    onPublishExperience: (
        title: String,
        description: String,
        category: String,
        regionId: String,
        voiceEnabled: Boolean,
        unfilteredChat: Boolean,
        onDone: () -> Unit,
    ) -> Unit,
) {
    val strings = LocalMeStrings.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Hangout") }
    var chosenServer by remember(activeRegion) { mutableStateOf(activeRegion) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var unfilteredChat by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.createServerTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Text(
                    text = strings.createServerSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        // Middle East Regional Server Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = MeElectricBlue)
                    Text(strings.regionalServersTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(RegionalServer.entries, key = { it.id }) { server ->
                        val isSelected = server == chosenServer
                        Surface(
                            onClick = {
                                chosenServer = server
                                onSelectRegion(server)
                            },
                            color = if (isSelected) MeElectricBlue.copy(alpha = 0.22f) else CharcoalSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MeElectricBlue else CardOutline,
                            ),
                            modifier = Modifier
                                .width(156.dp)
                                .testTag("region_card_${server.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(OnlineGreen)
                                        )
                                        Text(
                                            text = if (isRtl) server.nameAr else server.nameEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MeElectricBlue, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(
                                    text = "${server.nodeCode} • ${server.pingMs}ms",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnlineGreen,
                                )
                                Text(
                                    text = if (isRtl) "${server.activeNodes} عقدة نشطة" else "${server.activeNodes} active nodes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Custom World / Server Form
        item {
            Surface(
                color = CharcoalSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            validationError = null
                        },
                        label = { Text(strings.serverNameHint) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SlateCard,
                            unfocusedContainerColor = SlateCard,
                            focusedBorderColor = MeElectricBlue,
                            unfocusedBorderColor = CardOutline,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_server_title_input"),
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            validationError = null
                        },
                        label = { Text(strings.serverDescHint) },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SlateCard,
                            unfocusedContainerColor = SlateCard,
                            focusedBorderColor = MeElectricBlue,
                            unfocusedBorderColor = CardOutline,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_server_desc_input"),
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("Hangout", "FPS", "Racing", "Strategy", "Survival").forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MeElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = SlateCard,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = MeElectricBlue)
                            Text(strings.voiceEnabledValue, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                        Switch(
                            checked = voiceEnabled,
                            onCheckedChange = { voiceEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MeElectricBlue),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, tint = OnlineGreen)
                            Text(strings.chatFeatureLabel, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                        Switch(
                            checked = unfilteredChat,
                            onCheckedChange = { unfilteredChat = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OnlineGreen),
                        )
                    }

                    if (validationError != null) {
                        Text(validationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }

                    Button(
                        onClick = {
                            if (title.trim().length < 2 || description.trim().length < 2) {
                                validationError = if (isRtl) "أدخل اسمًا ووصفًا واضحًا للسيرفر" else "Enter title and description (2+ chars)"
                            } else {
                                onPublishExperience(
                                    title,
                                    description,
                                    selectedCategory,
                                    chosenServer.id,
                                    voiceEnabled,
                                    unfilteredChat,
                                ) {
                                    title = ""
                                    description = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("publish_server_button"),
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.publishServerBtn, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
