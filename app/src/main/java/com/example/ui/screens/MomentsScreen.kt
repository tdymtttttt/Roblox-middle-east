package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MomentClip
import com.example.data.model.RegionalExperience
import com.example.data.model.RegionalServer
import com.example.data.model.UiState
import com.example.ui.components.AvatarCircle
import com.example.ui.components.ExperienceArtworkBanner
import com.example.ui.components.formatCompactCount
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.MeGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun MomentsScreen(
    momentsState: UiState<List<MomentClip>>,
    experiences: List<RegionalExperience>,
    authorName: String,
    activeRegion: RegionalServer,
    isRtl: Boolean,
    onLikeMoment: (MomentClip) -> Unit,
    onPlayExperience: (RegionalExperience) -> Unit,
    onPostMoment: (String, String, RegionalExperience?, () -> Unit) -> Unit,
) {
    val strings = LocalMeStrings.current
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        when (momentsState) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MeElectricBlue)
            }

            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(momentsState.message, color = MaterialTheme.colorScheme.error)
            }

            is UiState.Success -> {
                val clips = momentsState.data
                if (clips.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(strings.momentsTitle, color = TextSecondary)
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { clips.size })
                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val clip = clips[page]
                        val linkedExp = experiences.firstOrNull { it.id == clip.experienceId }
                            ?: experiences.firstOrNull()
                        MomentFullBleedCard(
                            clip = clip,
                            isRtl = isRtl,
                            onLike = { onLikeMoment(clip) },
                            onLaunchGame = { if (linkedExp != null) onPlayExperience(linkedExp) },
                        )
                    }
                }
            }
        }

        // Top Overlay Header (≡ اللحظات ... +)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = null, tint = Color.White)
                Text(
                    text = strings.momentsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("create_moment_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.createMoment, tint = Color.White)
                }
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = Color.White)
                }
            }
        }
    }

    if (showCreateDialog) {
        var caption by remember { mutableStateOf("") }
        var bubble by remember { mutableStateOf("أفضل لحظة!") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = CharcoalSurface,
            title = { Text(strings.createMoment, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text(strings.serverDescHint) },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bubble,
                        onValueChange = { bubble = it },
                        label = { Text("فقاعة الكلام") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (caption.isNotBlank()) {
                            onPostMoment(caption, bubble, experiences.firstOrNull()) {
                                showCreateDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                ) {
                    Text(strings.sendBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun MomentFullBleedCard(
    clip: MomentClip,
    isRtl: Boolean,
    onLike: () -> Unit,
    onLaunchGame: () -> Unit,
) {
    val strings = LocalMeStrings.current
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.35f) }

    LaunchedEffect(isPlaying, clip.id) {
        while (isPlaying) {
            delay(250L)
            progress = (progress + 0.025f).let { if (it > 1f) 0f else it }
        }
    }

    val sceneGradient = if (clip.sceneTheme == "campfire") {
        listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A))
    } else {
        listOf(Color(0xFF1E3A8A), Color(0xFF111827), Color(0xFF090D16))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(sceneGradient)),
    ) {
        // Stylized 3D Campfire / Arena Moment Scene Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            // Horizon ground
            drawCircle(
                color = if (clip.sceneTheme == "campfire") Color(0xFFF59E0B).copy(alpha = 0.24f) else Color(0xFF3B82F6).copy(alpha = 0.24f),
                radius = size.minDimension * 0.36f,
                center = Offset(cx, cy),
            )
            // Stylized glow
            drawCircle(
                color = if (clip.sceneTheme == "campfire") Color(0xFFFB923C).copy(alpha = 0.72f) else Color(0xFF60A5FA).copy(alpha = 0.65f),
                radius = 48f,
                center = Offset(cx, cy + 40f),
            )
        }

        // Speech bubble overlay matching screenshot 2 ("إنه أمر رائع!")
        if (clip.speechBubble.isNotBlank()) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 140.dp),
            ) {
                Text(
                    text = clip.speechBubble,
                    color = Color.Black,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }

        // Side Vertical Action Rail (Likes, Comments, Share)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 140.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onLike,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .testTag("moment_like_button"),
                ) {
                    Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = Color.White)
                }
                Text(
                    text = formatCompactCount(clip.likesCount, isRtl),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.AutoMirrored.Rounded.Comment, contentDescription = null, tint = Color.White)
                Text("${clip.commentsCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White)
                Text("${clip.sharesCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }

        // Bottom Author Caption + Scrubber + Game Launch Bar (Matches screenshot 2)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AvatarCircle(name = clip.authorName, themeKey = "emerald", size = 34.dp)
                Text(
                    text = clip.authorName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                if (clip.verifiedAuthor) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = MeElectricBlue, modifier = Modifier.size(16.dp))
                }
            }

            Text(
                text = clip.caption,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
            )

            Text(
                text = "👍 🔥 💀  ${formatCompactCount(clip.likesCount, isRtl)} تفاعل",
                style = MaterialTheme.typography.labelSmall,
                color = MeGold,
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
            )

            // Playback controls & Pinned Game Launch Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    ExperienceArtworkBanner(
                        bannerKey = if (clip.sceneTheme == "campfire") "backpacking" else "rivals",
                        title = "",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = clip.experienceTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { progress = (progress - 0.2f).coerceAtLeast(0f) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.FastRewind, contentDescription = null, tint = MeGold, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { isPlaying = !isPlaying }, modifier = Modifier.size(28.dp)) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = MeGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(onClick = { progress = (progress + 0.2f).coerceAtMost(1f) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.FastForward, contentDescription = null, tint = MeGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Button(
                    onClick = onLaunchGame,
                    colors = ButtonDefaults.buttonColors(containerColor = MeElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("moment_play_button"),
                ) {
                    Text(strings.playNow, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
