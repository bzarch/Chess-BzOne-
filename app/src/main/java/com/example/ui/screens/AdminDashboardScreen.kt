package com.example.ui.screens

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
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.ui.GlassIconCircleButton
import com.example.core.ui.GlassModal
import com.example.core.ui.LiquidGlassButton
import com.example.online.FairPlayReport
import com.example.online.OnlineAuthHelper
import com.example.online.OnlinePlayerProfile
import com.example.online.OnlineRepository
import com.example.online.OnlineTournamentCup
import com.example.online.OnlineUiState
import com.example.online.OnlineViewModel
import com.example.ui.theme.V4Accent
import com.example.ui.theme.V4Gold

@Composable
fun AdminDashboardScreen(
    onlineVm: OnlineViewModel,
    onOpenRoom: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val isAdmin by onlineVm.isAdmin.collectAsStateWithLifecycle()
    val user by onlineVm.currentUser.collectAsStateWithLifecycle()
    val feedback by onlineVm.feedback.collectAsStateWithLifecycle()
    val config by onlineVm.systemConfig.collectAsStateWithLifecycle()
    val cupsState by onlineVm.tournaments.collectAsStateWithLifecycle()
    val usersState by onlineVm.adminUsers.collectAsStateWithLifecycle()
    val roomsState by onlineVm.adminRooms.collectAsStateWithLifecycle()
    val annsState by onlineVm.adminAnnouncements.collectAsStateWithLifecycle()
    val reportsState by onlineVm.adminReports.collectAsStateWithLifecycle()
    val logsState by onlineVm.adminLogs.collectAsStateWithLifecycle()
    val cupEntries by onlineVm.selectedCupEntries.collectAsStateWithLifecycle()
    val cupPairings by onlineVm.selectedCupPairings.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingPlayer by remember { mutableStateOf<OnlinePlayerProfile?>(null) }
    var inboxTargetPlayer by remember { mutableStateOf<OnlinePlayerProfile?>(null) }
    var managingEntriesCup by remember { mutableStateOf<OnlineTournamentCup?>(null) }
    var cupModalTab by remember { mutableIntStateOf(0) } // 0=Peserta, 1=Pairing, 2=Klasemen

    LaunchedEffect(managingEntriesCup?.id) {
        onlineVm.watchTournamentDetails(managingEntriesCup?.id)
        cupModalTab = 0
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassIconCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        onClick = onBack,
                        testTag = "admin_back_button"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ADMIN DASHBOARD",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = V4Gold
                        )
                        Text(
                            text = user?.email ?: OnlineAuthHelper.ADMIN_EMAIL,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = V4Gold, modifier = Modifier.size(26.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))

            if (!isAdmin) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Akses Ditolak", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Dashboard Admin hanya dapat dibuka oleh akun Google terverifikasi ${OnlineAuthHelper.ADMIN_EMAIL}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                return@Column
            }

            feedback?.let { fb ->
                Surface(
                    onClick = onlineVm::clearFeedback,
                    shape = RoundedCornerShape(12.dp),
                    color = if (fb.isError) MaterialTheme.colorScheme.errorContainer else V4Accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, if (fb.isError) MaterialTheme.colorScheme.error else V4Accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = fb.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (fb.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            val cups = (cupsState as? OnlineUiState.Success)?.data ?: emptyList()
            val users = (usersState as? OnlineUiState.Success)?.data ?: emptyList()
            val rooms = (roomsState as? OnlineUiState.Success)?.data ?: emptyList()
            val anns = (annsState as? OnlineUiState.Success)?.data ?: emptyList()
            val reports = (reportsState as? OnlineUiState.Success)?.data ?: emptyList()
            val logs = (logsState as? OnlineUiState.Success)?.data ?: emptyList()
            val openReports = reports.count { it.status == "open" }

            // 8 Admin V2 tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    Triple(0, "Ringkasan", Icons.Rounded.Dashboard),
                    Triple(1, "Cup", Icons.Rounded.EmojiEvents),
                    Triple(2, "Pemain", Icons.Rounded.People),
                    Triple(3, "Room", Icons.Rounded.MeetingRoom),
                    Triple(4, "Siaran", Icons.Rounded.Campaign),
                    Triple(5, if (openReports > 0) "Laporan ($openReports)" else "Laporan", Icons.Rounded.Report),
                    Triple(6, "Ekspor", Icons.Rounded.Download),
                    Triple(7, "Log", Icons.Rounded.History)
                )
                tabs.forEach { (idx, label, icon) ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedTab) {
                0 -> AdminOverviewAndConfigTab(
                    totalUsers = users.size,
                    bannedUsers = users.count { it.accountStatus == "banned" },
                    openCups = cups.count { it.status == "open" || it.status == "live" },
                    activeRooms = rooms.count { it.status == "waiting" || it.status == "playing" },
                    activeAnnouncements = anns.count { it.active },
                    openReports = openReports,
                    config = config,
                    onSaveConfig = onlineVm::adminSaveSystemConfig,
                    modifier = Modifier.weight(1f)
                )
                1 -> AdminCupsTab(
                    cups = cups,
                    onCreateCup = onlineVm::adminCreateCup,
                    onDuplicateCup = onlineVm::adminDuplicateCup,
                    onSetStatus = onlineVm::adminSetCupStatus,
                    onDeleteCup = onlineVm::adminDeleteCup,
                    onManageEntries = { managingEntriesCup = it },
                    modifier = Modifier.weight(1f)
                )
                2 -> AdminPlayersTab(
                    players = users,
                    onEditPlayer = { editingPlayer = it },
                    onMessagePlayer = { inboxTargetPlayer = it },
                    modifier = Modifier.weight(1f)
                )
                3 -> AdminRoomsTab(
                    rooms = rooms,
                    onOpenRoom = onOpenRoom,
                    onSettleElo = { room -> onlineVm.adminSettleRoomElo(room, users) },
                    onCloseRoom = onlineVm::adminCloseRoom,
                    onResetRoom = onlineVm::adminResetRoom,
                    onDeleteRoom = onlineVm::adminDeleteRoom,
                    modifier = Modifier.weight(1f)
                )
                4 -> AdminAnnouncementsTab(
                    announcements = anns,
                    onCreate = onlineVm::adminCreateAnnouncement,
                    onToggle = onlineVm::adminToggleAnnouncement,
                    onDelete = onlineVm::adminDeleteAnnouncement,
                    modifier = Modifier.weight(1f)
                )
                5 -> AdminReportsTab(
                    reports = reports,
                    allUsers = users,
                    onUpdateReport = onlineVm::adminUpdateReport,
                    onQuickEditUser = { editingPlayer = it },
                    modifier = Modifier.weight(1f)
                )
                6 -> AdminExportTab(
                    cups = cups,
                    users = users,
                    reports = reports,
                    logs = logs,
                    onCopyText = { label, content ->
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(label, content))
                        Toast.makeText(ctx, "$label disalin ke clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                )
                else -> AdminLogsTab(
                    logs = logs,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Player Edit Modal
    editingPlayer?.let { p ->
        var eloText by remember(p.userId) { mutableStateOf(p.eloRating.toString()) }
        var trophiesText by remember(p.userId) { mutableStateOf(p.trophiesWon.toString()) }
        var badge by remember(p.userId) { mutableStateOf(p.badge) }
        var isBanned by remember(p.userId) { mutableStateOf(p.accountStatus == "banned") }
        var banReason by remember(p.userId) { mutableStateOf(p.banReason ?: "") }

        GlassModal(onDismiss = { editingPlayer = null }) {
            Text("Kelola Pemain • ${p.displayName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = V4Gold)
            Text(p.email ?: p.userId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = eloText,
                    onValueChange = { eloText = it.filter(Char::isDigit).take(4) },
                    label = { Text("ELO") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = trophiesText,
                    onValueChange = { trophiesText = it.filter(Char::isDigit).take(5) },
                    label = { Text("Trofi Cup") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Badge", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("none", "vip", "mod", "champion", "verified").forEach { b ->
                    FilterChip(selected = badge == b, onClick = { badge = b }, label = { Text(b.uppercase()) })
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Blokir Akun (Banned)", style = MaterialTheme.typography.bodyMedium, color = if (isBanned) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                Switch(checked = isBanned, onCheckedChange = { isBanned = it })
            }
            if (isBanned) {
                OutlinedTextField(
                    value = banReason,
                    onValueChange = { banReason = it.take(300) },
                    label = { Text("Alasan Blokir") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = "Simpan",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        onlineVm.adminUpdatePlayer(
                            player = p,
                            elo = eloText.toIntOrNull() ?: p.eloRating,
                            trophies = trophiesText.toIntOrNull() ?: p.trophiesWon,
                            badge = badge,
                            status = if (isBanned) "banned" else "active",
                            banReason = if (isBanned) banReason else ""
                        )
                        editingPlayer = null
                    },
                    primary = true,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Batal",
                    primary = false,
                    onClick = { editingPlayer = null },
                    height = 48.dp,
                    modifier = Modifier.weight(0.7f)
                )
            }
        }
    }

    // Direct Player Inbox Message Modal
    inboxTargetPlayer?.let { p ->
        var msgTitle by remember(p.userId) { mutableStateOf("Pesan dari Admin BZONE") }
        var msgBody by remember(p.userId) { mutableStateOf("") }
        var category by remember(p.userId) { mutableStateOf("info") }
        GlassModal(onDismiss = { inboxTargetPlayer = null }) {
            Text("Kirim Inbox • ${p.displayName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = V4Gold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("info", "award", "warning").forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.uppercase()) })
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = msgTitle, onValueChange = { msgTitle = it.take(100) }, label = { Text("Judul Pesan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = msgBody, onValueChange = { msgBody = it.take(500) }, label = { Text("Isi Pesan") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = "Kirim",
                    icon = Icons.Rounded.Mail,
                    enabled = msgTitle.isNotBlank() && msgBody.isNotBlank(),
                    primary = true,
                    height = 48.dp,
                    onClick = {
                        onlineVm.adminSendInbox(p.userId, p.displayName, msgTitle, msgBody, category)
                        inboxTargetPlayer = null
                    },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(text = "Batal", primary = false, height = 48.dp, onClick = { inboxTargetPlayer = null }, modifier = Modifier.weight(0.7f))
            }
        }
    }

    // Cup Entries, Swiss Pairings & Podium Award Modal
    managingEntriesCup?.let { cup ->
        val usersList = (usersState as? OnlineUiState.Success)?.data ?: emptyList()
        val standings = remember(cupEntries, cupPairings) {
            OnlineRepository.computeSwissStandings(cupEntries, cupPairings)
        }
        GlassModal(onDismiss = { managingEntriesCup = null }) {
            Text("Kelola Cup • ${cup.title}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = V4Gold)
            Text("Ronde ${cup.currentRound} • ${cup.status.uppercase()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = cupModalTab == 0, onClick = { cupModalTab = 0 }, label = { Text("Peserta (${cupEntries.size})") })
                FilterChip(selected = cupModalTab == 1, onClick = { cupModalTab = 1 }, label = { Text("Pairing (${cupPairings.size})") })
                FilterChip(selected = cupModalTab == 2, onClick = { cupModalTab = 2 }, label = { Text("Klasemen & Podium") })
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (cupModalTab) {
                    0 -> {
                        if (cupEntries.isEmpty()) {
                            Text("Belum ada peserta.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            cupEntries.forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.displayName, style = MaterialTheme.typography.bodyMedium)
                                        Text("ELO ${entry.eloRating}", style = MaterialTheme.typography.labelSmall, color = V4Gold)
                                    }
                                    Surface(
                                        onClick = { onlineVm.adminKickEntry(cup.id, entry) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text("Kick", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onErrorContainer)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        LiquidGlassButton(
                            text = "Mulai Ronde Berikutnya (Auto Swiss + Room)",
                            primary = true,
                            height = 48.dp,
                            enabled = cupEntries.size >= 2,
                            onClick = { onlineVm.adminGenerateNextRound(cup, cupEntries, cupPairings) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        cupPairings.forEach { p ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("R${p.roundNumber} • ${p.whiteName} vs ${p.blackName} (${p.result.uppercase()})", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                if (p.blackUid.isNotBlank()) {
                                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("white_win" to "W", "draw" to "D", "black_win" to "B").forEach { (res, lbl) ->
                                            FilterChip(selected = p.result == res, onClick = { onlineVm.adminSetPairingResult(cup.id, p.id, res) }, label = { Text(lbl) })
                                        }
                                        if (!p.roomId.isNullOrBlank()) {
                                            FilterChip(selected = false, onClick = {
                                                val rid = p.roomId
                                                managingEntriesCup = null
                                                onOpenRoom(rid)
                                            }, label = { Text("Tonton") })
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        if (standings.isEmpty()) {
                            Text("Belum ada klasemen.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            standings.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("#${idx + 1} ${row.displayName} (BH ${"%.1f".format(row.buchholz)})", style = MaterialTheme.typography.bodySmall)
                                    Text("${"%.1f".format(row.points)} pt", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LiquidGlassButton(
                                text = "Hadiah Podium 1–3 (+ELO, Trofi & Inbox)",
                                primary = true,
                                height = 48.dp,
                                onClick = { onlineVm.adminAwardPodium(cup, standings, usersList) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LiquidGlassButton(
                text = "Tutup",
                primary = false,
                onClick = { managingEntriesCup = null },
                height = 48.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AdminOverviewAndConfigTab(
    totalUsers: Int,
    bannedUsers: Int,
    openCups: Int,
    activeRooms: Int,
    activeAnnouncements: Int,
    openReports: Int,
    config: com.example.online.SystemConfigModel?,
    onSaveConfig: (Boolean, String, Boolean, Boolean, String, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var maintMode by remember(config?.updatedAt) { mutableStateOf(config?.maintenanceMode ?: false) }
    var maintMsg by remember(config?.updatedAt) { mutableStateOf(config?.maintenanceMessage ?: "") }
    var allowRoom by remember(config?.updatedAt) { mutableStateOf(config?.allowRoomCreation ?: true) }
    var allowCup by remember(config?.updatedAt) { mutableStateOf(config?.allowCupRegistration ?: true) }
    var banner by remember(config?.updatedAt) { mutableStateOf(config?.featuredBannerText ?: "") }
    var startElo by remember(config?.updatedAt) { mutableStateOf((config?.defaultStartingElo ?: 1200).toString()) }
    var minVer by remember(config?.updatedAt) { mutableStateOf(config?.minAppVersion ?: "15.0") }

    Column(modifier = modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Total Pemain", totalUsers.toString(), V4Accent, Modifier.weight(1f))
            StatTile("Diblokir", bannedUsers.toString(), MaterialTheme.colorScheme.error, Modifier.weight(1f))
            StatTile("Cup Aktif", openCups.toString(), V4Gold, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Room Aktif", activeRooms.toString(), Color(0xFF22C55E), Modifier.weight(1f))
            StatTile("Siaran Aktif", activeAnnouncements.toString(), V4Accent, Modifier.weight(1f))
            StatTile("Laporan Open", openReports.toString(), if (openReports > 0) MaterialTheme.colorScheme.error else V4Gold, Modifier.weight(1f))
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Konfigurasi Sistem Global & Feature Flags", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mode Maintenance Online", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = maintMode, onCheckedChange = { maintMode = it })
                }
                OutlinedTextField(
                    value = maintMsg,
                    onValueChange = { maintMsg = it.take(300) },
                    label = { Text("Pesan Maintenance") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Izinkan Buat Room Baru", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = allowRoom, onCheckedChange = { allowRoom = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Izinkan Pendaftaran Cup", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = allowCup, onCheckedChange = { allowCup = it })
                }
                OutlinedTextField(
                    value = banner,
                    onValueChange = { banner = it.take(140) },
                    label = { Text("Banner Unggulan Online Hub") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startElo,
                        onValueChange = { startElo = it.filter(Char::isDigit).take(4) },
                        label = { Text("Default Elo") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minVer,
                        onValueChange = { minVer = it.take(20) },
                        label = { Text("Min Versi App") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                LiquidGlassButton(
                    text = "Simpan Konfigurasi",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        onSaveConfig(maintMode, maintMsg, allowRoom, allowCup, banner, startElo.toIntOrNull() ?: 1200, minVer)
                    },
                    primary = true,
                    height = 48.dp,
                    testTag = "admin_save_config_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AdminCupsTab(
    cups: List<OnlineTournamentCup>,
    onCreateCup: (String, String, String, Int, String, String, String, Boolean) -> Unit,
    onDuplicateCup: (OnlineTournamentCup) -> Unit,
    onSetStatus: (OnlineTournamentCup, String, Boolean) -> Unit,
    onDeleteCup: (OnlineTournamentCup) -> Unit,
    onManageEntries: (OnlineTournamentCup) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var format by remember { mutableStateOf("swiss") }
    var timeControl by remember { mutableStateOf("5+3") }
    var maxPlayers by remember { mutableStateOf("32") }
    var startInfo by remember { mutableStateOf("Sabtu 20:00 WIB") }
    var prize by remember { mutableStateOf("Trofi Juara + Badge") }
    var desc by remember { mutableStateOf("") }
    var featured by remember { mutableStateOf(true) }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, V4Accent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Buat Turnamen Cup Baru", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                    OutlinedTextField(value = title, onValueChange = { title = it.take(80) }, label = { Text("Judul Cup") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("swiss", "knockout", "round_robin", "arena").forEach { f ->
                            FilterChip(selected = format == f, onClick = { format = f }, label = { Text(f.uppercase()) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = timeControl, onValueChange = { timeControl = it.take(24) }, label = { Text("Waktu") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = maxPlayers, onValueChange = { maxPlayers = it.filter(Char::isDigit).take(3) }, label = { Text("Max Pemain") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = startInfo, onValueChange = { startInfo = it.take(60) }, label = { Text("Jadwal Mulai") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prize, onValueChange = { prize = it.take(80) }, label = { Text("Hadiah / Trofi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it.take(400) }, label = { Text("Deskripsi (Opsional)") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Tampilkan Unggulan (Featured)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = featured, onCheckedChange = { featured = it })
                    }
                    LiquidGlassButton(
                        text = "Publikasikan Cup",
                        icon = Icons.Rounded.Add,
                        onClick = {
                            onCreateCup(title, format, timeControl, maxPlayers.toIntOrNull() ?: 32, startInfo, prize, desc, featured)
                            title = ""
                            desc = ""
                        },
                        enabled = title.trim().length >= 3,
                        primary = true,
                        height = 48.dp,
                        testTag = "admin_create_cup_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        items(cups, key = { it.id }) { cup ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (cup.featured) V4Gold else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${cup.title} (${cup.registeredCount}/${cup.maxPlayers})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        Text("R${cup.currentRound} • ${cup.status.uppercase()}", style = MaterialTheme.typography.labelSmall, color = V4Gold)
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("open", "live", "finished", "cancelled").forEach { st ->
                            FilterChip(
                                selected = cup.status == st,
                                onClick = { onSetStatus(cup, st, cup.featured) },
                                label = { Text(st.uppercase()) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        LiquidGlassButton(text = "Kelola & Pairing", onClick = { onManageEntries(cup) }, primary = true, height = 48.dp)
                        LiquidGlassButton(text = "Duplikat", icon = Icons.Rounded.ContentCopy, onClick = { onDuplicateCup(cup) }, primary = false, height = 48.dp)
                        LiquidGlassButton(
                            text = if (cup.featured) "Unpin" else "Pin",
                            onClick = { onSetStatus(cup, cup.status, !cup.featured) },
                            primary = false,
                            height = 48.dp
                        )
                        GlassIconCircleButton(
                            icon = Icons.Rounded.Delete,
                            contentDescription = "Hapus Cup",
                            onClick = { onDeleteCup(cup) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPlayersTab(
    players: List<OnlinePlayerProfile>,
    onEditPlayer: (OnlinePlayerProfile) -> Unit,
    onMessagePlayer: (OnlinePlayerProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    val filtered = players.filter { p ->
        val matchesText = query.isBlank() ||
            p.displayName.contains(query, ignoreCase = true) ||
            (p.email ?: "").contains(query, ignoreCase = true) ||
            p.userId.contains(query, ignoreCase = true)
        val matchesFilter = when (filter) {
            "active" -> p.accountStatus != "banned"
            "banned" -> p.accountStatus == "banned"
            "vip" -> p.badge != "none"
            else -> true
        }
        matchesText && matchesFilter
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari nama / email / UID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("all" to "Semua", "active" to "Aktif", "banned" to "Banned", "vip" to "Berbadge").forEach { (k, lbl) ->
                FilterChip(selected = filter == k, onClick = { filter = k }, label = { Text(lbl) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(filtered, key = { it.userId }) { p ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (p.accountStatus == "banned") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(p.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                BadgeChip(p.badge)
                                if (p.accountStatus == "banned") {
                                    Text("BANNED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
                                }
                            }
                            Text(p.email ?: p.userId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("ELO ${p.eloRating} • ${p.trophiesWon} Cup • W${p.wins}/L${p.losses}/D${p.draws}", style = MaterialTheme.typography.labelSmall, color = V4Gold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassIconCircleButton(
                                icon = Icons.Rounded.Mail,
                                contentDescription = "Kirim Pesan Inbox",
                                onClick = { onMessagePlayer(p) }
                            )
                            GlassIconCircleButton(
                                icon = Icons.Rounded.Edit,
                                contentDescription = "Edit Pemain",
                                onClick = { onEditPlayer(p) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRoomsTab(
    rooms: List<com.example.online.OnlineRoom>,
    onOpenRoom: (String) -> Unit,
    onSettleElo: (com.example.online.OnlineRoom) -> Unit,
    onCloseRoom: (String, String?, String) -> Unit,
    onResetRoom: (String) -> Unit,
    onDeleteRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("all") }
    val filtered = rooms.filter { statusFilter == "all" || it.status == statusFilter }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("all", "waiting", "playing", "finished", "cancelled").forEach { st ->
                FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st.uppercase()) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(filtered, key = { it.id }) { room ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${room.hostName} vs ${room.guestName ?: "—"} • ${room.status.uppercase()}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("TC ${room.timeControl} • Move ${room.moveCount} • ${room.endReason ?: "-"} • ELO: ${if (room.eloSettled) "Selesai" else "Belum"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LiquidGlassButton(text = "Tonton", icon = Icons.Rounded.Visibility, onClick = { onOpenRoom(room.id) }, primary = false, height = 48.dp)
                            if (room.status == "finished" && !room.eloSettled && !room.guestUid.isNullOrBlank()) {
                                LiquidGlassButton(text = "Hitung ELO", onClick = { onSettleElo(room) }, primary = true, height = 48.dp)
                            }
                            LiquidGlassButton(text = "Tutup Seri", onClick = { onCloseRoom(room.id, null, "admin_draw") }, primary = false, height = 48.dp)
                            LiquidGlassButton(text = "Win Host", onClick = { onCloseRoom(room.id, room.hostUid, "admin_award_host") }, primary = false, height = 48.dp)
                            if (!room.guestUid.isNullOrBlank()) {
                                LiquidGlassButton(text = "Win Guest", onClick = { onCloseRoom(room.id, room.guestUid, "admin_award_guest") }, primary = false, height = 48.dp)
                            }
                            LiquidGlassButton(text = "Reset", onClick = { onResetRoom(room.id) }, primary = false, height = 48.dp)
                            GlassIconCircleButton(icon = Icons.Rounded.Delete, contentDescription = "Hapus Room", onClick = { onDeleteRoom(room.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAnnouncementsTab(
    announcements: List<com.example.online.GlobalAnnouncement>,
    onCreate: (String, String, String, Boolean, Boolean) -> Unit,
    onToggle: (com.example.online.GlobalAnnouncement, Boolean, Boolean) -> Unit,
    onDelete: (com.example.online.GlobalAnnouncement) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("info") }
    var pinned by remember { mutableStateOf(false) }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, V4Accent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Kirim Pengumuman Global", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                    OutlinedTextField(value = title, onValueChange = { title = it.take(100) }, label = { Text("Judul") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it.take(600) }, label = { Text("Isi Pengumuman") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("info", "tournament", "update", "maintenance", "event").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.uppercase()) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Sematkan di Atas (Pinned)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = pinned, onCheckedChange = { pinned = it })
                    }
                    LiquidGlassButton(
                        text = "Tayangkan Pengumuman",
                        icon = Icons.Rounded.Campaign,
                        onClick = {
                            onCreate(title, body, category, pinned, true)
                            title = ""
                            body = ""
                        },
                        enabled = title.trim().length >= 2 && body.trim().length >= 2,
                        primary = true,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        items(announcements, key = { it.id }) { ann ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (ann.active) V4Accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${ann.title} (${ann.category.uppercase()})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassButton(
                            text = if (ann.active) "Nonaktifkan" else "Aktifkan",
                            onClick = { onToggle(ann, !ann.active, ann.pinned) },
                            primary = false,
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = if (ann.pinned) "Unpin" else "Pin",
                            onClick = { onToggle(ann, ann.active, !ann.pinned) },
                            primary = false,
                            height = 48.dp,
                            modifier = Modifier.weight(0.8f)
                        )
                        GlassIconCircleButton(icon = Icons.Rounded.Delete, contentDescription = "Hapus Pengumuman", onClick = { onDelete(ann) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportsTab(
    reports: List<FairPlayReport>,
    allUsers: List<OnlinePlayerProfile>,
    onUpdateReport: (String, String, String) -> Unit,
    onQuickEditUser: (OnlinePlayerProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf("open") }
    val filtered = reports.filter { filter == "all" || it.status == filter }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("open" to "Terbuka", "resolved" to "Selesai", "dismissed" to "Ditolak", "all" to "Semua").forEach { (k, lbl) ->
                FilterChip(selected = filter == k, onClick = { filter = k }, label = { Text(lbl) })
            }
        }
        if (filtered.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tidak ada laporan fair play pada filter ini.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(filtered, key = { it.id }) { rep ->
                    var noteText by remember(rep.id) { mutableStateOf(rep.adminNote ?: "") }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (rep.status == "open") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${rep.reason.uppercase()} • ${rep.targetName}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(rep.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = V4Gold)
                            }
                            Text("Pelapor: ${rep.reporterName} • Room: ${rep.roomId ?: "-"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (rep.note.isNotBlank()) Text(rep.note, style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it.take(300) },
                                label = { Text("Catatan Admin") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LiquidGlassButton(text = "Selesaikan", primary = true, height = 48.dp, onClick = { onUpdateReport(rep.id, "resolved", noteText) })
                                LiquidGlassButton(text = "Tolak", primary = false, height = 48.dp, onClick = { onUpdateReport(rep.id, "dismissed", noteText) })
                                val targetProfile = allUsers.firstOrNull { it.userId == rep.targetUid }
                                if (targetProfile != null) {
                                    LiquidGlassButton(text = "Edit/Ban", primary = false, height = 48.dp, onClick = { onQuickEditUser(targetProfile) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminExportTab(
    cups: List<OnlineTournamentCup>,
    users: List<OnlinePlayerProfile>,
    reports: List<FairPlayReport>,
    logs: List<com.example.online.AdminAuditLog>,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val playersCsv = remember(users) {
            buildString {
                appendLine("userId,displayName,email,eloRating,trophiesWon,wins,losses,draws,badge,status")
                users.forEach { u ->
                    appendLine("${u.userId},\"${u.displayName.replace("\"", "\"\"")}\",\"${u.email.orEmpty()}\",${u.eloRating},${u.trophiesWon},${u.wins},${u.losses},${u.draws},${u.badge},${u.accountStatus}")
                }
            }
        }
        val cupsCsv = remember(cups) {
            buildString {
                appendLine("id,title,format,timeControl,status,round,registered,maxPlayers,prize")
                cups.forEach { c ->
                    appendLine("${c.id},\"${c.title.replace("\"", "\"\"")}\",${c.format},${c.timeControl},${c.status},${c.currentRound},${c.registeredCount},${c.maxPlayers},\"${c.prizeLabel.replace("\"", "\"\"")}\"")
                }
            }
        }
        val logsJson = remember(logs, reports) {
            buildString {
                appendLine("{")
                appendLine("  \"openReports\": ${reports.count { it.status == "open" }},")
                appendLine("  \"totalReports\": ${reports.size},")
                appendLine("  \"auditLogs\": [")
                logs.forEachIndexed { i, l ->
                    val comma = if (i < logs.lastIndex) "," else ""
                    appendLine("    {\"action\":\"${l.action}\",\"collection\":\"${l.targetCollection}\",\"target\":\"${l.targetId}\",\"detail\":\"${l.detail.replace("\"", "'")}\"}$comma")
                }
                appendLine("  ]")
                appendLine("}")
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ekspor Laporan Admin (CSV / JSON)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                Text("Salin data pemain, turnamen cup, dan audit log langsung ke clipboard untuk arsip atau spreadsheet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LiquidGlassButton(text = "Salin CSV Pemain (${users.size})", icon = Icons.Rounded.ContentCopy, primary = true, height = 48.dp, onClick = { onCopyText("CSV Pemain", playersCsv) }, modifier = Modifier.fillMaxWidth())
                LiquidGlassButton(text = "Salin CSV Turnamen Cup (${cups.size})", icon = Icons.Rounded.ContentCopy, primary = false, height = 48.dp, onClick = { onCopyText("CSV Cup", cupsCsv) }, modifier = Modifier.fillMaxWidth())
                LiquidGlassButton(text = "Salin JSON Audit & Laporan (${logs.size})", icon = Icons.Rounded.ContentCopy, primary = false, height = 48.dp, onClick = { onCopyText("JSON Audit Log", logsJson) }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun AdminLogsTab(
    logs: List<com.example.online.AdminAuditLog>,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Belum ada aktivitas admin yang tercatat.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
        }
        return
    }
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(logs, key = { it.id }) { log ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(log.action, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                        Text(log.targetCollection, style = MaterialTheme.typography.labelSmall, color = V4Accent)
                    }
                    Text(log.detail, style = MaterialTheme.typography.bodySmall)
                    Text("${log.actorEmail} • ${log.targetId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
