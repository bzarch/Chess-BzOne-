package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.core.ui.LocalBzoneStrings
import com.example.online.CloudSaveProgress
import com.example.online.GlobalAnnouncement
import com.example.online.LeaderboardEntry
import com.example.online.OnlineRepository
import com.example.online.OnlineRoom
import com.example.online.OnlineTournamentCup
import com.example.online.OnlineUiState
import com.example.online.OnlineViewModel
import com.example.online.UserInboxMessage
import com.example.ui.theme.V4Accent
import com.example.ui.theme.V4Gold

@Composable
fun OnlineArenaScreen(
    onlineVm: OnlineViewModel,
    fallbackPlayerName: String,
    completedStoryCsv: String = "",
    characterBondCsv: String = "",
    offlineElo: Int = 1200,
    offlineTrophies: Int = 0,
    onRestoreCloudSave: (CloudSaveProgress) -> Unit = {},
    onOpenRoom: (String) -> Unit = {},
    onOpenAdmin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalBzoneStrings.current
    val ctx = LocalContext.current
    val user by onlineVm.currentUser.collectAsStateWithLifecycle()
    val isAdmin by onlineVm.isAdmin.collectAsStateWithLifecycle()
    val authBusy by onlineVm.authBusy.collectAsStateWithLifecycle()
    val feedback by onlineVm.feedback.collectAsStateWithLifecycle()
    val myProfile by onlineVm.myProfile.collectAsStateWithLifecycle()
    val systemConfig by onlineVm.systemConfig.collectAsStateWithLifecycle()
    val tournamentsState by onlineVm.tournaments.collectAsStateWithLifecycle()
    val leaderboardState by onlineVm.leaderboard.collectAsStateWithLifecycle()
    val announcementsState by onlineVm.announcements.collectAsStateWithLifecycle()
    val myInbox by onlineVm.myInbox.collectAsStateWithLifecycle()
    val waitingRooms by onlineVm.waitingRooms.collectAsStateWithLifecycle()
    val liveRooms by onlineVm.liveRooms.collectAsStateWithLifecycle()
    val myRooms by onlineVm.myRooms.collectAsStateWithLifecycle()
    val selectedEntries by onlineVm.selectedCupEntries.collectAsStateWithLifecycle()
    val selectedPairings by onlineVm.selectedCupPairings.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedTimeControl by remember { mutableStateOf("5+3") }
    var entriesModalCup by remember { mutableStateOf<OnlineTournamentCup?>(null) }
    var modalSection by remember { mutableIntStateOf(0) } // 0=Peserta, 1=Klasemen, 2=Pairing

    LaunchedEffect(Unit) {
        onlineVm.tryAutoSignIn(ctx)
    }

    LaunchedEffect(entriesModalCup?.id) {
        onlineVm.watchTournamentDetails(entriesModalCup?.id)
        modalSection = 0
    }

    val isBanned = myProfile?.accountStatus == "banned"
    val unreadCount = myInbox.count { !it.read }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassIconCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (s.isIndonesian) "Kembali" else "Back",
                        onClick = onBack,
                        testTag = "online_back_button"
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (s.isIndonesian) "ONLINE CUP & ARENA" else "ONLINE CUP & ARENA",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (s.isIndonesian) "Turnamen, Room & Peringkat Global" else "Tournaments, Rooms & Global Ranking",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (user != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isAdmin) {
                            Surface(
                                onClick = onOpenAdmin,
                                shape = RoundedCornerShape(10.dp),
                                color = V4Gold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, V4Gold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("online_open_admin_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin", tint = V4Gold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ADMIN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                                }
                            }
                        }
                        GlassIconCircleButton(
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = if (s.isIndonesian) "Keluar" else "Sign Out",
                            onClick = { onlineVm.signOut(ctx) },
                            testTag = "online_signout_button"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(10.dp))

            // Feedback banner
            feedback?.let { fb ->
                Surface(
                    onClick = onlineVm::clearFeedback,
                    shape = RoundedCornerShape(12.dp),
                    color = if (fb.isError) MaterialTheme.colorScheme.errorContainer else V4Accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, if (fb.isError) MaterialTheme.colorScheme.error else V4Accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Text(
                        text = fb.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (fb.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (user == null) {
                // Signed-out Google Sign-In Card
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(V4Accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = V4Gold, modifier = Modifier.size(34.dp))
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (s.isIndonesian) "Masuk ke BZONE Online" else "Sign in to BZONE Online",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (s.isIndonesian)
                                    "Login dengan akun Google untuk mengikuti Turnamen Cup resmi, membuat Ruang Online, dan masuk Papan Peringkat Global. Mode offline tetap bisa dimainkan tanpa login."
                                else
                                    "Sign in with Google to join official Cups, create Online Rooms, and climb the Global Leaderboard. Offline play stays available anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            LiquidGlassButton(
                                text = if (authBusy) (if (s.isIndonesian) "Memproses..." else "Signing in...") else (if (s.isIndonesian) "Masuk dengan Google" else "Sign in with Google"),
                                icon = Icons.Rounded.Login,
                                onClick = { onlineVm.signInWithGoogle(ctx, fallbackPlayerName) },
                                enabled = !authBusy,
                                primary = true,
                                accentColor = V4Accent,
                                height = 52.dp,
                                testTag = "online_google_signin_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Signed-in Header Card
                val curUser = user!!
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(V4Accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (myProfile?.displayName ?: curUser.displayName ?: "P").take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = V4Accent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = myProfile?.displayName ?: curUser.displayName ?: "Commander",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    BadgeChip(myProfile?.badge ?: "none")
                                }
                                Text(
                                    text = curUser.email ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ELO ${myProfile?.eloRating ?: 1200}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = V4Gold
                            )
                            Text(
                                text = "${myProfile?.trophiesWon ?: 0} Cup",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // System Config banners
                systemConfig?.let { cfg ->
                    if (cfg.maintenanceMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cfg.maintenanceMessage.ifBlank { "Mode online sedang pemeliharaan." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    } else if (cfg.featuredBannerText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = V4Gold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, V4Gold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = V4Gold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(cfg.featuredBannerText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                if (isBanned) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Akun online kamu sedang dibatasi. Alasan: ${myProfile?.banReason?.ifBlank { "Kebijakan fair play" } ?: "Kebijakan fair play"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, if (s.isIndonesian) "Turnamen Cup" else "Cups", Icons.Rounded.EmojiEvents),
                        Triple(1, if (s.isIndonesian) "Ruang Online" else "Rooms", Icons.Rounded.MeetingRoom),
                        Triple(2, if (s.isIndonesian) "Peringkat" else "Ranking", Icons.Rounded.Leaderboard),
                        Triple(3, if (s.isIndonesian) "Pengumuman" else "News", Icons.Rounded.Campaign),
                        Triple(
                            4,
                            if (unreadCount > 0) (if (s.isIndonesian) "Inbox ($unreadCount)" else "Inbox ($unreadCount)")
                            else (if (s.isIndonesian) "Kotak Masuk" else "Inbox"),
                            Icons.Rounded.Inbox
                        )
                    )
                    tabs.forEach { (idx, label, icon) ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("online_tab_$idx")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        val allowJoin = (systemConfig?.allowCupRegistration ?: true) && !(systemConfig?.maintenanceMode ?: false) && !isBanned
                        when (val st = tournamentsState) {
                            is OnlineUiState.Loading -> LoadingBox()
                            is OnlineUiState.Error -> ErrorBox(st.message)
                            is OnlineUiState.Success -> {
                                if (st.data.isEmpty()) {
                                    EmptyBox(if (s.isIndonesian) "Belum ada Turnamen Cup resmi. Admin dapat menambahkannya dari Dashboard Admin." else "No official Cups yet.")
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                        items(st.data, key = { it.id }) { cup ->
                                            CupCard(
                                                cup = cup,
                                                canRegister = allowJoin && cup.status == "open" && cup.registeredCount < cup.maxPlayers,
                                                onRegister = { onlineVm.registerTournament(cup) },
                                                onLeave = { onlineVm.leaveTournament(cup) },
                                                onShowEntries = { entriesModalCup = cup }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        val allowCreate = (systemConfig?.allowRoomCreation ?: true) && !(systemConfig?.maintenanceMode ?: false) && !isBanned
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (s.isIndonesian) "Buat Ruang Online" else "Create Online Room",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("3+0", "3+2", "5+3", "10+0", "15+10").forEach { tc ->
                                            FilterChip(
                                                selected = selectedTimeControl == tc,
                                                onClick = { selectedTimeControl = tc },
                                                label = { Text(tc) }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LiquidGlassButton(
                                        text = if (s.isIndonesian) "Buat Room ($selectedTimeControl)" else "Create Room ($selectedTimeControl)",
                                        icon = Icons.Rounded.Add,
                                        onClick = { onlineVm.createOnlineRoom(selectedTimeControl) { id -> onOpenRoom(id) } },
                                        enabled = allowCreate,
                                        primary = true,
                                        height = 48.dp,
                                        testTag = "online_create_room_button",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                if (myRooms.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = if (s.isIndonesian) "Ruang Saya" else "My Rooms",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = V4Gold
                                        )
                                    }
                                    items(myRooms, key = { "my_${it.id}" }) { room ->
                                        RoomRowCard(
                                            room = room,
                                            myUid = curUser.uid,
                                            canJoin = false,
                                            onOpen = { onOpenRoom(room.id) },
                                            onJoin = {},
                                            onCancel = { onlineVm.cancelOnlineRoom(room) },
                                            onResign = { onlineVm.resignOnlineRoom(room) }
                                        )
                                    }
                                }
                                val liveOthers = liveRooms.filter { it.hostUid != curUser.uid && it.guestUid != curUser.uid }
                                if (liveOthers.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = if (s.isIndonesian) "Tonton Live Sekarang" else "Watch Live Now",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF22C55E)
                                        )
                                    }
                                    items(liveOthers, key = { "live_${it.id}" }) { room ->
                                        RoomRowCard(
                                            room = room,
                                            myUid = curUser.uid,
                                            canJoin = false,
                                            isLiveSpectate = true,
                                            onOpen = { onOpenRoom(room.id) },
                                            onJoin = {},
                                            onCancel = {},
                                            onResign = {}
                                        )
                                    }
                                }
                                item {
                                    Text(
                                        text = if (s.isIndonesian) "Ruang Menunggu Lawan" else "Open Waiting Rooms",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = V4Accent
                                    )
                                }
                                val openOthers = waitingRooms.filter { it.hostUid != curUser.uid }
                                if (openOthers.isEmpty()) {
                                    item {
                                        Text(
                                            text = if (s.isIndonesian) "Belum ada ruang lawan yang terbuka." else "No open opponent rooms yet.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                } else {
                                    items(openOthers, key = { "open_${it.id}" }) { room ->
                                        RoomRowCard(
                                            room = room,
                                            myUid = curUser.uid,
                                            canJoin = allowCreate,
                                            onOpen = { onOpenRoom(room.id) },
                                            onJoin = { onlineVm.joinOnlineRoom(room) { id -> onOpenRoom(id) } },
                                            onCancel = {},
                                            onResign = {}
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        when (val st = leaderboardState) {
                            is OnlineUiState.Loading -> LoadingBox()
                            is OnlineUiState.Error -> ErrorBox(st.message)
                            is OnlineUiState.Success -> {
                                if (st.data.isEmpty()) {
                                    EmptyBox(if (s.isIndonesian) "Belum ada data peringkat." else "No leaderboard entries yet.")
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                        items(st.data.withIndex().toList(), key = { it.value.userId }) { (idx, entry) ->
                                            LeaderboardRowCard(rank = idx + 1, entry = entry)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        when (val st = announcementsState) {
                            is OnlineUiState.Loading -> LoadingBox()
                            is OnlineUiState.Error -> ErrorBox(st.message)
                            is OnlineUiState.Success -> {
                                if (st.data.isEmpty()) {
                                    EmptyBox(if (s.isIndonesian) "Belum ada pengumuman aktif." else "No active announcements.")
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                        items(st.data, key = { it.id }) { ann ->
                                            AnnouncementCard(ann)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            // Cloud Save Card for Story Mode & Character Bond
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, V4Accent.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (s.isIndonesian) "Cloud Save Story & Bond" else "Story & Bond Cloud Save",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = V4Gold
                                        )
                                        Text(
                                            text = if (s.isIndonesian)
                                                "Backup progres cerita & ikatan karakter ke akun Google kamu secara opsional."
                                            else
                                                "Optionally back up your story progress and character bond to your Google account.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            LiquidGlassButton(
                                                text = if (s.isIndonesian) "Simpan Cloud" else "Backup",
                                                icon = Icons.Rounded.CloudUpload,
                                                primary = true,
                                                height = 48.dp,
                                                onClick = {
                                                    onlineVm.backupToCloud(
                                                        completedStoryCsv = completedStoryCsv,
                                                        characterBondCsv = characterBondCsv,
                                                        offlineElo = offlineElo,
                                                        offlineTrophies = offlineTrophies
                                                    )
                                                },
                                                testTag = "online_cloud_backup_button",
                                                modifier = Modifier.weight(1f)
                                            )
                                            LiquidGlassButton(
                                                text = if (s.isIndonesian) "Pulihkan" else "Restore",
                                                icon = Icons.Rounded.CloudDownload,
                                                primary = false,
                                                height = 48.dp,
                                                onClick = { onlineVm.restoreFromCloud(onRestoreCloudSave) },
                                                testTag = "online_cloud_restore_button",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                            if (myInbox.isEmpty()) {
                                item {
                                    EmptyBox(if (s.isIndonesian) "Kotak masuk kosong. Hadiah turnamen & pesan admin akan muncul di sini." else "Inbox is empty.")
                                }
                            } else {
                                items(myInbox, key = { it.id }) { msg ->
                                    InboxMessageCard(msg = msg, onMarkRead = { onlineVm.markInboxRead(msg.id) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    entriesModalCup?.let { cup ->
        val standings = remember(selectedEntries, selectedPairings) {
            OnlineRepository.computeSwissStandings(selectedEntries, selectedPairings)
        }
        GlassModal(onDismiss = { entriesModalCup = null }) {
            Text(
                text = cup.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = V4Gold
            )
            Text(
                text = "${cup.format.uppercase()} • Ronde ${cup.currentRound} • ${cup.status.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = modalSection == 0, onClick = { modalSection = 0 }, label = { Text("Peserta (${selectedEntries.size})") })
                FilterChip(selected = modalSection == 1, onClick = { modalSection = 1 }, label = { Text("Klasemen") })
                FilterChip(selected = modalSection == 2, onClick = { modalSection = 2 }, label = { Text("Pairing (${selectedPairings.size})") })
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (modalSection) {
                    0 -> {
                        if (selectedEntries.isEmpty()) {
                            Text("Belum ada peserta terdaftar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            selectedEntries.forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(entry.displayName, style = MaterialTheme.typography.bodyMedium)
                                    Text("ELO ${entry.eloRating}", style = MaterialTheme.typography.labelMedium, color = V4Gold)
                                }
                            }
                        }
                    }
                    1 -> {
                        if (standings.isEmpty()) {
                            Text("Belum ada data klasemen.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            standings.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("#${idx + 1} ${row.displayName}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("W${row.wins} D${row.draws} L${row.losses} • BH ${"%.1f".format(row.buchholz)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("${"%.1f".format(row.points)} pt", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                                }
                            }
                        }
                    }
                    else -> {
                        if (selectedPairings.isEmpty()) {
                            Text("Belum ada pairing ronde.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            selectedPairings.forEach { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("R${p.roundNumber} • ${p.whiteName} vs ${p.blackName}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                        Text("Hasil: ${p.result.uppercase()}", style = MaterialTheme.typography.labelSmall, color = V4Gold)
                                    }
                                    if (!p.roomId.isNullOrBlank()) {
                                        LiquidGlassButton(
                                            text = "Buka",
                                            primary = false,
                                            height = 48.dp,
                                            onClick = {
                                                val rid = p.roomId
                                                entriesModalCup = null
                                                onOpenRoom(rid)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LiquidGlassButton(
                text = "Tutup",
                primary = false,
                onClick = { entriesModalCup = null },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun BadgeChip(badge: String) {
    if (badge == "none" || badge.isBlank()) return
    val (label, color) = when (badge) {
        "vip" -> "VIP" to Color(0xFFF59E0B)
        "mod" -> "MOD" to Color(0xFF38BDF8)
        "champion" -> "CHAMP" to V4Gold
        "verified" -> "✓" to Color(0xFF22C55E)
        else -> badge.uppercase() to V4Accent
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = color)
    }
}

@Composable
private fun CupCard(
    cup: OnlineTournamentCup,
    canRegister: Boolean,
    onRegister: () -> Unit,
    onLeave: () -> Unit,
    onShowEntries: () -> Unit
) {
    val ratio = if (cup.maxPlayers > 0) cup.registeredCount.toFloat() / cup.maxPlayers else 0f
    val statusColor = when (cup.status) {
        "open" -> Color(0xFF22C55E)
        "live" -> V4Gold
        "finished" -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.error
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (cup.featured) V4Gold else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(cup.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(cup.status.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = statusColor)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${cup.format.uppercase()} • ${cup.timeControl} • ${cup.startInfo} • ${cup.prizeLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!cup.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(cup.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Peserta: ${cup.registeredCount}/${cup.maxPlayers}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = "Daftar",
                    icon = Icons.Rounded.CloudDone,
                    onClick = onRegister,
                    enabled = canRegister,
                    primary = true,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Peserta",
                    icon = Icons.Rounded.Group,
                    onClick = onShowEntries,
                    primary = false,
                    height = 48.dp,
                    modifier = Modifier.weight(0.8f)
                )
                if (cup.status == "open") {
                    LiquidGlassButton(
                        text = "Batal",
                        onClick = onLeave,
                        primary = false,
                        height = 48.dp,
                        modifier = Modifier.weight(0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomRowCard(
    room: OnlineRoom,
    myUid: String,
    canJoin: Boolean,
    isLiveSpectate: Boolean = false,
    onOpen: () -> Unit = {},
    onJoin: () -> Unit,
    onCancel: () -> Unit,
    onResign: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isLiveSpectate) Color(0xFF22C55E).copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${room.hostName} vs ${room.guestName ?: "Menunggu..."}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(room.timeControl, style = MaterialTheme.typography.labelMedium, color = V4Gold)
            }
            Text(
                text = "Status: ${room.status.uppercase()} • Langkah: ${room.moveCount} • Giliran: ${if (room.turn == "w") "Putih" else "Hitam"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isLiveSpectate) {
                    LiquidGlassButton(
                        text = "Tonton Live",
                        icon = Icons.Rounded.Visibility,
                        onClick = onOpen,
                        primary = false,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (canJoin) {
                    LiquidGlassButton(
                        text = "Gabung",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onJoin,
                        primary = true,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (room.status == "waiting" && room.hostUid == myUid) {
                    LiquidGlassButton(
                        text = "Buka Room",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onOpen,
                        primary = true,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Batal",
                        onClick = onCancel,
                        primary = false,
                        height = 48.dp,
                        modifier = Modifier.weight(0.8f)
                    )
                } else if (room.status == "playing" && (room.hostUid == myUid || room.guestUid == myUid)) {
                    LiquidGlassButton(
                        text = "Main",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onOpen,
                        primary = true,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Menyerah",
                        onClick = onResign,
                        primary = false,
                        height = 48.dp,
                        modifier = Modifier.weight(0.8f)
                    )
                } else {
                    LiquidGlassButton(
                        text = "Lihat Hasil",
                        icon = Icons.Rounded.Visibility,
                        onClick = onOpen,
                        primary = false,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun InboxMessageCard(msg: UserInboxMessage, onMarkRead: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (!msg.read) V4Gold else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = msg.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (msg.category == "award") V4Gold else V4Accent
                )
                if (!msg.read) {
                    Text("BARU", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = V4Gold)
                }
            }
            Text(msg.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(msg.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!msg.read) {
                Spacer(modifier = Modifier.height(4.dp))
                LiquidGlassButton(
                    text = "Tandai Dibaca",
                    primary = false,
                    height = 48.dp,
                    onClick = onMarkRead,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(rank: Int, entry: LeaderboardEntry) {
    val rankColor = when (rank) {
        1 -> V4Gold
        2 -> Color(0xFFCBD5E1)
        3 -> Color(0xFFCD7F32)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text("#$rank", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = rankColor, modifier = Modifier.width(38.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(entry.displayName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        BadgeChip(entry.badge)
                    }
                    Text("W${entry.wins} / L${entry.losses} / D${entry.draws} • ${entry.trophiesWon} Cup", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("${entry.eloRating}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = V4Gold)
        }
    }
}

@Composable
private fun AnnouncementCard(ann: GlobalAnnouncement) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (ann.pinned) V4Gold else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (ann.pinned) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = V4Gold, modifier = Modifier.size(15.dp))
                }
                Text(ann.category.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = V4Accent)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(4.dp))
            Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LoadingBox() {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorBox(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(14.dp))
    }
}

@Composable
private fun EmptyBox(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
    }
}
