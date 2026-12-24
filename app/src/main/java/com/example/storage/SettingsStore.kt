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
import com.example.core.model.CharacterAccessory
import com.example.core.model.CharacterEmote
import com.example.core.model.CharacterGender
import com.example.core.model.CommanderSkin
import com.example.core.model.CommentaryFrequency
import com.example.core.model.CommentatorStyle
import com.example.core.model.CrowdMode
import com.example.core.model.GameMode
import com.example.core.model.GraphicsQuality
import com.example.core.model.HairStyle
import com.example.core.model.PieceTheme
import com.example.core.model.PlayerSettings
import com.example.core.model.RenderMode
import com.example.core.model.RobotSkin
import com.example.core.model.ScreenOrientationMode
import com.example.core.model.StageEnvironment
import com.example.core.model.TableTheme
import com.example.core.model.TimeOfDay
import com.example.core.model.VoicePersona
import com.example.core.model.WeatherMode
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
        val SHOW_COMMANDER = booleanPreferencesKey("show_commander")
        val COMMANDER_GENDER = stringPreferencesKey("commander_gender")
        val ROBOT_GENDER = stringPreferencesKey("robot_gender")
        val COMMANDER_SKIN = stringPreferencesKey("commander_skin")
        val COMMANDER_EMOTE = stringPreferencesKey("commander_emote")
        val ROBOT_EMOTE = stringPreferencesKey("robot_emote")
        val CROWD_MODE = stringPreferencesKey("crowd_mode")
        val CROWD_COUNT = intPreferencesKey("crowd_count")
        val STAGE_ENV = stringPreferencesKey("stage_env")
        val DECOR_CLOCK = booleanPreferencesKey("decor_clock")
        val DECOR_LAMP = booleanPreferencesKey("decor_lamp")
        val DECOR_COFFEE = booleanPreferencesKey("decor_coffee")
        val DECOR_TROPHY = booleanPreferencesKey("decor_trophy")
        val DECOR_PLANTS = booleanPreferencesKey("decor_plants")
        val DECOR_BOOKS = booleanPreferencesKey("decor_books")
        val DECOR_TRAY = booleanPreferencesKey("decor_tray")
        val DECOR_BANNER = booleanPreferencesKey("decor_banner")
        val CHAR_VOICE = booleanPreferencesKey("char_voice")
        val AUTO_BANTER = booleanPreferencesKey("auto_banter")
        val CUSTOM_CMD_SPEECH = stringPreferencesKey("custom_cmd_speech")
        val CUSTOM_BOT_SPEECH = stringPreferencesKey("custom_bot_speech")
        val CMD_ACCESSORY = stringPreferencesKey("cmd_accessory")
        val BOT_ACCESSORY = stringPreferencesKey("bot_accessory")
        val CMD_HAIR = stringPreferencesKey("cmd_hair")
        val BOT_HAIR = stringPreferencesKey("bot_hair")
        val TIME_OF_DAY = stringPreferencesKey("time_of_day")
        val WEATHER_MODE = stringPreferencesKey("weather_mode")
        val COMMENTATOR_STYLE = stringPreferencesKey("commentator_style")
        val VENUE_AMBIENT = booleanPreferencesKey("venue_ambient")
        val CINEMATIC_CAM = booleanPreferencesKey("cinematic_cam")
        val AUTO_INTRO_SHAKE = booleanPreferencesKey("auto_intro_shake")
        val DECOR_GORENGAN = booleanPreferencesKey("decor_gorengan")
        val DECOR_ES_TEH = booleanPreferencesKey("decor_es_teh")
        val DECOR_ASHTRAY = booleanPreferencesKey("decor_ashtray")
        val DECOR_MINI_FAN = booleanPreferencesKey("decor_mini_fan")
        val TROPHIES_WON = intPreferencesKey("trophies_won")
        val CAMERA_SENSITIVITY = floatPreferencesKey("camera_sensitivity")
        val CAMERA_LOCK_ORBIT = booleanPreferencesKey("camera_lock_orbit")
        val TTS_VOLUME = floatPreferencesKey("tts_volume")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val COMMENTARY_FREQ = stringPreferencesKey("commentary_freq")
        val SAVED_BRACKET_SIZE = intPreferencesKey("saved_bracket_size")
        val SAVED_BRACKET_ROUND = intPreferencesKey("saved_bracket_round")
        val SAVED_BRACKET_CHAMP = booleanPreferencesKey("saved_bracket_champ")
        val SAVED_BRACKET_DEFEATED = stringPreferencesKey("saved_bracket_defeated")
        val SAVED_BRACKET_PENDING = booleanPreferencesKey("saved_bracket_pending")
        val VOICE_PERSONA = stringPreferencesKey("voice_persona")
        val UI_VOL = floatPreferencesKey("ui_volume")
        val STORY_COMPLETED = stringPreferencesKey("story_completed_csv")
        val CHAR_BOND = stringPreferencesKey("character_bond_csv")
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
            orientationMode = ScreenOrientationMode.fromId(p[Keys.ORIENTATION_MODE] ?: "portrait"),
            tableTheme = TableTheme.entries.firstOrNull { it.id == p[Keys.TABLE_THEME] } ?: TableTheme.WALNUT_CLUB,
            robotSkin = RobotSkin.entries.firstOrNull { it.id == p[Keys.ROBOT_SKIN] } ?: RobotSkin.CHROME_TITAN,
            show3DRobotAndTable = p[Keys.SHOW_3D_TABLE_ROBOT] ?: true,
            customGeminiApiKey = p[Keys.CUSTOM_GEMINI_KEY] ?: "",
            customGeminiModel = (p[Keys.CUSTOM_GEMINI_MODEL] ?: "gemini-2.5-flash").ifBlank { "gemini-2.5-flash" },
            showCommander = p[Keys.SHOW_COMMANDER] ?: true,
            commanderGender = CharacterGender.fromId(p[Keys.COMMANDER_GENDER] ?: "male"),
            robotGender = CharacterGender.fromId(p[Keys.ROBOT_GENDER] ?: "male"),
            commanderSkin = CommanderSkin.entries.firstOrNull { it.id == p[Keys.COMMANDER_SKIN] } ?: CommanderSkin.ADMIRAL_CYAN,
            commanderEmote = CharacterEmote.fromId(p[Keys.COMMANDER_EMOTE] ?: "coffee").let { if (it == CharacterEmote.HANDSHAKE) CharacterEmote.IDLE else it },
            robotEmote = CharacterEmote.fromId(p[Keys.ROBOT_EMOTE] ?: "idle").let { if (it == CharacterEmote.HANDSHAKE) CharacterEmote.IDLE else it },
            crowdMode = CrowdMode.fromId(p[Keys.CROWD_MODE] ?: "anomaly"),
            crowdCount = (p[Keys.CROWD_COUNT] ?: 14).coerceIn(0, 24),
            stageEnvironment = StageEnvironment.fromId(p[Keys.STAGE_ENV] ?: "tournament"),
            decorClock = p[Keys.DECOR_CLOCK] ?: true,
            decorLamp = p[Keys.DECOR_LAMP] ?: true,
            decorCoffeeSet = p[Keys.DECOR_COFFEE] ?: true,
            decorTrophy = p[Keys.DECOR_TROPHY] ?: true,
            decorPlants = p[Keys.DECOR_PLANTS] ?: true,
            decorBooks = p[Keys.DECOR_BOOKS] ?: true,
            decorTray = p[Keys.DECOR_TRAY] ?: true,
            decorBanner = p[Keys.DECOR_BANNER] ?: true,
            characterVoiceEnabled = p[Keys.CHAR_VOICE] ?: true,
            autoCharacterBanter = p[Keys.AUTO_BANTER] ?: true,
            customCommanderSpeech = p[Keys.CUSTOM_CMD_SPEECH] ?: "Ayo mulai pertandingan terbaik!",
            customRobotSpeech = p[Keys.CUSTOM_BOT_SPEECH] ?: "Sistem siap. Kalkulasi dimulai!",
            commanderAccessory = CharacterAccessory.fromId(p[Keys.CMD_ACCESSORY] ?: "none"),
            robotAccessory = CharacterAccessory.fromId(p[Keys.BOT_ACCESSORY] ?: "none"),
            commanderHair = HairStyle.fromId(p[Keys.CMD_HAIR] ?: "default"),
            robotHair = HairStyle.fromId(p[Keys.BOT_HAIR] ?: "default"),
            timeOfDay = TimeOfDay.fromId(p[Keys.TIME_OF_DAY] ?: "auto"),
            weatherMode = WeatherMode.fromId(p[Keys.WEATHER_MODE] ?: "clear"),
            commentatorStyle = CommentatorStyle.fromId(p[Keys.COMMENTATOR_STYLE] ?: "tongkrongan"),
            venueAmbientEnabled = p[Keys.VENUE_AMBIENT] ?: true,
            cinematicCamera = p[Keys.CINEMATIC_CAM] ?: true,
            autoIntroHandshake = p[Keys.AUTO_INTRO_SHAKE] ?: false,
            decorGorengan = p[Keys.DECOR_GORENGAN] ?: false,
            decorEsTeh = p[Keys.DECOR_ES_TEH] ?: false,
            decorAshtray = p[Keys.DECOR_ASHTRAY] ?: false,
            decorMiniFan = p[Keys.DECOR_MINI_FAN] ?: false,
            trophiesWon = (p[Keys.TROPHIES_WON] ?: 0).coerceAtLeast(0),
            cameraSensitivity = (p[Keys.CAMERA_SENSITIVITY] ?: 1.0f).coerceIn(0.4f, 2.2f),
            cameraLockOrbit = p[Keys.CAMERA_LOCK_ORBIT] ?: false,
            ttsVolume = (p[Keys.TTS_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            ttsSpeechRate = (p[Keys.TTS_SPEECH_RATE] ?: 0.94f).coerceIn(0.6f, 1.4f),
            commentaryFrequency = CommentaryFrequency.fromId(p[Keys.COMMENTARY_FREQ] ?: "normal"),
            savedBracketSize = p[Keys.SAVED_BRACKET_SIZE] ?: 0,
            savedBracketRound = (p[Keys.SAVED_BRACKET_ROUND] ?: 0).coerceAtLeast(0),
            savedBracketChampion = p[Keys.SAVED_BRACKET_CHAMP] ?: false,
            savedBracketDefeatedCsv = p[Keys.SAVED_BRACKET_DEFEATED] ?: "",
            savedBracketMatchPending = p[Keys.SAVED_BRACKET_PENDING] ?: false,
            voicePersona = VoicePersona.fromId(p[Keys.VOICE_PERSONA] ?: "pro_calm"),
            uiVolume = (p[Keys.UI_VOL] ?: 0.75f).coerceIn(0f, 1f),
            completedStoryChaptersCsv = p[Keys.STORY_COMPLETED] ?: "",
            characterBondCsv = p[Keys.CHAR_BOND] ?: ""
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
            p[Keys.SHOW_COMMANDER] = s.showCommander
            p[Keys.COMMANDER_GENDER] = s.commanderGender.id
            p[Keys.ROBOT_GENDER] = s.robotGender.id
            p[Keys.COMMANDER_SKIN] = s.commanderSkin.id
            p[Keys.COMMANDER_EMOTE] = if (s.commanderEmote == CharacterEmote.HANDSHAKE) CharacterEmote.IDLE.id else s.commanderEmote.id
            p[Keys.ROBOT_EMOTE] = if (s.robotEmote == CharacterEmote.HANDSHAKE) CharacterEmote.IDLE.id else s.robotEmote.id
            p[Keys.CROWD_MODE] = s.crowdMode.id
            p[Keys.CROWD_COUNT] = s.crowdCount.coerceIn(0, 24)
            p[Keys.STAGE_ENV] = s.stageEnvironment.id
            p[Keys.DECOR_CLOCK] = s.decorClock
            p[Keys.DECOR_LAMP] = s.decorLamp
            p[Keys.DECOR_COFFEE] = s.decorCoffeeSet
            p[Keys.DECOR_TROPHY] = s.decorTrophy
            p[Keys.DECOR_PLANTS] = s.decorPlants
            p[Keys.DECOR_BOOKS] = s.decorBooks
            p[Keys.DECOR_TRAY] = s.decorTray
            p[Keys.DECOR_BANNER] = s.decorBanner
            p[Keys.CHAR_VOICE] = s.characterVoiceEnabled
            p[Keys.AUTO_BANTER] = s.autoCharacterBanter
            p[Keys.CUSTOM_CMD_SPEECH] = s.customCommanderSpeech.take(140)
            p[Keys.CUSTOM_BOT_SPEECH] = s.customRobotSpeech.take(140)
            p[Keys.CMD_ACCESSORY] = s.commanderAccessory.id
            p[Keys.BOT_ACCESSORY] = s.robotAccessory.id
            p[Keys.CMD_HAIR] = s.commanderHair.id
            p[Keys.BOT_HAIR] = s.robotHair.id
            p[Keys.TIME_OF_DAY] = s.timeOfDay.id
            p[Keys.WEATHER_MODE] = s.weatherMode.id
            p[Keys.COMMENTATOR_STYLE] = s.commentatorStyle.id
            p[Keys.VENUE_AMBIENT] = s.venueAmbientEnabled
            p[Keys.CINEMATIC_CAM] = s.cinematicCamera
            p[Keys.AUTO_INTRO_SHAKE] = s.autoIntroHandshake
            p[Keys.DECOR_GORENGAN] = s.decorGorengan
            p[Keys.DECOR_ES_TEH] = s.decorEsTeh
            p[Keys.DECOR_ASHTRAY] = s.decorAshtray
            p[Keys.DECOR_MINI_FAN] = s.decorMiniFan
            p[Keys.TROPHIES_WON] = s.trophiesWon.coerceAtLeast(0)
            p[Keys.CAMERA_SENSITIVITY] = s.cameraSensitivity.coerceIn(0.4f, 2.2f)
            p[Keys.CAMERA_LOCK_ORBIT] = s.cameraLockOrbit
            p[Keys.TTS_VOLUME] = s.ttsVolume.coerceIn(0f, 1f)
            p[Keys.TTS_SPEECH_RATE] = s.ttsSpeechRate.coerceIn(0.6f, 1.4f)
            p[Keys.COMMENTARY_FREQ] = s.commentaryFrequency.id
            p[Keys.SAVED_BRACKET_SIZE] = s.savedBracketSize
            p[Keys.SAVED_BRACKET_ROUND] = s.savedBracketRound.coerceAtLeast(0)
            p[Keys.SAVED_BRACKET_CHAMP] = s.savedBracketChampion
            p[Keys.SAVED_BRACKET_DEFEATED] = s.savedBracketDefeatedCsv
            p[Keys.SAVED_BRACKET_PENDING] = s.savedBracketMatchPending
            p[Keys.VOICE_PERSONA] = s.voicePersona.id
            p[Keys.UI_VOL] = s.uiVolume.coerceIn(0f, 1f)
            p[Keys.STORY_COMPLETED] = s.completedStoryChaptersCsv
            p[Keys.CHAR_BOND] = s.characterBondCsv
        }
    }

    suspend fun resetSettings() {
        context.dataStore.edit { it.clear() }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T =
        if (name == null) fallback else enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
