package com.example.renderer3d

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.model.BoardTheme
import com.example.core.model.ChessMove
import com.example.core.model.GameMode
import com.example.core.model.GameState
import com.example.core.model.GameStatus
import com.example.core.model.GraphicsQuality
import com.example.core.model.PieceColor
import com.example.core.model.PieceTheme
import com.example.core.model.PieceType
import com.example.core.model.PlayerSettings
import com.example.core.model.RobotSkin
import com.example.core.model.Square
import com.example.core.model.TableTheme
import com.example.engine.ChessEngine
import com.example.renderer2d.BoardPalette
import com.example.renderer2d.BoardTextureStyle
import com.example.renderer2d.CommanderStyle
import com.example.renderer2d.PieceStyle
import com.example.renderer2d.RobotStyle
import com.example.renderer2d.TableStyle
import com.example.renderer2d.commanderStyleFor
import com.example.renderer2d.paletteFor
import com.example.renderer2d.pieceStyleFor
import com.example.renderer2d.robotStyleFor
import com.example.renderer2d.tableStyleFor
import com.example.core.model.CommanderSkin
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.ConcurrentLinkedQueue
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Controller handle allowing Compose UI to reset camera or switch perspective/top-down/robot view */
class Camera3DController {
    internal var onReset: (() -> Unit)? = null
    internal var onToggleTopDown: ((Boolean) -> Unit)? = null
    internal var onSetPitchPreset: ((Float) -> Unit)? = null
    internal var onFocusRobot: (() -> Unit)? = null
    internal var onFocusCommander: (() -> Unit)? = null
    internal var onFocusSide: (() -> Unit)? = null
    internal var onCaptureBitmap: (() -> Bitmap?)? = null
    fun resetCamera() = onReset?.invoke() ?: Unit
    fun setTopDown(topDown: Boolean) = onToggleTopDown?.invoke(topDown) ?: Unit
    fun setPitchPreset(degrees: Float) = onSetPitchPreset?.invoke(degrees) ?: Unit
    fun focusRobot() = onFocusRobot?.invoke() ?: Unit
    fun focusCommander() = onFocusCommander?.invoke() ?: Unit
    fun focusSide() = onFocusSide?.invoke() ?: Unit
    fun captureBitmap(): Bitmap? = onCaptureBitmap?.invoke()
}

@Composable
fun ChessBoard3D(
    state: GameState,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    theme: BoardTheme,
    pieceTheme: PieceTheme = PieceTheme.CLASSIC_STAUNTON,
    tableTheme: TableTheme = TableTheme.WALNUT_CLUB,
    robotSkin: RobotSkin = RobotSkin.CHROME_TITAN,
    showTableAndRobot: Boolean = true,
    showRobotOpponent: Boolean = true,
    isAiThinking: Boolean = false,
    flipped: Boolean,
    showLegalHints: Boolean,
    showCoordinates: Boolean = true,
    fpsLimit: Int = 60,
    viewerColor: PieceColor = PieceColor.WHITE,
    autoOrbit: Boolean = false,
    shadowsEnabled: Boolean = true,
    quality: GraphicsQuality = GraphicsQuality.MEDIUM,
    hintMove: ChessMove? = null,
    threatSquares: List<Square> = emptyList(),
    isLightMode: Boolean = false,
    settings: PlayerSettings? = null,
    robotSpeaking: Boolean = false,
    commanderSpeaking: Boolean = false,
    cameraController: Camera3DController? = null,
    onFallback2D: (() -> Unit)? = null,
    onSquareTap: ((Square) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val holder = remember {
        SceneStateHolder(
            state = state,
            selectedSquare = selectedSquare,
            legalMoves = legalMoves,
            theme = theme,
            pieceTheme = pieceTheme,
            tableTheme = tableTheme,
            robotSkin = robotSkin,
            showTableAndRobot = showTableAndRobot,
            showRobotOpponent = showRobotOpponent,
            isAiThinking = isAiThinking,
            flipped = flipped,
            showLegalHints = showLegalHints,
            showCoordinates = showCoordinates,
            fpsLimit = fpsLimit,
            viewerColor = viewerColor,
            autoOrbit = autoOrbit,
            shadowsEnabled = shadowsEnabled,
            quality = quality,
            hintMove = hintMove,
            threatSquares = threatSquares,
            isLightMode = isLightMode,
            settings = settings,
            robotSpeaking = robotSpeaking,
            commanderSpeaking = commanderSpeaking
        )
    }
    holder.state = state
    holder.selectedSquare = selectedSquare
    holder.legalMoves = legalMoves
    holder.theme = theme
    holder.pieceTheme = pieceTheme
    holder.tableTheme = tableTheme
    holder.robotSkin = robotSkin
    holder.showTableAndRobot = showTableAndRobot
    holder.showRobotOpponent = showRobotOpponent
    holder.isAiThinking = isAiThinking
    holder.flipped = flipped
    holder.showLegalHints = showLegalHints
    holder.showCoordinates = showCoordinates
    holder.fpsLimit = fpsLimit
    holder.viewerColor = viewerColor
    holder.autoOrbit = autoOrbit
    holder.shadowsEnabled = shadowsEnabled
    holder.quality = quality
    holder.hintMove = hintMove
    holder.threatSquares = threatSquares
    holder.isLightMode = isLightMode
    holder.settings = settings
    holder.robotSpeaking = robotSpeaking
    holder.commanderSpeaking = commanderSpeaking
    holder.onFallback2D = onFallback2D
    holder.onSquareTap = onSquareTap

    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = modifier.testTag("chess_board_3d"),
        factory = { ctx ->
            ChessTextureView(ctx, holder).also { view ->
                cameraController?.onReset = { view.resetCamera() }
                cameraController?.onToggleTopDown = { td -> view.setTopDown(td) }
                cameraController?.onSetPitchPreset = { deg -> view.setPitchPreset(deg) }
                cameraController?.onFocusRobot = { view.focusRobot() }
                cameraController?.onFocusCommander = { view.focusCommander() }
                cameraController?.onFocusSide = { view.focusSide() }
                cameraController?.onCaptureBitmap = { view.bitmap }
            }
        },
        update = { view ->
            cameraController?.onReset = { view.resetCamera() }
            cameraController?.onToggleTopDown = { td -> view.setTopDown(td) }
            cameraController?.onSetPitchPreset = { deg -> view.setPitchPreset(deg) }
            cameraController?.onFocusRobot = { view.focusRobot() }
            cameraController?.onFocusCommander = { view.focusCommander() }
            cameraController?.onFocusSide = { view.focusSide() }
            cameraController?.onCaptureBitmap = { view.bitmap }
            view.setLifecycleOwner(lifecycleOwner)
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            cameraController?.onReset = null
            cameraController?.onToggleTopDown = null
            cameraController?.onSetPitchPreset = null
            cameraController?.onFocusRobot = null
            cameraController?.onFocusCommander = null
            cameraController?.onFocusSide = null
            cameraController?.onCaptureBitmap = null
        }
    }
}

private class SceneStateHolder(
    @Volatile var state: GameState,
    @Volatile var selectedSquare: Square?,
    @Volatile var legalMoves: List<ChessMove>,
    @Volatile var theme: BoardTheme,
    @Volatile var pieceTheme: PieceTheme,
    @Volatile var tableTheme: TableTheme = TableTheme.WALNUT_CLUB,
    @Volatile var robotSkin: RobotSkin = RobotSkin.CHROME_TITAN,
    @Volatile var showTableAndRobot: Boolean = true,
    @Volatile var showRobotOpponent: Boolean = true,
    @Volatile var isAiThinking: Boolean = false,
    @Volatile var flipped: Boolean,
    @Volatile var showLegalHints: Boolean,
    @Volatile var showCoordinates: Boolean = true,
    @Volatile var fpsLimit: Int = 60,
    @Volatile var viewerColor: PieceColor,
    @Volatile var autoOrbit: Boolean,
    @Volatile var shadowsEnabled: Boolean,
    @Volatile var quality: GraphicsQuality = GraphicsQuality.MEDIUM,
    @Volatile var hintMove: ChessMove? = null,
    @Volatile var threatSquares: List<Square> = emptyList(),
    @Volatile var isLightMode: Boolean = false,
    @Volatile var settings: PlayerSettings? = null,
    @Volatile var robotSpeaking: Boolean = false,
    @Volatile var commanderSpeaking: Boolean = false,
    @Volatile var onFallback2D: (() -> Unit)? = null,
    @Volatile var onSquareTap: ((Square) -> Unit)? = null
)

/**
 * TextureView-backed OpenGL ES 2.0 chessboard.
 * Unlike GLSurfaceView, TextureView renders directly into the HWUI display list so it:
 * - Never blocks ViewRootImpl SurfaceSyncGroup transactions during startup or navigation.
 * - Clips cleanly to Compose RoundedCornerShape cards and fades properly in Crossfade transitions.
 */
@SuppressLint("ViewConstructor")
private class ChessTextureView(
    context: Context,
    private val holder: SceneStateHolder
) : TextureView(context), TextureView.SurfaceTextureListener {

    private val renderer = Chess3DRenderer(holder)
    private var glThread: GLRenderThread? = null
    private var pendingStart: Runnable? = null
    private var boundLifecycle: Lifecycle? = null
    private val lifecycleObserver = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> glThread?.setPaused(false)
            Lifecycle.Event.ON_PAUSE -> glThread?.setPaused(true)
            else -> Unit
        }
    }

    private var lastX = 0f
    private var lastY = 0f
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                renderer.zoomBy(detector.scaleFactor)
                return true
            }
        }
    )

    init {
        isOpaque = true
        surfaceTextureListener = this
    }

    fun setLifecycleOwner(owner: androidx.lifecycle.LifecycleOwner) {
        val next = owner.lifecycle
        if (boundLifecycle === next) return
        boundLifecycle?.removeObserver(lifecycleObserver)
        boundLifecycle = next
        next.addObserver(lifecycleObserver)
    }

    override fun onDetachedFromWindow() {
        boundLifecycle?.removeObserver(lifecycleObserver)
        boundLifecycle = null
        stopThread()
        super.onDetachedFromWindow()
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        stopThread()
        // Defer EGL context creation slightly so MainActivity's initial SurfaceSyncGroup completes immediately
        val startTask = Runnable {
            pendingStart = null
            if (!isAvailable || surfaceTexture !== surface) return@Runnable
            val qualityInterval = when (holder.quality) {
                GraphicsQuality.LOW -> 33L
                GraphicsQuality.MEDIUM -> 22L
                GraphicsQuality.HIGH -> 16L
            }
            val fpsInterval = if (holder.fpsLimit <= 30) 33L else 16L
            val baseInterval = maxOf(qualityInterval, fpsInterval)
            val thread = GLRenderThread(
                surfaceTexture = surface,
                initialWidth = width,
                initialHeight = height,
                renderer = renderer,
                frameIntervalMs = if (holder.autoOrbit) baseInterval.coerceAtLeast(24L) else baseInterval,
                onInitFailed = { post { holder.onFallback2D?.invoke() } }
            )
            glThread = thread
            thread.start()
        }
        pendingStart = startTask
        val delayMs = if (holder.autoOrbit) 200L else 60L
        postDelayed(startTask, delayMs)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        glThread?.onResize(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        val task = pendingStart
        if (task != null) {
            removeCallbacks(task)
            pendingStart = null
        }
        val active = glThread
        glThread = null
        if (active == null) {
            return true
        }
        // Let GLRenderThread release the SurfaceTexture on its own thread without stalling UI thread
        active.requestStopAsync(releaseSurfaceOnExit = true)
        return false
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    private fun stopThread() {
        val task = pendingStart
        if (task != null) {
            removeCallbacks(task)
            pendingStart = null
        }
        val active = glThread
        glThread = null
        active?.requestStopAsync(releaseSurfaceOnExit = false)
    }

    fun resetCamera() {
        glThread?.enqueue { renderer.resetCamera(holder.flipped) }
    }

    fun setTopDown(topDown: Boolean) {
        glThread?.enqueue { renderer.setTopDown(topDown) }
    }

    fun setPitchPreset(degrees: Float) {
        glThread?.enqueue { renderer.setPitchPreset(degrees) }
    }

    fun focusRobot() {
        glThread?.enqueue { renderer.focusRobot(holder.flipped) }
    }

    fun focusCommander() {
        glThread?.enqueue { renderer.focusCommander(holder.flipped) }
    }

    fun focusSide() {
        glThread?.enqueue { renderer.focusSide() }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
                downX = event.x
                downY = event.y
                moved = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1 && !scaleDetector.isInProgress) {
                    val dx = event.x - lastX
                    val dy = event.y - lastY
                    if (abs(event.x - downX) > 12f || abs(event.y - downY) > 12f) {
                        moved = true
                    }
                    renderer.orbitBy(dx * 0.42f, dy * 0.32f)
                    lastX = event.x
                    lastY = event.y
                }
            }
            MotionEvent.ACTION_UP -> {
                if (!moved && !scaleDetector.isInProgress && holder.onSquareTap != null) {
                    val x = event.x
                    val y = event.y
                    val w = width.toFloat()
                    val h = height.toFloat()
                    glThread?.enqueue {
                        val hit = renderer.pickSquare(x, y, w, h)
                        if (hit != null) {
                            post { holder.onSquareTap?.invoke(hit) }
                        }
                    }
                }
            }
        }
        return true
    }
}

private class GLRenderThread(
    private val surfaceTexture: SurfaceTexture,
    initialWidth: Int,
    initialHeight: Int,
    private val renderer: Chess3DRenderer,
    private val frameIntervalMs: Long = 22L,
    private val onInitFailed: (() -> Unit)? = null
) : Thread("BzoneGL3DThread") {

    private val queue = ConcurrentLinkedQueue<Runnable>()
    @Volatile private var running = true
    @Volatile private var paused = false
    @Volatile private var width = initialWidth
    @Volatile private var height = initialHeight
    @Volatile private var sizeDirty = true
    @Volatile private var releaseSurface = false
    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
    private val pauseLock = Object()

    fun enqueue(task: Runnable) {
        queue.offer(task)
    }

    fun onResize(w: Int, h: Int) {
        width = w
        height = h
        sizeDirty = true
    }

    fun setPaused(value: Boolean) {
        synchronized(pauseLock) {
            paused = value
            pauseLock.notifyAll()
        }
    }

    fun requestStopAsync(releaseSurfaceOnExit: Boolean) {
        if (releaseSurfaceOnExit) releaseSurface = true
        running = false
        synchronized(pauseLock) {
            paused = false
            pauseLock.notifyAll()
        }
    }

    override fun run() {
        val egl = javax.microedition.khronos.egl.EGLContext.getEGL() as EGL10
        var display: EGLDisplay = EGL10.EGL_NO_DISPLAY
        var context: EGLContext = EGL10.EGL_NO_CONTEXT
        var surface: EGLSurface = EGL10.EGL_NO_SURFACE
        try {
            display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
            if (display === EGL10.EGL_NO_DISPLAY) {
                onInitFailed?.invoke()
                return
            }
            val version = IntArray(2)
            if (!egl.eglInitialize(display, version)) {
                onInitFailed?.invoke()
                return
            }

            val configSpec = intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 8,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_STENCIL_SIZE, 0,
                EGL10.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfig = IntArray(1)
            if (!egl.eglChooseConfig(display, configSpec, configs, 1, numConfig) || numConfig[0] == 0 || configs[0] == null) {
                onInitFailed?.invoke()
                return
            }
            val config = configs[0]!!
            val attribList = intArrayOf(0x3098 /* EGL_CONTEXT_CLIENT_VERSION */, 2, EGL10.EGL_NONE)
            context = egl.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, attribList)
            if (context === EGL10.EGL_NO_CONTEXT) {
                onInitFailed?.invoke()
                return
            }

            surface = egl.eglCreateWindowSurface(display, config, surfaceTexture, null)
            if (surface === EGL10.EGL_NO_SURFACE) {
                onInitFailed?.invoke()
                return
            }

            if (!egl.eglMakeCurrent(display, surface, surface, context)) {
                onInitFailed?.invoke()
                return
            }

            renderer.onSurfaceCreated()

            while (running) {
                synchronized(pauseLock) {
                    while (paused && running) {
                        try {
                            pauseLock.wait(200L)
                        } catch (_: InterruptedException) {
                            break
                        }
                    }
                }
                if (!running) break

                val frameStartNs = System.nanoTime()

                while (true) {
                    val cmd = queue.poll() ?: break
                    cmd.run()
                }

                if (sizeDirty) {
                    sizeDirty = false
                    renderer.onSurfaceChanged(width, height)
                }

                renderer.onDrawFrame()
                egl.eglSwapBuffers(display, surface)

                val elapsedMs = (System.nanoTime() - frameStartNs) / 1_000_000L
                val sleepMs = (frameIntervalMs - elapsedMs).coerceAtLeast(4L)
                try {
                    sleep(sleepMs)
                } catch (_: InterruptedException) {
                    break
                }
            }
        } catch (_: Exception) {
            // Safely exit GL thread if EGL surface is torn down during rapid navigation
        } finally {
            try {
                if (display !== EGL10.EGL_NO_DISPLAY) {
                    egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
                    if (surface !== EGL10.EGL_NO_SURFACE) egl.eglDestroySurface(display, surface)
                    if (context !== EGL10.EGL_NO_CONTEXT) egl.eglDestroyContext(display, context)
                    egl.eglTerminate(display)
                }
            } catch (_: Exception) {
                // Ignore cleanup errors on shutdown
            }
            if (releaseSurface) {
                try {
                    surfaceTexture.release()
                } catch (_: Exception) {
                    // Already released
                }
            }
        }
    }
}

private class Chess3DRenderer(private val holder: SceneStateHolder) {

    private var program = 0
    private var aPos = 0
    private var aNorm = 0
    private var uMvp = 0
    private var uModel = 0
    private var uColor = 0
    private var uAlpha = 0
    private var uShininess = 0
    private var uMetallic = 0
    private var uTextureMode = 0
    private var uLightDir = 0
    private var uEyePos = 0

    // V7.5 Procedural coordinate glyph texture shader
    private var texProgram = 0
    private var texAPos = 0
    private var texAUv = 0
    private var texUMvp = 0
    private var texUSampler = 0
    private var texUColor = 0
    private var texUAlpha = 0
    private var texUUvOffset = 0
    private var coordTextureId = 0
    private lateinit var quadVertBuffer: FloatBuffer
    private lateinit var quadUvBuffer: FloatBuffer
    private var lastLightMode: Boolean? = null
    private var lastEnvKey: String? = null

    private val viewMat = FloatArray(16)
    private val projMat = FloatArray(16)
    private val vpMat = FloatArray(16)
    private val modelMat = FloatArray(16)
    private val mvpMat = FloatArray(16)
    private val invVpMat = FloatArray(16)

    // Reusable color arrays to avoid per-frame allocations (V3/V7.5 studio tones)
    private val checkColor = floatArrayOf(0.84f, 0.31f, 0.30f)
    private val threatColor = floatArrayOf(0.92f, 0.64f, 0.24f)
    private val hintArrowColor = floatArrayOf(0.32f, 0.80f, 0.62f)
    private val kothColor = floatArrayOf(0.85f, 0.76f, 0.61f)
    private val fogColor = floatArrayOf(0.11f, 0.11f, 0.10f)
    private val mysteryColor = floatArrayOf(0.55f, 0.49f, 0.40f)
    private val shadowColor = floatArrayOf(0.05f, 0.04f, 0.03f)
    private val scratchBlend = FloatArray(3)

    private var cachedBoardTheme: BoardTheme? = null
    private var cachedPalette: BoardPalette? = null
    private var cachedPieceTheme: PieceTheme? = null
    private var cachedPieceStyle: PieceStyle? = null
    private var cachedTableTheme: TableTheme? = null
    private var cachedTableStyle: TableStyle? = null
    private var cachedRobotSkin: RobotSkin? = null
    private var cachedRobotStyle: RobotStyle? = null
    private var cachedCommanderSkin: CommanderSkin? = null
    private var cachedCommanderStyle: CommanderStyle? = null
    private val defaultStageSettings = PlayerSettings()
    private lateinit var hdPrims: HdPrimitiveLibrary
    private lateinit var hdCtx: HdDrawContext
    private val clockFaceColor = floatArrayOf(0.95f, 0.93f, 0.88f)
    private val clockHandColor = floatArrayOf(0.14f, 0.14f, 0.16f)
    private val cupColor = floatArrayOf(0.88f, 0.85f, 0.79f)
    private val coffeeColor = floatArrayOf(0.18f, 0.11f, 0.06f)
    private val trayFeltColor = floatArrayOf(0.11f, 0.16f, 0.13f)
    private val visorDarkColor = floatArrayOf(0.06f, 0.08f, 0.11f)
    private val activeLampColor = floatArrayOf(0.24f, 0.90f, 0.56f)
    private val thinkLampColor = floatArrayOf(0.98f, 0.72f, 0.18f)

    // Smooth 3D move slide animation & capture burst FX state
    private var lastObservedHistorySize = -1
    private var animFrom: Square? = null
    private var animTo: Square? = null
    private var animStartNs = 0L
    private val moveAnimDurationNs = 230_000_000L
    private var burstSq: Square? = null
    private var burstStartNs = 0L
    private val burstDurationNs = 380_000_000L
    private val burstColor = floatArrayOf(0.85f, 0.76f, 0.61f)
    private val coordColor = floatArrayOf(0.94f, 0.87f, 0.72f)
    private val tickColor = floatArrayOf(0.76f, 0.67f, 0.49f)

    @Volatile private var yawDeg = 0f
    @Volatile private var pitchDeg = 46f
    @Volatile private var distance = 12.2f
    @Volatile private var targetYawDeg = 0f
    @Volatile private var targetPitchDeg = 46f
    @Volatile private var targetDistance = 12.2f
    @Volatile private var animatingCamera = false
    private var viewportAspect = 1f
    private var lastFrameNs = System.nanoTime()

    private lateinit var boxMesh: Mesh
    private lateinit var discMesh: Mesh
    private lateinit var ringMesh: Mesh
    private lateinit var pieceMeshes: Map<PieceType, Mesh>

    fun onSurfaceCreated() {
        applyClearColor(holder.isLightMode)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        aPos = GLES20.glGetAttribLocation(program, "aPos")
        aNorm = GLES20.glGetAttribLocation(program, "aNorm")
        uMvp = GLES20.glGetUniformLocation(program, "uMvp")
        uModel = GLES20.glGetUniformLocation(program, "uModel")
        uColor = GLES20.glGetUniformLocation(program, "uColor")
        uAlpha = GLES20.glGetUniformLocation(program, "uAlpha")
        uShininess = GLES20.glGetUniformLocation(program, "uShininess")
        uMetallic = GLES20.glGetUniformLocation(program, "uMetallic")
        uTextureMode = GLES20.glGetUniformLocation(program, "uTextureMode")
        uLightDir = GLES20.glGetUniformLocation(program, "uLightDir")
        uEyePos = GLES20.glGetUniformLocation(program, "uEyePos")

        // V7.5 textured quad shader for crisp 3D frame coordinates (A-H incl. C/F, 1-8)
        val tvs = compileShader(GLES20.GL_VERTEX_SHADER, TEX_VERTEX_SHADER)
        val tfs = compileShader(GLES20.GL_FRAGMENT_SHADER, TEX_FRAGMENT_SHADER)
        texProgram = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, tvs)
            GLES20.glAttachShader(it, tfs)
            GLES20.glLinkProgram(it)
        }
        texAPos = GLES20.glGetAttribLocation(texProgram, "aPos")
        texAUv = GLES20.glGetAttribLocation(texProgram, "aUv")
        texUMvp = GLES20.glGetUniformLocation(texProgram, "uMvp")
        texUSampler = GLES20.glGetUniformLocation(texProgram, "uSampler")
        texUColor = GLES20.glGetUniformLocation(texProgram, "uColor")
        texUAlpha = GLES20.glGetUniformLocation(texProgram, "uAlpha")
        texUUvOffset = GLES20.glGetUniformLocation(texProgram, "uUvOffset")

        val qv = floatArrayOf(
            -0.5f, 0f,  0.5f,
             0.5f, 0f,  0.5f,
             0.5f, 0f, -0.5f,
            -0.5f, 0f,  0.5f,
             0.5f, 0f, -0.5f,
            -0.5f, 0f, -0.5f
        )
        val quv = floatArrayOf(
            0f, 0.5f,
            0.125f, 0.5f,
            0.125f, 0f,
            0f, 0.5f,
            0.125f, 0f,
            0f, 0f
        )
        quadVertBuffer = ByteBuffer.allocateDirect(qv.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(qv); position(0) }
        quadUvBuffer = ByteBuffer.allocateDirect(quv.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(quv); position(0) }
        coordTextureId = createCoordinateAtlasTexture()

        val segs = when (holder.quality) {
            GraphicsQuality.LOW -> 10
            GraphicsQuality.MEDIUM -> 14
            GraphicsQuality.HIGH -> 20
        }
        val discSegs = when (holder.quality) {
            GraphicsQuality.LOW -> 12
            GraphicsQuality.MEDIUM -> 16
            GraphicsQuality.HIGH -> 24
        }
        boxMesh = MeshBuilder.createBox()
        discMesh = MeshBuilder.createDisc(discSegs)
        ringMesh = MeshBuilder.createRing(discSegs, innerRadius = 0.72f, outerRadius = 1.0f)
        hdPrims = HdPrimitiveLibrary.build(highDetail = holder.quality != GraphicsQuality.LOW)
        hdCtx = HdDrawContext(vpMat, aPos, aNorm, uMvp, uModel, uColor, uAlpha, uShininess, uMetallic, uTextureMode)
        pieceMeshes = mapOf(
            PieceType.PAWN to MeshBuilder.createLathe(
                listOf(0.0f to 0.30f, 0.09f to 0.30f, 0.14f to 0.22f, 0.42f to 0.11f, 0.50f to 0.17f, 0.62f to 0.17f, 0.72f to 0.11f, 0.78f to 0.02f),
                segs
            ),
            PieceType.ROOK to MeshBuilder.createLathe(
                listOf(0.0f to 0.34f, 0.11f to 0.34f, 0.18f to 0.24f, 0.64f to 0.21f, 0.72f to 0.30f, 0.90f to 0.30f, 0.94f to 0.22f, 0.85f to 0.20f),
                segs
            ),
            PieceType.KNIGHT to MeshBuilder.createKnight(segs),
            PieceType.BISHOP to MeshBuilder.createLathe(
                listOf(0.0f to 0.33f, 0.11f to 0.33f, 0.18f to 0.21f, 0.52f to 0.15f, 0.68f to 0.23f, 0.88f to 0.16f, 0.98f to 0.06f, 1.05f to 0.02f),
                segs
            ),
            PieceType.QUEEN to MeshBuilder.createQueen(segs),
            PieceType.KING to MeshBuilder.createKing(segs),
            PieceType.ARCHBISHOP to MeshBuilder.createLathe(
                listOf(0.0f to 0.35f, 0.11f to 0.35f, 0.18f to 0.22f, 0.60f to 0.16f, 0.76f to 0.26f, 0.96f to 0.14f, 1.14f to 0.04f),
                segs
            ),
            PieceType.CHANCELLOR to MeshBuilder.createLathe(
                listOf(0.0f to 0.36f, 0.12f to 0.36f, 0.20f to 0.25f, 0.68f to 0.22f, 0.80f to 0.31f, 1.02f to 0.28f, 1.12f to 0.08f),
                segs
            )
        )
        if (holder.autoOrbit) {
            yawDeg = 28f
            pitchDeg = 32f
            distance = if (holder.showTableAndRobot) 15.2f else 12.6f
        } else {
            yawDeg = if (holder.flipped) 180f else 0f
            pitchDeg = if (holder.showTableAndRobot) 36f else 46f
            distance = if (holder.showTableAndRobot) 14.8f else 12.2f
        }
        targetYawDeg = yawDeg
        targetPitchDeg = pitchDeg
        targetDistance = distance
        lastObservedHistorySize = holder.state.history.size
        lastFrameNs = System.nanoTime()
    }

    private fun applyClearColor(isLightMode: Boolean) {
        val env = holder.settings?.stageEnvironment ?: com.example.core.model.StageEnvironment.TOURNAMENT
        val tod = holder.settings?.timeOfDay ?: com.example.core.model.TimeOfDay.AUTO_VENUE
        val key = "${isLightMode}_${env.id}_${tod.id}"
        if (lastLightMode == isLightMode && lastEnvKey == key) return
        lastLightMode = isLightMode
        lastEnvKey = key
        val sky = StageEnvironments3D.skyColorFor(env, isLightMode, tod)
        GLES20.glClearColor(sky[0], sky[1], sky[2], 1.0f)
    }

    private fun createCoordinateAtlasTexture(): Int {
        val cell = 64
        val bmp = Bitmap.createBitmap(cell * 8, cell * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val fm = paint.fontMetrics
        val baselineOffset = -(fm.ascent + fm.descent) / 2f
        for (i in 0 until 8) {
            val fileChar = ('A' + i).toString()
            canvas.drawText(fileChar, i * cell + cell / 2f, cell / 2f + baselineOffset, paint)
            val rankChar = ('1' + i).toString()
            canvas.drawText(rankChar, i * cell + cell / 2f, cell + cell / 2f + baselineOffset, paint)
        }
        val texIds = IntArray(1)
        GLES20.glGenTextures(1, texIds, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        bmp.recycle()
        return texIds[0]
    }

    fun onSurfaceChanged(width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        viewportAspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        // Slightly widen FOV on narrow portrait viewports so the full 8x8 frame stays unclipped
        val fov = if (viewportAspect < 1.0f) 46f else 42f
        Matrix.perspectiveM(projMat, 0, fov, viewportAspect, 1.0f, 65f)
    }

    fun orbitBy(dx: Float, dy: Float) {
        animatingCamera = false
        yawDeg += dx
        pitchDeg = (pitchDeg + dy).coerceIn(14f, 84f)
        targetYawDeg = yawDeg
        targetPitchDeg = pitchDeg
    }

    fun zoomBy(scaleFactor: Float) {
        animatingCamera = false
        distance = (distance / scaleFactor).coerceIn(6.8f, 24.0f)
        targetDistance = distance
    }

    fun resetCamera(flipped: Boolean) {
        targetYawDeg = if (flipped) 180f else 0f
        targetPitchDeg = if (holder.showTableAndRobot) 36f else 46f
        targetDistance = if (holder.showTableAndRobot) {
            if (viewportAspect < 1.0f) 15.8f else 14.0f
        } else {
            if (viewportAspect < 1.0f) 13.4f else 12.0f
        }
        animatingCamera = true
    }

    fun setTopDown(topDown: Boolean) {
        targetPitchDeg = if (topDown) 83f else if (holder.showTableAndRobot) 36f else 46f
        targetDistance = if (topDown) {
            if (viewportAspect < 1.0f) 13.6f else 12.4f
        } else {
            if (holder.showTableAndRobot) {
                if (viewportAspect < 1.0f) 15.8f else 14.0f
            } else {
                if (viewportAspect < 1.0f) 13.4f else 12.0f
            }
        }
        animatingCamera = true
    }

    fun setPitchPreset(degrees: Float) {
        val clamped = degrees.coerceIn(18f, 88f)
        targetPitchDeg = clamped
        targetDistance = when {
            clamped >= 80f -> if (viewportAspect < 1.0f) 13.6f else 12.4f
            clamped <= 30f -> if (holder.showTableAndRobot) (if (viewportAspect < 1.0f) 16.5f else 15.2f) else 13.2f
            else -> if (holder.showTableAndRobot) (if (viewportAspect < 1.0f) 15.4f else 13.8f) else (if (viewportAspect < 1.0f) 13.4f else 12.0f)
        }
        animatingCamera = true
    }

    fun focusRobot(flipped: Boolean) {
        targetYawDeg = if (flipped) 188f else 8f
        targetPitchDeg = 18f
        targetDistance = if (viewportAspect < 1.0f) 16.2f else 14.8f
        animatingCamera = true
    }

    fun focusCommander(flipped: Boolean) {
        targetYawDeg = if (flipped) 12f else 192f
        targetPitchDeg = 18f
        targetDistance = if (viewportAspect < 1.0f) 16.2f else 14.8f
        animatingCamera = true
    }

    fun focusSide() {
        targetYawDeg = 82f
        targetPitchDeg = 19f
        targetDistance = if (viewportAspect < 1.0f) 21.0f else 17.5f
        animatingCamera = true
    }

    private fun resolveTableStyle(theme: TableTheme): TableStyle {
        if (cachedTableTheme != theme || cachedTableStyle == null) {
            cachedTableTheme = theme
            cachedTableStyle = tableStyleFor(theme)
        }
        return cachedTableStyle!!
    }

    private fun resolveRobotStyle(skin: RobotSkin): RobotStyle {
        if (cachedRobotSkin != skin || cachedRobotStyle == null) {
            cachedRobotSkin = skin
            cachedRobotStyle = robotStyleFor(skin)
        }
        return cachedRobotStyle!!
    }

    private fun resolveCommanderStyle(skin: CommanderSkin): CommanderStyle {
        if (cachedCommanderSkin != skin || cachedCommanderStyle == null) {
            cachedCommanderSkin = skin
            cachedCommanderStyle = commanderStyleFor(skin)
        }
        return cachedCommanderStyle!!
    }

    private fun resolvePalette(theme: BoardTheme): BoardPalette {
        if (cachedBoardTheme != theme || cachedPalette == null) {
            cachedBoardTheme = theme
            cachedPalette = paletteFor(theme)
            cachedPieceTheme = null // re-resolve piece style against new board palette
        }
        return cachedPalette!!
    }

    private fun resolvePieceStyle(pieceTheme: PieceTheme, pal: BoardPalette): PieceStyle {
        if (cachedPieceTheme != pieceTheme || cachedPieceStyle == null) {
            cachedPieceTheme = pieceTheme
            cachedPieceStyle = pieceStyleFor(pieceTheme, pal)
        }
        return cachedPieceStyle!!
    }

    fun onDrawFrame() {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastFrameNs = now

        val gs = holder.state
        val pal = resolvePalette(holder.theme)
        val pStyle = resolvePieceStyle(holder.pieceTheme, pal)

        if (holder.autoOrbit) {
            yawDeg += dt * 7.5f
            targetYawDeg = yawDeg
        } else if (gs.status is GameStatus.Checkmate) {
            yawDeg += dt * 12f
            targetYawDeg = yawDeg
        } else if (animatingCamera) {
            val k = (dt * 8.5f).coerceIn(0f, 1f)
            var dYaw = (targetYawDeg - yawDeg) % 360f
            if (dYaw > 180f) dYaw -= 360f
            if (dYaw < -180f) dYaw += 360f
            yawDeg += dYaw * k
            pitchDeg += (targetPitchDeg - pitchDeg) * k
            distance += (targetDistance - distance) * k
            if (abs(dYaw) < 0.2f && abs(targetPitchDeg - pitchDeg) < 0.15f && abs(targetDistance - distance) < 0.03f) {
                yawDeg = targetYawDeg
                pitchDeg = targetPitchDeg
                distance = targetDistance
                animatingCamera = false
            }
        }

        // Trigger smooth 3D piece slide & capture burst FX when a single new move lands
        val histSize = gs.history.size
        if (histSize != lastObservedHistorySize) {
            val lm = gs.lastMove()
            if (lastObservedHistorySize >= 0 && histSize == lastObservedHistorySize + 1 && lm != null) {
                animFrom = lm.from
                animTo = lm.to
                animStartNs = now
                if (lm.isCapture) {
                    burstSq = lm.to
                    burstStartNs = now
                }
            } else {
                animFrom = null
                animTo = null
                burstSq = null
            }
            lastObservedHistorySize = histSize
        }
        val animT = if (animFrom != null && animTo != null) {
            val raw = ((now - animStartNs).toFloat() / moveAnimDurationNs.toFloat()).coerceIn(0f, 1f)
            if (raw >= 1f) {
                animFrom = null
                animTo = null
                1f
            } else {
                1f - (1f - raw) * (1f - raw) * (1f - raw)
            }
        } else 1f
        val burstT = if (burstSq != null) {
            val raw = ((now - burstStartNs).toFloat() / burstDurationNs.toFloat()).coerceIn(0f, 1f)
            if (raw >= 1f) {
                burstSq = null
                1f
            } else raw
        } else 1f

        applyClearColor(holder.isLightMode)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        val yawRad = yawDeg * PI / 180.0
        val pitchRad = pitchDeg * PI / 180.0
        val eyeX = (distance * cos(pitchRad) * sin(yawRad)).toFloat()
        val eyeY = (distance * sin(pitchRad)).toFloat()
        val eyeZ = (distance * cos(pitchRad) * cos(yawRad)).toFloat()

        Matrix.setLookAtM(viewMat, 0, eyeX, eyeY, eyeZ, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMat, 0, projMat, 0, viewMat, 0)
        Matrix.invertM(invVpMat, 0, vpMat, 0)

        GLES20.glUniform3f(uEyePos, eyeX, eyeY, eyeZ)
        GLES20.glUniform3f(uLightDir, 0.45f, 0.85f, 0.55f)
        GLES20.glUniform1f(uShininess, pal.shininess)
        GLES20.glUniform1f(uMetallic, 0f)
        val texMode = when (pal.textureStyle) {
            BoardTextureStyle.WOOD -> 1f
            BoardTextureStyle.NEON -> 2f
            BoardTextureStyle.STONE -> 3f
            else -> 0f
        }
        GLES20.glUniform1f(uTextureMode, texMode)

        val bw = gs.width.toFloat()
        val bh = gs.height.toFloat()
        val halfW = (bw - 1f) / 2f
        val halfH = (bh - 1f) / 2f

        // 0. V10.0 HD 3D Venue / Weather / Time-of-Day + Table, Props, AI Robot, Commander & Spectators
        if (holder.showTableAndRobot) {
            val st = holder.settings ?: defaultStageSettings
            val tStyle = resolveTableStyle(holder.tableTheme)
            val isGameOver = gs.status is GameStatus.Checkmate || gs.status is GameStatus.VariantWin
            val isExcited = gs.status is GameStatus.Check || holder.robotSpeaking || holder.commanderSpeaking
            val checkedSide = (gs.status as? GameStatus.Check)?.side
            val commanderSide = if (holder.flipped) PieceColor.BLACK else PieceColor.WHITE
            val robotSide = commanderSide.opposite()
            val isMovingNow = animFrom != null && animTo != null
            val lastMover = gs.sideToMove.opposite()
            val moveWave = if (isMovingNow) sin(animT * PI).toFloat().coerceIn(0f, 1f) else 0f
            val robotReach = if (isMovingNow && lastMover == robotSide) moveWave else 0f
            val commanderReach = if (isMovingNow && lastMover == commanderSide) moveWave else 0f
            StageEnvironments3D.drawEnvironment(
                ctx = hdCtx,
                p = hdPrims,
                env = st.stageEnvironment,
                halfH = halfH,
                tStyle = tStyle,
                nowNs = now,
                weather = st.weatherMode,
                timeOfDay = st.timeOfDay
            )
            StageScene3D.drawTableAndProps(
                ctx = hdCtx,
                p = hdPrims,
                bw = bw,
                bh = bh,
                halfW = halfW,
                halfH = halfH,
                tStyle = tStyle,
                settings = st,
                gs = gs,
                isAiThinking = holder.isAiThinking,
                nowNs = now
            )
            if (holder.showRobotOpponent) {
                val rStyle = resolveRobotStyle(holder.robotSkin)
                StageScene3D.drawHdRobot(
                    ctx = hdCtx,
                    p = hdPrims,
                    halfH = halfH,
                    rStyle = rStyle,
                    emote = st.robotEmote,
                    gender = st.robotGender,
                    flipped = holder.flipped,
                    isThinking = holder.isAiThinking,
                    isSpeaking = holder.robotSpeaking,
                    isGameOver = isGameOver,
                    nowNs = now,
                    hair = st.robotHair,
                    accessory = st.robotAccessory,
                    isShocked = checkedSide == robotSide,
                    moveReach = robotReach
                )
            }
            if (st.showCommander) {
                val cStyle = resolveCommanderStyle(st.commanderSkin)
                StageScene3D.drawHdCommander(
                    ctx = hdCtx,
                    p = hdPrims,
                    halfH = halfH,
                    cStyle = cStyle,
                    emote = st.commanderEmote,
                    gender = st.commanderGender,
                    flipped = holder.flipped,
                    isSpeaking = holder.commanderSpeaking,
                    isGameOver = isGameOver,
                    nowNs = now,
                    hair = st.commanderHair,
                    accessory = st.commanderAccessory,
                    isShocked = checkedSide == commanderSide,
                    moveReach = commanderReach
                )
            }
            StageScene3D.drawTournamentCrowd(
                ctx = hdCtx,
                p = hdPrims,
                crowdMode = st.crowdMode,
                crowdCount = st.crowdCount,
                isExcited = isExcited,
                isGameOver = isGameOver,
                tStyle = tStyle,
                nowNs = now
            )
            // Restore board shader settings
            GLES20.glUniform1f(uShininess, pal.shininess)
            GLES20.glUniform1f(uMetallic, 0f)
            GLES20.glUniform1f(uTextureMode, texMode)
        }

        // 1. Beveled Board Frame Base
        drawMesh(boxMesh, 0f, -0.26f, 0f, bw + 0.96f, 0.36f, bh + 0.96f, pal.glFrameRgb, 1f)
        // Thin champagne/accent trim rim
        drawMesh(boxMesh, 0f, -0.07f, 0f, bw + 0.16f, 0.06f, bh + 0.16f, pal.glAccentRgb, 0.78f)
        // Subtle brass ticks along frame edge (crisp glyphs drawn right after pieces pass)
        if (holder.showCoordinates) {
            val frameEdgeZ = halfH + 0.94f
            val frameEdgeX = halfW + 0.94f
            for (f in 0 until gs.width) {
                val wx = f - halfW
                drawMesh(boxMesh, wx, -0.075f, frameEdgeZ, 0.18f, 0.02f, 0.04f, tickColor, 0.55f)
                drawMesh(boxMesh, wx, -0.075f, -frameEdgeZ, 0.18f, 0.02f, 0.04f, tickColor, 0.55f)
            }
            for (r in 0 until gs.height) {
                val wz = halfH - r
                drawMesh(boxMesh, -frameEdgeX, -0.075f, wz, 0.04f, 0.02f, 0.18f, tickColor, 0.55f)
                drawMesh(boxMesh, frameEdgeX, -0.075f, wz, 0.04f, 0.02f, 0.18f, tickColor, 0.55f)
            }
        }

        val lastMove = gs.lastMove()
        val selected = holder.selectedSquare
        val showHints = holder.showLegalHints
        val legalTargets = if (showHints) holder.legalMoves.map { it.to }.toSet() else emptySet()
        val threatSet = holder.threatSquares.toSet()
        val visSquares = if (gs.mode == GameMode.FOG_OF_WAR) {
            ChessEngine.computeVisibleSquares(gs, holder.viewerColor)
        } else null
        val checkSq = (gs.status as? GameStatus.Check)?.let { gs.kingSquare(it.side) }
            ?: (gs.status as? GameStatus.Checkmate)?.let { gs.kingSquare(it.winner.opposite()) }
        val pulse = (sin(now * 6.0e-9) * 0.5 + 0.5).toFloat()

        // 2. Board Tiles
        for (r in 0 until gs.height) {
            for (f in 0 until gs.width) {
                val sq = Square(f, r)
                val wx = f - halfW
                val wz = halfH - r
                val isLight = (f + r) % 2 == 1
                var tileColor = if (isLight) pal.glLightRgb else pal.glDarkRgb
                if (sq == selected) {
                    tileColor = pal.glAccentRgb
                } else if (sq == checkSq) {
                    tileColor = blendInto(tileColor, checkColor, 0.65f + 0.2f * pulse)
                } else if (sq in threatSet) {
                    tileColor = blendInto(tileColor, threatColor, 0.34f)
                } else if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                    tileColor = blendInto(tileColor, pal.glAccentRgb, 0.38f)
                } else if (gs.mode == GameMode.KING_OF_THE_HILL && f in 3..4 && r in 3..4) {
                    tileColor = blendInto(tileColor, kothColor, 0.4f)
                }
                drawMesh(boxMesh, wx, -0.04f, wz, 0.98f, 0.09f, 0.98f, tileColor, 1f)

                if (sq == checkSq) {
                    val rCheck = 0.41f + pulse * 0.07f
                    drawMesh(ringMesh, wx, 0.022f, wz, rCheck, 0.03f, rCheck, checkColor, 0.65f + 0.25f * pulse)
                } else if (sq in threatSet) {
                    drawMesh(ringMesh, wx, 0.017f, wz, 0.44f, 0.02f, 0.44f, threatColor, 0.58f)
                }

                if (showHints && sq in legalTargets) {
                    val hasEnemy = gs.board[sq] != null
                    if (hasEnemy) {
                        drawMesh(ringMesh, wx, 0.018f, wz, 0.46f, 0.03f, 0.46f, pal.glAccentRgb, 0.88f)
                    } else {
                        drawMesh(discMesh, wx, 0.016f, wz, 0.16f, 0.03f, 0.16f, pal.glAccentRgb, 0.84f)
                    }
                }
                if (visSquares != null && sq !in visSquares) {
                    drawMesh(boxMesh, wx, 0.12f, wz, 0.99f, 0.26f, 0.99f, fogColor, 0.82f)
                }
            }
        }

        // V7.5 3D Hint / Best-Move Arrow
        val hm = holder.hintMove
        if (hm != null && (visSquares == null || (hm.from in visSquares && hm.to in visSquares))) {
            val fx = hm.from.file - halfW
            val fz = halfH - hm.from.rank
            val tx = hm.to.file - halfW
            val tz = halfH - hm.to.rank
            val dx = tx - fx
            val dz = tz - fz
            val len = sqrt(dx * dx + dz * dz)
            if (len > 0.2f) {
                val angleDeg = Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()
                val mx = (fx + tx) / 2f
                val mz = (fz + tz) / 2f
                drawMesh(boxMesh, mx, 0.06f, mz, 0.11f, 0.035f, (len - 0.30f).coerceAtLeast(0.15f), hintArrowColor, 0.88f, rotYDeg = angleDeg)
                val headOffset = 0.22f
                val ux = dx / len
                val uz = dz / len
                val hx = tx - ux * headOffset
                val hz = tz - uz * headOffset
                drawMesh(boxMesh, hx - uz * 0.12f, 0.062f, hz + ux * 0.12f, 0.09f, 0.035f, 0.34f, hintArrowColor, 0.92f, rotYDeg = angleDeg - 38f)
                drawMesh(boxMesh, hx + uz * 0.12f, 0.062f, hz - ux * 0.12f, 0.09f, 0.035f, 0.34f, hintArrowColor, 0.92f, rotYDeg = angleDeg + 38f)
                drawMesh(ringMesh, tx, 0.025f, tz, 0.42f, 0.025f, 0.42f, hintArrowColor, 0.85f)
            }
        }

        // Capture burst expanding champagne ring FX
        val bSq = burstSq
        if (bSq != null && burstT < 1f) {
            val ease = 1f - (1f - burstT) * (1f - burstT)
            val radius = 0.28f + ease * 0.62f
            val alpha = (1f - burstT) * 0.65f
            val bx = bSq.file - halfW
            val bz = halfH - bSq.rank
            drawMesh(ringMesh, bx, 0.04f + ease * 0.08f, bz, radius, 0.02f, radius, burstColor, alpha)
        }

        // 3. 3D Chess Pieces styled by active PieceTheme
        GLES20.glUniform1f(uShininess, pStyle.glShininess)
        GLES20.glUniform1f(uMetallic, if (pStyle.isMetallic) 1f else 0f)
        GLES20.glUniform1f(uTextureMode, 0f)

        val shadows = holder.shadowsEnabled && holder.quality != GraphicsQuality.LOW
        val softDoubleShadow = shadows && holder.quality == GraphicsQuality.HIGH
        val viewerColor = holder.viewerColor
        for ((sq, piece) in gs.board) {
            if (visSquares != null && sq !in visSquares) continue
            var wx = sq.file - halfW
            var wz = halfH - sq.rank
            var hopLift = 0f
            val af = animFrom
            val at = animTo
            if (af != null && at != null && sq == at && animT < 1f) {
                val fx = af.file - halfW
                val fz = halfH - af.rank
                wx = fx + (wx - fx) * animT
                wz = fz + (wz - fz) * animT
                // Parabolic jump arc — significantly higher leap for Knights!
                val peak = if (piece.type == PieceType.KNIGHT) 0.82f else 0.28f
                hopLift = sin(animT * PI).toFloat() * peak
            }
            val isDisguised = gs.mode == GameMode.MYSTERY_CHESS &&
                piece.color != viewerColor && !piece.revealed
            val mesh = pieceMeshes[if (isDisguised) PieceType.PAWN else piece.type] ?: continue
            val color = when {
                isDisguised -> mysteryColor
                piece.color == PieceColor.WHITE -> pStyle.glWhiteRgb
                else -> pStyle.glBlackRgb
            }
            val alpha = when {
                isDisguised -> 1f
                piece.color == PieceColor.WHITE -> pStyle.glWhiteAlpha
                else -> pStyle.glBlackAlpha
            }
            val lift = (if (sq == selected) 0.20f else 0.0f) + hopLift
            if (shadows) {
                val shadowScale = (1f - (lift * 0.28f)).coerceIn(0.65f, 1f)
                drawMesh(discMesh, wx + 0.06f, 0.008f, wz + 0.05f, 0.41f * shadowScale, 0.01f, 0.41f * shadowScale, shadowColor, 0.34f)
                if (softDoubleShadow) {
                    drawMesh(discMesh, wx + 0.10f, 0.007f, wz + 0.09f, 0.48f * shadowScale, 0.008f, 0.48f * shadowScale, shadowColor, 0.16f)
                }
            }
            val rotY = if (piece.type == PieceType.KNIGHT) {
                if (piece.color == PieceColor.WHITE) 0f else 180f
            } else 0f
            drawMesh(mesh, wx, 0.005f + lift, wz, 1.0f, 1.0f, 1.0f, color, alpha, rotY)
            if (piece.type == PieceType.KING || piece.type == PieceType.QUEEN || piece.type == PieceType.ARCHBISHOP || piece.type == PieceType.CHANCELLOR || piece.isEvolved) {
                drawMesh(discMesh, wx, 0.055f + lift, wz, 0.40f, 0.035f, 0.40f, pal.glAccentRgb, 0.65f)
            }
        }

        // 4. V7.5 Crisp procedural 3D coordinate labels (A-H incl. C/F, 1-8) on the walnut frame
        if (holder.showCoordinates && coordTextureId != 0) {
            GLES20.glUseProgram(texProgram)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, coordTextureId)
            GLES20.glUniform1i(texUSampler, 0)
            GLES20.glUniform3f(texUColor, coordColor[0], coordColor[1], coordColor[2])
            GLES20.glUniform1f(texUAlpha, 0.90f)
            val rimY = -0.073f
            val fileZ = halfH + 0.72f
            val rankX = halfW + 0.72f
            val glyphRotY = if (holder.flipped) 180f else 0f
            for (f in 0 until gs.width.coerceAtMost(8)) {
                val wx = f - halfW
                // White-side edge (+Z)
                drawCoordGlyph(wx, rimY, fileZ, 0.40f, 0f, f * 0.125f, 0f)
                // Black-side edge (-Z) rotated upright for opposite viewer
                drawCoordGlyph(wx, rimY, -fileZ, 0.40f, 180f, f * 0.125f, 0f)
            }
            for (r in 0 until gs.height.coerceAtMost(8)) {
                val wz = halfH - r
                drawCoordGlyph(-rankX, rimY, wz, 0.40f, glyphRotY, r * 0.125f, 0.5f)
                drawCoordGlyph(rankX, rimY, wz, 0.40f, glyphRotY, r * 0.125f, 0.5f)
            }
        }
    }

    private fun drawCoordGlyph(
        tx: Float, ty: Float, tz: Float,
        size: Float,
        rotYDeg: Float,
        uOffset: Float,
        vOffset: Float
    ) {
        Matrix.setIdentityM(modelMat, 0)
        Matrix.translateM(modelMat, 0, tx, ty, tz)
        if (rotYDeg != 0f) Matrix.rotateM(modelMat, 0, rotYDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMat, 0, size, 1f, size)
        Matrix.multiplyMM(mvpMat, 0, vpMat, 0, modelMat, 0)

        GLES20.glUniformMatrix4fv(texUMvp, 1, false, mvpMat, 0)
        GLES20.glUniform2f(texUUvOffset, uOffset, vOffset)
        GLES20.glEnableVertexAttribArray(texAPos)
        GLES20.glVertexAttribPointer(texAPos, 3, GLES20.GL_FLOAT, false, 0, quadVertBuffer)
        GLES20.glEnableVertexAttribArray(texAUv)
        GLES20.glVertexAttribPointer(texAUv, 2, GLES20.GL_FLOAT, false, 0, quadUvBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
        GLES20.glDisableVertexAttribArray(texAPos)
        GLES20.glDisableVertexAttribArray(texAUv)
    }

    fun pickSquare(touchX: Float, touchY: Float, viewW: Float, viewH: Float): Square? {
        if (viewW <= 0f || viewH <= 0f) return null
        val ndcX = (2f * touchX) / viewW - 1f
        val ndcY = 1f - (2f * touchY) / viewH

        val near = floatArrayOf(ndcX, ndcY, -1f, 1f)
        val far = floatArrayOf(ndcX, ndcY, 1f, 1f)
        val worldNear = FloatArray(4)
        val worldFar = FloatArray(4)
        Matrix.multiplyMV(worldNear, 0, invVpMat, 0, near, 0)
        Matrix.multiplyMV(worldFar, 0, invVpMat, 0, far, 0)
        for (i in 0..2) {
            worldNear[i] /= worldNear[3]
            worldFar[i] /= worldFar[3]
        }
        val dy = worldFar[1] - worldNear[1]
        if (abs(dy) < 0.0001f) return null
        val t = -worldNear[1] / dy
        if (t < 0f) return null
        val hitX = worldNear[0] + t * (worldFar[0] - worldNear[0])
        val hitZ = worldNear[2] + t * (worldFar[2] - worldNear[2])

        val gs = holder.state
        val halfW = (gs.width - 1f) / 2f
        val halfH = (gs.height - 1f) / 2f
        val file = kotlin.math.round(hitX + halfW).toInt()
        val rank = kotlin.math.round(halfH - hitZ).toInt()
        return if (gs.inBounds(file, rank)) Square(file, rank) else null
    }

    private fun drawRealisticTableAndProps(
        bw: Float,
        bh: Float,
        halfW: Float,
        halfH: Float,
        tStyle: TableStyle,
        gs: GameState,
        nowNs: Long
    ) {
        val tableW = bw + 5.8f
        val tableD = bh + 5.2f

        // Studio floor plane far below the table legs
        GLES20.glUniform1f(uShininess, 10f)
        GLES20.glUniform1f(uMetallic, 0f)
        GLES20.glUniform1f(uTextureMode, 0f)
        drawMesh(boxMesh, 0f, -4.42f, 0f, 44f, 0.14f, 44f, tStyle.glFloorRgb, 1f)

        // Realistic tabletop slab grounded directly under board frame (y=-0.44)
        GLES20.glUniform1f(uShininess, tStyle.glShininess)
        GLES20.glUniform1f(uMetallic, if (tStyle.glTextureMode == 2f) 0.35f else 0.06f)
        GLES20.glUniform1f(uTextureMode, tStyle.glTextureMode)
        drawMesh(boxMesh, 0f, -0.60f, 0f, tableW, 0.34f, tableD, tStyle.glTopRgb, 1f)

        // Beveled inlaid brass / accent trim framing the tabletop perimeter
        val trimH = 0.08f
        val trimW = 0.18f
        val trimY = -0.46f
        GLES20.glUniform1f(uMetallic, 0.75f)
        GLES20.glUniform1f(uShininess, 80f)
        drawMesh(boxMesh, 0f, trimY, tableD / 2f - 0.09f, tableW, trimH, trimW, tStyle.glTrimRgb, 1f)
        drawMesh(boxMesh, 0f, trimY, -tableD / 2f + 0.09f, tableW, trimH, trimW, tStyle.glTrimRgb, 1f)
        drawMesh(boxMesh, tableW / 2f - 0.09f, trimY, 0f, trimW, trimH, tableD, tStyle.glTrimRgb, 1f)
        drawMesh(boxMesh, -tableW / 2f + 0.09f, trimY, 0f, trimW, trimH, tableD, tStyle.glTrimRgb, 1f)

        // Table apron skirt underneath
        GLES20.glUniform1f(uMetallic, 0.10f)
        GLES20.glUniform1f(uShininess, 24f)
        drawMesh(boxMesh, 0f, -1.02f, 0f, tableW - 1.2f, 0.50f, tableD - 1.2f, tStyle.glLegRgb, 1f)

        // Pedestal column or 4 sturdy corner legs down to studio floor
        if (tStyle.isPedestal) {
            drawMesh(boxMesh, 0f, -2.65f, 0f, 1.95f, 2.95f, 1.95f, tStyle.glLegRgb, 1f)
            drawMesh(boxMesh, 0f, -4.18f, 0f, 5.2f, 0.34f, 5.2f, tStyle.glLegRgb, 1f)
            drawMesh(boxMesh, 0f, -4.00f, 0f, 5.3f, 0.08f, 5.3f, tStyle.glTrimRgb, 0.85f)
        } else {
            val lx = tableW / 2f - 0.95f
            val lz = tableD / 2f - 0.95f
            drawMesh(boxMesh, -lx, -2.70f, -lz, 0.46f, 3.30f, 0.46f, tStyle.glLegRgb, 1f)
            drawMesh(boxMesh,  lx, -2.70f, -lz, 0.46f, 3.30f, 0.46f, tStyle.glLegRgb, 1f)
            drawMesh(boxMesh, -lx, -2.70f,  lz, 0.46f, 3.30f, 0.46f, tStyle.glLegRgb, 1f)
            drawMesh(boxMesh,  lx, -2.70f,  lz, 0.46f, 3.30f, 0.46f, tStyle.glLegRgb, 1f)
        }

        // Tabletop Prop 1: Classic Dual Chess Clock (right side)
        val clockX = halfW + 1.85f
        val clockZ = 0f
        drawMesh(boxMesh, clockX, -0.17f, clockZ, 0.86f, 0.54f, 2.05f, tStyle.glClockRgb, 1f)
        drawMesh(boxMesh, clockX - 0.44f, -0.15f, -0.50f, 0.04f, 0.34f, 0.68f, clockFaceColor, 1f)
        drawMesh(boxMesh, clockX - 0.44f, -0.15f,  0.50f, 0.04f, 0.34f, 0.68f, clockFaceColor, 1f)
        drawMesh(boxMesh, clockX - 0.46f, -0.15f, -0.50f, 0.03f, 0.22f, 0.04f, clockHandColor, 1f)
        drawMesh(boxMesh, clockX - 0.46f, -0.15f,  0.50f, 0.03f, 0.22f, 0.04f, clockHandColor, 1f)
        // Brass buttons on top + active turn lamp
        drawMesh(boxMesh, clockX, 0.14f, -0.50f, 0.34f, 0.10f, 0.34f, tStyle.glTrimRgb, 1f)
        drawMesh(boxMesh, clockX, 0.14f,  0.50f, 0.34f, 0.10f, 0.34f, tStyle.glTrimRgb, 1f)
        val lampZ = if (gs.sideToMove == PieceColor.WHITE) 0.50f else -0.50f
        val blink = 0.72f + 0.28f * sin(nowNs * 4.5e-9).toFloat()
        drawMesh(discMesh, clockX - 0.36f, 0.11f, lampZ, 0.10f, 0.03f, 0.10f, if (holder.isAiThinking) thinkLampColor else activeLampColor, blink)

        // Tabletop Prop 2: Captured-piece recessed felt tray (left side)
        val trayX = -halfW - 1.85f
        drawMesh(boxMesh, trayX, -0.39f, 0f, 1.38f, 0.09f, bh - 0.8f, tStyle.glTrimRgb, 1f)
        drawMesh(boxMesh, trayX, -0.36f, 0f, 1.18f, 0.06f, bh - 1.0f, trayFeltColor, 1f)
        val whiteCapCount = gs.capturedByWhite.size.coerceAtMost(8)
        val blackCapCount = gs.capturedByBlack.size.coerceAtMost(8)
        for (i in 0 until whiteCapCount) {
            val cz = -((bh - 1.6f) / 2f) + (i * 0.44f)
            drawMesh(discMesh, trayX - 0.26f, -0.31f, cz, 0.15f, 0.10f, 0.15f, clockHandColor, 1f)
        }
        for (i in 0 until blackCapCount) {
            val cz = ((bh - 1.6f) / 2f) - (i * 0.44f)
            drawMesh(discMesh, trayX + 0.26f, -0.31f, cz, 0.15f, 0.10f, 0.15f, clockFaceColor, 1f)
        }

        // Tabletop Prop 3: Studio Espresso Mug on Coaster (front-right corner)
        val mugX = halfW + 1.85f
        val mugZ = halfH + 1.25f
        drawMesh(discMesh, mugX, -0.415f, mugZ, 0.56f, 0.03f, 0.56f, tStyle.glTrimRgb, 0.92f)
        drawMesh(boxMesh, mugX, -0.05f, mugZ, 0.54f, 0.68f, 0.54f, cupColor, 1f)
        drawMesh(discMesh, mugX, 0.30f, mugZ, 0.23f, 0.02f, 0.23f, coffeeColor, 1f)
        // Mug handle
        drawMesh(boxMesh, mugX + 0.34f, -0.05f, mugZ, 0.16f, 0.38f, 0.10f, cupColor, 1f)
    }

    private fun drawSeatedAiRobot(
        halfH: Float,
        rStyle: RobotStyle,
        flipped: Boolean,
        isThinking: Boolean,
        isGameOver: Boolean,
        nowNs: Long
    ) {
        val tSec = nowNs * 1.0e-9
        val breath = (sin(tSec * 2.0) * 0.055).toFloat()
        val thinkPulse = (sin(tSec * if (isThinking) 9.5 else 2.8) * 0.5 + 0.5).toFloat()
        val headScanYaw = if (isThinking) {
            (sin(tSec * 2.4) * 18.0).toFloat()
        } else {
            (sin(tSec * 0.85) * 12.0).toFloat()
        }
        val thinkLean = if (isThinking) 11f else 2f
        val celebBounce = if (isGameOver) abs(sin(tSec * 5.0)).toFloat() * 0.22f else 0f

        // Place robot & chair always opposite the player's viewing side
        val seatZ = if (flipped) (halfH + 4.35f) else -(halfH + 4.35f)
        val facingYaw = if (flipped) 180f else 0f

        fun part(
            lx: Float, ly: Float, lz: Float,
            sx: Float, sy: Float, sz: Float,
            rgb: FloatArray,
            alpha: Float = 1f,
            rotX: Float = 0f,
            rotY: Float = 0f
        ) {
            val dir = if (flipped) -1f else 1f
            val wx = lx * dir
            val wz = seatZ + lz * dir
            drawMesh(boxMesh, wx, ly, wz, sx, sy, sz, rgb, alpha, rotYDeg = facingYaw + rotY, rotXDeg = rotX)
        }

        // --- HIGH-BACK CHESS CHAIR ---
        GLES20.glUniform1f(uShininess, 22f)
        GLES20.glUniform1f(uMetallic, 0.08f)
        GLES20.glUniform1f(uTextureMode, 0f)
        // Seat cushion
        part(0f, -2.05f, 0f, 2.7f, 0.34f, 2.35f, rStyle.glChairRgb)
        // Tall backrest tilted slightly backward
        part(0f, -0.05f, -1.12f, 2.7f, 3.85f, 0.34f, rStyle.glChairRgb, rotX = -6f)
        // Headrest trim pad
        part(0f, 1.85f, -1.25f, 2.0f, 0.65f, 0.38f, rStyle.glSecondaryRgb, rotX = -6f)
        // Left & right armrests
        part(-1.42f, -1.18f, 0.05f, 0.28f, 0.24f, 2.1f, rStyle.glChairRgb)
        part( 1.42f, -1.18f, 0.05f, 0.28f, 0.24f, 2.1f, rStyle.glChairRgb)
        part(-1.42f, -1.62f, -0.75f, 0.24f, 0.72f, 0.24f, rStyle.glSecondaryRgb)
        part( 1.42f, -1.62f, -0.75f, 0.24f, 0.72f, 0.24f, rStyle.glSecondaryRgb)
        // 4 sturdy chair legs reaching floor
        part(-1.12f, -3.22f, -0.92f, 0.26f, 2.25f, 0.26f, rStyle.glSecondaryRgb)
        part( 1.12f, -3.22f, -0.92f, 0.26f, 2.25f, 0.26f, rStyle.glSecondaryRgb)
        part(-1.12f, -3.22f,  0.92f, 0.26f, 2.25f, 0.26f, rStyle.glSecondaryRgb)
        part( 1.12f, -3.22f,  0.92f, 0.26f, 2.25f, 0.26f, rStyle.glSecondaryRgb)

        // --- SEATED ANIMATED AI ROBOT ---
        GLES20.glUniform1f(uShininess, rStyle.glShininess)
        GLES20.glUniform1f(uMetallic, rStyle.glMetallic)

        // Hips / pelvis resting cleanly on seat
        part(0f, -1.62f, -0.05f, 1.55f, 0.56f, 1.05f, rStyle.glSecondaryRgb)
        // Seated thighs extending forward under table
        part(-0.54f, -1.62f, 0.85f, 0.54f, 0.48f, 1.55f, rStyle.glPrimaryRgb)
        part( 0.54f, -1.62f, 0.85f, 0.54f, 0.48f, 1.55f, rStyle.glPrimaryRgb)
        // Knee joints
        part(-0.54f, -1.68f, 1.62f, 0.46f, 0.46f, 0.46f, rStyle.glSecondaryRgb)
        part( 0.54f, -1.68f, 1.62f, 0.46f, 0.46f, 0.46f, rStyle.glSecondaryRgb)
        // Lower legs / shins & metallic boots resting on floor
        part(-0.54f, -2.92f, 1.62f, 0.44f, 2.20f, 0.44f, rStyle.glPrimaryRgb)
        part( 0.54f, -2.92f, 1.62f, 0.44f, 2.20f, 0.44f, rStyle.glPrimaryRgb)
        part(-0.54f, -4.12f, 1.88f, 0.56f, 0.34f, 0.86f, rStyle.glSecondaryRgb)
        part( 0.54f, -4.12f, 1.88f, 0.56f, 0.34f, 0.86f, rStyle.glSecondaryRgb)

        // Armored upper torso (with breathing rise & thinking forward lean!)
        val torsoY = -0.18f + breath + celebBounce
        val torsoZ = if (isThinking) 0.16f else 0.0f
        part(0f, torsoY - 0.58f, torsoZ, 1.28f, 0.82f, 0.82f, rStyle.glSecondaryRgb, rotX = thinkLean * 0.5f)
        part(0f, torsoY + 0.32f, torsoZ + 0.05f, 2.02f, 1.38f, 1.06f, rStyle.glPrimaryRgb, rotX = thinkLean)
        // Chest armor plate + glowing AI reactor core
        part(0f, torsoY + 0.36f, torsoZ + 0.58f, 1.28f, 0.86f, 0.16f, rStyle.glSecondaryRgb, rotX = thinkLean)
        val coreRgb = if (isThinking) blendInto(rStyle.glVisorRgb, thinkLampColor, thinkPulse * 0.6f) else rStyle.glVisorRgb
        part(0f, torsoY + 0.38f, torsoZ + 0.69f, 0.48f, 0.48f, 0.10f, coreRgb, alpha = 0.85f + 0.15f * thinkPulse, rotX = thinkLean)

        // Shoulder pauldrons & articulated arms reaching toward table rim
        val armHover = if (isThinking) (sin(tSec * 6.0) * 0.07).toFloat() else (sin(tSec * 1.4) * 0.03).toFloat()
        part(-1.26f, torsoY + 0.68f, torsoZ + 0.02f, 0.62f, 0.62f, 0.72f, rStyle.glSecondaryRgb)
        part( 1.26f, torsoY + 0.68f, torsoZ + 0.02f, 0.62f, 0.62f, 0.72f, rStyle.glSecondaryRgb)
        // Upper arms angled forward
        part(-1.28f, torsoY - 0.05f, torsoZ + 0.36f, 0.44f, 1.12f, 0.44f, rStyle.glPrimaryRgb, rotX = -28f)
        part( 1.28f, torsoY - 0.05f, torsoZ + 0.36f, 0.44f, 1.12f, 0.44f, rStyle.glPrimaryRgb, rotX = -28f)
        // Forearms & robotic hands hovering near board side
        part(-1.12f, -0.32f + armHover, torsoZ + 1.26f, 0.38f, 0.34f, 1.38f, rStyle.glPrimaryRgb, rotX = 6f)
        part( 1.12f, -0.32f - armHover, torsoZ + 1.26f, 0.38f, 0.34f, 1.38f, rStyle.glPrimaryRgb, rotX = 6f)
        part(-1.02f, -0.30f + armHover, torsoZ + 2.02f, 0.44f, 0.24f, 0.42f, rStyle.glSecondaryRgb)
        part( 1.02f, -0.30f - armHover, torsoZ + 2.02f, 0.44f, 0.24f, 0.42f, rStyle.glSecondaryRgb)

        // Neck column
        val headY = 1.88f + breath + celebBounce
        val headZ = torsoZ + if (isThinking) 0.26f else 0.06f
        val headPitch = if (isThinking) 18f else 8f
        part(0f, 1.22f + breath + celebBounce, headZ - 0.06f, 0.56f, 0.52f, 0.56f, rStyle.glSecondaryRgb)

        // Expressive Robot Head (gently scanning board!)
        part(0f, headY, headZ, 1.26f, 1.08f, 1.16f, rStyle.glPrimaryRgb, rotX = headPitch, rotY = headScanYaw)
        // Recessed dark visor housing
        part(0f, headY + 0.04f, headZ + 0.52f, 1.04f, 0.52f, 0.22f, visorDarkColor, rotX = headPitch, rotY = headScanYaw)
        // Glowing curved visor eyes (shifting left/right as robot thinks!)
        val eyeShift = (sin(tSec * if (isThinking) 4.2 else 1.2) * 0.08).toFloat()
        part(-0.24f + eyeShift, headY + 0.06f, headZ + 0.65f, 0.28f, 0.16f, 0.08f, coreRgb, alpha = 0.92f, rotX = headPitch, rotY = headScanYaw)
        part( 0.24f + eyeShift, headY + 0.06f, headZ + 0.65f, 0.28f, 0.16f, 0.08f, coreRgb, alpha = 0.92f, rotX = headPitch, rotY = headScanYaw)
        // Crown crest fin (chess grandmaster silhouette!) + ear antennae
        part(0f, headY + 0.66f, headZ - 0.04f, 0.22f, 0.34f, 0.88f, rStyle.glSecondaryRgb, rotX = headPitch, rotY = headScanYaw)
        part(-0.70f, headY + 0.10f, headZ, 0.18f, 0.48f, 0.32f, rStyle.glSecondaryRgb, rotX = headPitch, rotY = headScanYaw)
        part( 0.70f, headY + 0.10f, headZ, 0.18f, 0.48f, 0.32f, rStyle.glSecondaryRgb, rotX = headPitch, rotY = headScanYaw)
        part(-0.70f, headY + 0.52f, headZ, 0.08f, 0.52f, 0.08f, coreRgb, rotX = headPitch, rotY = headScanYaw)
        part( 0.70f, headY + 0.52f, headZ, 0.08f, 0.52f, 0.08f, coreRgb, rotX = headPitch, rotY = headScanYaw)
    }

    private fun drawMesh(
        mesh: Mesh,
        tx: Float,
        ty: Float,
        tz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rgb: FloatArray,
        alpha: Float,
        rotYDeg: Float = 0f,
        rotXDeg: Float = 0f
    ) {
        Matrix.setIdentityM(modelMat, 0)
        Matrix.translateM(modelMat, 0, tx, ty, tz)
        if (rotYDeg != 0f) Matrix.rotateM(modelMat, 0, rotYDeg, 0f, 1f, 0f)
        if (rotXDeg != 0f) Matrix.rotateM(modelMat, 0, rotXDeg, 1f, 0f, 0f)
        Matrix.scaleM(modelMat, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMat, 0, vpMat, 0, modelMat, 0)

        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvpMat, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMat, 0)
        GLES20.glUniform3f(uColor, rgb[0], rgb[1], rgb[2])
        GLES20.glUniform1f(uAlpha, alpha)

        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(aNorm)
        GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aNorm)
    }

    private fun blendInto(a: FloatArray, b: FloatArray, t: Float): FloatArray {
        scratchBlend[0] = a[0] * (1 - t) + b[0] * t
        scratchBlend[1] = a[1] * (1 - t) + b[1] * t
        scratchBlend[2] = a[2] * (1 - t) + b[2] * t
        return scratchBlend
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            attribute vec3 aPos;
            attribute vec3 aNorm;
            varying vec3 vNorm;
            varying vec3 vWorldPos;
            void main() {
                vec4 world = uModel * vec4(aPos, 1.0);
                vWorldPos = world.xyz;
                vNorm = normalize(mat3(uModel) * aNorm);
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uColor;
            uniform float uAlpha;
            uniform float uShininess;
            uniform float uMetallic;
            uniform float uTextureMode;
            uniform vec3 uLightDir;
            uniform vec3 uEyePos;
            varying vec3 vNorm;
            varying vec3 vWorldPos;
            void main() {
                vec3 N = normalize(vNorm);
                vec3 Lkey = normalize(uLightDir);
                vec3 Lfill = normalize(vec3(-0.65, 0.42, -0.55));
                vec3 V = normalize(uEyePos - vWorldPos);
                vec3 Hkey = normalize(Lkey + V);
                float diffKey = max(dot(N, Lkey), 0.0);
                float diffFill = max(dot(N, Lfill), 0.0) * 0.28;
                float spec = pow(max(dot(N, Hkey), 0.0), uShininess);
                float rim = pow(1.0 - max(dot(N, V), 0.0), 3.0) * (0.20 + uMetallic * 0.14);
                float hemi = mix(0.24, 0.42, clamp(N.y * 0.5 + 0.5, 0.0, 1.0));
                float grain = 0.0;
                if (uTextureMode > 0.5 && uTextureMode < 1.5) {
                    grain = sin(vWorldPos.z * 24.0 + sin(vWorldPos.x * 5.0) * 1.6) * 0.036;
                } else if (uTextureMode >= 1.5 && uTextureMode < 2.5) {
                    float gx = step(0.95, abs(fract(vWorldPos.x) * 2.0 - 1.0));
                    float gz = step(0.95, abs(fract(vWorldPos.z) * 2.0 - 1.0));
                    grain = max(gx, gz) * 0.06;
                } else if (uTextureMode >= 2.5) {
                    grain = sin(vWorldPos.x * 34.0) * sin(vWorldPos.z * 30.0) * 0.028;
                } else {
                    grain = sin(vWorldPos.x * 12.0 + sin(vWorldPos.z * 8.0) * 1.2) * 0.022;
                }
                float topSheen = smoothstep(0.55, 1.0, N.y) * 0.04;
                vec3 baseCol = clamp(uColor + vec3(grain + topSheen), 0.0, 1.0);
                vec3 keyTint = vec3(1.0, 0.96, 0.89);
                vec3 fillTint = vec3(0.84, 0.88, 0.94);
                vec3 specTint = mix(vec3(0.98, 0.94, 0.86), baseCol * 1.12 + vec3(0.18), uMetallic * 0.65);
                vec3 col = baseCol * (hemi + 0.66 * diffKey * keyTint + diffFill * fillTint) + specTint * (spec * (0.42 + uMetallic * 0.25) + rim);
                gl_FragColor = vec4(col, uAlpha);
            }
        """

        private const val TEX_VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform vec2 uUvOffset;
            attribute vec3 aPos;
            attribute vec2 aUv;
            varying vec2 vUv;
            void main() {
                vUv = aUv + uUvOffset;
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val TEX_FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uSampler;
            uniform vec3 uColor;
            uniform float uAlpha;
            varying vec2 vUv;
            void main() {
                vec4 tex = texture2D(uSampler, vUv);
                float a = tex.a * uAlpha;
                if (a < 0.04) discard;
                gl_FragColor = vec4(uColor, a);
            }
        """
    }
}

private class Mesh(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val vertexCount: Int
)

private object MeshBuilder {
    // Precomputed unit box geometry (zero extra ByteBuffer allocations in loops)
    private val unitBoxVertices: FloatArray
    private val unitBoxNormals: FloatArray

    init {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        fun face(nx: Float, ny: Float, nz: Float, vararg pts: FloatArray) {
            val idx = intArrayOf(0, 1, 2, 0, 2, 3)
            for (i in idx) {
                v.add(pts[i][0]); v.add(pts[i][1]); v.add(pts[i][2])
                n.add(nx); n.add(ny); n.add(nz)
            }
        }
        val h = 0.5f
        face(0f, 1f, 0f, floatArrayOf(-h, h, h), floatArrayOf(h, h, h), floatArrayOf(h, h, -h), floatArrayOf(-h, h, -h))
        face(0f, -1f, 0f, floatArrayOf(-h, -h, -h), floatArrayOf(h, -h, -h), floatArrayOf(h, -h, h), floatArrayOf(-h, -h, h))
        face(0f, 0f, 1f, floatArrayOf(-h, -h, h), floatArrayOf(h, -h, h), floatArrayOf(h, h, h), floatArrayOf(-h, h, h))
        face(0f, 0f, -1f, floatArrayOf(h, -h, -h), floatArrayOf(-h, -h, -h), floatArrayOf(-h, h, -h), floatArrayOf(h, h, -h))
        face(1f, 0f, 0f, floatArrayOf(h, -h, h), floatArrayOf(h, -h, -h), floatArrayOf(h, h, -h), floatArrayOf(h, h, h))
        face(-1f, 0f, 0f, floatArrayOf(-h, -h, -h), floatArrayOf(-h, -h, h), floatArrayOf(-h, h, h), floatArrayOf(-h, h, -h))
        unitBoxVertices = v.toFloatArray()
        unitBoxNormals = n.toFloatArray()
    }

    fun createBox(): Mesh = toMesh(unitBoxVertices, unitBoxNormals)

    fun createDisc(segments: Int): Mesh {
        val v = FloatArray(segments * 9)
        val n = FloatArray(segments * 9)
        var idx = 0
        for (i in 0 until segments) {
            val a0 = 2.0 * PI * i / segments
            val a1 = 2.0 * PI * (i + 1) / segments
            v[idx] = 0f; v[idx + 1] = 0f; v[idx + 2] = 0f
            v[idx + 3] = cos(a0).toFloat(); v[idx + 4] = 0f; v[idx + 5] = sin(a0).toFloat()
            v[idx + 6] = cos(a1).toFloat(); v[idx + 7] = 0f; v[idx + 8] = sin(a1).toFloat()
            n[idx + 1] = 1f; n[idx + 4] = 1f; n[idx + 7] = 1f
            idx += 9
        }
        return toMesh(v, n)
    }

    fun createRing(segments: Int, innerRadius: Float, outerRadius: Float): Mesh {
        val v = FloatArray(segments * 18)
        val n = FloatArray(segments * 18)
        var idx = 0
        for (i in 0 until segments) {
            val a0 = 2.0 * PI * i / segments
            val a1 = 2.0 * PI * (i + 1) / segments
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()

            v[idx] = innerRadius * c0; v[idx + 1] = 0f; v[idx + 2] = innerRadius * s0
            v[idx + 3] = outerRadius * c0; v[idx + 4] = 0f; v[idx + 5] = outerRadius * s0
            v[idx + 6] = outerRadius * c1; v[idx + 7] = 0f; v[idx + 8] = outerRadius * s1
            v[idx + 9] = innerRadius * c0; v[idx + 10] = 0f; v[idx + 11] = innerRadius * s0
            v[idx + 12] = outerRadius * c1; v[idx + 13] = 0f; v[idx + 14] = outerRadius * s1
            v[idx + 15] = innerRadius * c1; v[idx + 16] = 0f; v[idx + 17] = innerRadius * s1
            for (k in 0 until 6) n[idx + k * 3 + 1] = 1f
            idx += 18
        }
        return toMesh(v, n)
    }

    private fun buildLatheArrays(profile: List<Pair<Float, Float>>, segments: Int): Pair<MutableList<Float>, MutableList<Float>> {
        val v = mutableListOf<Float>()
        val n = mutableListOf<Float>()
        for (p in 0 until profile.size - 1) {
            val (y0, r0) = profile[p]
            val (y1, r1) = profile[p + 1]
            val slope = r0 - r1
            val dy = (y1 - y0).coerceAtLeast(0.01f)
            val nLen = sqrt(slope * slope + dy * dy)
            val ny = slope / nLen
            val nr = dy / nLen
            for (s in 0 until segments) {
                val a0 = 2.0 * PI * s / segments
                val a1 = 2.0 * PI * (s + 1) / segments
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()

                v.add(r0 * c0); v.add(y0); v.add(r0 * s0); n.add(nr * c0); n.add(ny); n.add(nr * s0)
                v.add(r0 * c1); v.add(y0); v.add(r0 * s1); n.add(nr * c1); n.add(ny); n.add(nr * s1)
                v.add(r1 * c1); v.add(y1); v.add(r1 * s1); n.add(nr * c1); n.add(ny); n.add(nr * s1)

                v.add(r0 * c0); v.add(y0); v.add(r0 * s0); n.add(nr * c0); n.add(ny); n.add(nr * s0)
                v.add(r1 * c1); v.add(y1); v.add(r1 * s1); n.add(nr * c1); n.add(ny); n.add(nr * s1)
                v.add(r1 * c0); v.add(y1); v.add(r1 * s0); n.add(nr * c0); n.add(ny); n.add(nr * s0)
            }
        }
        return v to n
    }

    fun createLathe(profile: List<Pair<Float, Float>>, segments: Int = 16): Mesh {
        val (v, n) = buildLatheArrays(profile, segments)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    private fun appendBox(
        v: MutableList<Float>,
        n: MutableList<Float>,
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        rotXDeg: Float = 0f
    ) {
        val rad = rotXDeg * PI / 180.0
        val rxCos = cos(rad).toFloat()
        val rxSin = sin(rad).toFloat()
        var i = 0
        while (i < unitBoxVertices.size) {
            val lx = unitBoxVertices[i] * sx
            val ly = unitBoxVertices[i + 1] * sy
            val lz = unitBoxVertices[i + 2] * sz
            v.add(cx + lx)
            v.add(cy + ly * rxCos - lz * rxSin)
            v.add(cz + ly * rxSin + lz * rxCos)
            val nx = unitBoxNormals[i]
            val ny = unitBoxNormals[i + 1]
            val nz = unitBoxNormals[i + 2]
            n.add(nx)
            n.add(ny * rxCos - nz * rxSin)
            n.add(ny * rxSin + nz * rxCos)
            i += 3
        }
    }

    fun createKing(segments: Int = 14): Mesh {
        val (v, n) = buildLatheArrays(
            listOf(0.0f to 0.38f, 0.12f to 0.38f, 0.22f to 0.24f, 0.72f to 0.18f, 0.86f to 0.28f, 1.04f to 0.24f, 1.15f to 0.16f, 1.24f to 0.08f),
            segments
        )
        appendBox(v, n, 0f, 1.38f, 0f, 0.08f, 0.30f, 0.08f)
        appendBox(v, n, 0f, 1.42f, 0f, 0.22f, 0.075f, 0.08f)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createQueen(segments: Int = 14): Mesh {
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.36f, 0.12f to 0.36f, 0.21f to 0.23f,
                0.66f to 0.16f, 0.78f to 0.27f, 0.88f to 0.24f,
                1.00f to 0.31f, 1.06f to 0.22f, 1.15f to 0.12f, 1.21f to 0.04f
            ),
            segments
        )
        for (i in 0 until 6) {
            val ang = 2.0 * PI * i / 6.0
            val fx = (cos(ang) * 0.27).toFloat()
            val fz = (sin(ang) * 0.27).toFloat()
            appendBox(v, n, fx, 1.09f, fz, 0.065f, 0.11f, 0.065f)
        }
        appendBox(v, n, 0f, 1.26f, 0f, 0.10f, 0.10f, 0.10f)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createKnight(segments: Int = 12): Mesh {
        val (v, n) = buildLatheArrays(
            listOf(0f to 0.35f, 0.10f to 0.35f, 0.18f to 0.28f, 0.26f to 0.22f),
            segments
        )
        appendBox(v, n, 0f, 0.42f, 0.06f, 0.28f, 0.38f, 0.30f, rotXDeg = -18f)
        appendBox(v, n, 0f, 0.66f, 0.04f, 0.24f, 0.32f, 0.26f, rotXDeg = 22f)
        appendBox(v, n, 0f, 0.62f, 0.16f, 0.12f, 0.46f, 0.12f, rotXDeg = 14f)
        appendBox(v, n, 0f, 0.78f, -0.11f, 0.22f, 0.20f, 0.34f, rotXDeg = -16f)
        appendBox(v, n, 0f, 0.70f, -0.27f, 0.16f, 0.14f, 0.20f, rotXDeg = -28f)
        appendBox(v, n, -0.075f, 0.94f, 0.05f, 0.055f, 0.16f, 0.075f, rotXDeg = 12f)
        appendBox(v, n, 0.075f, 0.94f, 0.05f, 0.055f, 0.16f, 0.075f, rotXDeg = 12f)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    private fun toMesh(v: FloatArray, n: FloatArray): Mesh {
        val vb = ByteBuffer.allocateDirect(v.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(v); position(0) }
        val nb = ByteBuffer.allocateDirect(n.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            .apply { put(n); position(0) }
        return Mesh(vb, nb, v.size / 3)
    }
}
