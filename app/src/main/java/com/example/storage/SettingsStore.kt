package com.example.storage

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AiDifficulty
import com.example.core.model.AiPersonality
import com.example.core.model.BoardTheme
import com.example.core.model.GameMode
import com.example.core.model.GraphicsQuality
import com.example.core.model.PieceTheme
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.model.RobotSkin
import com.example.core.model.ScreenOrientationMode
import com.example.core.model.TableTheme
import com.example.core.ui.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bzone_chess_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val RENDER_MODE = stringPreferencesKey("render_mode")
        val QUALITY = stringPreferencesKey("quality")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val PIECE_THEME = stringPreferencesKey("piece_theme")
        val SHADOWS = booleanPreferencesKey("shadows")
        val LIGHTING = booleanPreferencesKey("lighting")
        val ANIM_INTENSITY = floatPreferencesKey("anim_intensity")
        val FPS_LIMIT = intPreferencesKey("fps_limit")
        val AI_DIFFICULTY = stringPreferencesKey("ai_difficulty")
        val AI_PERSONALITY = stringPreferencesKey("ai_personality")
        val LEGAL_HINTS = booleanPreferencesKey("legal_hints")
        val AUTO_ROTATE = booleanPreferencesKey("auto_rotate")
        val CONFIRM_MOVE = booleanPreferencesKey("confirm_move")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val MASTER_VOL = floatPreferencesKey("master_vol")
        val SFX_VOL = floatPreferencesKey("sfx_vol")
        val AMBIENT_VOL = floatPreferencesKey("ambient_vol")
        val VIBRATION = booleanPreferencesKey("vibration")
        val REDUCE_ANIM = booleanPreferencesKey("reduce_anim")
        val REDUCE_TRANS = booleanPreferencesKey("reduce_trans")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val LANGUAGE = stringPreferencesKey("language")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val SHOW_EVAL_BAR = booleanPreferencesKey("show_eval_bar")
        val SHOW_COORDS = booleanPreferencesKey("show_coords")
        val AUDIO_MUTED = booleanPreferencesKey("audio_muted")
        val ADAPTIVE_AI_LEVEL = intPreferencesKey("adaptive_ai_level")
        val LIGHT_MODE = booleanPreferencesKey("light_mode")
        val PERF_PROFILE = stringPreferencesKey("perf_profile")
        val BZONE_LEVEL = intPreferencesKey("bzone_level")
        val ACTIVE_AI_ID = stringPreferencesKey("active_ai_id")
        val LOCK_DIFF = booleanPreferencesKey("lock_diff")
        val COMPETITIVE_MODE = booleanPreferencesKey("competitive_mode")
        val LEARNING_ENABLED = booleanPreferencesKey("learning_enabled")
        val COORD_STYLE = stringPreferencesKey("coord_style")
        val PIECE_LABEL_STYLE = stringPreferencesKey("piece_label_style")
        val ID_NOTATION = booleanPreferencesKey("id_notation")
        val TABLETOP_MODE = booleanPreferencesKey("tabletop_mode")
        val PLAYER1_NAME = stringPreferencesKey("player1_name")
        val PLAYER2_NAME = stringPreferencesKey("player2_name")
        val ONLINE_COACH = booleanPreferencesKey("online_coach")
        val COORD_BEST_SCORE = intPreferencesKey("coord_best_score")
        val FULLSCREEN_MODE = booleanPreferencesKey("fullscreen_mode")
        val ORIENTATION_MODE = stringPreferencesKey("orientation_mode")
        val TABLE_THEME = stringPreferencesKey("table_theme")
        val ROBOT_SKIN = stringPreferencesKey("robot_skin")
        val SHOW_3D_TABLE_ROBOT = booleanPreferencesKey("show_3d_table_robot")
        val CUSTOM_GEMINI_KEY = stringPreferencesKey("custom_gemini_api_key")
        val CUSTOM_GEMINI_MODEL = stringPreferencesKey("custom_gemini_model")
    }

    val settingsFlow: Flow<PlayerSettings> = context.dataStore.data.map { p ->
        PlayerSettings(
            renderMode = enumOrDefault(p[Keys.RENDER_MODE], RenderMode.MODE_3D),
            quality = enumOrDefault(p[Keys.QUALITY], GraphicsQuality.MEDIUM),
            boardTheme = BoardTheme.entries.firstOrNull { it.id == p[Keys.BOARD_THEME] } ?: BoardTheme.CLASSIC_WOOD,
            pieceTheme = PieceTheme.entries.firstOrNull { it.id == p[Keys.PIECE_THEME] } ?: PieceTheme.CLASSIC_STAUNTON,
            shadowsEnabled = p[Keys.SHADOWS] ?: true,
            lightingEffects = p[Keys.LIGHTING] ?: true,
            animationIntensity = p[Keys.ANIM_INTENSITY] ?: 0.85f,
            fpsLimit = p[Keys.FPS_LIMIT] ?: 60,
            aiDifficulty = enumOrDefault(p[Keys.AI_DIFFICULTY], AiDifficulty.MEDIUM),
            aiPersonality = enumOrDefault(p[Keys.AI_PERSONALITY], AiPersonality.BALANCED),
            adaptiveAiLevel = (p[Keys.ADAPTIVE_AI_LEVEL] ?: 2).coerceIn(1, 6),
            showLegalHints = p[Keys.LEGAL_HINTS] ?: true,
            showCoordinates = p[Keys.SHOW_COORDS] ?: true,
            autoRotateBoard = p[Keys.AUTO_ROTATE] ?: false,
            confirmMove = p[Keys.CONFIRM_MOVE] ?: false,
            defaultMode = enumOrDefault(p[Keys.DEFAULT_MODE], GameMode.STANDARD),
            masterVolume = p[Keys.MASTER_VOL] ?: 0.8f,
            sfxVolume = p[Keys.SFX_VOL] ?: 0.9f,
            ambientVolume = p[Keys.AMBIENT_VOL] ?: 0.35f,
            audioMuted = p[Keys.AUDIO_MUTED] ?: false,
            vibrationEnabled = p[Keys.VIBRATION] ?: true,
            reduceAnimations = p[Keys.REDUCE_ANIM] ?: false,
            reduceTransparency = p[Keys.REDUCE_TRANS] ?: false,
            highContrast = p[Keys.HIGH_CONTRAST] ?: false,
            largeText = p[Keys.LARGE_TEXT] ?: false,
            language = AppLanguage.entries.firstOrNull { it.code == p[Keys.LANGUAGE] } ?: AppLanguage.ID,
            batterySaver = p[Keys.BATTERY_SAVER] ?: false,
            showEvalBar = p[Keys.SHOW_EVAL_BAR] ?: true,
            isLightMode = p[Keys.LIGHT_MODE] ?: false,
            performanceProfileId = p[Keys.PERF_PROFILE] ?: "BALANCED",
            bzoneLevelIndex = (p[Keys.BZONE_LEVEL] ?: 5).coerceIn(1, 10),
            activeAiProfileId = p[Keys.ACTIVE_AI_ID] ?: "bz_strategist",
            lockDifficulty = p[Keys.LOCK_DIFF] ?: false,
            competitiveMode = p[Keys.COMPETITIVE_MODE] ?: false,
            learningEnabled = p[Keys.LEARNING_ENABLED] ?: true,
            coordinateStyle = p[Keys.COORD_STYLE] ?: "OUTER_BOLD",
            pieceLabelStyle = p[Keys.PIECE_LABEL_STYLE] ?: "OFF",
            useIndonesianNotation = p[Keys.ID_NOTATION] ?: false,
            tabletopMode = p[Keys.TABLETOP_MODE] ?: false,
            player1Name = p[Keys.PLAYER1_NAME] ?: "",
            player2Name = p[Keys.PLAYER2_NAME] ?: "",
            onlineCoachEnabled = p[Keys.ONLINE_COACH] ?: true,
            coordTrainerBestScore = p[Keys.COORD_BEST_SCORE] ?: 0,
            fullscreenMode = p[Keys.FULLSCREEN_MODE] ?: false,
            orientationMode = ScreenOrientationMode.fromId(p[Keys.ORIENTATION_MODE] ?: "auto"),
            tableTheme = TableTheme.entries.firstOrNull { it.id == p[Keys.TABLE_THEME] } ?: TableTheme.WALNUT_CLUB,
            robotSkin = RobotSkin.entries.firstOrNull { it.id == p[Keys.ROBOT_SKIN] } ?: RobotSkin.CHROME_TITAN,
            show3DRobotAndTable = p[Keys.SHOW_3D_TABLE_ROBOT] ?: true,
            customGeminiApiKey = p[Keys.CUSTOM_GEMINI_KEY] ?: "",
            customGeminiModel = (p[Keys.CUSTOM_GEMINI_MODEL] ?: "gemini-2.5-flash").ifBlank { "gemini-2.5-flash" }
        )
    }

    suspend fun updateSettings(s: PlayerSettings) {
        context.dataStore.edit { p ->
            p[Keys.RENDER_MODE] = s.renderMode.name
            p[Keys.QUALITY] = s.quality.name
            p[Keys.BOARD_THEME] = s.boardTheme.id
            p[Keys.PIECE_THEME] = s.pieceTheme.id
            p[Keys.SHADOWS] = s.shadowsEnabled
            p[Keys.LIGHTING] = s.lightingEffects
            p[Keys.ANIM_INTENSITY] = s.animationIntensity
            p[Keys.FPS_LIMIT] = s.fpsLimit
            p[Keys.AI_DIFFICULTY] = s.aiDifficulty.name
            p[Keys.AI_PERSONALITY] = s.aiPersonality.name
            p[Keys.ADAPTIVE_AI_LEVEL] = s.adaptiveAiLevel.coerceIn(1, 6)
            p[Keys.LEGAL_HINTS] = s.showLegalHints
            p[Keys.SHOW_COORDS] = s.showCoordinates
            p[Keys.AUTO_ROTATE] = s.autoRotateBoard
            p[Keys.CONFIRM_MOVE] = s.confirmMove
            p[Keys.DEFAULT_MODE] = s.defaultMode.name
            p[Keys.MASTER_VOL] = s.masterVolume
            p[Keys.SFX_VOL] = s.sfxVolume
            p[Keys.AMBIENT_VOL] = s.ambientVolume
            p[Keys.AUDIO_MUTED] = s.audioMuted
            p[Keys.VIBRATION] = s.vibrationEnabled
            p[Keys.REDUCE_ANIM] = s.reduceAnimations
            p[Keys.REDUCE_TRANS] = s.reduceTransparency
            p[Keys.HIGH_CONTRAST] = s.highContrast
            p[Keys.LARGE_TEXT] = s.largeText
            p[Keys.LANGUAGE] = s.language.code
            p[Keys.BATTERY_SAVER] = s.batterySaver
            p[Keys.SHOW_EVAL_BAR] = s.showEvalBar
            p[Keys.LIGHT_MODE] = s.isLightMode
            p[Keys.PERF_PROFILE] = s.performanceProfileId
            p[Keys.BZONE_LEVEL] = s.bzoneLevelIndex.coerceIn(1, 10)
            p[Keys.ACTIVE_AI_ID] = s.activeAiProfileId
            p[Keys.LOCK_DIFF] = s.lockDifficulty
            p[Keys.COMPETITIVE_MODE] = s.competitiveMode
            p[Keys.LEARNING_ENABLED] = s.learningEnabled
            p[Keys.COORD_STYLE] = s.coordinateStyle
            p[Keys.PIECE_LABEL_STYLE] = s.pieceLabelStyle
            p[Keys.ID_NOTATION] = s.useIndonesianNotation
            p[Keys.TABLETOP_MODE] = s.tabletopMode
            p[Keys.PLAYER1_NAME] = s.player1Name
            p[Keys.PLAYER2_NAME] = s.player2Name
            p[Keys.ONLINE_COACH] = s.onlineCoachEnabled
            p[Keys.COORD_BEST_SCORE] = s.coordTrainerBestScore
            p[Keys.FULLSCREEN_MODE] = s.fullscreenMode
            p[Keys.ORIENTATION_MODE] = s.orientationMode.id
            p[Keys.TABLE_THEME] = s.tableTheme.id
            p[Keys.ROBOT_SKIN] = s.robotSkin.id
            p[Keys.SHOW_3D_TABLE_ROBOT] = s.show3DRobotAndTable
            p[Keys.CUSTOM_GEMINI_KEY] = s.customGeminiApiKey.trim()
            p[Keys.CUSTOM_GEMINI_MODEL] = s.customGeminiModel.trim().ifBlank { "gemini-2.5-flash" }
        }
    }

    suspend fun resetSettings() {
        context.dataStore.edit { it.clear() }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T =
        if (name == null) fallback else enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
