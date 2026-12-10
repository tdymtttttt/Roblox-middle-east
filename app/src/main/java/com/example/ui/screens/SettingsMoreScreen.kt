package com.example.ui.screens

import android.app.Activity
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsMoreScreen(
    isAnonymousModeActive: Boolean,
    onBack: () -> Unit,
    onSwitchToAnonymousMode: () -> Unit,
    onAnonymousTipSent: (String) -> Unit,
) {
    val strings = LocalMeStrings.current
    val context = LocalContext.current
    var showTipDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        Surface(
            color = CharcoalSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("more_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.cancelLabel,
                        tint = Color.White,
                    )
                }
                Column {
                    Text(
                        text = strings.moreButtonLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.settingsSectionTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Anonymous (No User Mode) card
            item {
                Surface(
                    onClick = {
                        if (!isAnonymousModeActive) {
                            onSwitchToAnonymousMode()
                        }
                    },
                    color = CharcoalSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isAnonymousModeActive) OnlineGreen.copy(alpha = 0.7f) else CardOutline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("more_anonymous_mode_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SlateCard),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonOff,
                                contentDescription = null,
                                tint = if (isAnonymousModeActive) OnlineGreen else Color.White,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.anonymousModeButton,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (isAnonymousModeActive) strings.anonymousBadge else strings.switchToAnonymousButton,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAnonymousModeActive) OnlineGreen else TextSecondary,
                            )
                        }
                        if (!isAnonymousModeActive) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            // Anonymous Tip Button
            item {
                Surface(
                    onClick = { showTipDialog = true },
                    color = CharcoalSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MeElectricBlue.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("anonymous_tip_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MeElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = strings.anonymousTipButton,
                                tint = MeElectricBlue,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.anonymousTipButton,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.anonymousTipTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                        )
                    }
                }
            }

            // Exit Button -> Closes the App
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        val activity = context as? Activity
                        activity?.finishAndRemoveTask() ?: activity?.finishAffinity()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.18f),
                        contentColor = Color(0xFFFCA5A5),
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("exit_app_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                        contentDescription = strings.exitAppButton,
                        tint = Color(0xFFFCA5A5),
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Column {
                        Text(
                            text = strings.exitAppButton,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFCA5A5),
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = strings.exitAppSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }

    if (showTipDialog) {
        var tipText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTipDialog = false },
            containerColor = CharcoalSurface,
            title = {
                Text(
                    text = strings.anonymousTipTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.anonymousTipBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    OutlinedTextField(
                        value = tipText,
                        onValueChange = { tipText = it },
                        placeholder = { Text(strings.anonymousTipInputHint, color = TextSecondary) },
                        maxLines = 4,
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
                            .testTag("anonymous_tip_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = tipText.trim()
                        val prefs = context.applicationContext
                            .getSharedPreferences("roblox_me_anonymous_tips", Context.MODE_PRIVATE)
                        if (cleaned.isNotEmpty()) {
                            prefs.edit().putString("last_tip", cleaned).apply()
                        }
                        showTipDialog = false
                        onAnonymousTipSent(strings.anonymousTipSentToast)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                    modifier = Modifier.testTag("submit_anonymous_tip_button"),
                ) {
                    Text(strings.sendAnonymousTip, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTipDialog = false }) {
                    Text(strings.cancelLabel, color = TextSecondary)
                }
            },
        )
    }
}
