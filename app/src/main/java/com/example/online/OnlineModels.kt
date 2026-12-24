package com.example.online

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface OnlineUiState<out T> {
    data object Loading : OnlineUiState<Nothing>
    data class Success<T>(val data: T) : OnlineUiState<T>
    data class Error(val message: String) : OnlineUiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class OnlinePlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val email: String? = null,
    val photoUrl: String? = null,
    val eloRating: Int = 1200,
    val trophiesWon: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val badge: String = "none",
    val accountStatus: String = "active",
    val banReason: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val eloRating: Int = 1200,
    val trophiesWon: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val badge: String = "none",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineTournamentCup(
    @DocumentId val id: String = "",
    val title: String = "",
    val format: String = "swiss",
    val timeControl: String = "5+3",
    val status: String = "open",
    val maxPlayers: Int = 32,
    val registeredCount: Int = 0,
    val startInfo: String = "",
    val prizeLabel: String = "",
    val description: String? = null,
    val featured: Boolean = false,
    val currentRound: Int = 0,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineTournamentEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val eloRating: Int = 1200,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineTournamentPairing(
    @DocumentId val id: String = "",
    val roundNumber: Int = 1,
    val whiteUid: String = "",
    val whiteName: String = "",
    val blackUid: String = "",
    val blackName: String = "",
    val roomId: String? = null,
    val result: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineStandingRow(
    val userId: String,
    val displayName: String,
    val eloRating: Int,
    val points: Double,
    val buchholz: Double,
    val wins: Int,
    val draws: Int,
    val losses: Int
)

@Keep
@IgnoreExtraProperties
data class OnlineRoom(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "Host",
    val guestUid: String? = null,
    val guestName: String? = null,
    val fen: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
    val lastMoveUci: String? = null,
    val moveCount: Int = 0,
    val turn: String = "w",
    val status: String = "waiting",
    val winnerUid: String? = null,
    val endReason: String? = null,
    val drawOfferBy: String? = null,
    val whiteTimeSec: Int? = null,
    val blackTimeSec: Int? = null,
    val tournamentId: String? = null,
    val roundNumber: Int? = null,
    val eloSettled: Boolean = false,
    val timeControl: String = "5+3",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val kind: String = "chat",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalAnnouncement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "info",
    val pinned: Boolean = false,
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SystemConfigModel(
    @DocumentId val id: String = "",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val allowRoomCreation: Boolean = true,
    val allowCupRegistration: Boolean = true,
    val featuredBannerText: String = "",
    val defaultStartingElo: Int = 1200,
    val minAppVersion: String = "15.0",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FairPlayReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val targetUid: String = "",
    val targetName: String = "",
    val roomId: String? = null,
    val reason: String = "other",
    val note: String = "",
    val status: String = "open",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserInboxMessage(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "info",
    val read: Boolean = false,
    val sentBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudSaveProgress(
    @DocumentId val id: String = "",
    val completedStoryChaptersCsv: String = "",
    val characterBondCsv: String = "",
    val offlineElo: Int = 1200,
    val offlineTrophies: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
