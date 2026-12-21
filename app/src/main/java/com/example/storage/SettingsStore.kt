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
            showLegalHints = p[Keys.LEGAL_HINTS] ?: true,
            autoRotateBoard = p[Keys.AUTO_ROTATE] ?: false,
            confirmMove = p[Keys.CONFIRM_MOVE] ?: false,
            defaultMode = enumOrDefault(p[Keys.DEFAULT_MODE], GameMode.STANDARD),
            masterVolume = p[Keys.MASTER_VOL] ?: 0.8f,
            sfxVolume = p[Keys.SFX_VOL] ?: 0.9f,
            ambientVolume = p[Keys.AMBIENT_VOL] ?: 0.35f,
            vibrationEnabled = p[Keys.VIBRATION] ?: true,
            reduceAnimations = p[Keys.REDUCE_ANIM] ?: false,
            reduceTransparency = p[Keys.REDUCE_TRANS] ?: false,
            highContrast = p[Keys.HIGH_CONTRAST] ?: false,
            largeText = p[Keys.LARGE_TEXT] ?: false,
            language = AppLanguage.entries.firstOrNull { it.code == p[Keys.LANGUAGE] } ?: AppLanguage.ID,
            batterySaver = p[Keys.BATTERY_SAVER] ?: false,
            showEvalBar = p[Keys.SHOW_EVAL_BAR] ?: true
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
            p[Keys.LEGAL_HINTS] = s.showLegalHints
            p[Keys.AUTO_ROTATE] = s.autoRotateBoard
            p[Keys.CONFIRM_MOVE] = s.confirmMove
            p[Keys.DEFAULT_MODE] = s.defaultMode.name
            p[Keys.MASTER_VOL] = s.masterVolume
            p[Keys.SFX_VOL] = s.sfxVolume
            p[Keys.AMBIENT_VOL] = s.ambientVolume
            p[Keys.VIBRATION] = s.vibrationEnabled
            p[Keys.REDUCE_ANIM] = s.reduceAnimations
            p[Keys.REDUCE_TRANS] = s.reduceTransparency
            p[Keys.HIGH_CONTRAST] = s.highContrast
            p[Keys.LARGE_TEXT] = s.largeText
            p[Keys.LANGUAGE] = s.language.code
            p[Keys.BATTERY_SAVER] = s.batterySaver
            p[Keys.SHOW_EVAL_BAR] = s.showEvalBar
        }
    }

    suspend fun resetSettings() {
        context.dataStore.edit { it.clear() }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T =
        if (name == null) fallback else enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
