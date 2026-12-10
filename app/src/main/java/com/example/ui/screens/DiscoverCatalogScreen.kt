package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarCatalogEntry
import com.example.data.model.CatalogPresets
import com.example.data.model.RegionalExperience
import com.example.ui.components.ExperienceArtworkBanner
import com.example.ui.localization.LocalMeStrings
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.MeElectricBlue
import com.example.ui.theme.MeGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextSecondary

@Composable
fun DiscoverCatalogScreen(
    experiences: List<RegionalExperience>,
    ownedItemKeys: Set<String>,
    equippedKey: String,
    meCoins: Long,
    isRtl: Boolean,
    onBack: () -> Unit,
    onOpenExperience: (RegionalExperience) -> Unit,
    onBuyOrEquip: (AvatarCatalogEntry) -> Unit,
) {
    BackHandler(onBack = onBack)

    val strings = LocalMeStrings.current
    var query by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("tops") }

    val filteredExperiences = remember(experiences, query) {
        if (query.isBlank()) experiences
        else experiences.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Search Input Top Bar (Matches screenshot 3)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalSurface)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("discover_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchPlaceholder, color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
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
                    modifier = Modifier
                        .weight(1f)
                        .testTag("discover_search_input"),
                )
            }
        }

        // Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val chips = listOf(
                    "tops" to strings.topsChip,
                    "games" to strings.gamesChip,
                    "people" to strings.peopleChip,
                    "servers" to strings.meServersChip,
                )
                items(chips, key = { it.first }) { (key, label) ->
                    FilterChip(
                        selected = selectedChip == key,
                        onClick = { selectedChip = key },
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
        }

        // Featured Banner (Matches screenshot 3 hero banner)
        item {
            val hero = filteredExperiences.firstOrNull()
            if (hero != null) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenExperience(hero) },
                ) {
                    ExperienceArtworkBanner(
                        bannerKey = hero.bannerKey,
                        title = hero.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, CardOutline, RoundedCornerShape(18.dp)),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(hero.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("By ${hero.ownerName}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = MeElectricBlue, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Avatar Shop Section ("امنح الأفاتار طابعًا مميزًا")
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.avatarSectionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Toll, contentDescription = null, tint = MeGold, modifier = Modifier.size(16.dp))
                    Text("$meCoins", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(CatalogPresets.avatarItems, key = { it.itemKey }) { item ->
                    val isOwned = item.itemKey in ownedItemKeys
                    val isEquipped = equippedKey == item.itemKey

                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isEquipped) MeElectricBlue else CardOutline
                        ),
                        modifier = Modifier.width(134.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(item.themeColorHex).copy(alpha = 0.55f), CharcoalSurface)
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color(item.themeColorHex)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Checkroom, contentDescription = null, tint = Color.White)
                                }
                            }
                            Text(
                                text = if (isRtl) item.titleAr else item.titleEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.creator,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.Toll, contentDescription = null, tint = MeGold, modifier = Modifier.size(14.dp))
                                Text("${item.priceCoins}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            Button(
                                onClick = { onBuyOrEquip(item) },
                                enabled = !isEquipped && (isOwned || meCoins >= item.priceCoins),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) Color(0xFF1E293B) else MeElectricBlue
                                ),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                            ) {
                                Text(
                                    text = if (isEquipped) strings.equippedLabel else strings.buyAndEquip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Games Row
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Games", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filteredExperiences, key = { "search_${it.id}" }) { exp ->
                    Column(
                        modifier = Modifier
                            .width(150.dp)
                            .clickable { onOpenExperience(exp) },
                    ) {
                        ExperienceArtworkBanner(
                            bannerKey = exp.bannerKey,
                            title = exp.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = exp.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
