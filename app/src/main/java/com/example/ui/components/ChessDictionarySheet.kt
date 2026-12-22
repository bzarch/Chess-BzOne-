package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.PieceType
import com.example.core.model.PlayerSettings
import com.example.core.ui.ChessNotationFormatter
import com.example.core.ui.CoordinateStyle
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.GlassSegmentedControl
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.core.ui.PieceLabelStyle
import com.example.ui.theme.GrandmasterAccent
import com.example.ui.theme.V4Gold

@Composable
fun ChessDictionarySheet(
    settings: PlayerSettings,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalBzoneStrings.current
    val isId = s.isIndonesian

    GlassBottomSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isId) "Kamus & Pengaturan Notasi Catur" else "Chess Notation & Board Guide",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isId) {
                    "Atur tampilan huruf tepi papan (A–H, 1–8), kode bidak, dan bahasa notasi agar mudah dibaca."
                } else {
                    "Customize board coordinates (A–H, 1–8), piece labels, and notation language."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Quick toggles
            Text(
                text = if (isId) "Gaya Koordinat Papan (C, F, A–H, 1–8)" else "Board Coordinate Style",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GlassSegmentedControl(
                options = CoordinateStyle.entries.map { if (isId) it.labelId else it.labelEn },
                selectedIndex = CoordinateStyle.fromId(settings.coordinateStyle).ordinal,
                onSelect = { idx ->
                    val chosen = CoordinateStyle.entries[idx]
                    onUpdateSettings {
                        it.copy(
                            coordinateStyle = chosen.id,
                            showCoordinates = chosen != CoordinateStyle.OFF
                        )
                    }
                },
                testTagPrefix = "dict_coord"
            )

            Text(
                text = if (isId) "Bahasa Kode Notasi" else "Notation Language",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GlassSegmentedControl(
                options = listOf("Internasional (K/Q/R/B/N)", "Indonesia (R/M/B/G/K)"),
                selectedIndex = if (settings.useIndonesianNotation) 1 else 0,
                onSelect = { idx -> onUpdateSettings { it.copy(useIndonesianNotation = idx == 1) } },
                testTagPrefix = "dict_notation"
            )

            Text(
                text = if (isId) "Label Nama/Kode di Bidak (Papan 2D)" else "Piece Labels on 2D Board",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PieceLabelStyle.entries.forEach { st ->
                    val sel = PieceLabelStyle.fromId(settings.pieceLabelStyle) == st
                    FilterChip(
                        selected = sel,
                        onClick = { onUpdateSettings { it.copy(pieceLabelStyle = st.id) } },
                        label = { Text(if (isId) st.labelId else st.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GrandmasterAccent.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                            containerColor = MaterialTheme.colorScheme.background,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = sel,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = GrandmasterAccent
                        )
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Piece Names Table
            Text(
                text = if (isId) "Arti Kode Bidak (EN vs ID)" else "Piece Codes (EN vs ID)",
                style = MaterialTheme.typography.titleMedium,
                color = GrandmasterAccent
            )
            Text(
                text = if (isId) {
                    "Penting: huruf R berarti Rook (Benteng) di notasi Internasional, tetapi berarti Raja di notasi Indonesia."
                } else {
                    "Note: R stands for Rook in International SAN, but Raja (King) in Indonesian chess notation."
                },
                style = MaterialTheme.typography.bodySmall,
                color = V4Gold
            )
            val pieces = listOf(
                PieceType.KING to "∞",
                PieceType.QUEEN to "9",
                PieceType.ROOK to "5",
                PieceType.BISHOP to "3",
                PieceType.KNIGHT to "3",
                PieceType.PAWN to "1"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(if (isId) "Bidak" else "Piece", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.5f))
                    Text("EN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(36.dp))
                    Text("ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(36.dp))
                    Text(if (isId) "Poin" else "Pts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(36.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                pieces.forEach { (pt, pts) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ChessNotationFormatter.friendlyNameId(pt)} / ${pt.displayNameEn}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1.5f)
                        )
                        Text(ChessNotationFormatter.codeEn(pt), style = MaterialTheme.typography.labelLarge, color = GrandmasterAccent, modifier = Modifier.width(36.dp))
                        Text(ChessNotationFormatter.codeId(pt), style = MaterialTheme.typography.labelLarge, color = V4Gold, modifier = Modifier.width(36.dp))
                        Text(pts, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(36.dp))
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Coordinates & Symbols explanation
            Text(
                text = if (isId) "Cara Baca Kolom C, F & Simbol" else "Reading Files (C, F) & Symbols",
                style = MaterialTheme.typography.titleMedium,
                color = GrandmasterAccent
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                GuideLine("A – H", if (isId) "Kolom / lajur kiri ke kanan (contoh: C = lajur ke-3, F = lajur ke-6)" else "Files left to right (e.g. C = 3rd file, F = 6th file)")
                GuideLine("1 – 8", if (isId) "Baris / rank dari sisi Putih (1) ke Hitam (8)" else "Ranks from White side (1) to Black side (8)")
                GuideLine("C4 / F7", if (isId) "Gabungan kolom + baris (mis. Gc4 = Gajah ke C4, Mxf7# = Ratu makan F7 skakmat)" else "File + Rank (e.g. Bc4 = Bishop to C4, Qxf7# = Queen takes F7 mate)")
                GuideLine("x", if (isId) "Makan bidak lawan (contoh: exf5 = pion makan di F5)" else "Capture (e.g. exf5)")
                GuideLine("+", if (isId) "Skak (Raja sedang diserang)" else "Check (King is attacked)")
                GuideLine("#", if (isId) "Skakmat (permainan selesai)" else "Checkmate (game over)")
                GuideLine("O-O", if (isId) "Rokade pendek (Raja + Benteng kanan)" else "Kingside castling")
                GuideLine("O-O-O", if (isId) "Rokade panjang (Raja + Benteng kiri)" else "Queenside castling")
                GuideLine("=Q / =M", if (isId) "Promosi pion menjadi Ratu/Menteri" else "Pawn promotion to Queen")
            }

            Spacer(modifier = Modifier.height(6.dp))
            LiquidGlassButton(
                text = if (isId) "Mengerti / Tutup" else "Got It / Close",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GuideLine(symbol: String, desc: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = GrandmasterAccent,
            modifier = Modifier.width(64.dp)
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
