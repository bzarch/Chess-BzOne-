package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.BoardTheme
import com.example.core.model.CommanderSkin
import com.example.core.model.PieceTheme
import com.example.core.model.RobotSkin
import com.example.core.model.StageEnvironment
import com.example.core.model.TableTheme
import com.example.core.ui.GlassBottomSheet
import com.example.core.ui.LocalBzoneStrings
import com.example.renderer2d.MiniBoardPreview
import com.example.renderer2d.MiniPiecePreview
import com.example.renderer2d.commanderStyleFor
import com.example.renderer2d.robotStyleFor
import com.example.renderer2d.tableStyleFor
import com.example.renderer3d.envPreviewFor
import com.example.ui.theme.GrandmasterAccent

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
                color = if (selected) GrandmasterAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                shape = shape,
                modifier = Modifier
                    .width(92.dp)
                    .testTag("board_skin_${theme.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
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
                        accent = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(68.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SkinItemLabel(title = theme.title, selected = selected)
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
                color = if (selected) GrandmasterAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                shape = shape,
                modifier = Modifier
                    .width(98.dp)
                    .testTag("piece_skin_${pt.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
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
                        accent = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SkinItemLabel(title = pt.title, selected = selected)
                }
            }
        }
    }
}

@Composable
fun TableSkinCarousel(
    selectedTable: TableTheme,
    onSelect: (TableTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TableTheme.entries.forEach { table ->
            val selected = selectedTable == table
            val st = tableStyleFor(table)
            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = if (selected) GrandmasterAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                shape = shape,
                modifier = Modifier
                    .width(102.dp)
                    .testTag("table_skin_${table.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
                        shape = shape
                    )
                    .clickable { onSelect(table) }
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        // Table top slab
                        drawRoundRect(
                            color = st.previewTop,
                            topLeft = Offset(w * 0.08f, h * 0.18f),
                            size = Size(w * 0.84f, h * 0.40f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        // Trim inlay
                        drawRoundRect(
                            color = st.previewTrim,
                            topLeft = Offset(w * 0.08f, h * 0.18f),
                            size = Size(w * 0.84f, h * 0.40f),
                            cornerRadius = CornerRadius(6f, 6f),
                            style = Stroke(width = 3f)
                        )
                        // Legs or pedestal
                        val legColor = Color(st.glLegRgb[0], st.glLegRgb[1], st.glLegRgb[2])
                        if (st.isPedestal) {
                            drawRect(legColor, Offset(w * 0.42f, h * 0.58f), Size(w * 0.16f, h * 0.28f))
                            drawRoundRect(legColor, Offset(w * 0.24f, h * 0.84f), Size(w * 0.52f, h * 0.10f), CornerRadius(3f, 3f))
                        } else {
                            drawRect(legColor, Offset(w * 0.16f, h * 0.58f), Size(w * 0.10f, h * 0.34f))
                            drawRect(legColor, Offset(w * 0.74f, h * 0.58f), Size(w * 0.10f, h * 0.34f))
                        }
                        // Tiny board silhouette sitting on table
                        drawRect(st.previewTrim.copy(alpha = 0.75f), Offset(w * 0.28f, h * 0.08f), Size(w * 0.44f, h * 0.12f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SkinItemLabel(
                        title = if (s.isIndonesian) table.titleId else table.titleEn,
                        selected = selected
                    )
                }
            }
        }
    }
}

@Composable
fun RobotSkinCarousel(
    selectedRobot: RobotSkin,
    onSelect: (RobotSkin) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RobotSkin.entries.forEach { robot ->
            val selected = selectedRobot == robot
            val rs = robotStyleFor(robot)
            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = if (selected) GrandmasterAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                shape = shape,
                modifier = Modifier
                    .width(102.dp)
                    .testTag("robot_skin_${robot.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
                        shape = shape
                    )
                    .clickable { onSelect(robot) }
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        // Antennae + crown crest
                        drawRect(rs.previewVisor, Offset(cx - w * 0.22f, h * 0.04f), Size(3f, h * 0.20f))
                        drawRect(rs.previewVisor, Offset(cx + w * 0.22f - 3f, h * 0.04f), Size(3f, h * 0.20f))
                        drawRect(rs.previewSecondary, Offset(cx - w * 0.04f, h * 0.05f), Size(w * 0.08f, h * 0.12f))
                        // Robot head
                        drawRoundRect(
                            color = rs.previewPrimary,
                            topLeft = Offset(cx - w * 0.20f, h * 0.16f),
                            size = Size(w * 0.40f, h * 0.34f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        // Visor bar + glowing eyes
                        drawRoundRect(
                            color = Color(0xFF0E131B),
                            topLeft = Offset(cx - w * 0.15f, h * 0.24f),
                            size = Size(w * 0.30f, h * 0.14f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawCircle(rs.previewVisor, radius = h * 0.05f, center = Offset(cx - w * 0.07f, h * 0.31f))
                        drawCircle(rs.previewVisor, radius = h * 0.05f, center = Offset(cx + w * 0.07f, h * 0.31f))
                        // Shoulders & torso
                        drawRoundRect(
                            color = rs.previewSecondary,
                            topLeft = Offset(cx - w * 0.30f, h * 0.56f),
                            size = Size(w * 0.60f, h * 0.38f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        // Chest core glow
                        drawRoundRect(
                            color = rs.previewVisor,
                            topLeft = Offset(cx - w * 0.07f, h * 0.66f),
                            size = Size(w * 0.14f, h * 0.14f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SkinItemLabel(
                        title = if (s.isIndonesian) robot.titleId else robot.titleEn,
                        selected = selected
                    )
                }
            }
        }
    }
}

@Composable
fun CommanderSkinCarousel(
    selectedCommander: CommanderSkin,
    onSelect: (CommanderSkin) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CommanderSkin.entries.forEach { skin ->
            val selected = selectedCommander == skin
            val cs = commanderStyleFor(skin)
            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = if (selected) GrandmasterAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                shape = shape,
                modifier = Modifier
                    .width(104.dp)
                    .testTag("commander_skin_${skin.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
                        shape = shape
                    )
                    .clickable { onSelect(skin) }
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        // Officer cap / crown
                        drawRoundRect(
                            color = cs.previewCoat,
                            topLeft = Offset(cx - w * 0.18f, h * 0.06f),
                            size = Size(w * 0.36f, h * 0.14f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawCircle(cs.previewTrim, radius = h * 0.04f, center = Offset(cx, h * 0.12f))
                        // Head
                        drawCircle(
                            color = Color(cs.glSkinRgb[0], cs.glSkinRgb[1], cs.glSkinRgb[2]),
                            radius = h * 0.15f,
                            center = Offset(cx, h * 0.32f)
                        )
                        // Visor bar
                        drawRoundRect(
                            color = cs.previewAccent,
                            topLeft = Offset(cx - w * 0.12f, h * 0.28f),
                            size = Size(w * 0.24f, h * 0.07f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        // Tailored coat shoulders & torso
                        drawRoundRect(
                            color = cs.previewCoat,
                            topLeft = Offset(cx - w * 0.30f, h * 0.52f),
                            size = Size(w * 0.60f, h * 0.42f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        // Epaulettes & gold lapel sash
                        drawCircle(cs.previewTrim, radius = h * 0.06f, center = Offset(cx - w * 0.25f, h * 0.56f))
                        drawCircle(cs.previewTrim, radius = h * 0.06f, center = Offset(cx + w * 0.25f, h * 0.56f))
                        drawRect(cs.previewTrim, Offset(cx - w * 0.04f, h * 0.54f), Size(w * 0.08f, h * 0.34f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SkinItemLabel(
                        title = if (s.isIndonesian) skin.titleId else skin.titleEn,
                        selected = selected
                    )
                }
            }
        }
    }
}

@Composable
fun EnvironmentSkinCarousel(
    selectedEnv: StageEnvironment,
    onSelect: (StageEnvironment) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StageEnvironment.entries.forEach { env ->
            val selected = selectedEnv == env
            val pal = envPreviewFor(env)
            val shape = RoundedCornerShape(16.dp)
            Surface(
                color = if (selected) GrandmasterAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                shape = shape,
                modifier = Modifier
                    .width(114.dp)
                    .testTag("stage_env_${env.id}")
                    .clip(shape)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) GrandmasterAccent else MaterialTheme.colorScheme.outline,
                        shape = shape
                    )
                    .clickable { onSelect(env) }
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        val w = size.width
                        val h = size.height
                        drawRect(pal.sky, Offset.Zero, Size(w, h * 0.58f))
                        drawRect(pal.horizon, Offset(0f, h * 0.58f), Size(w, h * 0.42f))
                        drawCircle(pal.accent.copy(alpha = 0.85f), radius = h * 0.20f, center = Offset(w * 0.5f, h * 0.50f))
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(w * 0.22f, h * 0.68f),
                            size = Size(w * 0.56f, h * 0.18f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SkinItemLabel(
                        title = if (s.isIndonesian) env.titleId else env.titleEn,
                        selected = selected
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinItemLabel(title: String, selected: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = GrandmasterAccent,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SkinPickerSheet(
    boardTheme: BoardTheme,
    pieceTheme: PieceTheme,
    tableTheme: TableTheme = TableTheme.WALNUT_CLUB,
    robotSkin: RobotSkin = RobotSkin.CHROME_TITAN,
    commanderSkin: CommanderSkin = CommanderSkin.ADMIRAL_CYAN,
    stageEnvironment: StageEnvironment = StageEnvironment.TOURNAMENT,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onSelectPieceTheme: (PieceTheme) -> Unit,
    onSelectTableTheme: (TableTheme) -> Unit = {},
    onSelectRobotSkin: (RobotSkin) -> Unit = {},
    onSelectCommanderSkin: (CommanderSkin) -> Unit = {},
    onSelectEnvironment: (StageEnvironment) -> Unit = {},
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
                tint = GrandmasterAccent,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = if (s.isIndonesian) "Galeri Skin & Latar Lengkap" else "Full Skin & Venue Gallery",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (s.isIndonesian) {
                        "${BoardTheme.entries.size} papan • ${PieceTheme.entries.size} bidak • ${TableTheme.entries.size} meja • ${RobotSkin.entries.size} robot • ${CommanderSkin.entries.size} cmd • ${StageEnvironment.entries.size} latar"
                    } else {
                        "${BoardTheme.entries.size} boards • ${PieceTheme.entries.size} pieces • ${TableTheme.entries.size} tables • ${RobotSkin.entries.size} robots • ${CommanderSkin.entries.size} cmd • ${StageEnvironment.entries.size} venues"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            if (s.isIndonesian) "Latar Suasana 3D (${StageEnvironment.entries.size})" else "3D Stage Venues (${StageEnvironment.entries.size})",
            style = MaterialTheme.typography.labelLarge,
            color = GrandmasterAccent
        )
        Spacer(modifier = Modifier.height(8.dp))
        EnvironmentSkinCarousel(selectedEnv = stageEnvironment, onSelect = onSelectEnvironment)

        Spacer(modifier = Modifier.height(14.dp))
        Text("${s.boardTheme} (${BoardTheme.entries.size})", style = MaterialTheme.typography.labelLarge, color = GrandmasterAccent)
        Spacer(modifier = Modifier.height(8.dp))
        BoardSkinCarousel(selectedTheme = boardTheme, pieceTheme = pieceTheme, onSelect = onSelectBoardTheme)

        Spacer(modifier = Modifier.height(14.dp))
        Text("${s.pieceTheme} (${PieceTheme.entries.size})", style = MaterialTheme.typography.labelLarge, color = GrandmasterAccent)
        Spacer(modifier = Modifier.height(8.dp))
        PieceSkinCarousel(boardTheme = boardTheme, selectedPieceTheme = pieceTheme, onSelect = onSelectPieceTheme)

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            if (s.isIndonesian) "Skin Meja 3D (${TableTheme.entries.size})" else "3D Table Skins (${TableTheme.entries.size})",
            style = MaterialTheme.typography.labelLarge,
            color = GrandmasterAccent
        )
        Spacer(modifier = Modifier.height(8.dp))
        TableSkinCarousel(selectedTable = tableTheme, onSelect = onSelectTableTheme)

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            if (s.isIndonesian) "Skin Robot AI 3D (${RobotSkin.entries.size})" else "3D AI Robot Skins (${RobotSkin.entries.size})",
            style = MaterialTheme.typography.labelLarge,
            color = GrandmasterAccent
        )
        Spacer(modifier = Modifier.height(8.dp))
        RobotSkinCarousel(selectedRobot = robotSkin, onSelect = onSelectRobotSkin)

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            if (s.isIndonesian) "Skin Commander 3D (${CommanderSkin.entries.size})" else "3D Commander Skins (${CommanderSkin.entries.size})",
            style = MaterialTheme.typography.labelLarge,
            color = GrandmasterAccent
        )
        Spacer(modifier = Modifier.height(8.dp))
        CommanderSkinCarousel(selectedCommander = commanderSkin, onSelect = onSelectCommanderSkin)
        Spacer(modifier = Modifier.height(8.dp))
    }
}
