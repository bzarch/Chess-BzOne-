package com.example.renderer2d

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.BoardTheme
import com.example.core.model.ChessMove
import com.example.core.model.ChessPiece
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.core.model.PieceTheme
import com.example.core.model.PieceType
import com.example.core.model.Square
import com.example.core.ui.ChessNotationFormatter
import com.example.core.ui.CoordinateStyle
import com.example.core.ui.PieceLabelStyle
import com.example.engine.ChessEngine
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalViolet
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChessBoard2D(
    state: GameState,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    theme: BoardTheme,
    pieceTheme: PieceTheme,
    flipped: Boolean,
    showLegalHints: Boolean,
    showCoordinates: Boolean = true,
    reduceAnimations: Boolean = false,
    viewerColor: PieceColor = PieceColor.WHITE,
    hintMove: ChessMove? = null,
    bestMoveArrow: ChessMove? = null,
    threatSquares: List<Square> = emptyList(),
    swapSource: Square? = null,
    premoveFrom: Square? = null,
    premoveTo: Square? = null,
    coordinateStyle: String = "OUTER_BOLD",
    pieceLabelStyle: String = "OFF",
    useIndonesianNotation: Boolean = false,
    onSquareTap: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(theme) { paletteFor(theme) }
    val textMeasurer = rememberTextMeasurer()
    val effectiveCoordStyle = if (!showCoordinates) CoordinateStyle.OFF else CoordinateStyle.fromId(coordinateStyle)
    val effectivePieceLabel = remember(pieceLabelStyle) { PieceLabelStyle.fromId(pieceLabelStyle) }
    val visibleSquares = remember(state.board, state.mode, viewerColor) {
        if (state.mode == GameMode.FOG_OF_WAR) {
            ChessEngine.computeVisibleSquares(state, viewerColor)
        } else null
    }
    val checkSquare = (state.status as? GameStatus.Check)?.let { state.kingSquare(it.side) }
        ?: (state.status as? GameStatus.Checkmate)?.let { state.kingSquare(it.winner.opposite()) }

    val pulseAlpha by animateFloatAsState(
        targetValue = if (selectedSquare != null) 0.55f else 0f,
        animationSpec = spring(),
        label = "selectPulse"
    )

    // Smooth slide & explosion animation when lastMove changes
    val lastMoveKey = state.history.size to state.lastMove()?.toUci()
    val moveAnim = remember { Animatable(1f) }
    LaunchedEffect(lastMoveKey, reduceAnimations) {
        if (state.history.isNotEmpty()) {
            if (reduceAnimations) {
                moveAnim.snapTo(1f)
            } else {
                moveAnim.snapTo(0f)
                moveAnim.animateTo(1f, animationSpec = tween(220, easing = FastOutSlowInEasing))
            }
        }
    }

    var draggingFrom by remember { mutableStateOf<Square?>(null) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }

    val aspect = state.width.toFloat() / state.height.toFloat()
    val shape = RoundedCornerShape(20.dp)

    val outerCoords = effectiveCoordStyle == CoordinateStyle.OUTER_BOLD
    val frameTextColor = remember(palette.frameColor) {
        val lum = palette.frameColor.red * 0.299f + palette.frameColor.green * 0.587f + palette.frameColor.blue * 0.114f
        if (lum < 0.5f) Color(0xFFF1E8D6) else Color(0xFF1A1F29)
    }

    Column(
        modifier = modifier
            .aspectRatio(aspect)
            .shadow(16.dp, shape, spotColor = palette.accent.copy(alpha = 0.25f))
            .clip(shape)
            .background(palette.frameColor)
            .border(1.5.dp, palette.frameBorder.copy(alpha = 0.55f), shape)
            .padding(if (outerCoords) 4.dp else 6.dp)
            .testTag("chess_board_2d")
    ) {
        if (outerCoords) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp)
                    .height(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until state.width) {
                    val f = if (flipped) state.width - 1 - col else col
                    Text(
                        text = ('A' + f).toString(),
                        color = frameTextColor.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (outerCoords) {
                Column(
                    modifier = Modifier
                        .width(15.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    for (row in 0 until state.height) {
                        val r = if (flipped) row else state.height - 1 - row
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${r + 1}",
                                color = frameTextColor.copy(alpha = 0.85f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(state.width, state.height, flipped) {
                    detectTapGestures { offset ->
                        val cellW = size.width.toFloat() / state.width
                        val cellH = size.height.toFloat() / state.height
                        val col = (offset.x / cellW).toInt().coerceIn(0, state.width - 1)
                        val row = (offset.y / cellH).toInt().coerceIn(0, state.height - 1)
                        val file = if (flipped) state.width - 1 - col else col
                        val rank = if (flipped) row else state.height - 1 - row
                        onSquareTap(Square(file, rank))
                    }
                }
                .pointerInput(state.width, state.height, flipped, state.board) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val cellW = size.width.toFloat() / state.width
                            val cellH = size.height.toFloat() / state.height
                            val col = (offset.x / cellW).toInt().coerceIn(0, state.width - 1)
                            val row = (offset.y / cellH).toInt().coerceIn(0, state.height - 1)
                            val file = if (flipped) state.width - 1 - col else col
                            val rank = if (flipped) row else state.height - 1 - row
                            val sq = Square(file, rank)
                            if (state.board[sq] != null) {
                                draggingFrom = sq
                                dragPosition = offset
                                onSquareTap(sq)
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragPosition = change.position
                        },
                        onDragEnd = {
                            val pos = dragPosition
                            val from = draggingFrom
                            draggingFrom = null
                            dragPosition = null
                            if (pos != null && from != null) {
                                val cellW = size.width.toFloat() / state.width
                                val cellH = size.height.toFloat() / state.height
                                val col = (pos.x / cellW).toInt().coerceIn(0, state.width - 1)
                                val row = (pos.y / cellH).toInt().coerceIn(0, state.height - 1)
                                val file = if (flipped) state.width - 1 - col else col
                                val rank = if (flipped) row else state.height - 1 - row
                                val dest = Square(file, rank)
                                if (dest != from) onSquareTap(dest)
                            }
                        },
                        onDragCancel = {
                            draggingFrom = null
                            dragPosition = null
                        }
                    )
                }
        ) {
            val cellW = size.width / state.width
            val cellH = size.height / state.height
            val lastMove = state.lastMove()
            val targetMap = legalMoves.associateBy { it.to }

            for (r in 0 until state.height) {
                for (f in 0 until state.width) {
                    val sq = Square(f, r)
                    val col = if (flipped) state.width - 1 - f else f
                    val row = if (flipped) r else state.height - 1 - r
                    val topLeft = Offset(col * cellW, row * cellH)
                    val isLight = (f + r) % 2 == 1
                    val baseColor = if (isLight) palette.lightSquare else palette.darkSquare

                    drawRect(
                        color = baseColor,
                        topLeft = topLeft,
                        size = Size(cellW, cellH)
                    )
                    drawSquareTexture(
                        textureStyle = palette.textureStyle,
                        isLight = isLight,
                        topLeft = topLeft,
                        cellW = cellW,
                        cellH = cellH,
                        seed = f * 31 + r * 17,
                        accent = palette.accent
                    )

                    // King of the Hill center glow
                    if (state.mode == GameMode.KING_OF_THE_HILL && f in 3..4 && r in 3..4) {
                        drawRect(
                            color = AmberWarn.copy(alpha = 0.24f),
                            topLeft = topLeft,
                            size = Size(cellW, cellH)
                        )
                        drawRect(
                            color = AmberWarn.copy(alpha = 0.65f),
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellW - 4f, cellH - 4f),
                            style = Stroke(width = 2f)
                        )
                    }

                    // Last move highlight
                    if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                        drawRect(color = palette.lastMoveTint, topLeft = topLeft, size = Size(cellW, cellH))
                    }

                    // Queued premove highlight
                    if (sq == premoveFrom || sq == premoveTo) {
                        drawRect(color = AmberWarn.copy(alpha = 0.34f), topLeft = topLeft, size = Size(cellW, cellH))
                        drawRect(
                            color = AmberWarn.copy(alpha = 0.85f),
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellW - 4f, cellH - 4f),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Selected square glow
                    if (sq == selectedSquare || sq == swapSource) {
                        val c = if (sq == swapSource) RoyalViolet else palette.accent
                        drawRect(color = c.copy(alpha = pulseAlpha.coerceAtLeast(0.42f)), topLeft = topLeft, size = Size(cellW, cellH))
                    }

                    // Check crimson halo
                    if (sq == checkSquare) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(CrimsonCheck.copy(alpha = 0.85f), CrimsonCheck.copy(alpha = 0.15f)),
                                center = Offset(topLeft.x + cellW / 2f, topLeft.y + cellH / 2f),
                                radius = cellW * 0.72f
                            ),
                            topLeft = topLeft,
                            size = Size(cellW, cellH)
                        )
                    }

                    // Shield crystal ring (BZONE Power Chess)
                    if (state.shieldedSquare == sq && state.mode == GameMode.BZONE_POWER) {
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.75f),
                            radius = minOf(cellW, cellH) * 0.46f,
                            center = Offset(topLeft.x + cellW / 2f, topLeft.y + cellH / 2f),
                            style = Stroke(width = 4f)
                        )
                    }

                    // Legal move dots & capture rings
                    if (showLegalHints && sq in targetMap) {
                        val mv = targetMap[sq]!!
                        val center = Offset(topLeft.x + cellW / 2f, topLeft.y + cellH / 2f)
                        if (mv.isCapture || state.board[sq] != null) {
                            drawCircle(
                                color = palette.accent.copy(alpha = 0.8f),
                                radius = minOf(cellW, cellH) * 0.42f,
                                center = center,
                                style = Stroke(width = cellW * 0.085f)
                            )
                        } else {
                            drawCircle(
                                color = palette.accent.copy(alpha = 0.72f),
                                radius = minOf(cellW, cellH) * 0.16f,
                                center = center
                            )
                        }
                    }

                    // Coordinates on outer edges (INNER corner mode)
                    if (effectiveCoordStyle == CoordinateStyle.INNER) {
                        val textColor = (if (isLight) palette.darkSquare else palette.lightSquare).copy(alpha = 0.86f)
                        if (col == 0) {
                            val lbl = "${r + 1}"
                            val layout = textMeasurer.measure(
                                lbl,
                                TextStyle(fontSize = (minOf(cellW, cellH) * 0.21f / density).sp, fontWeight = FontWeight.Bold, color = textColor)
                            )
                            drawText(layout, topLeft = topLeft + Offset(4f, 2f))
                        }
                        if (row == state.height - 1) {
                            val lbl = ('A' + f).toString()
                            val layout = textMeasurer.measure(
                                lbl,
                                TextStyle(fontSize = (minOf(cellW, cellH) * 0.21f / density).sp, fontWeight = FontWeight.Bold, color = textColor)
                            )
                            drawText(
                                layout,
                                topLeft = topLeft + Offset(cellW - layout.size.width - 4f, cellH - layout.size.height - 2f)
                            )
                        }
                    }

                    // Hanging piece / coach tactical threat highlight
                    if (sq in threatSquares) {
                        drawRect(
                            color = CrimsonCheck.copy(alpha = 0.22f),
                            topLeft = topLeft,
                            size = Size(cellW, cellH)
                        )
                        drawRect(
                            color = CrimsonCheck.copy(alpha = 0.78f),
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellW - 4f, cellH - 4f),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Piece rendering OR Fog of War shroud
                    val isFogged = visibleSquares != null && sq !in visibleSquares
                    if (isFogged) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xD8060E1B), Color(0xE80A1526))
                            ),
                            topLeft = topLeft,
                            size = Size(cellW, cellH)
                        )
                    } else {
                        val piece = state.board[sq]
                        if (piece != null && sq != draggingFrom) {
                            val isDisguised = state.mode == GameMode.MYSTERY_CHESS &&
                                piece.color != viewerColor && !piece.revealed
                            val drawTopLeft = if (lastMove != null && sq == lastMove.to && !lastMove.isDrop && moveAnim.value < 1f) {
                                val fCol = if (flipped) state.width - 1 - lastMove.from.file else lastMove.from.file
                                val fRow = if (flipped) lastMove.from.rank else state.height - 1 - lastMove.from.rank
                                val startTL = Offset(fCol * cellW, fRow * cellH)
                                Offset(
                                    startTL.x + (topLeft.x - startTL.x) * moveAnim.value,
                                    startTL.y + (topLeft.y - startTL.y) * moveAnim.value
                                )
                            } else topLeft

                            if (isDisguised) {
                                drawMysteryPiece(drawTopLeft, cellW, cellH, palette)
                            } else {
                                drawVectorChessPiece(
                                    piece = piece,
                                    topLeft = drawTopLeft,
                                    cellW = cellW,
                                    cellH = cellH,
                                    palette = palette,
                                    pieceTheme = pieceTheme
                                )
                                if (piece.isEvolved) {
                                    drawCircle(
                                        color = AmberWarn,
                                        radius = minOf(cellW, cellH) * 0.09f,
                                        center = drawTopLeft + Offset(cellW * 0.84f, cellH * 0.16f)
                                    )
                                }
                                // Optional piece name / code label pill for easy learning
                                val badgeText = ChessNotationFormatter.pieceBadgeText(piece.type, effectivePieceLabel, useIndonesianNotation)
                                if (badgeText != null && cellW >= 32f) {
                                    val fsSp = if (effectivePieceLabel == PieceLabelStyle.NAME) {
                                        (minOf(cellW, cellH) * 0.135f / density).coerceIn(6.5f, 10f)
                                    } else {
                                        (minOf(cellW, cellH) * 0.17f / density).coerceIn(7.5f, 11f)
                                    }
                                    val layout = textMeasurer.measure(
                                        badgeText,
                                        TextStyle(
                                            fontSize = fsSp.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (piece.color == PieceColor.WHITE) Color(0xFF10151D) else Color(0xFFF4F6FA)
                                        )
                                    )
                                    val pillW = (layout.size.width + 8f).coerceAtMost(cellW - 2f)
                                    val pillH = layout.size.height + 2f
                                    val pillLeft = drawTopLeft.x + (cellW - pillW) / 2f
                                    val pillTop = drawTopLeft.y + cellH - pillH - 1.5f
                                    drawRoundRect(
                                        color = if (piece.color == PieceColor.WHITE) Color(0xE8F4F6FA) else Color(0xE810151D),
                                        topLeft = Offset(pillLeft, pillTop),
                                        size = Size(pillW, pillH),
                                        cornerRadius = CornerRadius(6f, 6f)
                                    )
                                    drawText(
                                        layout,
                                        topLeft = Offset(
                                            drawTopLeft.x + (cellW - layout.size.width) / 2f,
                                            pillTop + 1f
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Atomic Chess 3x3 capture shockwave animation
            if (state.mode == GameMode.ATOMIC && lastMove != null && lastMove.isCapture && moveAnim.value < 1f) {
                val eCol = if (flipped) state.width - 1 - lastMove.to.file else lastMove.to.file
                val eRow = if (flipped) lastMove.to.rank else state.height - 1 - lastMove.to.rank
                val center = Offset((eCol + 0.5f) * cellW, (eRow + 0.5f) * cellH)
                val blastRadius = cellW * (0.4f + moveAnim.value * 1.4f)
                drawCircle(
                    color = Color(0xFFFB7185).copy(alpha = (1f - moveAnim.value) * 0.85f),
                    radius = blastRadius,
                    center = center,
                    style = Stroke(width = 6f * (1f - moveAnim.value) + 2f)
                )
                drawCircle(
                    color = AmberWarn.copy(alpha = (1f - moveAnim.value) * 0.45f),
                    radius = blastRadius * 0.72f,
                    center = center
                )
            }

            // Active dragged piece floating smoothly under finger
            val dFrom = draggingFrom
            val dPos = dragPosition
            if (dFrom != null && dPos != null) {
                val dPiece = state.board[dFrom]
                if (dPiece != null) {
                    drawVectorChessPiece(
                        piece = dPiece,
                        topLeft = Offset(dPos.x - cellW * 0.55f, dPos.y - cellH * 0.75f),
                        cellW = cellW * 1.1f,
                        cellH = cellH * 1.1f,
                        palette = palette,
                        pieceTheme = pieceTheme
                    )
                }
            }

            // AI Coach Hint Arrow
            if (hintMove != null) {
                val startCol = if (flipped) state.width - 1 - hintMove.from.file else hintMove.from.file
                val startRow = if (flipped) hintMove.from.rank else state.height - 1 - hintMove.from.rank
                val endCol = if (flipped) state.width - 1 - hintMove.to.file else hintMove.to.file
                val endRow = if (flipped) hintMove.to.rank else state.height - 1 - hintMove.to.rank
                val start = Offset((startCol + 0.5f) * cellW, (startRow + 0.5f) * cellH)
                val end = Offset((endCol + 0.5f) * cellW, (endRow + 0.5f) * cellH)
                drawArrow(start, end, EmeraldWin.copy(alpha = 0.88f), strokeWidth = cellW * 0.12f)
            }
            // Analysis Best-Move Arrow
            if (bestMoveArrow != null) {
                val startCol = if (flipped) state.width - 1 - bestMoveArrow.from.file else bestMoveArrow.from.file
                val startRow = if (flipped) bestMoveArrow.from.rank else state.height - 1 - bestMoveArrow.from.rank
                val endCol = if (flipped) state.width - 1 - bestMoveArrow.to.file else bestMoveArrow.to.file
                val endRow = if (flipped) bestMoveArrow.to.rank else state.height - 1 - bestMoveArrow.to.rank
                val start = Offset((startCol + 0.5f) * cellW, (startRow + 0.5f) * cellH)
                val end = Offset((endCol + 0.5f) * cellW, (endRow + 0.5f) * cellH)
                drawArrow(start, end, ElectricCyan.copy(alpha = 0.88f), strokeWidth = cellW * 0.12f)
            }
        }
            }
            if (outerCoords) {
                Spacer(modifier = Modifier.width(15.dp))
            }
        }
        if (outerCoords) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp)
                    .height(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until state.width) {
                    val f = if (flipped) state.width - 1 - col else col
                    Text(
                        text = ('A' + f).toString(),
                        color = frameTextColor.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun MiniBoardPreview(
    theme: BoardTheme = BoardTheme.OBSIDIAN,
    pieceTheme: PieceTheme = PieceTheme.NEO_GLASS,
    accent: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    val palette = remember(theme) { paletteFor(theme) }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.frameColor)
            .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(2.dp)
            .clip(RoundedCornerShape(10.dp))
    ) {
        val cells = 6
        val cw = size.width / cells
        val ch = size.height / cells
        for (r in 0 until cells) {
            for (f in 0 until cells) {
                val isLight = (f + r) % 2 != 0
                val tl = Offset(f * cw, r * ch)
                drawRect(
                    color = if (isLight) palette.lightSquare else palette.darkSquare,
                    topLeft = tl,
                    size = Size(cw, ch)
                )
                drawSquareTexture(palette.textureStyle, isLight, tl, cw, ch, f * 13 + r * 7, palette.accent)
            }
        }
        val previewPieces = listOf(PieceType.ROOK, PieceType.KNIGHT, PieceType.QUEEN, PieceType.KING, PieceType.BISHOP, PieceType.ROOK)
        previewPieces.forEachIndexed { idx, pt ->
            drawVectorChessPiece(
                ChessPiece(PieceColor.BLACK, pt),
                Offset(idx * cw, 0f), cw, ch, palette, pieceTheme
            )
            drawVectorChessPiece(
                ChessPiece(PieceColor.WHITE, pt),
                Offset(idx * cw, (cells - 1) * ch), cw, ch, palette, pieceTheme
            )
        }
    }
}

@Composable
fun MiniPiecePreview(
    boardTheme: BoardTheme,
    pieceTheme: PieceTheme,
    accent: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    val palette = remember(boardTheme) { paletteFor(boardTheme) }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(palette.darkSquare, palette.lightSquare.copy(alpha = 0.85f))
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
    ) {
        val cw = size.width / 2f
        val ch = size.height
        drawVectorChessPiece(
            ChessPiece(PieceColor.WHITE, PieceType.KING),
            Offset(0f, 0f), cw, ch, palette, pieceTheme
        )
        drawVectorChessPiece(
            ChessPiece(PieceColor.BLACK, PieceType.KNIGHT),
            Offset(cw, 0f), cw, ch, palette, pieceTheme
        )
    }
}

private fun DrawScope.drawSquareTexture(
    textureStyle: BoardTextureStyle,
    isLight: Boolean,
    topLeft: Offset,
    cellW: Float,
    cellH: Float,
    seed: Int,
    accent: Color
) {
    when (textureStyle) {
        BoardTextureStyle.GLASS -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = if (isLight) 0.14f else 0.06f), Color.Transparent),
                    start = topLeft,
                    end = Offset(topLeft.x + cellW, topLeft.y + cellH * 0.65f)
                ),
                topLeft = topLeft,
                size = Size(cellW, cellH)
            )
        }
        BoardTextureStyle.WOOD -> {
            val grainColor = if (isLight) Color(0x18663D14) else Color(0x22261004)
            for (i in 1..3) {
                val y = topLeft.y + cellH * (i * 0.24f + ((seed + i * 5) % 7) * 0.01f)
                drawLine(
                    color = grainColor,
                    start = Offset(topLeft.x, y),
                    end = Offset(topLeft.x + cellW, y + (((seed + i) % 3) - 1) * 1.5f),
                    strokeWidth = (cellH * 0.03f).coerceAtLeast(1f)
                )
            }
        }
        BoardTextureStyle.MARBLE -> {
            val veinAlpha = if (isLight) 0.14f else 0.09f
            val veinColor = Color.White.copy(alpha = veinAlpha)
            val off = ((seed % 5) / 5f) * 0.35f
            drawLine(
                color = veinColor,
                start = Offset(topLeft.x + cellW * off, topLeft.y),
                end = Offset(topLeft.x + cellW * (0.65f + off * 0.4f), topLeft.y + cellH),
                strokeWidth = (cellW * 0.035f).coerceAtLeast(1f)
            )
            drawLine(
                color = veinColor.copy(alpha = veinAlpha * 0.6f),
                start = Offset(topLeft.x, topLeft.y + cellH * (0.35f + off)),
                end = Offset(topLeft.x + cellW, topLeft.y + cellH * (0.75f - off * 0.5f)),
                strokeWidth = (cellW * 0.02f).coerceAtLeast(0.8f)
            )
        }
        BoardTextureStyle.NEON -> {
            drawRect(
                color = accent.copy(alpha = if (isLight) 0.18f else 0.10f),
                topLeft = topLeft,
                size = Size(cellW, cellH),
                style = Stroke(width = 1f)
            )
        }
        BoardTextureStyle.STONE -> {
            val speck = if (isLight) Color(0x16000000) else Color(0x14FFFFFF)
            for (i in 0..2) {
                val sx = ((seed * 17 + i * 29) % 10) / 10f
                val sy = ((seed * 13 + i * 37) % 10) / 10f
                drawCircle(
                    color = speck,
                    radius = (cellW * 0.035f).coerceAtLeast(1f),
                    center = Offset(topLeft.x + cellW * sx, topLeft.y + cellH * sy)
                )
            }
        }
    }
}

private fun DrawScope.drawMysteryPiece(
    topLeft: Offset,
    cellW: Float,
    cellH: Float,
    palette: BoardPalette
) {
    val cx = topLeft.x + cellW / 2f
    val cy = topLeft.y + cellH / 2f
    val r = minOf(cellW, cellH) * 0.34f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(RoyalViolet.copy(alpha = 0.85f), Color(0xFF141B2D)),
            center = Offset(cx, cy - r * 0.2f),
            radius = r * 1.4f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = palette.accent.copy(alpha = 0.8f),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = cellW * 0.045f)
    )
    // Question silhouette dot + hook
    drawArc(
        color = Color.White,
        startAngle = 190f,
        sweepAngle = 220f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.28f, cy - r * 0.42f),
        size = Size(r * 0.56f, r * 0.48f),
        style = Stroke(width = cellW * 0.055f, cap = StrokeCap.Round)
    )
    drawCircle(color = Color.White, radius = r * 0.1f, center = Offset(cx, cy + r * 0.38f))
}

internal fun DrawScope.drawVectorChessPiece(
    piece: ChessPiece,
    topLeft: Offset,
    cellW: Float,
    cellH: Float,
    palette: BoardPalette,
    pieceTheme: PieceTheme
) {
    val w = minOf(cellW, cellH)
    val ox = topLeft.x + (cellW - w) / 2f
    val oy = topLeft.y + (cellH - w) / 2f
    fun pt(nx: Float, ny: Float) = Offset(ox + nx * w, oy + ny * w)

    val pStyle = pieceStyleFor(pieceTheme, palette)
    val isWhite = piece.color == PieceColor.WHITE
    val fillBrush = if (isWhite) {
        Brush.linearGradient(
            colors = listOf(pStyle.whiteTop, pStyle.whiteBottom),
            start = pt(0.28f, 0.14f),
            end = pt(0.76f, 0.86f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(pStyle.blackTop, pStyle.blackBottom),
            start = pt(0.28f, 0.14f),
            end = pt(0.76f, 0.86f)
        )
    }
    val strokeColor = if (isWhite) pStyle.whiteStroke else pStyle.blackStroke
    val specColor = if (isWhite) pStyle.whiteSpec else pStyle.blackSpec
    val glowColor = if (isWhite) pStyle.glowWhite else pStyle.glowBlack
    val strokeStyle = Stroke(width = (w * 0.044f).coerceAtLeast(1.3f), join = StrokeJoin.Round, cap = StrokeCap.Round)

    // Subtle ground contact shadow
    drawOval(
        color = Color(0x66000000),
        topLeft = pt(0.18f, 0.79f),
        size = Size(w * 0.64f, w * 0.14f)
    )
    // Optional luminous aura for Glass / Crystal / Gold / Holo skins
    if (glowColor != null && w >= 24f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, Color.Transparent),
                center = pt(0.50f, 0.56f),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = pt(0.50f, 0.56f)
        )
    }

    val path = Path()
    when (piece.type) {
        PieceType.PAWN -> {
            drawCircle(fillBrush, radius = w * 0.165f, center = pt(0.50f, 0.29f))
            drawCircle(strokeColor, radius = w * 0.165f, center = pt(0.50f, 0.29f), style = strokeStyle)
            // Specular highlight dot
            drawCircle(specColor.copy(alpha = 0.65f), radius = w * 0.048f, center = pt(0.44f, 0.24f))
            path.apply {
                moveTo(pt(0.30f, 0.83f).x, pt(0.30f, 0.83f).y)
                lineTo(pt(0.70f, 0.83f).x, pt(0.70f, 0.83f).y)
                quadraticTo(pt(0.62f, 0.64f).x, pt(0.62f, 0.64f).y, pt(0.59f, 0.46f).x, pt(0.59f, 0.46f).y)
                lineTo(pt(0.41f, 0.46f).x, pt(0.41f, 0.46f).y)
                quadraticTo(pt(0.38f, 0.64f).x, pt(0.38f, 0.64f).y, pt(0.30f, 0.83f).x, pt(0.30f, 0.83f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, strokeColor, style = strokeStyle)
            // Pedestal collar line
            drawLine(specColor.copy(alpha = 0.55f), pt(0.36f, 0.77f), pt(0.64f, 0.77f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        }
        PieceType.ROOK -> {
            path.apply {
                moveTo(pt(0.24f, 0.84f).x, pt(0.24f, 0.84f).y)
                lineTo(pt(0.76f, 0.84f).x, pt(0.76f, 0.84f).y)
                lineTo(pt(0.68f, 0.69f).x, pt(0.68f, 0.69f).y)
                lineTo(pt(0.64f, 0.36f).x, pt(0.64f, 0.36f).y)
                lineTo(pt(0.74f, 0.30f).x, pt(0.74f, 0.30f).y)
                lineTo(pt(0.74f, 0.17f).x, pt(0.74f, 0.17f).y)
                lineTo(pt(0.62f, 0.17f).x, pt(0.62f, 0.17f).y)
                lineTo(pt(0.62f, 0.25f).x, pt(0.62f, 0.25f).y)
                lineTo(pt(0.55f, 0.25f).x, pt(0.55f, 0.25f).y)
                lineTo(pt(0.55f, 0.17f).x, pt(0.55f, 0.17f).y)
                lineTo(pt(0.45f, 0.17f).x, pt(0.45f, 0.17f).y)
                lineTo(pt(0.45f, 0.25f).x, pt(0.45f, 0.25f).y)
                lineTo(pt(0.38f, 0.25f).x, pt(0.38f, 0.25f).y)
                lineTo(pt(0.38f, 0.17f).x, pt(0.38f, 0.17f).y)
                lineTo(pt(0.26f, 0.17f).x, pt(0.26f, 0.17f).y)
                lineTo(pt(0.26f, 0.30f).x, pt(0.26f, 0.30f).y)
                lineTo(pt(0.36f, 0.36f).x, pt(0.36f, 0.36f).y)
                lineTo(pt(0.32f, 0.69f).x, pt(0.32f, 0.69f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, strokeColor, style = strokeStyle)
            drawLine(specColor.copy(alpha = 0.55f), pt(0.38f, 0.42f), pt(0.36f, 0.68f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
            drawLine(specColor.copy(alpha = 0.55f), pt(0.30f, 0.77f), pt(0.70f, 0.77f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
        }
        PieceType.KNIGHT -> {
            path.apply {
                moveTo(pt(0.25f, 0.84f).x, pt(0.25f, 0.84f).y)
                lineTo(pt(0.76f, 0.84f).x, pt(0.76f, 0.84f).y)
                quadraticTo(pt(0.74f, 0.42f).x, pt(0.74f, 0.42f).y, pt(0.60f, 0.21f).x, pt(0.60f, 0.21f).y)
                lineTo(pt(0.49f, 0.22f).x, pt(0.49f, 0.22f).y)
                lineTo(pt(0.42f, 0.13f).x, pt(0.42f, 0.13f).y)
                lineTo(pt(0.36f, 0.27f).x, pt(0.36f, 0.27f).y)
                lineTo(pt(0.21f, 0.47f).x, pt(0.21f, 0.47f).y)
                quadraticTo(pt(0.24f, 0.58f).x, pt(0.24f, 0.58f).y, pt(0.34f, 0.54f).x, pt(0.34f, 0.54f).y)
                lineTo(pt(0.47f, 0.46f).x, pt(0.47f, 0.46f).y)
                quadraticTo(pt(0.44f, 0.62f).x, pt(0.44f, 0.62f).y, pt(0.29f, 0.72f).x, pt(0.29f, 0.72f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, strokeColor, style = strokeStyle)
            drawCircle(strokeColor, radius = w * 0.032f, center = pt(0.43f, 0.34f))
            drawLine(specColor.copy(alpha = 0.50f), pt(0.57f, 0.28f), pt(0.66f, 0.56f), strokeWidth = w * 0.028f, cap = StrokeCap.Round)
            drawLine(specColor.copy(alpha = 0.55f), pt(0.31f, 0.77f), pt(0.70f, 0.77f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        }
        PieceType.BISHOP -> {
            drawCircle(fillBrush, radius = w * 0.068f, center = pt(0.50f, 0.15f))
            drawCircle(strokeColor, radius = w * 0.068f, center = pt(0.50f, 0.15f), style = strokeStyle)
            path.apply {
                moveTo(pt(0.27f, 0.84f).x, pt(0.27f, 0.84f).y)
                lineTo(pt(0.73f, 0.84f).x, pt(0.73f, 0.84f).y)
                lineTo(pt(0.61f, 0.65f).x, pt(0.61f, 0.65f).y)
                quadraticTo(pt(0.69f, 0.42f).x, pt(0.69f, 0.42f).y, pt(0.50f, 0.21f).x, pt(0.50f, 0.21f).y)
                quadraticTo(pt(0.31f, 0.42f).x, pt(0.31f, 0.42f).y, pt(0.39f, 0.65f).x, pt(0.39f, 0.65f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, strokeColor, style = strokeStyle)
            drawLine(strokeColor, pt(0.41f, 0.42f), pt(0.58f, 0.50f), strokeWidth = w * 0.042f, cap = StrokeCap.Round)
            drawLine(specColor.copy(alpha = 0.55f), pt(0.34f, 0.77f), pt(0.66f, 0.77f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        }
        PieceType.QUEEN -> {
            path.apply {
                moveTo(pt(0.24f, 0.84f).x, pt(0.24f, 0.84f).y)
                lineTo(pt(0.76f, 0.84f).x, pt(0.76f, 0.84f).y)
                lineTo(pt(0.84f, 0.30f).x, pt(0.84f, 0.30f).y)
                lineTo(pt(0.66f, 0.52f).x, pt(0.66f, 0.52f).y)
                lineTo(pt(0.68f, 0.24f).x, pt(0.68f, 0.24f).y)
                lineTo(pt(0.56f, 0.47f).x, pt(0.56f, 0.47f).y)
                lineTo(pt(0.50f, 0.19f).x, pt(0.50f, 0.19f).y)
                lineTo(pt(0.44f, 0.47f).x, pt(0.44f, 0.47f).y)
                lineTo(pt(0.32f, 0.24f).x, pt(0.32f, 0.24f).y)
                lineTo(pt(0.34f, 0.52f).x, pt(0.34f, 0.52f).y)
                lineTo(pt(0.16f, 0.30f).x, pt(0.16f, 0.30f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, strokeColor, style = strokeStyle)
            listOf(pt(0.16f, 0.26f), pt(0.32f, 0.20f), pt(0.50f, 0.15f), pt(0.68f, 0.20f), pt(0.84f, 0.26f)).forEach {
                drawCircle(fillBrush, radius = w * 0.044f, center = it)
                drawCircle(strokeColor, radius = w * 0.044f, center = it, style = strokeStyle)
            }
            drawLine(specColor.copy(alpha = 0.60f), pt(0.28f, 0.76f), pt(0.72f, 0.76f), strokeWidth = w * 0.036f, cap = StrokeCap.Round)
        }
        PieceType.KING -> {
            // Refined cross finial
            drawLine(strokeColor, pt(0.50f, 0.09f), pt(0.50f, 0.29f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
            drawLine(strokeColor, pt(0.39f, 0.17f), pt(0.61f, 0.17f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
            path.apply {
                moveTo(pt(0.24f, 0.84f).x, pt(0.24f, 0.84f).y)
                lineTo(pt(0.76f, 0.84f).x, pt(0.76f, 0.84f).y)
                lineTo(pt(0.81f, 0.44f).x, pt(0.81f, 0.44f).y)
                quadraticTo(pt(0.71f, 0.27f).x, pt(0.71f, 0.27f).y, pt(0.50f, 0.39f).x, pt(0.50f, 0.39f).y)
                quadraticTo(pt(0.29f, 0.27f).x, pt(0.29f, 0.27f).y, pt(0.19f, 0.44f).x, pt(0.19f, 0.44f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, strokeColor, style = strokeStyle)
            drawLine(specColor.copy(alpha = 0.65f), pt(0.29f, 0.76f), pt(0.71f, 0.76f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
            drawCircle(specColor.copy(alpha = 0.55f), radius = w * 0.045f, center = pt(0.36f, 0.46f))
        }
        PieceType.ARCHBISHOP -> {
            drawCircle(RoyalViolet.copy(alpha = 0.28f), radius = w * 0.38f, center = pt(0.50f, 0.52f))
            path.apply {
                moveTo(pt(0.26f, 0.84f).x, pt(0.26f, 0.84f).y)
                lineTo(pt(0.74f, 0.84f).x, pt(0.74f, 0.84f).y)
                lineTo(pt(0.70f, 0.36f).x, pt(0.70f, 0.36f).y)
                lineTo(pt(0.50f, 0.14f).x, pt(0.50f, 0.14f).y)
                lineTo(pt(0.30f, 0.36f).x, pt(0.30f, 0.36f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, RoyalViolet, style = strokeStyle)
            drawRoundRect(RoyalViolet, pt(0.42f, 0.42f), Size(w * 0.16f, w * 0.24f), CornerRadius(6f, 6f), style = strokeStyle)
        }
        PieceType.CHANCELLOR -> {
            drawCircle(ElectricCyan.copy(alpha = 0.28f), radius = w * 0.38f, center = pt(0.50f, 0.52f))
            path.apply {
                moveTo(pt(0.24f, 0.84f).x, pt(0.24f, 0.84f).y)
                lineTo(pt(0.76f, 0.84f).x, pt(0.76f, 0.84f).y)
                lineTo(pt(0.76f, 0.24f).x, pt(0.76f, 0.24f).y)
                lineTo(pt(0.62f, 0.14f).x, pt(0.62f, 0.14f).y)
                lineTo(pt(0.50f, 0.26f).x, pt(0.50f, 0.26f).y)
                lineTo(pt(0.38f, 0.14f).x, pt(0.38f, 0.14f).y)
                lineTo(pt(0.24f, 0.24f).x, pt(0.24f, 0.24f).y)
                close()
            }
            drawPath(path, fillBrush, style = Fill)
            drawPath(path, ElectricCyan, style = strokeStyle)
            drawCircle(ElectricCyan, radius = w * 0.09f, center = pt(0.50f, 0.52f), style = strokeStyle)
        }
    }
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color, strokeWidth: Float) {
    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val headLen = strokeWidth * 2.4f
    val lineEnd = Offset(
        end.x - (headLen * 0.55f * cos(angle)).toFloat(),
        end.y - (headLen * 0.55f * sin(angle)).toFloat()
    )
    drawLine(color = color, start = start, end = lineEnd, strokeWidth = strokeWidth, cap = StrokeCap.Round)
    val left = Offset(
        end.x - (headLen * cos(angle - PI / 6)).toFloat(),
        end.y - (headLen * sin(angle - PI / 6)).toFloat()
    )
    val right = Offset(
        end.x - (headLen * cos(angle + PI / 6)).toFloat(),
        end.y - (headLen * sin(angle + PI / 6)).toFloat()
    )
    val p = Path().apply {
        moveTo(end.x, end.y)
        lineTo(left.x, left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawPath(p, color)
}
