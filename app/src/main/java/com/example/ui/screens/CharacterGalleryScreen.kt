package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.PlayerSettings
import com.example.core.ui.GlassBadge
import com.example.core.ui.GlassNavigationBar
import com.example.core.ui.GlassProgressBar
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LiquidGlassCard
import com.example.core.ui.LocalBzoneStrings
import com.example.story.CharacterGalleryEntry
import com.example.story.GalleryRole
import com.example.story.StoryModeCatalog
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun CharacterGalleryScreen(
    settings: PlayerSettings,
    onApplySkin: (CharacterGalleryEntry) -> Unit,
    onDuelCharacter: (CharacterGalleryEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    var roleFilter by remember { mutableStateOf<GalleryRole?>(null) }
    val bonds = remember(settings.characterBondCsv) {
        StoryModeCatalog.parseBondMap(settings.characterBondCsv)
    }
    val entries = remember(roleFilter) {
        StoryModeCatalog.GALLERY_ENTRIES.filter { roleFilter == null || it.role == roleFilter }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassNavigationBar(
                title = if (s.isIndonesian) "Galeri Karakter" else "Character Gallery",
                subtitle = if (s.isIndonesian) "Profil, kutipan & tingkat keakraban (Bond)" else "Bios, quotes & Bond level",
                onBack = onBack,
                backIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                trailing = {
                    GlassBadge(text = "${entries.size}", color = GrandmasterAccent)
                }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GalleryFilterChip(
                    label = if (s.isIndonesian) "Semua" else "All",
                    selected = roleFilter == null,
                    onClick = { roleFilter = null }
                )
                GalleryFilterChip(
                    label = "Commander",
                    selected = roleFilter == GalleryRole.COMMANDER,
                    onClick = { roleFilter = GalleryRole.COMMANDER }
                )
                GalleryFilterChip(
                    label = "Robot AI",
                    selected = roleFilter == GalleryRole.ROBOT,
                    onClick = { roleFilter = GalleryRole.ROBOT }
                )
            }
        }

        items(entries, key = { it.id }) { entry ->
            val bond = StoryModeCatalog.bondProgress(bonds[entry.id] ?: 0)
            val isEquipped = (entry.commanderSkin != null && entry.commanderSkin == settings.commanderSkin) ||
                (entry.robotSkin != null && entry.robotSkin == settings.robotSkin)
            LiquidGlassCard(
                accentBorder = isEquipped,
                accentColor = GrandmasterAccent,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("gallery_card_${entry.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${if (entry.role == GalleryRole.COMMANDER) "Commander" else "Robot AI"} • ${if (s.isIndonesian) entry.favoriteVenue.titleId else entry.favoriteVenue.titleEn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    GlassBadge(
                        text = "Bond Lv.${bond.level}",
                        color = if (bond.level >= 3) EmeraldWin else V4Gold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (s.isIndonesian) entry.bioId else entry.bioEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${if (s.isIndonesian) entry.quoteId else entry.quoteEn}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrandmasterAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (s.isIndonesian) bond.titleId else bond.titleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${bond.xp} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldWin
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                GlassProgressBar(progress = bond.fraction, height = 5.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (isEquipped) {
                            if (s.isIndonesian) "Dipakai" else "Equipped"
                        } else {
                            if (s.isIndonesian) "Gunakan" else "Equip"
                        },
                        icon = if (isEquipped) Icons.Rounded.Check else null,
                        primary = false,
                        onClick = { onApplySkin(entry) },
                        testTag = "gallery_equip_${entry.id}",
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Ajak Duel" else "Duel",
                        icon = Icons.Rounded.SportsEsports,
                        onClick = { onDuelCharacter(entry) },
                        testTag = "gallery_duel_${entry.id}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
            containerColor = MaterialTheme.colorScheme.background,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = GrandmasterAccent.copy(alpha = 0.65f)
        )
    )
}
