package com.example.ai

/**
 * Pure Kotlin JSON exporter/importer for BZONE AI character profiles and Evolution weights.
 * Zero org.json dependency so it runs identically on Android and pure JVM unit tests.
 */
data class AiProfileExportEntry(
    val id: String,
    val name: String,
    val taglineId: String,
    val generation: Int,
    val versionLabel: String,
    val eloRating: Int,
    val profile: PersonalityProfile,
    val weights: EvalWeights
)

data class AiProfileExportBundle(
    val formatVersion: Int = 1,
    val app: String = "BZONE CHESS V6.0",
    val entries: List<AiProfileExportEntry> = emptyList()
)

object AiProfileJsonCodec {

    fun exportToJson(entries: List<AiProfileExportEntry>): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"formatVersion\": 1,\n")
        sb.append("  \"app\": \"BZONE CHESS V6.0\",\n")
        sb.append("  \"profiles\": [\n")
        entries.forEachIndexed { idx, e ->
            sb.append("    {\n")
            sb.append("      \"id\": \"${esc(e.id)}\",\n")
            sb.append("      \"name\": \"${esc(e.name)}\",\n")
            sb.append("      \"taglineId\": \"${esc(e.taglineId)}\",\n")
            sb.append("      \"generation\": ${e.generation},\n")
            sb.append("      \"versionLabel\": \"${esc(e.versionLabel)}\",\n")
            sb.append("      \"eloRating\": ${e.eloRating},\n")
            sb.append("      \"personalityCsv\": \"${esc(e.profile.clamped().toCompactString())}\",\n")
            sb.append("      \"weightsCsv\": \"${esc(e.weights.clamped().toCompactString())}\"\n")
            sb.append("    }")
            if (idx < entries.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ]\n")
        sb.append("}")
        return sb.toString()
    }

    fun importFromJson(rawJson: String): Result<AiProfileExportBundle> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("{")) {
            return Result.failure(IllegalArgumentException("Format JSON tidak valid (harus diawali '{')."))
        }
        return try {
            val profilesStart = trimmed.indexOf("\"profiles\"")
            if (profilesStart < 0) {
                return Result.failure(IllegalArgumentException("Field \"profiles\" tidak ditemukan."))
            }
            val arrayStart = trimmed.indexOf('[', profilesStart)
            if (arrayStart < 0) {
                return Result.failure(IllegalArgumentException("Array \"profiles\" tidak ditemukan."))
            }
            val arrayEnd = findMatchingBracket(trimmed, arrayStart, '[', ']')
            if (arrayEnd < 0) {
                return Result.failure(IllegalArgumentException("Array JSON tidak tertutup dengan benar."))
            }
            val arrayContent = trimmed.substring(arrayStart + 1, arrayEnd)
            val objects = splitTopLevelObjects(arrayContent)
            val parsed = objects.mapNotNull { obj ->
                val map = parseFlatObject(obj)
                val name = map["name"]?.trim()?.take(24) ?: return@mapNotNull null
                if (name.isEmpty()) return@mapNotNull null
                val rawId = map["id"]?.trim()?.take(48)
                    ?.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                    .orEmpty()
                val safeId = if (rawId.isBlank() || PersonalityProfile.BUILT_IN.any { it.id == rawId }) {
                    "imp_${rawId.ifBlank { "ai" }}_${kotlin.math.abs(name.hashCode() % 10000)}"
                } else {
                    rawId
                }
                val tagline = map["taglineId"]?.trim()?.take(90).orEmpty()
                    .ifBlank { "Karakter impor JSON lokal" }
                val gen = map["generation"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                val ver = map["versionLabel"]?.trim()?.take(16).orEmpty().ifBlank { "Gen $gen" }
                val elo = map["eloRating"]?.toIntOrNull()?.coerceIn(600, 2800) ?: 1200
                val pCsv = map["personalityCsv"].orEmpty()
                val wCsv = map["weightsCsv"].orEmpty()
                AiProfileExportEntry(
                    id = safeId,
                    name = name,
                    taglineId = tagline,
                    generation = gen,
                    versionLabel = ver,
                    eloRating = elo,
                    profile = PersonalityProfile.fromCompactString(safeId, name, pCsv, tagline).copy(
                        isBuiltIn = false,
                        generation = gen,
                        versionLabel = ver
                    ),
                    weights = EvalWeights.fromCompactString(wCsv).clamped()
                )
            }
            if (parsed.isEmpty()) {
                Result.failure(IllegalArgumentException("Tidak ada profil AI valid yang dapat dibaca dari JSON."))
            } else {
                Result.success(AiProfileExportBundle(entries = parsed))
            }
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Gagal membaca JSON: ${e.message ?: "format rusak"}"))
        }
    }

    private fun esc(value: String): String = buildString {
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private fun findMatchingBracket(s: String, start: Int, open: Char, close: Char): Int {
        var depth = 0
        var inString = false
        var escaped = false
        for (i in start until s.length) {
            val ch = s[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inString) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (inString) continue
            if (ch == open) depth++
            if (ch == close) {
                depth--
                if (depth == 0) return i
            }
        }
        return -1
    }

    private fun splitTopLevelObjects(content: String): List<String> {
        val result = mutableListOf<String>()
        var i = 0
        while (i < content.length) {
            val start = content.indexOf('{', i)
            if (start < 0) break
            val end = findMatchingBracket(content, start, '{', '}')
            if (end < 0) break
            result.add(content.substring(start + 1, end))
            i = end + 1
        }
        return result
    }

    private fun parseFlatObject(body: String): Map<String, String> {
        val out = linkedMapOf<String, String>()
        var i = 0
        val n = body.length
        while (i < n) {
            val keyStart = body.indexOf('"', i)
            if (keyStart < 0) break
            val (key, afterKey) = readJsonString(body, keyStart) ?: break
            val colon = body.indexOf(':', afterKey)
            if (colon < 0) break
            var vStart = colon + 1
            while (vStart < n && body[vStart].isWhitespace()) vStart++
            if (vStart >= n) break
            if (body[vStart] == '"') {
                val (strVal, afterVal) = readJsonString(body, vStart) ?: break
                out[key] = strVal
                i = afterVal
            } else {
                var vEnd = vStart
                while (vEnd < n && body[vEnd] != ',' && body[vEnd] != '}') vEnd++
                out[key] = body.substring(vStart, vEnd).trim()
                i = vEnd + 1
            }
        }
        return out
    }

    private fun readJsonString(s: String, startQuote: Int): Pair<String, Int>? {
        val sb = StringBuilder()
        var i = startQuote + 1
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (val nxt = s[i + 1]) {
                    '\\' -> sb.append('\\')
                    '"' -> sb.append('"')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    else -> sb.append(nxt)
                }
                i += 2
            } else if (ch == '"') {
                return sb.toString() to (i + 1)
            } else {
                sb.append(ch)
                i++
            }
        }
        return null
    }
}
