package com.example.ai

import android.util.Log
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.PieceColor
import com.example.core.ui.ChessNotationFormatter
import com.example.engine.FenCodec
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiChessCoach"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface OnlineCoachUiState {
    data object Idle : OnlineCoachUiState
    data object Loading : OnlineCoachUiState
    data class Streaming(val text: String) : OnlineCoachUiState
    data class Success(val text: String) : OnlineCoachUiState
    data class Error(val message: String) : OnlineCoachUiState
}

/**
 * Hybrid Online Chess Coach powered by Firebase AI Logic (Gemini).
 * Grounded strictly in real outputs from the local BzoneAiEngine (FEN, Multi-PV, eval, hanging pieces)
 * — Gemini explains strategy and mistakes naturally without inventing illegal tactics.
 */
object GeminiChessCoach {

    private val systemPrompt = content {
        text(
            """
            Kamu adalah Pelatih Catur BZONE (grandmaster yang sabar, ringkas, dan jelas).
            Tugasmu menjelaskan posisi catur berdasarkan DATA ENGINE LOKAL yang diberikan oleh aplikasi.
            ATURAN WAJIB:
            1. Jangan mengarang langkah legal yang bertentangan dengan data engine lokal. Selalu prioritaskan kandidat terbaik (Multi-PV) dan evaluasi centipawn yang diberikan.
            2. Gunakan istilah bidak yang ramah sesuai bahasa pengguna:
               - Bahasa Indonesia: Raja, Ratu (Menteri), Benteng, Gajah, Kuda, Pion. Jelaskan jika memakai kode notasi Indonesia (R/M/B/G/K) atau Inggris (K/Q/R/B/N).
               - English: King, Queen, Rook, Bishop, Knight, Pawn.
            3. Jawaban maksimal 4-6 kalimat pendek atau poin ringkas agar nyaman dibaca di layar HP.
            4. Fokus pada: (a) siapa unggul & kenapa, (b) ancaman taktis / bidak menggantung, (c) rencana 1-2 langkah ke depan.
            5. Hindari markdown berlebihan atau emoji.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    /**
     * Streams a grounded explanation of a chess position and optional user question.
     * Emits Streaming deltas via [onUpdate] and returns the complete final text.
     */
    suspend fun explainPositionStream(
        state: GameState,
        evalWhiteCp: Int,
        multiPvLines: List<PvLine>,
        lastMoveSan: String?,
        betterMoveSan: String?,
        moveLabel: String?,
        userQuestion: String?,
        isIndonesian: Boolean,
        useIndonesianNotation: Boolean,
        onUpdate: (String) -> Unit
    ): String {
        val fen = FenCodec.toFen(state)
        val turn = if (state.sideToMove == PieceColor.WHITE) {
            if (isIndonesian) "Putih" else "White"
        } else {
            if (isIndonesian) "Hitam" else "Black"
        }
        val hanging = BzoneCoach.findHangingPieces(state, state.sideToMove)
            .joinToString(", ") { ChessNotationFormatter.formatSquareUpper(it) }
            .ifBlank { if (isIndonesian) "Tidak ada" else "None" }

        val whiteAdv = ChessNotationFormatter.materialAdvantagePoints(state.board, PieceColor.WHITE)
        val pvText = if (multiPvLines.isEmpty()) {
            if (isIndonesian) "Belum dihitung" else "Not computed"
        } else {
            multiPvLines.mapIndexed { idx, line ->
                val pvStr = line.pvUci.take(4).joinToString(" ")
                val score = line.scoreCp
                "${idx + 1}. ${line.uci} (eval=${score}cp, pv: $pvStr)"
            }.joinToString("\n")
        }

        val lastSanFmt = lastMoveSan?.let { ChessNotationFormatter.formatSan(it, useIndonesianNotation) } ?: "-"
        val betterSanFmt = betterMoveSan?.let { ChessNotationFormatter.formatSan(it, useIndonesianNotation) } ?: "-"
        val langInstruction = if (isIndonesian) {
            if (useIndonesianNotation) {
                "Jawab dalam Bahasa Indonesia. Gunakan notasi bidak Indonesia (R=Raja, M=Menteri/Ratu, B=Benteng, G=Gajah, K=Kuda, P=Pion)."
            } else {
                "Jawab dalam Bahasa Indonesia. Gunakan nama bidak Indonesia (Raja, Ratu/Menteri, Benteng, Gajah, Kuda, Pion) dengan kode notasi internasional (K/Q/R/B/N)."
            }
        } else {
            "Answer in English using standard algebraic notation (K/Q/R/B/N)."
        }

        val prompt = buildString {
            appendLine(langInstruction)
            appendLine("Mode: ${state.mode.name}")
            appendLine("FEN: $fen")
            appendLine("Giliran: $turn")
            appendLine("Evaluasi engine lokal (sudut pandang Putih): ${evalWhiteCp} cp")
            appendLine("Selisih material (Putih - Hitam): $whiteAdv poin")
            appendLine("Langkah terakhir: $lastSanFmt (label: ${moveLabel ?: "-"})")
            appendLine("Saran langkah lebih baik: $betterSanFmt")
            appendLine("Bidak menggantung milik $turn: $hanging")
            appendLine("Kandidat Multi-PV dari engine lokal:")
            appendLine(pvText)
            if (!userQuestion.isNullOrBlank()) {
                appendLine("Pertanyaan pemain: ${userQuestion.trim()}")
            } else {
                appendLine("Tugas: Jelaskan posisi ini, kenapa langkah terakhir dinilai demikian (jika ada), dan rencana terbaik untuk $turn.")
            }
        }

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onUpdate(accumulated.toString())
                }
            }
            val result = accumulated.toString().trim()
            if (result.isBlank()) {
                throw IllegalStateException(
                    if (isIndonesian) "Pelatih AI mengembalikan respons kosong."
                    else "AI Coach returned an empty response."
                )
            }
            result
        }
    }

    /** Formats a clear error message for UI without swallowing real App Check / network issues. */
    fun formatErrorMessage(e: Exception, isIndonesian: Boolean): String = when (e) {
        is TimeoutCancellationException ->
            if (isIndonesian) "Waktu tunggu habis. Periksa koneksi internet lalu coba lagi."
            else "Request timed out. Check your internet connection and try again."
        is QuotaExceededException ->
            if (isIndonesian) "Kuota AI sementara penuh. Coba beberapa saat lagi."
            else "AI quota temporarily reached. Please try again shortly."
        is ServerException -> {
            val raw = e.localizedMessage ?: "Server error"
            if (isIndonesian) "Gagal menghubungi AI Pelatih: $raw"
            else "Could not reach AI Coach: $raw"
        }
        else -> {
            val raw = e.localizedMessage ?: e.javaClass.simpleName
            if (isIndonesian) "Offline / gagal memuat Pelatih AI: $raw"
            else "Offline / failed to load AI Coach: $raw"
        }
    }
}
