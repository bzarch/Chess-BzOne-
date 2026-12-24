package com.example.online

import android.content.Context
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.pow
import kotlin.math.roundToInt

private const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

class OnlineRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private fun requireUser(): FirebaseUser =
        auth.currentUser ?: throw IllegalStateException("Silakan login dengan Google terlebih dahulu.")

    private fun requireAdmin(): FirebaseUser {
        val u = requireUser()
        if (!OnlineAuthHelper.isVerifiedAdmin(u)) {
            throw SecurityException("Akses khusus admin (${OnlineAuthHelper.ADMIN_EMAIL}).")
        }
        return u
    }

    private suspend fun writeAuditLog(
        actor: FirebaseUser,
        action: String,
        targetCollection: String,
        targetId: String,
        detail: String
    ) {
        val logData = mapOf(
            "actorUid" to actor.uid,
            "actorEmail" to (actor.email ?: OnlineAuthHelper.ADMIN_EMAIL),
            "action" to action.take(60),
            "targetCollection" to targetCollection.take(50),
            "targetId" to targetId.take(128),
            "detail" to detail.trim().ifEmpty { action }.take(400),
            "createdAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            db.collection("admin_logs").add(logData).await()
        }.onFailure { e ->
            if (e is Exception) handleFirestoreError(e, OperationType.CREATE, "admin_logs")
        }
    }

    // --- Profile & Leaderboard Sync ---
    suspend fun ensureUserProfile(user: FirebaseUser, fallbackName: String): Result<Unit> = try {
        val userRef = db.collection("users").document(user.uid)
        val lbRef = db.collection("leaderboards").document(user.uid)
        val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: fallbackName).trim().take(50).ifEmpty { "Player" }
        val snap = userRef.get().await()
        if (!snap.exists()) {
            val userPayload = mapOf(
                "userId" to user.uid,
                "displayName" to safeName,
                "email" to user.email?.take(120),
                "photoUrl" to user.photoUrl?.toString()?.take(500),
                "eloRating" to 1200,
                "trophiesWon" to 0,
                "wins" to 0,
                "losses" to 0,
                "draws" to 0,
                "badge" to "none",
                "accountStatus" to "active",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            userRef.set(userPayload).await()
        } else {
            val updateUser = mapOf(
                "displayName" to safeName,
                "email" to user.email?.take(120),
                "photoUrl" to user.photoUrl?.toString()?.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            userRef.update(updateUser).await()
        }

        val lbSnap = lbRef.get().await()
        if (!lbSnap.exists()) {
            lbRef.set(
                mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "eloRating" to 1200,
                    "trophiesWon" to 0,
                    "wins" to 0,
                    "losses" to 0,
                    "draws" to 0,
                    "badge" to "none",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            lbRef.update(
                mapOf(
                    "displayName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${user.uid}")
        Result.failure(e)
    }

    fun observeMyProfile(uid: String): Flow<OnlinePlayerProfile?> =
        db.collection("users").document(uid).snapshots().map { doc ->
            if (doc.exists()) doc.toObject(OnlinePlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            else null
        }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboards")
            .orderBy("eloRating", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { it.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }

    // --- Cloud Save Progress (Story + Bond + Offline Elo) ---
    suspend fun saveCloudProgress(
        completedStoryCsv: String,
        characterBondCsv: String,
        offlineElo: Int,
        offlineTrophies: Int
    ): Result<Unit> = try {
        val user = requireUser()
        db.collection("users").document(user.uid).collection("cloud_save").document("progress").set(
            mapOf(
                "completedStoryChaptersCsv" to completedStoryCsv.take(1000),
                "characterBondCsv" to characterBondCsv.take(2000),
                "offlineElo" to offlineElo.coerceIn(100, 4000),
                "offlineTrophies" to offlineTrophies.coerceIn(0, 10000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/cloud_save/progress")
        Result.failure(e)
    }

    suspend fun loadCloudProgress(): Result<CloudSaveProgress?> = try {
        val user = requireUser()
        val snap = db.collection("users").document(user.uid).collection("cloud_save").document("progress").get().await()
        Result.success(
            if (snap.exists()) snap.toObject(CloudSaveProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            else null
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/cloud_save/progress")
        Result.failure(e)
    }

    // --- User Inbox ---
    fun observeMyInbox(uid: String): Flow<List<UserInboxMessage>> =
        db.collection("users").document(uid).collection("inbox")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { it.toObject(UserInboxMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }

    suspend fun markInboxRead(msgId: String): Result<Unit> = try {
        val user = requireUser()
        db.collection("users").document(user.uid).collection("inbox").document(msgId)
            .update("read", true).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/inbox/$msgId")
        Result.failure(e)
    }

    suspend fun adminSendInboxMessage(
        targetUid: String,
        targetName: String,
        title: String,
        body: String,
        category: String
    ): Result<Unit> = try {
        val admin = requireAdmin()
        val safeTitle = title.trim().take(80)
        val safeBody = body.trim().take(500)
        require(safeTitle.length >= 2 && safeBody.length >= 2) { "Judul & isi pesan wajib diisi." }
        val safeCat = if (category in listOf("info", "warning", "award", "tournament")) category else "info"
        db.collection("users").document(targetUid).collection("inbox").add(
            mapOf(
                "title" to safeTitle,
                "body" to safeBody,
                "category" to safeCat,
                "read" to false,
                "sentBy" to admin.uid,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(admin, "INBOX_SEND", "users/$targetUid/inbox", targetUid, "Pesan ke $targetName: $safeTitle")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "users/$targetUid/inbox")
        Result.failure(e)
    }

    // --- System Config ---
    fun observeSystemConfig(): Flow<SystemConfigModel?> =
        db.collection("system_config").document("global").snapshots().map { doc ->
            if (doc.exists()) doc.toObject(SystemConfigModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            else null
        }

    suspend fun updateSystemConfig(
        maintenanceMode: Boolean,
        maintenanceMessage: String,
        allowRoomCreation: Boolean,
        allowCupRegistration: Boolean,
        featuredBannerText: String,
        defaultStartingElo: Int,
        minAppVersion: String
    ): Result<Unit> = try {
        val admin = requireAdmin()
        db.collection("system_config").document("global").set(
            mapOf(
                "maintenanceMode" to maintenanceMode,
                "maintenanceMessage" to maintenanceMessage.trim().take(300),
                "allowRoomCreation" to allowRoomCreation,
                "allowCupRegistration" to allowCupRegistration,
                "featuredBannerText" to featuredBannerText.trim().take(140),
                "defaultStartingElo" to defaultStartingElo.coerceIn(400, 2400),
                "minAppVersion" to minAppVersion.trim().ifEmpty { "15.0" }.take(20),
                "updatedBy" to admin.uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(
            admin, "CONFIG_UPDATE", "system_config", "global",
            "maint=$maintenanceMode room=$allowRoomCreation cup=$allowCupRegistration minVer=$minAppVersion"
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "system_config/global")
        Result.failure(e)
    }

    // --- Announcements ---
    fun observeActiveAnnouncements(): Flow<List<GlobalAnnouncement>> =
        db.collection("announcements")
            .whereEqualTo("active", true)
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(GlobalAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedWith(compareByDescending<GlobalAnnouncement> { it.pinned }.thenByDescending { it.updatedAt?.seconds ?: 0L })
            }

    fun observeAllAnnouncementsForAdmin(): Flow<List<GlobalAnnouncement>> =
        db.collection("announcements")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(GlobalAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedWith(compareByDescending<GlobalAnnouncement> { it.pinned }.thenByDescending { it.updatedAt?.seconds ?: 0L })
            }

    suspend fun createAnnouncement(title: String, body: String, category: String, pinned: Boolean, active: Boolean): Result<Unit> = try {
        val admin = requireAdmin()
        val safeTitle = title.trim().take(100)
        val safeBody = body.trim().take(600)
        require(safeTitle.length >= 2 && safeBody.length >= 2) { "Judul & isi minimal 2 karakter." }
        val safeCat = if (category in listOf("info", "tournament", "update", "maintenance", "event")) category else "info"
        val docRef = db.collection("announcements").document()
        docRef.set(
            mapOf(
                "title" to safeTitle, "body" to safeBody, "category" to safeCat,
                "pinned" to pinned, "active" to active, "createdBy" to admin.uid,
                "createdAt" to FieldValue.serverTimestamp(), "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(admin, "ANN_CREATE", "announcements", docRef.id, "Buat pengumuman: $safeTitle")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "announcements")
        Result.failure(e)
    }

    suspend fun updateAnnouncementFlags(id: String, active: Boolean, pinned: Boolean): Result<Unit> = try {
        val admin = requireAdmin()
        db.collection("announcements").document(id).update(
            mapOf("active" to active, "pinned" to pinned, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(admin, "ANN_UPDATE", "announcements", id, "active=$active pinned=$pinned")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "announcements/$id")
        Result.failure(e)
    }

    suspend fun deleteAnnouncement(id: String, title: String): Result<Unit> = try {
        val admin = requireAdmin()
        db.collection("announcements").document(id).delete().await()
        writeAuditLog(admin, "ANN_DELETE", "announcements", id, "Hapus pengumuman: $title")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "announcements/$id")
        Result.failure(e)
    }

    // --- Tournaments / Cups, Entries & Pairings ---
    fun observeTournaments(): Flow<List<OnlineTournamentCup>> =
        db.collection("tournaments")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(OnlineTournamentCup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedWith(compareByDescending<OnlineTournamentCup> { it.featured }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }

    fun observeTournamentEntries(tournamentId: String): Flow<List<OnlineTournamentEntry>> =
        db.collection("tournaments").document(tournamentId).collection("entries")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(OnlineTournamentEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedByDescending { it.eloRating }
            }

    fun observeTournamentPairings(tournamentId: String): Flow<List<OnlineTournamentPairing>> =
        db.collection("tournaments").document(tournamentId).collection("pairings")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(OnlineTournamentPairing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedWith(compareByDescending<OnlineTournamentPairing> { it.roundNumber }.thenBy { it.whiteName })
            }

    suspend fun registerForTournament(tournamentId: String, displayName: String, eloRating: Int): Result<Unit> = try {
        val user = requireUser()
        val cupRef = db.collection("tournaments").document(tournamentId)
        val entryRef = cupRef.collection("entries").document(user.uid)
        db.runTransaction { tx ->
            val cupSnap = tx.get(cupRef)
            if (tx.get(entryRef).exists()) throw IllegalStateException("Kamu sudah terdaftar di turnamen ini.")
            val status = cupSnap.getString("status") ?: "closed"
            val maxP = (cupSnap.getLong("maxPlayers") ?: 0L).toInt()
            val curP = (cupSnap.getLong("registeredCount") ?: 0L).toInt()
            if (status != "open") throw IllegalStateException("Pendaftaran turnamen sudah ditutup.")
            if (curP >= maxP) throw IllegalStateException("Kuota turnamen sudah penuh.")
            tx.set(
                entryRef,
                mapOf(
                    "userId" to user.uid,
                    "displayName" to displayName.trim().ifEmpty { "Player" }.take(50),
                    "eloRating" to eloRating.coerceIn(100, 4000),
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            tx.update(cupRef, mapOf("registeredCount" to curP + 1, "updatedAt" to FieldValue.serverTimestamp()))
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "tournaments/$tournamentId/entries")
        Result.failure(e)
    }

    suspend fun leaveTournament(tournamentId: String): Result<Unit> = try {
        val user = requireUser()
        val cupRef = db.collection("tournaments").document(tournamentId)
        val entryRef = cupRef.collection("entries").document(user.uid)
        db.runTransaction { tx ->
            val cupSnap = tx.get(cupRef)
            if (!tx.get(entryRef).exists()) return@runTransaction
            val curP = (cupSnap.getLong("registeredCount") ?: 0L).toInt()
            tx.delete(entryRef)
            tx.update(cupRef, mapOf("registeredCount" to (curP - 1).coerceAtLeast(0), "updatedAt" to FieldValue.serverTimestamp()))
        }.await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "tournaments/$tournamentId/entries")
        Result.failure(e)
    }

    suspend fun adminCreateTournament(
        title: String, format: String, timeControl: String, maxPlayers: Int,
        startInfo: String, prizeLabel: String, description: String, featured: Boolean
    ): Result<Unit> = try {
        val admin = requireAdmin()
        val safeTitle = title.trim().take(80)
        require(safeTitle.length >= 3) { "Judul turnamen minimal 3 karakter." }
        val safeFormat = if (format in listOf("swiss", "knockout", "round_robin", "arena")) format else "swiss"
        val docRef = db.collection("tournaments").document()
        val payload = mapOf(
            "title" to safeTitle, "format" to safeFormat,
            "timeControl" to timeControl.trim().ifEmpty { "5+3" }.take(24),
            "status" to "open", "maxPlayers" to maxPlayers.coerceIn(4, 256),
            "registeredCount" to 0, "currentRound" to 0,
            "startInfo" to startInfo.trim().ifEmpty { "Segera" }.take(60),
            "prizeLabel" to prizeLabel.trim().ifEmpty { "Trofi Juara" }.take(80),
            "description" to description.trim().take(400).takeIf { it.isNotEmpty() },
            "featured" to featured, "createdBy" to admin.uid,
            "createdAt" to FieldValue.serverTimestamp(), "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.set(payload).await()
        writeAuditLog(admin, "CUP_CREATE", "tournaments", docRef.id, "Buat Cup: $safeTitle ($safeFormat, $timeControl)")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "tournaments")
        Result.failure(e)
    }

    suspend fun adminDuplicateTournament(cup: OnlineTournamentCup): Result<Unit> =
        adminCreateTournament(
            title = "${cup.title.take(68)} (Copy)",
            format = cup.format,
            timeControl = cup.timeControl,
            maxPlayers = cup.maxPlayers,
            startInfo = cup.startInfo,
            prizeLabel = cup.prizeLabel,
            description = cup.description ?: "",
            featured = false
        )

    suspend fun adminUpdateTournamentStatus(tournamentId: String, status: String, featured: Boolean): Result<Unit> = try {
        val admin = requireAdmin()
        val safeStatus = if (status in listOf("open", "live", "finished", "cancelled")) status else "open"
        db.collection("tournaments").document(tournamentId).update(
            mapOf("status" to safeStatus, "featured" to featured, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        writeAuditLog(admin, "CUP_UPDATE", "tournaments", tournamentId, "status=$safeStatus featured=$featured")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "tournaments/$tournamentId")
        Result.failure(e)
    }

    suspend fun adminDeleteTournament(tournamentId: String, title: String): Result<Unit> = try {
        val admin = requireAdmin()
        db.collection("tournaments").document(tournamentId).delete().await()
        writeAuditLog(admin, "CUP_DELETE", "tournaments", tournamentId, "Hapus Cup: $title")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "tournaments/$tournamentId")
        Result.failure(e)
    }

    suspend fun adminKickTournamentEntry(tournamentId: String, targetUid: String, targetName: String): Result<Unit> = try {
        val admin = requireAdmin()
        val cupRef = db.collection("tournaments").document(tournamentId)
        val entryRef = cupRef.collection("entries").document(targetUid)
        db.runTransaction { tx ->
            val cupSnap = tx.get(cupRef)
            if (tx.get(entryRef).exists()) {
                val curP = (cupSnap.getLong("registeredCount") ?: 0L).toInt()
                tx.delete(entryRef)
                tx.update(cupRef, mapOf("registeredCount" to (curP - 1).coerceAtLeast(0), "updatedAt" to FieldValue.serverTimestamp()))
            }
        }.await()
        writeAuditLog(admin, "CUP_KICK", "tournaments/$tournamentId/entries", targetUid, "Keluarkan $targetName")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "tournaments/$tournamentId/entries/$targetUid")
        Result.failure(e)
    }

    suspend fun adminGenerateNextSwissRound(
        cup: OnlineTournamentCup,
        entries: List<OnlineTournamentEntry>,
        existingPairings: List<OnlineTournamentPairing>
    ): Result<Int> = try {
        val admin = requireAdmin()
        require(entries.size >= 2) { "Minimal 2 peserta untuk memulai ronde." }
        val nextRound = (existingPairings.maxOfOrNull { it.roundNumber } ?: cup.currentRound) + 1
        val standings = computeSwissStandings(entries, existingPairings)
        val ordered = standings.toMutableList()
        val pastOpponents = existingPairings.flatMap { p ->
            if (p.blackUid.isBlank()) emptyList()
            else listOf(p.whiteUid to p.blackUid, p.blackUid to p.whiteUid)
        }.toSet()
        val used = mutableSetOf<String>()
        val cupRef = db.collection("tournaments").document(cup.id)
        val pairingsCol = cupRef.collection("pairings")

        var createdCount = 0
        val baseSec = parseTimeControlSeconds(cup.timeControl)
        for (i in ordered.indices) {
            val a = ordered[i]
            if (a.userId in used) continue
            val opp = ordered.subList(i + 1, ordered.size).firstOrNull { b ->
                b.userId !in used && (a.userId to b.userId) !in pastOpponents
            } ?: ordered.subList(i + 1, ordered.size).firstOrNull { b -> b.userId !in used }
            if (opp != null) {
                used.add(a.userId)
                used.add(opp.userId)
                val roomRef = db.collection("online_rooms").document()
                roomRef.set(
                    mapOf(
                        "hostUid" to a.userId,
                        "hostName" to a.displayName,
                        "guestUid" to opp.userId,
                        "guestName" to opp.displayName,
                        "fen" to START_FEN,
                        "moveCount" to 0,
                        "turn" to "w",
                        "status" to "playing",
                        "whiteTimeSec" to baseSec,
                        "blackTimeSec" to baseSec,
                        "tournamentId" to cup.id,
                        "roundNumber" to nextRound,
                        "eloSettled" to false,
                        "timeControl" to cup.timeControl,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                pairingsCol.add(
                    mapOf(
                        "roundNumber" to nextRound,
                        "whiteUid" to a.userId,
                        "whiteName" to a.displayName,
                        "blackUid" to opp.userId,
                        "blackName" to opp.displayName,
                        "roomId" to roomRef.id,
                        "result" to "pending",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                createdCount++
            }
        }
        // Bye for odd player
        val byePlayer = ordered.firstOrNull { it.userId !in used }
        if (byePlayer != null) {
            pairingsCol.add(
                mapOf(
                    "roundNumber" to nextRound,
                    "whiteUid" to byePlayer.userId,
                    "whiteName" to byePlayer.displayName,
                    "blackUid" to "",
                    "blackName" to "BYE",
                    "result" to "bye",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        cupRef.update(mapOf("status" to "live", "currentRound" to nextRound, "updatedAt" to FieldValue.serverTimestamp())).await()
        writeAuditLog(admin, "CUP_PAIRING", "tournaments/${cup.id}/pairings", cup.id, "Ronde $nextRound: $createdCount meja dibuat")
        Result.success(nextRound)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "tournaments/${cup.id}/pairings")
        Result.failure(e)
    }

    suspend fun adminSetPairingResult(tournamentId: String, pairingId: String, result: String): Result<Unit> = try {
        val admin = requireAdmin()
        val safe = if (result in listOf("pending", "white_win", "black_win", "draw", "bye")) result else "pending"
        db.collection("tournaments").document(tournamentId).collection("pairings").document(pairingId)
            .update(mapOf("result" to safe, "updatedAt" to FieldValue.serverTimestamp())).await()
        writeAuditLog(admin, "PAIRING_RESULT", "tournaments/$tournamentId/pairings", pairingId, "result=$safe")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "tournaments/$tournamentId/pairings/$pairingId")
        Result.failure(e)
    }

    suspend fun adminAwardCupPodium(
        cup: OnlineTournamentCup,
        standings: List<OnlineStandingRow>,
        allUsers: List<OnlinePlayerProfile>
    ): Result<Int> = try {
        val admin = requireAdmin()
        val top3 = standings.take(3)
        require(top3.isNotEmpty()) { "Belum ada klasemen peserta." }
        var awarded = 0
        top3.forEachIndexed { idx, row ->
            val userDoc = allUsers.firstOrNull { it.userId == row.userId } ?: return@forEachIndexed
            val eloBonus = when (idx) { 0 -> 40; 1 -> 25; else -> 15 }
            val trophyBonus = if (idx == 0) 1 else 0
            val newBadge = if (idx == 0) "champion" else userDoc.badge
            adminUpdatePlayer(
                player = userDoc,
                newElo = (userDoc.eloRating + eloBonus).coerceAtMost(4000),
                newTrophies = userDoc.trophiesWon + trophyBonus,
                newBadge = newBadge,
                newStatus = userDoc.accountStatus,
                banReason = userDoc.banReason ?: ""
            )
            adminSendInboxMessage(
                targetUid = row.userId,
                targetName = row.displayName,
                title = "Juara #${idx + 1} • ${cup.title}",
                body = "Selamat! Kamu finis peringkat #${idx + 1} dengan ${row.points} poin (+$eloBonus ELO${if (trophyBonus > 0) ", +1 Trofi & Badge CHAMP" else ""}).",
                category = "award"
            )
            awarded++
        }
        adminUpdateTournamentStatus(cup.id, "finished", false)
        writeAuditLog(admin, "CUP_PODIUM", "tournaments", cup.id, "Hadiah podium diberikan ke $awarded juara")
        Result.success(awarded)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "tournaments/${cup.id}")
        Result.failure(e)
    }

    // --- Online Rooms (Live Play, Draw Offer, Quick Chat, Elo Settlement) ---
    fun observeRoom(roomId: String): Flow<OnlineRoom?> =
        db.collection("online_rooms").document(roomId).snapshots().map { doc ->
            if (doc.exists()) doc.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            else null
        }

    fun observeRoomMessages(roomId: String): Flow<List<RoomChatMessage>> =
        db.collection("online_rooms").document(roomId).collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limit(80)
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { it.toObject(RoomChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }

    fun observeWaitingRooms(): Flow<List<OnlineRoom>> =
        db.collection("online_rooms")
            .whereEqualTo("status", "waiting")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeLiveRooms(): Flow<List<OnlineRoom>> =
        db.collection("online_rooms")
            .whereEqualTo("status", "playing")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    fun observeMyHostedRooms(uid: String): Flow<List<OnlineRoom>> =
        db.collection("online_rooms").whereEqualTo("hostUid", uid).snapshots().map { qs ->
            qs.documents.mapNotNull { it.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        }

    fun observeMyJoinedRooms(uid: String): Flow<List<OnlineRoom>> =
        db.collection("online_rooms").whereEqualTo("guestUid", uid).snapshots().map { qs ->
            qs.documents.mapNotNull { it.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        }

    fun observeAllRoomsForAdmin(): Flow<List<OnlineRoom>> =
        db.collection("online_rooms").snapshots().map { qs ->
            qs.documents
                .mapNotNull { it.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .sortedByDescending { it.updatedAt?.seconds ?: 0L }
        }

    suspend fun createRoom(hostName: String, timeControl: String): Result<String> = try {
        val user = requireUser()
        val baseSec = parseTimeControlSeconds(timeControl)
        val ref = db.collection("online_rooms").document()
        ref.set(
            mapOf(
                "hostUid" to user.uid,
                "hostName" to hostName.trim().ifEmpty { "Host" }.take(50),
                "fen" to START_FEN,
                "moveCount" to 0,
                "turn" to "w",
                "status" to "waiting",
                "whiteTimeSec" to baseSec,
                "blackTimeSec" to baseSec,
                "eloSettled" to false,
                "timeControl" to timeControl.trim().ifEmpty { "5+3" }.take(24),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(ref.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "online_rooms")
        Result.failure(e)
    }

    suspend fun joinRoom(roomId: String, guestName: String): Result<Unit> = try {
        val user = requireUser()
        db.collection("online_rooms").document(roomId).update(
            mapOf(
                "guestUid" to user.uid,
                "guestName" to guestName.trim().ifEmpty { "Guest" }.take(50),
                "status" to "playing",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$roomId")
        Result.failure(e)
    }

    suspend fun submitOnlineMove(
        room: OnlineRoom,
        newFen: String,
        moveUci: String,
        nextTurn: String,
        newStatus: String,
        winnerUid: String?,
        endReason: String?,
        whiteTimeSec: Int,
        blackTimeSec: Int
    ): Result<Unit> = try {
        requireUser()
        val updates = mutableMapOf<String, Any>(
            "fen" to newFen.take(120),
            "lastMoveUci" to moveUci.take(10),
            "moveCount" to room.moveCount + 1,
            "turn" to nextTurn,
            "status" to newStatus,
            "drawOfferBy" to "",
            "whiteTimeSec" to whiteTimeSec.coerceIn(0, 7200),
            "blackTimeSec" to blackTimeSec.coerceIn(0, 7200),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!winnerUid.isNullOrBlank()) updates["winnerUid"] = winnerUid.take(128)
        if (!endReason.isNullOrBlank()) updates["endReason"] = endReason.take(80)
        db.collection("online_rooms").document(room.id).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/${room.id}")
        Result.failure(e)
    }

    suspend fun offerOrClearDraw(roomId: String, offerByUid: String): Result<Unit> = try {
        requireUser()
        db.collection("online_rooms").document(roomId).update(
            mapOf("drawOfferBy" to offerByUid, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$roomId")
        Result.failure(e)
    }

    suspend fun acceptDrawOffer(roomId: String): Result<Unit> = try {
        requireUser()
        db.collection("online_rooms").document(roomId).update(
            mapOf(
                "status" to "finished",
                "endReason" to "draw_agreement",
                "drawOfferBy" to "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$roomId")
        Result.failure(e)
    }

    suspend fun sendRoomMessage(roomId: String, senderName: String, text: String, kind: String): Result<Unit> = try {
        val user = requireUser()
        val safeText = text.trim().take(120)
        require(safeText.isNotEmpty()) { "Pesan kosong." }
        db.collection("online_rooms").document(roomId).collection("messages").add(
            mapOf(
                "senderUid" to user.uid,
                "senderName" to senderName.trim().ifEmpty { "Player" }.take(50),
                "text" to safeText,
                "kind" to if (kind == "emote") "emote" else "chat",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "online_rooms/$roomId/messages")
        Result.failure(e)
    }

    suspend fun cancelWaitingRoom(roomId: String): Result<Unit> = try {
        requireUser()
        db.collection("online_rooms").document(roomId).update(
            mapOf("status" to "cancelled", "endReason" to "host_cancelled", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$roomId")
        Result.failure(e)
    }

    suspend fun resignRoom(room: OnlineRoom): Result<Unit> = try {
        val user = requireUser()
        val winnerUid = if (room.hostUid == user.uid) room.guestUid else room.hostUid
        if (winnerUid.isNullOrBlank()) throw IllegalStateException("Lawan belum bergabung.")
        db.collection("online_rooms").document(room.id).update(
            mapOf("status" to "finished", "winnerUid" to winnerUid, "endReason" to "resign", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/${room.id}")
        Result.failure(e)
    }

    suspend fun adminCloseRoom(roomId: String, winnerUid: String?, endReason: String): Result<Unit> = try {
        val admin = requireAdmin()
        val updates = mutableMapOf<String, Any>(
            "status" to "finished",
            "endReason" to endReason.trim().ifEmpty { "admin_closed" }.take(80),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!winnerUid.isNullOrBlank()) updates["winnerUid"] = winnerUid.take(128)
        db.collection("online_rooms").document(roomId).update(updates).await()
        writeAuditLog(admin, "ROOM_CLOSE", "online_rooms", roomId, "Tutup room ($endReason, winner=${winnerUid ?: "draw"})")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$roomId")
        Result.failure(e)
    }

    suspend fun adminSettleRoomElo(room: OnlineRoom, allUsers: List<OnlinePlayerProfile>): Result<String> = try {
        val admin = requireAdmin()
        require(room.status == "finished") { "Room belum selesai." }
        require(!room.eloSettled) { "ELO room ini sudah dihitung sebelumnya." }
        val guestUid = room.guestUid ?: throw IllegalStateException("Tidak ada lawan (guest).")
        val white = allUsers.firstOrNull { it.userId == room.hostUid } ?: throw IllegalStateException("Profil host tidak ditemukan.")
        val black = allUsers.firstOrNull { it.userId == guestUid } ?: throw IllegalStateException("Profil guest tidak ditemukan.")
        val scoreWhite = when (room.winnerUid) {
            room.hostUid -> 1.0
            guestUid -> 0.0
            else -> 0.5
        }
        val (newW, newB) = computeEloPair(white.eloRating, black.eloRating, scoreWhite)
        adminUpdatePlayer(white, newW, white.trophiesWon, white.badge, white.accountStatus, white.banReason ?: "")
        adminUpdatePlayer(black, newB, black.trophiesWon, black.badge, black.accountStatus, black.banReason ?: "")
        db.collection("users").document(white.userId).update(
            mapOf(
                "wins" to white.wins + (if (scoreWhite == 1.0) 1 else 0),
                "losses" to white.losses + (if (scoreWhite == 0.0) 1 else 0),
                "draws" to white.draws + (if (scoreWhite == 0.5) 1 else 0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("users").document(black.userId).update(
            mapOf(
                "wins" to black.wins + (if (scoreWhite == 0.0) 1 else 0),
                "losses" to black.losses + (if (scoreWhite == 1.0) 1 else 0),
                "draws" to black.draws + (if (scoreWhite == 0.5) 1 else 0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("leaderboards").document(white.userId).update(
            mapOf(
                "wins" to white.wins + (if (scoreWhite == 1.0) 1 else 0),
                "losses" to white.losses + (if (scoreWhite == 0.0) 1 else 0),
                "draws" to white.draws + (if (scoreWhite == 0.5) 1 else 0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("leaderboards").document(black.userId).update(
            mapOf(
                "wins" to black.wins + (if (scoreWhite == 0.0) 1 else 0),
                "losses" to black.losses + (if (scoreWhite == 1.0) 1 else 0),
                "draws" to black.draws + (if (scoreWhite == 0.5) 1 else 0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("online_rooms").document(room.id).update(
            mapOf("eloSettled" to true, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        val summary = "${white.displayName}: ${white.eloRating}→$newW | ${black.displayName}: ${black.eloRating}→$newB"
        writeAuditLog(admin, "ELO_SETTLE", "online_rooms", room.id, summary)
        Result.success(summary)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "online_rooms/${room.id}")
        Result.failure(e)
    }

    suspend fun adminResetRoom(roomId: String): Result<Unit> = try {
        val admin = requireAdmin()
        db.collection("online_rooms").document(roomId).update(
            mapOf(
                "fen" to START_FEN, "lastMoveUci" to "", "moveCount" to 0,
                "turn" to "w", "status" to "playing", "winnerUid" to "",
                "endReason" to "", "drawOfferBy" to "", "eloSettled" to false,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(admin, "ROOM_RESET", "online_rooms", roomId, "Reset posisi room ke awal")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$roomId")
        Result.failure(e)
    }

    suspend fun adminDeleteRoom(roomId: String): Result<Unit> = try {
        val admin = requireAdmin()
        db.collection("online_rooms").document(roomId).delete().await()
        writeAuditLog(admin, "ROOM_DELETE", "online_rooms", roomId, "Hapus room")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "online_rooms/$roomId")
        Result.failure(e)
    }

    // --- Fair-Play Reports ---
    suspend fun submitFairPlayReport(
        reporterName: String,
        targetUid: String,
        targetName: String,
        roomId: String?,
        reason: String,
        note: String
    ): Result<Unit> = try {
        val user = requireUser()
        val safeReason = if (reason in listOf("stalling", "cheating", "abuse", "other")) reason else "other"
        val payload = mapOf(
            "reporterUid" to user.uid,
            "reporterName" to reporterName.trim().ifEmpty { "Player" }.take(50),
            "targetUid" to targetUid.take(128),
            "targetName" to targetName.trim().ifEmpty { "Opponent" }.take(50),
            "roomId" to roomId?.take(128),
            "reason" to safeReason,
            "note" to note.trim().take(400),
            "status" to "open",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        db.collection("reports").add(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "reports")
        Result.failure(e)
    }

    fun observeAllReportsForAdmin(): Flow<List<FairPlayReport>> =
        db.collection("reports")
            .snapshots()
            .map { qs ->
                qs.documents
                    .mapNotNull { it.toObject(FairPlayReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun adminUpdateReportStatus(reportId: String, status: String, adminNote: String): Result<Unit> = try {
        val admin = requireAdmin()
        val safeStatus = if (status in listOf("open", "resolved", "dismissed")) status else "resolved"
        db.collection("reports").document(reportId).update(
            mapOf(
                "status" to safeStatus,
                "adminNote" to adminNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        writeAuditLog(admin, "REPORT_$safeStatus".uppercase(), "reports", reportId, adminNote.ifBlank { "Status -> $safeStatus" })
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
        Result.failure(e)
    }

    // --- Admin Player Management ---
    fun observeAllUsersForAdmin(): Flow<List<OnlinePlayerProfile>> =
        db.collection("users").snapshots().map { qs ->
            qs.documents
                .mapNotNull { it.toObject(OnlinePlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .sortedByDescending { it.eloRating }
        }

    suspend fun adminUpdatePlayer(
        player: OnlinePlayerProfile,
        newElo: Int,
        newTrophies: Int,
        newBadge: String,
        newStatus: String,
        banReason: String
    ): Result<Unit> = try {
        val admin = requireAdmin()
        val safeElo = newElo.coerceIn(100, 4000)
        val safeTrophies = newTrophies.coerceIn(0, 10000)
        val safeBadge = if (newBadge in listOf("none", "vip", "mod", "champion", "verified")) newBadge else "none"
        val safeStatus = if (newStatus == "banned") "banned" else "active"
        val safeReason = banReason.trim().take(300)

        db.collection("users").document(player.userId).update(
            mapOf(
                "eloRating" to safeElo, "trophiesWon" to safeTrophies,
                "badge" to safeBadge, "accountStatus" to safeStatus,
                "banReason" to safeReason, "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        db.collection("leaderboards").document(player.userId).set(
            mapOf(
                "userId" to player.userId,
                "displayName" to player.displayName.take(50).ifEmpty { "Player" },
                "eloRating" to safeElo, "trophiesWon" to safeTrophies,
                "wins" to player.wins.coerceIn(0, 100000),
                "losses" to player.losses.coerceIn(0, 100000),
                "draws" to player.draws.coerceIn(0, 100000),
                "badge" to safeBadge,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        val action = when {
            safeStatus == "banned" && player.accountStatus != "banned" -> "PLAYER_BAN"
            safeStatus == "active" && player.accountStatus == "banned" -> "PLAYER_UNBAN"
            else -> "PLAYER_EDIT"
        }
        writeAuditLog(admin, action, "users", player.userId, "${player.displayName}: elo=$safeElo trophies=$safeTrophies badge=$safeBadge status=$safeStatus")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/${player.userId}")
        Result.failure(e)
    }

    // --- Admin Audit Logs ---
    fun observeAdminLogs(): Flow<List<AdminAuditLog>> =
        db.collection("admin_logs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(80)
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { it.toObject(AdminAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }

    companion object {
        fun parseTimeControlSeconds(tc: String): Int {
            val mins = tc.substringBefore('+').trim().toIntOrNull() ?: 5
            return (mins * 60).coerceIn(60, 3600)
        }

        fun computeEloPair(eloWhite: Int, eloBlack: Int, scoreWhite: Double, kFactor: Int = 24): Pair<Int, Int> {
            val expW = 1.0 / (1.0 + 10.0.pow((eloBlack - eloWhite) / 400.0))
            val expB = 1.0 - expW
            val newW = (eloWhite + kFactor * (scoreWhite - expW)).roundToInt().coerceIn(100, 4000)
            val newB = (eloBlack + kFactor * ((1.0 - scoreWhite) - expB)).roundToInt().coerceIn(100, 4000)
            return newW to newB
        }

        fun computeSwissStandings(
            entries: List<OnlineTournamentEntry>,
            pairings: List<OnlineTournamentPairing>
        ): List<OnlineStandingRow> {
            val points = mutableMapOf<String, Double>()
            val wins = mutableMapOf<String, Int>()
            val draws = mutableMapOf<String, Int>()
            val losses = mutableMapOf<String, Int>()
            val opponents = mutableMapOf<String, MutableList<String>>()
            entries.forEach { e ->
                points[e.userId] = 0.0
                wins[e.userId] = 0
                draws[e.userId] = 0
                losses[e.userId] = 0
                opponents[e.userId] = mutableListOf()
            }
            for (p in pairings) {
                when (p.result) {
                    "bye" -> {
                        points[p.whiteUid] = (points[p.whiteUid] ?: 0.0) + 1.0
                        wins[p.whiteUid] = (wins[p.whiteUid] ?: 0) + 1
                    }
                    "white_win" -> {
                        points[p.whiteUid] = (points[p.whiteUid] ?: 0.0) + 1.0
                        wins[p.whiteUid] = (wins[p.whiteUid] ?: 0) + 1
                        losses[p.blackUid] = (losses[p.blackUid] ?: 0) + 1
                        opponents.getOrPut(p.whiteUid) { mutableListOf() }.add(p.blackUid)
                        opponents.getOrPut(p.blackUid) { mutableListOf() }.add(p.whiteUid)
                    }
                    "black_win" -> {
                        points[p.blackUid] = (points[p.blackUid] ?: 0.0) + 1.0
                        wins[p.blackUid] = (wins[p.blackUid] ?: 0) + 1
                        losses[p.whiteUid] = (losses[p.whiteUid] ?: 0) + 1
                        opponents.getOrPut(p.whiteUid) { mutableListOf() }.add(p.blackUid)
                        opponents.getOrPut(p.blackUid) { mutableListOf() }.add(p.whiteUid)
                    }
                    "draw" -> {
                        points[p.whiteUid] = (points[p.whiteUid] ?: 0.0) + 0.5
                        points[p.blackUid] = (points[p.blackUid] ?: 0.0) + 0.5
                        draws[p.whiteUid] = (draws[p.whiteUid] ?: 0) + 1
                        draws[p.blackUid] = (draws[p.blackUid] ?: 0) + 1
                        opponents.getOrPut(p.whiteUid) { mutableListOf() }.add(p.blackUid)
                        opponents.getOrPut(p.blackUid) { mutableListOf() }.add(p.whiteUid)
                    }
                }
            }
            return entries.map { e ->
                val bh = (opponents[e.userId] ?: emptyList()).sumOf { opp -> points[opp] ?: 0.0 }
                OnlineStandingRow(
                    userId = e.userId,
                    displayName = e.displayName,
                    eloRating = e.eloRating,
                    points = points[e.userId] ?: 0.0,
                    buchholz = bh,
                    wins = wins[e.userId] ?: 0,
                    draws = draws[e.userId] ?: 0,
                    losses = losses[e.userId] ?: 0
                )
            }.sortedWith(
                compareByDescending<OnlineStandingRow> { it.points }
                    .thenByDescending { it.buchholz }
                    .thenByDescending { it.eloRating }
            )
        }
    }
}
