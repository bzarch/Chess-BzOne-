package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.ChessMove
import com.example.core.model.GameMode
import com.example.core.model.GameStatus
import com.example.core.model.PieceColor
import com.example.core.model.PieceType
import com.example.core.model.PlayerSettings
import com.example.core.model.Square
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassModal
import com.example.core.ui.LiquidGlassButton
import com.example.core.ui.LocalBzoneStrings
import com.example.engine.ChessEngine
import com.example.engine.FenCodec
import com.example.online.OnlineRepository
import com.example.online.OnlineViewModel
import com.example.renderer2d.ChessBoard2D
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.V4Accent
import com.example.ui.theme.V4Gold
import kotlinx.coroutines.delay

@Composable
fun OnlineMatchScreen(
    onlineVm: OnlineViewModel,
    settings: PlayerSettings,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val user by onlineVm.currentUser.collectAsStateWithLifecycle()
    val room by onlineVm.activeRoom.collectAsStateWithLifecycle()
    val messages by onlineVm.activeRoomMessages.collectAsStateWithLifecycle()
    val feedback by onlineVm.feedback.collectAsStateWithLifecycle()

    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var pendingPromotions by remember { mutableStateOf<List<ChessMove>?>(null) }
    var chatText by remember { mutableStateOf("") }
    var showResignDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("stalling") }
    var reportNote by remember { mutableStateOf("") }

    BackHandler {
        onlineVm.watchActiveRoom(null)
        onBack()
    }

    val active = room
    if (active == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = V4Accent)
                Text(
                    text = if (s.isIndonesian) "Memuat ruang pertandingan..." else "Loading match room...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LiquidGlassButton(
                    text = if (s.isIndonesian) "Kembali" else "Back",
                    primary = false,
                    onClick = {
                        onlineVm.watchActiveRoom(null)
                        onBack()
                    }
                )
            }
        }
        return
    }

    val myUid = user?.uid ?: ""
    val isHostWhite = myUid.isNotBlank() && myUid == active.hostUid
    val isGuestBlack = myUid.isNotBlank() && myUid == active.guestUid
    val isPlayer = isHostWhite || isGuestBlack
    val isSpectator = !isPlayer
    val myColor = if (isGuestBlack) PieceColor.BLACK else PieceColor.WHITE
    val boardFlipped = isGuestBlack

    val gameState = remember(active.fen, active.moveCount) {
        FenCodec.fromFen(active.fen, GameMode.STANDARD)
    }
    val allLegalMoves = remember(gameState) { ChessEngine.generateLegalMoves(gameState) }
    val legalForSelected = remember(selectedSquare, allLegalMoves) {
        if (selectedSquare == null) emptyList()
        else allLegalMoves.filter { it.from == selectedSquare }
    }
    val isMyTurn = isPlayer && active.status == "playing" && gameState.sideToMove == myColor

    // Local smooth chess clock synchronized to Firestore snapshots
    val defaultBaseSec = remember(active.timeControl) { OnlineRepository.parseTimeControlSeconds(active.timeControl) }
    var whiteSec by remember(active.id, active.moveCount, active.whiteTimeSec) {
        mutableIntStateOf(active.whiteTimeSec ?: defaultBaseSec)
    }
    var blackSec by remember(active.id, active.moveCount, active.blackTimeSec) {
        mutableIntStateOf(active.blackTimeSec ?: defaultBaseSec)
    }

    LaunchedEffect(active.id, active.status, active.turn, active.moveCount) {
        while (active.status == "playing") {
            delay(1000L)
            if (active.turn == "w") {
                if (whiteSec > 0) whiteSec -= 1
            } else {
                if (blackSec > 0) blackSec -= 1
            }
        }
    }

    LaunchedEffect(active.moveCount) {
        selectedSquare = null
        pendingPromotions = null
    }

    fun executeMove(mv: ChessMove) {
        val nextState = ChessEngine.makeMove(gameState, mv)
        val newFen = FenCodec.toFen(nextState)
        val nextTurn = if (nextState.sideToMove == PieceColor.WHITE) "w" else "b"
        var newStatus = "playing"
        var winnerUid: String? = null
        var endReason: String? = null
        when (val st = nextState.status) {
            is GameStatus.Checkmate -> {
                newStatus = "finished"
                winnerUid = if (st.winner == PieceColor.WHITE) active.hostUid else active.guestUid
                endReason = "checkmate"
            }
            is GameStatus.Stalemate -> {
                newStatus = "finished"
                endReason = "stalemate"
            }
            is GameStatus.Draw -> {
                newStatus = "finished"
                endReason = st.reason.lowercase().replace(' ', '_').take(60)
            }
            else -> Unit
        }
        selectedSquare = null
        pendingPromotions = null
        onlineVm.submitOnlineMove(
            room = active,
            newFen = newFen,
            moveUci = mv.toUci(),
            nextTurn = nextTurn,
            newStatus = newStatus,
            winnerUid = winnerUid,
            endReason = endReason,
            whiteTimeSec = whiteSec,
            blackTimeSec = blackSec
        )
    }

    val opponentUid = if (isHostWhite) active.guestUid.orEmpty() else active.hostUid
    val opponentName = if (isHostWhite) (active.guestName ?: "Lawan") else active.hostName
    val myName = if (isHostWhite) active.hostName else (active.guestName ?: "Saya")
    val topPlayerName = if (boardFlipped) active.hostName else (active.guestName ?: "Menunggu...")
    val topClock = if (boardFlipped) whiteSec else blackSec
    val bottomPlayerName = if (boardFlipped) (active.guestName ?: "Menunggu...") else active.hostName
    val bottomClock = if (boardFlipped) blackSec else whiteSec
    val topActive = active.status == "playing" && ((boardFlipped && active.turn == "w") || (!boardFlipped && active.turn == "b"))
    val bottomActive = active.status == "playing" && ((boardFlipped && active.turn == "b") || (!boardFlipped && active.turn == "w"))

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    GlassIconCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (s.isIndonesian) "Kembali" else "Back",
                        onClick = {
                            onlineVm.watchActiveRoom(null)
                            onBack()
                        },
                        testTag = "online_match_back_button"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isSpectator) (if (s.isIndonesian) "MODE PENONTON LIVE" else "LIVE SPECTATOR") else "ONLINE MATCH",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                            color = if (isSpectator) V4Gold else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "TC ${active.timeControl} • ${active.status.uppercase()} • Langkah ${active.moveCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isSpectator) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = V4Gold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, V4Gold)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = V4Gold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("LIVE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                        }
                    }
                } else if (opponentUid.isNotBlank()) {
                    GlassIconCircleButton(
                        icon = Icons.Rounded.Report,
                        contentDescription = "Laporkan Fair Play",
                        onClick = { showReportDialog = true },
                        testTag = "online_match_report_button"
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            feedback?.let { fb ->
                Surface(
                    onClick = onlineVm::clearFeedback,
                    shape = RoundedCornerShape(12.dp),
                    color = if (fb.isError) MaterialTheme.colorScheme.errorContainer else V4Accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, if (fb.isError) MaterialTheme.colorScheme.error else V4Accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = fb.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (fb.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Finished banner
            if (active.status == "finished" || active.status == "cancelled") {
                val winnerText = when {
                    active.winnerUid == active.hostUid -> "Pemenang: ${active.hostName} (Putih)"
                    !active.winnerUid.isNullOrBlank() && active.winnerUid == active.guestUid -> "Pemenang: ${active.guestName ?: "Hitam"} (Hitam)"
                    active.status == "cancelled" -> "Room Dibatalkan"
                    else -> "Hasil: Remis (Draw)"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = V4Gold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, V4Gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(winnerText, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                        Text(
                            text = "Alasan: ${active.endReason ?: active.status} • ELO: ${if (active.eloSettled) "Sudah dihitung" else "Menunggu settlement admin"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Draw offer banner
            val drawBy = active.drawOfferBy.orEmpty()
            if (active.status == "playing" && drawBy.isNotBlank() && isPlayer) {
                if (drawBy == myUid) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberWarn.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AmberWarn),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Menunggu jawaban tawaran remis...", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            LiquidGlassButton(
                                text = "Tarik",
                                primary = false,
                                height = 48.dp,
                                onClick = { onlineVm.declineDraw(active) }
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = V4Accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, V4Accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Lawan menawarkan hasil Remis (Draw).", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassButton(
                                    text = "Terima Remis",
                                    primary = true,
                                    height = 48.dp,
                                    onClick = { onlineVm.acceptDraw(active) },
                                    modifier = Modifier.weight(1f)
                                )
                                LiquidGlassButton(
                                    text = "Tolak",
                                    primary = false,
                                    height = 48.dp,
                                    onClick = { onlineVm.declineDraw(active) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Top player bar
            PlayerClockBar(
                name = topPlayerName,
                roleLabel = if (boardFlipped) "PUTIH" else "HITAM",
                timeSec = topClock,
                active = topActive
            )

            // Interactive 2D Board
            ChessBoard2D(
                state = gameState,
                selectedSquare = selectedSquare,
                legalMoves = if (isMyTurn) legalForSelected else emptyList(),
                theme = settings.boardTheme,
                pieceTheme = settings.pieceTheme,
                flipped = boardFlipped,
                showLegalHints = true,
                showCoordinates = settings.showCoordinates,
                reduceAnimations = settings.reduceAnimations,
                coordinateStyle = settings.coordinateStyle,
                pieceLabelStyle = settings.pieceLabelStyle,
                useIndonesianNotation = settings.useIndonesianNotation,
                onSquareTap = { sq ->
                    if (!isMyTurn) return@ChessBoard2D
                    val curSel = selectedSquare
                    if (curSel != null) {
                        val matching = allLegalMoves.filter { it.from == curSel && it.to == sq }
                        if (matching.isNotEmpty()) {
                            if (matching.size > 1 && matching.first().promotion != null) {
                                pendingPromotions = matching
                            } else {
                                executeMove(matching.first())
                            }
                            return@ChessBoard2D
                        }
                    }
                    val piece = gameState.board[sq]
                    selectedSquare = if (piece != null && piece.color == myColor) sq else null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("online_match_board")
            )

            // Bottom player bar
            PlayerClockBar(
                name = bottomPlayerName,
                roleLabel = if (boardFlipped) "HITAM" else "PUTIH",
                timeSec = bottomClock,
                active = bottomActive
            )

            // Turn indicator
            val turnMsg = when {
                active.status == "waiting" -> if (s.isIndonesian) "Menunggu lawan bergabung..." else "Waiting for opponent..."
                active.status != "playing" -> if (s.isIndonesian) "Pertandingan selesai" else "Match finished"
                isMyTurn -> if (s.isIndonesian) "Giliran Kamu (${if (myColor == PieceColor.WHITE) "Putih" else "Hitam"})" else "Your turn"
                isSpectator -> if (s.isIndonesian) "Giliran ${if (active.turn == "w") "Putih" else "Hitam"}" else "Turn: ${if (active.turn == "w") "White" else "Black"}"
                else -> if (s.isIndonesian) "Menunggu langkah lawan..." else "Waiting for opponent's move..."
            }
            Text(
                text = turnMsg,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isMyTurn) EmeraldWin else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Action Controls for active player
            if (isPlayer && active.status == "playing") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Tawar Remis" else "Offer Draw",
                        icon = Icons.Rounded.Handshake,
                        primary = false,
                        height = 48.dp,
                        onClick = { onlineVm.offerDraw(active) },
                        testTag = "online_offer_draw_button",
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (s.isIndonesian) "Menyerah" else "Resign",
                        icon = Icons.Rounded.Flag,
                        primary = false,
                        accentColor = CrimsonCheck,
                        height = 48.dp,
                        onClick = { showResignDialog = true },
                        testTag = "online_resign_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Chat & Emotes Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (s.isIndonesian) "Chat & Emote Ruang" else "Room Chat & Emotes",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = V4Accent
                    )
                    if (messages.isEmpty()) {
                        Text(
                            text = if (s.isIndonesian) "Belum ada pesan. Sapa lawanmu!" else "No messages yet. Say hello!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                val isMe = msg.senderUid == myUid
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isMe) V4Accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${msg.senderName}:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isMe) V4Accent else V4Gold
                                    )
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Quick emote & phrase chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("🤝 Salam!", "🔥 Mantap!", "🤔 Mikir dulu", "👏 Bagus!", "🏆 GG!").forEach { preset ->
                            FilterChip(
                                selected = false,
                                onClick = { onlineVm.sendChat(active.id, preset, if (preset.length <= 12) "emote" else "chat") },
                                label = { Text(preset) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatText,
                            onValueChange = { chatText = it.take(120) },
                            placeholder = { Text(if (s.isIndonesian) "Tulis pesan..." else "Send message...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("online_chat_input")
                        )
                        GlassIconCircleButton(
                            icon = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Kirim Pesan",
                            onClick = {
                                val t = chatText.trim()
                                if (t.isNotEmpty()) {
                                    onlineVm.sendChat(active.id, t, "chat")
                                    chatText = ""
                                }
                            },
                            testTag = "online_chat_send_button"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Promotion picker dialog
    pendingPromotions?.let { promos ->
        GlassModal(onDismiss = { pendingPromotions = null }) {
            Text(
                text = if (s.isIndonesian) "Pilih Promosi Pion" else "Choose Promotion",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = V4Gold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    PieceType.QUEEN to "Q",
                    PieceType.ROOK to "R",
                    PieceType.BISHOP to "B",
                    PieceType.KNIGHT to "N"
                ).forEach { (pt, lbl) ->
                    val mv = promos.firstOrNull { it.promotion == pt }
                    if (mv != null) {
                        LiquidGlassButton(
                            text = lbl,
                            primary = pt == PieceType.QUEEN,
                            height = 48.dp,
                            onClick = { executeMove(mv) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // Resign confirmation modal
    if (showResignDialog) {
        GlassModal(onDismiss = { showResignDialog = false }) {
            Text("Konfirmasi Menyerah", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CrimsonCheck)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Kamu akan dinyatakan kalah pada room ini ($myName vs $opponentName).", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = "Ya, Menyerah",
                    primary = true,
                    accentColor = CrimsonCheck,
                    height = 48.dp,
                    onClick = {
                        showResignDialog = false
                        onlineVm.resignOnlineRoom(active)
                    },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Batal",
                    primary = false,
                    height = 48.dp,
                    onClick = { showResignDialog = false },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Fair-Play Report Modal
    if (showReportDialog) {
        GlassModal(onDismiss = { showReportDialog = false }) {
            Text("Laporkan Fair Play", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = V4Gold)
            Text("Target: $opponentName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("stalling" to "Mengulur Waktu", "cheating" to "Curang", "abuse" to "Chat Kasar", "other" to "Lainnya").forEach { (k, lbl) ->
                    FilterChip(selected = reportReason == k, onClick = { reportReason = k }, label = { Text(lbl) })
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = reportNote,
                onValueChange = { reportNote = it.take(400) },
                label = { Text("Catatan singkat untuk Admin") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = "Kirim Laporan",
                    primary = true,
                    height = 48.dp,
                    onClick = {
                        onlineVm.submitReport(opponentUid, opponentName, active.id, reportReason, reportNote)
                        reportNote = ""
                        showReportDialog = false
                    },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Batal",
                    primary = false,
                    height = 48.dp,
                    onClick = { showReportDialog = false },
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }
}

@Composable
private fun PlayerClockBar(
    name: String,
    roleLabel: String,
    timeSec: Int,
    active: Boolean
) {
    val mm = (timeSec / 60).coerceAtLeast(0)
    val ss = (timeSec % 60).coerceAtLeast(0)
    val formatted = "%02d:%02d".format(mm, ss)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) V4Accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (active) V4Accent else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (roleLabel == "PUTIH") Color(0xFFF1F5F9) else Color(0xFF1E293B))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = roleLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = if (roleLabel == "PUTIH") Color(0xFF0F172A) else Color(0xFFF8FAFC)
                    )
                }
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (active && timeSec <= 20) CrimsonCheck else if (active) V4Gold else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
