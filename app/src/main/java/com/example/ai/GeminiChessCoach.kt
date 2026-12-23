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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val TAG = "GeminiChessCoach"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val CUSTOM_KEY_TIMEOUT_MS = 25_000
private const val DEFAULT_CUSTOM_MODEL = "gemini-2.5-flash"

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
 * Hybrid Online Chess Coach.
 * - Default (customApiKey blank): Firebase AI Logic (Gemini + App Check, no user API key needed).
 * - Custom (BYOK): calls Google Gemini Generative Language REST API with the user's own local key.
 * Grounded strictly in real outputs from the local BzoneAiEngine (FEN, Multi-PV, eval, hanging pieces).
 */
object GeminiChessCoach {

    private const val SYSTEM_PROMPT_TEXT = """Kamu adalah Pelatih Catur BZONE (grandmaster yang sabar, ringkas, dan jelas).
Tugasmu menjelaskan posisi catur berdasarkan DATA ENGINE LOKAL yang diberikan oleh aplikasi.
ATURAN WAJIB:
1. Jangan mengarang langkah legal yang bertentangan dengan data engine lokal. Selalu prioritaskan kandidat terbaik (Multi-PV) dan evaluasi centipawn yang diberikan.
2. Gunakan istilah bidak yang ramah sesuai bahasa pengguna:
   - Bahasa Indonesia: Raja, Ratu (Menteri), Benteng, Gajah, Kuda, Pion. Jelaskan jika memakai kode notasi Indonesia (R/M/B/G/K) atau Inggris (K/Q/R/B/N).
   - English: King, Queen, Rook, Bishop, Knight, Pawn.
3. Jawaban maksimal 4-6 kalimat pendek atau poin ringkas agar nyaman dibaca di layar HP.
4. Fokus pada: (a) siapa unggul & kenapa, (b) ancaman taktis / bidak menggantung, (c) rencana 1-2 langkah ke depan.
5. Hindari markdown berlebihan atau emoji."""

    private val systemPrompt = content {
        text(SYSTEM_PROMPT_TEXT)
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

    /** Calls the official Gemini REST API using the user's own local API key (never logged). */
    private suspend fun callWithCustomApiKey(
        apiKey: String,
        modelName: String,
        prompt: String,
        systemText: String? = SYSTEM_PROMPT_TEXT,
        isIndonesian: Boolean
    ): String = withContext(Dispatchers.IO) {
        val cleanModel = modelName.trim().ifBlank { DEFAULT_CUSTOM_MODEL }
            .replace(Regex("[^a-zA-Z0-9._-]"), "")
            .ifBlank { DEFAULT_CUSTOM_MODEL }
        val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$encodedKey"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CUSTOM_KEY_TIMEOUT_MS
            readTimeout = CUSTOM_KEY_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        try {
            val payload = JSONObject().apply {
                if (!systemText.isNullOrBlank()) {
                    put(
                        "systemInstruction",
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", systemText))
                        )
                    )
                }
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() }
            }.orEmpty()
            if (code !in 200..299) {
                val apiMsg = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
                }.getOrDefault("")
                val detail = apiMsg.ifBlank { "HTTP $code" }
                throw IllegalStateException(
                    if (isIndonesian) "API Key / Model error ($code): $detail"
                    else "API Key / Model error ($code): $detail"
                )
            }
            val json = JSONObject(body)
            val candidates = json.optJSONArray("candidates")
            val textOut = candidates
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                .orEmpty()
                .trim()
            if (textOut.isBlank()) {
                throw IllegalStateException(
                    if (isIndonesian) "Respons Gemini kosong. Coba model lain (mis. gemini-2.5-flash)."
                    else "Gemini returned an empty response. Try another model (e.g. gemini-2.5-flash)."
                )
            }
            textOut
        } finally {
            conn.disconnect()
        }
    }

    /** Verifies a user's custom Gemini API key with a minimal live request. */
    suspend fun testCustomApiKey(
        apiKey: String,
        modelName: String,
        isIndonesian: Boolean
    ): Result<String> {
        if (apiKey.trim().length < 15) {
            return Result.failure(
                IllegalArgumentException(
                    if (isIndonesian) "API Key terlalu pendek atau belum diisi."
                    else "API Key is empty or too short."
                )
            )
        }
        return runCatching {
            val reply = callWithCustomApiKey(
                apiKey = apiKey,
                modelName = modelName,
                prompt = if (isIndonesian) "Balas hanya dengan kata: OK BZONE" else "Reply only with: OK BZONE",
                systemText = null,
                isIndonesian = isIndonesian
            )
            if (isIndonesian) "Terhubung ke ${modelName.ifBlank { DEFAULT_CUSTOM_MODEL }}! ($reply)"
            else "Connected to ${modelName.ifBlank { DEFAULT_CUSTOM_MODEL }}! ($reply)"
        }
    }

    /**
     * Streams a grounded explanation of a chess position and optional user question.
     * Uses the user's own Gemini API key if provided, otherwise falls back to Firebase AI Logic.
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
        customApiKey: String = "",
        customModelName: String = DEFAULT_CUSTOM_MODEL,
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

        val trimmedKey = customApiKey.trim()
        if (trimmedKey.isNotEmpty()) {
            val result = callWithCustomApiKey(
                apiKey = trimmedKey,
                modelName = customModelName,
                prompt = prompt,
                systemText = SYSTEM_PROMPT_TEXT,
                isIndonesian = isIndonesian
            )
            onUpdate(result)
            return result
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
            if (isIndonesian) "Kuota AI sementara penuh. Coba beberapa saat lagi atau gunakan API Key sendiri di Pengaturan."
            else "AI quota temporarily reached. Try again shortly or set your own API Key in Settings."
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
