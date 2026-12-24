package com.example.online

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class OnlineFeedback(val message: String, val isError: Boolean = false)

class OnlineViewModel(
    private val appContext: Context,
    private val repo: OnlineRepository = OnlineRepository(appContext)
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isAdmin = MutableStateFlow(OnlineAuthHelper.isVerifiedAdmin(auth.currentUser))
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _feedback = MutableStateFlow<OnlineFeedback?>(null)
    val feedback: StateFlow<OnlineFeedback?> = _feedback.asStateFlow()

    private val _myProfile = MutableStateFlow<OnlinePlayerProfile?>(null)
    val myProfile: StateFlow<OnlinePlayerProfile?> = _myProfile.asStateFlow()

    private val _systemConfig = MutableStateFlow<SystemConfigModel?>(null)
    val systemConfig: StateFlow<SystemConfigModel?> = _systemConfig.asStateFlow()

    private val _tournaments = MutableStateFlow<OnlineUiState<List<OnlineTournamentCup>>>(OnlineUiState.Loading)
    val tournaments: StateFlow<OnlineUiState<List<OnlineTournamentCup>>> = _tournaments.asStateFlow()

    private val _leaderboard = MutableStateFlow<OnlineUiState<List<LeaderboardEntry>>>(OnlineUiState.Loading)
    val leaderboard: StateFlow<OnlineUiState<List<LeaderboardEntry>>> = _leaderboard.asStateFlow()

    private val _announcements = MutableStateFlow<OnlineUiState<List<GlobalAnnouncement>>>(OnlineUiState.Loading)
    val announcements: StateFlow<OnlineUiState<List<GlobalAnnouncement>>> = _announcements.asStateFlow()

    private val _myInbox = MutableStateFlow<List<UserInboxMessage>>(emptyList())
    val myInbox: StateFlow<List<UserInboxMessage>> = _myInbox.asStateFlow()

    private val _waitingRooms = MutableStateFlow<List<OnlineRoom>>(emptyList())
    val waitingRooms: StateFlow<List<OnlineRoom>> = _waitingRooms.asStateFlow()

    private val _liveRooms = MutableStateFlow<List<OnlineRoom>>(emptyList())
    val liveRooms: StateFlow<List<OnlineRoom>> = _liveRooms.asStateFlow()

    private val _myRooms = MutableStateFlow<List<OnlineRoom>>(emptyList())
    val myRooms: StateFlow<List<OnlineRoom>> = _myRooms.asStateFlow()

    // Active Live Online Match room & chat
    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _activeRoom = MutableStateFlow<OnlineRoom?>(null)
    val activeRoom: StateFlow<OnlineRoom?> = _activeRoom.asStateFlow()

    private val _activeRoomMessages = MutableStateFlow<List<RoomChatMessage>>(emptyList())
    val activeRoomMessages: StateFlow<List<RoomChatMessage>> = _activeRoomMessages.asStateFlow()

    // Cup entries & pairings
    private val _selectedCupEntries = MutableStateFlow<List<OnlineTournamentEntry>>(emptyList())
    val selectedCupEntries: StateFlow<List<OnlineTournamentEntry>> = _selectedCupEntries.asStateFlow()

    private val _selectedCupPairings = MutableStateFlow<List<OnlineTournamentPairing>>(emptyList())
    val selectedCupPairings: StateFlow<List<OnlineTournamentPairing>> = _selectedCupPairings.asStateFlow()

    // Admin-only streams
    private val _adminUsers = MutableStateFlow<OnlineUiState<List<OnlinePlayerProfile>>>(OnlineUiState.Loading)
    val adminUsers: StateFlow<OnlineUiState<List<OnlinePlayerProfile>>> = _adminUsers.asStateFlow()

    private val _adminRooms = MutableStateFlow<OnlineUiState<List<OnlineRoom>>>(OnlineUiState.Loading)
    val adminRooms: StateFlow<OnlineUiState<List<OnlineRoom>>> = _adminRooms.asStateFlow()

    private val _adminAnnouncements = MutableStateFlow<OnlineUiState<List<GlobalAnnouncement>>>(OnlineUiState.Loading)
    val adminAnnouncements: StateFlow<OnlineUiState<List<GlobalAnnouncement>>> = _adminAnnouncements.asStateFlow()

    private val _adminReports = MutableStateFlow<OnlineUiState<List<FairPlayReport>>>(OnlineUiState.Loading)
    val adminReports: StateFlow<OnlineUiState<List<FairPlayReport>>> = _adminReports.asStateFlow()

    private val _adminLogs = MutableStateFlow<OnlineUiState<List<AdminAuditLog>>>(OnlineUiState.Loading)
    val adminLogs: StateFlow<OnlineUiState<List<AdminAuditLog>>> = _adminLogs.asStateFlow()

    private var listenerJobs: MutableList<Job> = mutableListOf()
    private var entriesJob: Job? = null
    private var pairingsJob: Job? = null
    private var roomWatchJob: Job? = null
    private var roomChatJob: Job? = null
    private var hostedCache: List<OnlineRoom> = emptyList()
    private var joinedCache: List<OnlineRoom> = emptyList()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        _isAdmin.value = OnlineAuthHelper.isVerifiedAdmin(user)
        if (user != null) startListeners(user) else stopListeners()
    }

    init {
        auth.addAuthStateListener(authListener)
        auth.currentUser?.let { startListeners(it) }
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        stopListeners()
        super.onCleared()
    }

    fun clearFeedback() { _feedback.value = null }
    private fun showOk(msg: String) { _feedback.value = OnlineFeedback(msg, false) }
    private fun showErr(msg: String) { _feedback.value = OnlineFeedback(msg, true) }

    private fun extractFirestoreMessage(error: Throwable): String {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return fsErr?.message ?: error.message ?: "Gagal memuat data online."
    }

    private fun stopListeners() {
        entriesJob?.cancel(); entriesJob = null
        pairingsJob?.cancel(); pairingsJob = null
        roomWatchJob?.cancel(); roomWatchJob = null
        roomChatJob?.cancel(); roomChatJob = null
        listenerJobs.forEach { it.cancel() }
        listenerJobs.clear()
        hostedCache = emptyList()
        joinedCache = emptyList()
        _myProfile.value = null
        _myInbox.value = emptyList()
        _waitingRooms.value = emptyList()
        _liveRooms.value = emptyList()
        _myRooms.value = emptyList()
        _activeRoom.value = null
        _activeRoomMessages.value = emptyList()
        _selectedCupEntries.value = emptyList()
        _selectedCupPairings.value = emptyList()
    }

    private fun startListeners(user: FirebaseUser) {
        stopListeners()

        listenerJobs += viewModelScope.launch {
            repo.ensureUserProfile(user, user.displayName ?: "Commander")
        }
        listenerJobs += viewModelScope.launch {
            repo.observeMyProfile(user.uid)
                .catch { e -> if (e is CancellationException) throw e; _myProfile.value = null }
                .collect { _myProfile.value = it }
        }
        listenerJobs += viewModelScope.launch {
            repo.observeMyInbox(user.uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _myInbox.value = it }
        }
        listenerJobs += viewModelScope.launch {
            repo.observeSystemConfig()
                .catch { e -> if (e is CancellationException) throw e; _systemConfig.value = null }
                .collect { _systemConfig.value = it }
        }
        listenerJobs += viewModelScope.launch {
            _tournaments.value = OnlineUiState.Loading
            repo.observeTournaments()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _tournaments.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _tournaments.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            _leaderboard.value = OnlineUiState.Loading
            repo.observeLeaderboard()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _leaderboard.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _leaderboard.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            _announcements.value = OnlineUiState.Loading
            repo.observeActiveAnnouncements()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _announcements.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _announcements.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            repo.observeWaitingRooms()
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _waitingRooms.value = it }
        }
        listenerJobs += viewModelScope.launch {
            repo.observeLiveRooms()
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _liveRooms.value = it }
        }
        listenerJobs += viewModelScope.launch {
            repo.observeMyHostedRooms(user.uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { list ->
                    hostedCache = list
                    _myRooms.value = (hostedCache + joinedCache).distinctBy { it.id }
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
        }
        listenerJobs += viewModelScope.launch {
            repo.observeMyJoinedRooms(user.uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { list ->
                    joinedCache = list
                    _myRooms.value = (hostedCache + joinedCache).distinctBy { it.id }
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
        }
        if (OnlineAuthHelper.isVerifiedAdmin(user)) startAdminListeners()
    }

    private fun startAdminListeners() {
        listenerJobs += viewModelScope.launch {
            _adminUsers.value = OnlineUiState.Loading
            repo.observeAllUsersForAdmin()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _adminUsers.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _adminUsers.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            _adminRooms.value = OnlineUiState.Loading
            repo.observeAllRoomsForAdmin()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _adminRooms.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _adminRooms.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            _adminAnnouncements.value = OnlineUiState.Loading
            repo.observeAllAnnouncementsForAdmin()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _adminAnnouncements.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _adminAnnouncements.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            _adminReports.value = OnlineUiState.Loading
            repo.observeAllReportsForAdmin()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _adminReports.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _adminReports.value = OnlineUiState.Success(it) }
        }
        listenerJobs += viewModelScope.launch {
            _adminLogs.value = OnlineUiState.Loading
            repo.observeAdminLogs()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _adminLogs.value = OnlineUiState.Error(extractFirestoreMessage(e))
                }
                .collect { _adminLogs.value = OnlineUiState.Success(it) }
        }
    }

    // --- Watchers ---
    fun watchTournamentDetails(tournamentId: String?) {
        entriesJob?.cancel(); entriesJob = null
        pairingsJob?.cancel(); pairingsJob = null
        if (tournamentId.isNullOrBlank()) {
            _selectedCupEntries.value = emptyList()
            _selectedCupPairings.value = emptyList()
            return
        }
        entriesJob = viewModelScope.launch {
            repo.observeTournamentEntries(tournamentId)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _selectedCupEntries.value = it }
        }
        pairingsJob = viewModelScope.launch {
            repo.observeTournamentPairings(tournamentId)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _selectedCupPairings.value = it }
        }
    }

    fun watchActiveRoom(roomId: String?) {
        _activeRoomId.value = roomId
        roomWatchJob?.cancel(); roomWatchJob = null
        roomChatJob?.cancel(); roomChatJob = null
        if (roomId.isNullOrBlank()) {
            _activeRoom.value = null
            _activeRoomMessages.value = emptyList()
            return
        }
        roomWatchJob = viewModelScope.launch {
            repo.observeRoom(roomId)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _activeRoom.value = it }
        }
        roomChatJob = viewModelScope.launch {
            repo.observeRoomMessages(roomId)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { _activeRoomMessages.value = it }
        }
    }

    // --- Auth ---
    fun tryAutoSignIn(activityContext: Context) {
        if (_currentUser.value != null || _authBusy.value) return
        viewModelScope.launch { OnlineAuthHelper.attemptAutoSignIn(activityContext) }
    }

    fun signInWithGoogle(activityContext: Context, fallbackName: String) {
        if (_authBusy.value) return
        viewModelScope.launch {
            _authBusy.value = true
            OnlineAuthHelper.signInWithGoogle(activityContext)
                .onSuccess { user ->
                    repo.ensureUserProfile(user, fallbackName)
                    showOk("Berhasil login sebagai ${user.email ?: user.displayName ?: "Player"}")
                }
                .onFailure { showErr(it.message ?: "Login Google gagal.") }
            _authBusy.value = false
        }
    }

    fun signOut(activityContext: Context) {
        viewModelScope.launch {
            _authBusy.value = true
            OnlineAuthHelper.signOut(activityContext) { stopListeners() }
            showOk("Berhasil keluar dari akun online.")
            _authBusy.value = false
        }
    }

    // --- Cloud Save & Inbox ---
    fun backupToCloud(completedStoryCsv: String, characterBondCsv: String, offlineElo: Int, offlineTrophies: Int) {
        viewModelScope.launch {
            repo.saveCloudProgress(completedStoryCsv, characterBondCsv, offlineElo, offlineTrophies)
                .onSuccess { showOk("Progres Story & Bond berhasil disimpan ke Cloud!") }
                .onFailure { showErr(it.message ?: "Gagal backup ke Cloud.") }
        }
    }

    fun restoreFromCloud(onRestored: (CloudSaveProgress) -> Unit) {
        viewModelScope.launch {
            repo.loadCloudProgress()
                .onSuccess { save ->
                    if (save != null) {
                        onRestored(save)
                        showOk("Progres Story & Bond berhasil dipulihkan dari Cloud!")
                    } else {
                        showErr("Belum ada data backup cloud untuk akun ini.")
                    }
                }
                .onFailure { showErr(it.message ?: "Gagal memuat backup cloud.") }
        }
    }

    fun markInboxRead(msgId: String) {
        viewModelScope.launch { repo.markInboxRead(msgId) }
    }

    // --- Player Actions ---
    fun registerTournament(cup: OnlineTournamentCup) {
        val prof = _myProfile.value
        val name = prof?.displayName ?: _currentUser.value?.displayName ?: "Player"
        val elo = prof?.eloRating ?: 1200
        viewModelScope.launch {
            repo.registerForTournament(cup.id, name, elo)
                .onSuccess { showOk("Berhasil daftar ke ${cup.title}!") }
                .onFailure { showErr(it.message ?: "Gagal mendaftar turnamen.") }
        }
    }

    fun leaveTournament(cup: OnlineTournamentCup) {
        viewModelScope.launch {
            repo.leaveTournament(cup.id)
                .onSuccess { showOk("Batal daftar dari ${cup.title}.") }
                .onFailure { showErr(it.message ?: "Gagal membatalkan pendaftaran.") }
        }
    }

    fun createOnlineRoom(timeControl: String, onCreated: (String) -> Unit = {}) {
        val name = _myProfile.value?.displayName ?: _currentUser.value?.displayName ?: "Host"
        viewModelScope.launch {
            repo.createRoom(name, timeControl)
                .onSuccess { id ->
                    showOk("Ruang online dibuat ($timeControl).")
                    onCreated(id)
                }
                .onFailure { showErr(it.message ?: "Gagal membuat ruang.") }
        }
    }

    fun joinOnlineRoom(room: OnlineRoom, onJoined: (String) -> Unit = {}) {
        val name = _myProfile.value?.displayName ?: _currentUser.value?.displayName ?: "Guest"
        viewModelScope.launch {
            repo.joinRoom(room.id, name)
                .onSuccess {
                    showOk("Bergabung ke room ${room.hostName}!")
                    onJoined(room.id)
                }
                .onFailure { showErr(it.message ?: "Gagal bergabung ke room.") }
        }
    }

    fun submitOnlineMove(
        room: OnlineRoom, newFen: String, moveUci: String, nextTurn: String,
        newStatus: String, winnerUid: String?, endReason: String?,
        whiteTimeSec: Int, blackTimeSec: Int
    ) {
        viewModelScope.launch {
            repo.submitOnlineMove(room, newFen, moveUci, nextTurn, newStatus, winnerUid, endReason, whiteTimeSec, blackTimeSec)
                .onFailure { showErr(it.message ?: "Langkah gagal dikirim.") }
        }
    }

    fun offerDraw(room: OnlineRoom) {
        val uid = _currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.offerOrClearDraw(room.id, uid)
                .onSuccess { showOk("Tawaran remis dikirim.") }
                .onFailure { showErr(it.message ?: "Gagal menawarkan remis.") }
        }
    }

    fun declineDraw(room: OnlineRoom) {
        viewModelScope.launch { repo.offerOrClearDraw(room.id, "") }
    }

    fun acceptDraw(room: OnlineRoom) {
        viewModelScope.launch {
            repo.acceptDrawOffer(room.id)
                .onSuccess { showOk("Pertandingan berakhir remis (kesepakatan).") }
                .onFailure { showErr(it.message ?: "Gagal menerima remis.") }
        }
    }

    fun sendChat(roomId: String, text: String, kind: String = "chat") {
        val name = _myProfile.value?.displayName ?: _currentUser.value?.displayName ?: "Player"
        viewModelScope.launch {
            repo.sendRoomMessage(roomId, name, text, kind)
                .onFailure { showErr(it.message ?: "Gagal mengirim pesan.") }
        }
    }

    fun cancelOnlineRoom(room: OnlineRoom) {
        viewModelScope.launch {
            repo.cancelWaitingRoom(room.id)
                .onSuccess { showOk("Room dibatalkan.") }
                .onFailure { showErr(it.message ?: "Gagal membatalkan room.") }
        }
    }

    fun resignOnlineRoom(room: OnlineRoom) {
        viewModelScope.launch {
            repo.resignRoom(room)
                .onSuccess { showOk("Pertandingan diselesaikan (menyerah).") }
                .onFailure { showErr(it.message ?: "Gagal menyerah.") }
        }
    }

    fun submitReport(targetUid: String, targetName: String, roomId: String?, reason: String, note: String) {
        val myName = _myProfile.value?.displayName ?: _currentUser.value?.displayName ?: "Player"
        viewModelScope.launch {
            repo.submitFairPlayReport(myName, targetUid, targetName, roomId, reason, note)
                .onSuccess { showOk("Laporan fair play dikirim ke Admin.") }
                .onFailure { showErr(it.message ?: "Gagal mengirim laporan.") }
        }
    }

    // --- Admin Actions ---
    fun adminCreateCup(
        title: String, format: String, timeControl: String, maxPlayers: Int,
        startInfo: String, prizeLabel: String, description: String, featured: Boolean
    ) {
        viewModelScope.launch {
            repo.adminCreateTournament(title, format, timeControl, maxPlayers, startInfo, prizeLabel, description, featured)
                .onSuccess { showOk("Turnamen \"$title\" dibuat.") }
                .onFailure { showErr(it.message ?: "Gagal membuat turnamen.") }
        }
    }

    fun adminDuplicateCup(cup: OnlineTournamentCup) {
        viewModelScope.launch {
            repo.adminDuplicateTournament(cup)
                .onSuccess { showOk("Cup \"${cup.title}\" diduplikasi!") }
                .onFailure { showErr(it.message ?: "Gagal duplikasi cup.") }
        }
    }

    fun adminSetCupStatus(cup: OnlineTournamentCup, status: String, featured: Boolean) {
        viewModelScope.launch {
            repo.adminUpdateTournamentStatus(cup.id, status, featured)
                .onSuccess { showOk("Status ${cup.title} -> $status.") }
                .onFailure { showErr(it.message ?: "Gagal mengubah status turnamen.") }
        }
    }

    fun adminDeleteCup(cup: OnlineTournamentCup) {
        viewModelScope.launch {
            repo.adminDeleteTournament(cup.id, cup.title)
                .onSuccess { showOk("Turnamen ${cup.title} dihapus.") }
                .onFailure { showErr(it.message ?: "Gagal menghapus turnamen.") }
        }
    }

    fun adminKickEntry(tournamentId: String, entry: OnlineTournamentEntry) {
        viewModelScope.launch {
            repo.adminKickTournamentEntry(tournamentId, entry.userId, entry.displayName)
                .onSuccess { showOk("${entry.displayName} dikeluarkan.") }
                .onFailure { showErr(it.message ?: "Gagal mengeluarkan peserta.") }
        }
    }

    fun adminGenerateNextRound(cup: OnlineTournamentCup, entries: List<OnlineTournamentEntry>, existingPairings: List<OnlineTournamentPairing>) {
        viewModelScope.launch {
            repo.adminGenerateNextSwissRound(cup, entries, existingPairings)
                .onSuccess { rd -> showOk("Ronde $rd & room pertandingan otomatis dibuat!") }
                .onFailure { showErr(it.message ?: "Gagal membuat pairing ronde.") }
        }
    }

    fun adminSetPairingResult(tournamentId: String, pairingId: String, result: String) {
        viewModelScope.launch {
            repo.adminSetPairingResult(tournamentId, pairingId, result)
                .onSuccess { showOk("Hasil meja diperbarui -> $result.") }
                .onFailure { showErr(it.message ?: "Gagal update hasil meja.") }
        }
    }

    fun adminAwardPodium(cup: OnlineTournamentCup, standings: List<OnlineStandingRow>, allUsers: List<OnlinePlayerProfile>) {
        viewModelScope.launch {
            repo.adminAwardCupPodium(cup, standings, allUsers)
                .onSuccess { n -> showOk("Hadiah podium berhasil diberikan ke $n pemenang!") }
                .onFailure { showErr(it.message ?: "Gagal memberi hadiah podium.") }
        }
    }

    fun adminUpdatePlayer(player: OnlinePlayerProfile, elo: Int, trophies: Int, badge: String, status: String, banReason: String) {
        viewModelScope.launch {
            repo.adminUpdatePlayer(player, elo, trophies, badge, status, banReason)
                .onSuccess { showOk("Akun ${player.displayName} diperbarui.") }
                .onFailure { showErr(it.message ?: "Gagal memperbarui pemain.") }
        }
    }

    fun adminSendInbox(targetUid: String, targetName: String, title: String, body: String, category: String) {
        viewModelScope.launch {
            repo.adminSendInboxMessage(targetUid, targetName, title, body, category)
                .onSuccess { showOk("Pesan terkirim ke kotak masuk $targetName.") }
                .onFailure { showErr(it.message ?: "Gagal mengirim pesan.") }
        }
    }

    fun adminCloseRoom(roomId: String, winnerUid: String?, reason: String) {
        viewModelScope.launch {
            repo.adminCloseRoom(roomId, winnerUid, reason)
                .onSuccess { showOk("Room ditutup ($reason).") }
                .onFailure { showErr(it.message ?: "Gagal menutup room.") }
        }
    }

    fun adminSettleRoomElo(room: OnlineRoom, allUsers: List<OnlinePlayerProfile>) {
        viewModelScope.launch {
            repo.adminSettleRoomElo(room, allUsers)
                .onSuccess { msg -> showOk("ELO dihitung: $msg") }
                .onFailure { showErr(it.message ?: "Gagal hitung ELO.") }
        }
    }

    fun adminResetRoom(roomId: String) {
        viewModelScope.launch {
            repo.adminResetRoom(roomId)
                .onSuccess { showOk("Room di-reset ke posisi awal.") }
                .onFailure { showErr(it.message ?: "Gagal reset room.") }
        }
    }

    fun adminDeleteRoom(roomId: String) {
        viewModelScope.launch {
            repo.adminDeleteRoom(roomId)
                .onSuccess { showOk("Room dihapus.") }
                .onFailure { showErr(it.message ?: "Gagal menghapus room.") }
        }
    }

    fun adminUpdateReport(reportId: String, status: String, adminNote: String) {
        viewModelScope.launch {
            repo.adminUpdateReportStatus(reportId, status, adminNote)
                .onSuccess { showOk("Status laporan -> $status.") }
                .onFailure { showErr(it.message ?: "Gagal memperbarui laporan.") }
        }
    }

    fun adminCreateAnnouncement(title: String, body: String, category: String, pinned: Boolean, active: Boolean) {
        viewModelScope.launch {
            repo.createAnnouncement(title, body, category, pinned, active)
                .onSuccess { showOk("Pengumuman \"$title\" dipublikasikan.") }
                .onFailure { showErr(it.message ?: "Gagal membuat pengumuman.") }
        }
    }

    fun adminToggleAnnouncement(ann: GlobalAnnouncement, active: Boolean, pinned: Boolean) {
        viewModelScope.launch {
            repo.updateAnnouncementFlags(ann.id, active, pinned)
                .onSuccess { showOk("Pengumuman diperbarui.") }
                .onFailure { showErr(it.message ?: "Gagal mengubah pengumuman.") }
        }
    }

    fun adminDeleteAnnouncement(ann: GlobalAnnouncement) {
        viewModelScope.launch {
            repo.deleteAnnouncement(ann.id, ann.title)
                .onSuccess { showOk("Pengumuman dihapus.") }
                .onFailure { showErr(it.message ?: "Gagal menghapus pengumuman.") }
        }
    }

    fun adminSaveSystemConfig(
        maintenanceMode: Boolean, maintenanceMessage: String, allowRoomCreation: Boolean,
        allowCupRegistration: Boolean, featuredBannerText: String, defaultStartingElo: Int, minAppVersion: String
    ) {
        viewModelScope.launch {
            repo.updateSystemConfig(
                maintenanceMode, maintenanceMessage, allowRoomCreation,
                allowCupRegistration, featuredBannerText, defaultStartingElo, minAppVersion
            )
                .onSuccess { showOk("Konfigurasi sistem tersimpan!") }
                .onFailure { showErr(it.message ?: "Gagal menyimpan konfigurasi.") }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OnlineViewModel(context.applicationContext) as T
            }
        }
    }
}
