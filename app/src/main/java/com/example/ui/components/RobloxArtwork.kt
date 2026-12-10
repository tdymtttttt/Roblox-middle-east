package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RegionalServer
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.MeGold
import com.example.ui.theme.MeRoyalBlue
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun RobloxMeWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Stylized tilted square ring echoing the user's custom logo
        Box(
            modifier = Modifier
                .size(26.dp)
                .rotate(-14f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MeRoyalBlue)
            )
        }
        Text(
            text = "ROBLOX",
            fontFamily = DisplayLatinFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = Color.White,
            letterSpacing = 1.2.sp,
        )
        Surface(
            color = MeRoyalBlue,
            shape = RoundedCornerShape(6.dp),
        ) {
            Text(
                text = "ME",
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun RegionalServerBadge(
    server: RegionalServer,
    isRtl: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = SlateCard,
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardOutline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
            )
            Text(
                text = if (isRtl) "${server.nameAr} • ${server.pingMs}ms" else "${server.nameEn} • ${server.pingMs}ms",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun AvatarCircle(
    name: String,
    themeKey: String,
    size: Dp = 64.dp,
    online: Boolean = false,
    accessoryKey: String = "none",
) {
    val palette = when (themeKey) {
        "emerald" -> listOf(Color(0xFF065F46), Color(0xFF10B981))
        "gold" -> listOf(Color(0xFF92400E), Color(0xFFF59E0B))
        "violet" -> listOf(Color(0xFF5B21B6), Color(0xFF8B5CF6))
        "rose" -> listOf(Color(0xFF9D174D), Color(0xFFEC4899))
        "cyan" -> listOf(Color(0xFF155E75), Color(0xFF06B6D4))
        else -> listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))
    }

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(palette))
                .border(1.5.dp, Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // Stylized blocky Roblox character silhouette
            Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.2f)) {
                val headSize = this.size.width * 0.45f
                val headLeft = (this.size.width - headSize) / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(headLeft, 2f),
                    size = Size(headSize, headSize * 0.9f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
                val bodyWidth = this.size.width * 0.72f
                val bodyLeft = (this.size.width - bodyWidth) / 2f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(bodyLeft, headSize + 4f),
                    size = Size(bodyWidth, this.size.height * 0.48f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
            }
            if (accessoryKey != "none") {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MeGold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(16.dp),
                )
            }
        }
        if (online) {
            Box(
                modifier = Modifier
                    .size(size * 0.25f)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
                    .border(2.dp, Color(0xFF0E1015), CircleShape)
            )
        }
    }
}

@Composable
fun ExperienceArtworkBanner(
    bannerKey: String,
    title: String,
    modifier: Modifier = Modifier,
) {
    val (colors, icon) = when (bannerKey) {
        "rivals" -> listOf(Color(0xFF1D4ED8), Color(0xFFDC2626), Color(0xFF0F172A)) to Icons.Rounded.GpsFixed
        "ecos" -> listOf(Color(0xFF065F46), Color(0xFF15803D), Color(0xFF0F172A)) to Icons.Rounded.Forest
        "conquer" -> listOf(Color(0xFFB45309), Color(0xFFDC2626), Color(0xFF1E1B4B)) to Icons.Rounded.MilitaryTech
        "pixel_quest" -> listOf(Color(0xFF4F46E5), Color(0xFF0284C7), Color(0xFF0F172A)) to Icons.Rounded.DirectionsCar
        "ttk" -> listOf(Color(0xFF374151), Color(0xFF111827), Color(0xFF030712)) to Icons.Rounded.Shield
        "backpacking" -> listOf(Color(0xFF0369A1), Color(0xFF0D9488), Color(0xFF1E293B)) to Icons.Rounded.DirectionsBoat
        "custom" -> listOf(MeRoyalBlue, Color(0xFF7C3AED), Color(0xFF0F172A)) to Icons.Rounded.Public
        else -> listOf(Color(0xFF2563EB), Color(0xFF0EA5E9), Color(0xFF111827)) to Icons.Rounded.SportsEsports
    }

    Box(
        modifier = modifier
            .background(Brush.linearGradient(colors))
    ) {
        // Dynamic geometric battle/arena lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(0f, size.height * 0.78f),
                end = Offset(size.width, size.height * 0.25f),
                strokeWidth = 6f,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.8f, size.height * 0.3f),
                style = Stroke(width = 4f),
            )
            val wave = Path().apply {
                moveTo(0f, size.height * 0.9f)
                cubicTo(
                    size.width * 0.3f, size.height * 0.6f,
                    size.width * 0.7f, size.height * 1.0f,
                    size.width, size.height * 0.7f,
                )
            }
            drawPath(wave, color = Color.White.copy(alpha = 0.12f), style = Stroke(width = 5f))
        }

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.25f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .size(56.dp),
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                    )
                )
                .padding(12.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun ScreenTimeBarChart(
    modifier: Modifier = Modifier,
) {
    val days = listOf("الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "اليوم")
    val fractions = listOf(0.42f, 0.34f, 0.18f, 0.31f, 0.54f, 0.82f, 0.62f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(145.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEachIndexed { idx, _ ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .fillMaxHeight(fractions[idx])
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF3B82F6), MeRoyalBlue)
                                )
                            )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            days.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

fun formatCompactCount(count: Long, isRtl: Boolean): String {
    return when {
        count >= 1_000_000 -> {
            val m = count / 1_000_000.0
            if (isRtl) String.format("%.1f مليون", m) else String.format("%.1fM", m)
        }
        count >= 1_000 -> {
            val k = count / 1_000.0
            if (isRtl) String.format("%.1f ألف", k) else String.format("%.1fK", k)
        }
        else -> count.toString()
    }
}
