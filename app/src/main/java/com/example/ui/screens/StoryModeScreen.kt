package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.story.StoryChapter
import com.example.story.StoryModeCatalog
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun StoryModeScreen(
    settings: PlayerSettings,
    onStartChapter: (StoryChapter) -> Unit,
    onOpenGallery: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val completed = remember(settings.completedStoryChaptersCsv) {
        StoryModeCatalog.parseCompletedChapters(settings.completedStoryChaptersCsv)
    }
    val bonds = remember(settings.characterBondCsv) {
        StoryModeCatalog.parseBondMap(settings.characterBondCsv)
    }
    val progressFrac = completed.size.toFloat() / StoryModeCatalog.CHAPTERS.size.coerceAtLeast(1)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassNavigationBar(
                title = if (s.isIndonesian) "Story Mode" else "Story Mode",
                subtitle = if (s.isIndonesian) "Kisah rival Indonesia, Jepang & Cyber" else "Indo, Japan & Cyber rivals",
                onBack = onBack,
                backIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                trailing = {
                    GlassBadge(
                        text = "${completed.size}/${StoryModeCatalog.CHAPTERS.size}",
                        color = EmeraldWin
                    )
                }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))

            LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (s.isIndonesian) "Progres Cerita Offline" else "Offline Story Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    GlassBadge(text = "${(progressFrac * 100).toInt()}%", color = GrandmasterAccent)
                }
                Spacer(modifier = Modifier.height(8.dp))
                GlassProgressBar(progress = progressFrac, height = 7.dp)
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Buka Galeri Karakter & Bond" else "Open Character Gallery & Bond",
                    icon = Icons.Rounded.Favorite,
                    primary = false,
                    onClick = onOpenGallery,
                    testTag = "story_open_gallery_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        itemsIndexed(StoryModeCatalog.CHAPTERS, key = { _, ch -> ch.id }) { _, chapter ->
            val isDone = chapter.id in completed
            val galleryKey = StoryModeCatalog.galleryKeyForChapter(chapter)
            val bond = StoryModeCatalog.bondProgress(bonds[galleryKey] ?: 0)
            val timeLabel = "${chapter.timeSec / 60}+${chapter.incSec}"
            LiquidGlassCard(
                accentBorder = isDone,
                accentColor = EmeraldWin,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("story_card_${chapter.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (s.isIndonesian) chapter.titleId else chapter.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${chapter.rivalName} • ${if (s.isIndonesian) chapter.venue.titleId else chapter.venue.titleEn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = if (s.isIndonesian) "Selesai" else "Completed",
                            tint = EmeraldWin,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        GlassBadge(text = chapter.difficulty.title, color = V4Gold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${if (s.isIndonesian) chapter.introId else chapter.introEn}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassBadge(text = timeLabel, color = GrandmasterAccent)
                    GlassBadge(text = if (s.isIndonesian) chapter.personality.labelId else chapter.personality.title, color = V4Gold)
                    GlassBadge(text = "Bond Lv.${bond.level}", color = EmeraldWin)
                }
                Spacer(modifier = Modifier.height(8.dp))
                GlassProgressBar(progress = bond.fraction, height = 5.dp)
                Spacer(modifier = Modifier.height(10.dp))
                LiquidGlassButton(
                    text = if (isDone) {
                        if (s.isIndonesian) "Mainkan Ulang" else "Replay Chapter"
                    } else {
                        if (s.isIndonesian) "Mulai Bab ${chapter.number}" else "Play Chapter ${chapter.number}"
                    },
                    icon = if (isDone) Icons.Rounded.AutoAwesome else Icons.Rounded.PlayArrow,
                    primary = !isDone,
                    onClick = { onStartChapter(chapter) },
                    testTag = "story_start_${chapter.id}",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
