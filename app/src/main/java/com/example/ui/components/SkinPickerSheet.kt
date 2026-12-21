package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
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
import com.example.core.model.BoardTheme
import com.example.core.model.PieceTheme
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.LocalBzoneStrings
import com.example.renderer2d.MiniBoardPreview
import com.example.renderer2d.MiniPiecePreview
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftSilver

@Composable
fun BoardSkinCarousel(
    selectedTheme: BoardTheme,
    pieceTheme: PieceTheme,
    onSelect: (BoardTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoardTheme.entries.forEach { theme ->
            val selected = selectedTheme == theme
            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = if (selected) ElectricCyan.copy(alpha = 0.16f) else Color(0x55122038),
                shape = shape,
                modifier = Modifier
                    .width(90.dp)
                    .testTag("board_skin_${theme.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) ElectricCyan else Color(0x33FFFFFF),
                        shape = shape
                    )
                    .clickable { onSelect(theme) }
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MiniBoardPreview(
                        theme = theme,
                        pieceTheme = pieceTheme,
                        accent = if (selected) ElectricCyan else Color(0x44FFFFFF),
                        modifier = Modifier.size(68.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = theme.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) PearlWhite else SoftSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PieceSkinCarousel(
    boardTheme: BoardTheme,
    selectedPieceTheme: PieceTheme,
    onSelect: (PieceTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PieceTheme.entries.forEach { pt ->
            val selected = selectedPieceTheme == pt
            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = if (selected) RoyalViolet.copy(alpha = 0.20f) else Color(0x55122038),
                shape = shape,
                modifier = Modifier
                    .width(96.dp)
                    .testTag("piece_skin_${pt.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) RoyalViolet else Color(0x33FFFFFF),
                        shape = shape
                    )
                    .clickable { onSelect(pt) }
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MiniPiecePreview(
                        boardTheme = boardTheme,
                        pieceTheme = pt,
                        accent = if (selected) RoyalViolet else Color(0x44FFFFFF),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = RoyalViolet,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = pt.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) PearlWhite else SoftSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkinPickerSheet(
    boardTheme: BoardTheme,
    pieceTheme: PieceTheme,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onSelectPieceTheme: (PieceTheme) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalBzoneStrings.current
    GlassBottomSheet(onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(26.dp)
            )
            Column {
                Text(
                    text = if (s.isIndonesian) "Pilih Skin Catur" else "Chess Skins",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PearlWhite
                )
                Text(
                    text = if (s.isIndonesian) {
                        "${BoardTheme.entries.size} papan • ${PieceTheme.entries.size} gaya bidak (2D & 3D)"
                    } else {
                        "${BoardTheme.entries.size} boards • ${PieceTheme.entries.size} piece sets (2D & 3D)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftSilver
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = s.boardTheme,
            style = MaterialTheme.typography.labelLarge,
            color = ElectricCyan
        )
        Spacer(modifier = Modifier.height(8.dp))
        BoardSkinCarousel(
            selectedTheme = boardTheme,
            pieceTheme = pieceTheme,
            onSelect = onSelectBoardTheme
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = s.pieceTheme,
            style = MaterialTheme.typography.labelLarge,
            color = RoyalViolet
        )
        Spacer(modifier = Modifier.height(8.dp))
        PieceSkinCarousel(
            boardTheme = boardTheme,
            selectedPieceTheme = pieceTheme,
            onSelect = onSelectPieceTheme
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}
