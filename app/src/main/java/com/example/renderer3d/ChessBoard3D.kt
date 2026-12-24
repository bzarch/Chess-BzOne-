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
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.TextureView
import android.view.VelocityTracker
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
import com.example.core.model.TimeOfDay
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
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
                cameraController?.onCaptureBitmap = { view.captureBitmapGl() }
            }
        },
        update = { view ->
            cameraController?.onReset = { view.resetCamera() }
            cameraController?.onToggleTopDown = { td -> view.setTopDown(td) }
            cameraController?.onSetPitchPreset = { deg -> view.setPitchPreset(deg) }
            cameraController?.onFocusRobot = { view.focusRobot() }
            cameraController?.onFocusCommander = { view.focusCommander() }
            cameraController?.onFocusSide = { view.focusSide() }
            cameraController?.onCaptureBitmap = { view.captureBitmapGl() }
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
    @Volatile var onSquareTap: ((Square) -> Unit)? = null,
    @Volatile var camInitialized: Boolean = false,
    @Volatile var camYaw: Float = 0f,
    @Volatile var camPitch: Float = 36f,
    @Volatile var camDistance: Float = 14.8f,
    @Volatile var camLookX: Float = 0f,
    @Volatile var camLookY: Float = 0f,
    @Volatile var camLookZ: Float = 0f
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

    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var lastX = 0f
    private var lastY = 0f
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private var velocityTracker: VelocityTracker? = null
    private val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
    private val dragSlopPx = 8f * density
    private var wasMultiTouch = false

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                wasMultiTouch = true
                glThread?.enqueue { renderer.cancelFling() }
                return true
            }
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor.coerceIn(0.6f, 1.6f)
                glThread?.enqueue { renderer.zoomBy(factor) }
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (!wasMultiTouch) {
                    glThread?.enqueue { renderer.resetCamera(holder.flipped) }
                }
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
        velocityTracker?.recycle()
        velocityTracker = null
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

    fun captureBitmapGl(): Bitmap? {
        val thread = glThread
        if (thread != null && thread.isReadyForCapture()) {
            val latch = CountDownLatch(1)
            var result: Bitmap? = null
            thread.enqueue {
                result = try {
                    renderer.captureCurrentFrameBitmap()
                } catch (_: Exception) {
                    null
                } finally {
                    latch.countDown()
                }
            }
            try {
                latch.await(600L, TimeUnit.MILLISECONDS)
            } catch (_: InterruptedException) {
            }
            if (result != null) return result
        }
        return if (isAvailable) bitmap else null
    }

    private fun sensitivityScale(): Float {
        val userSens = (holder.settings?.cameraSensitivity ?: 1.0f).coerceIn(0.4f, 2.2f)
        return 0.38f * userSens / density
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        val locked = holder.settings?.cameraLockOrbit == true
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                velocityTracker?.clear() ?: run { velocityTracker = VelocityTracker.obtain() }
                velocityTracker?.addMovement(event)
                activePointerId = event.getPointerId(0)
                lastX = event.x
                lastY = event.y
                downX = event.x
                downY = event.y
                moved = false
                wasMultiTouch = false
                glThread?.enqueue { renderer.cancelFling() }
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                wasMultiTouch = true
                moved = true
                glThread?.enqueue { renderer.cancelFling() }
            }
            MotionEvent.ACTION_MOVE -> {
                velocityTracker?.addMovement(event)
                val idx = event.findPointerIndex(activePointerId)
                if (idx >= 0 && event.pointerCount == 1 && !scaleDetector.isInProgress && !wasMultiTouch) {
                    val curX = event.getX(idx)
                    val curY = event.getY(idx)
                    val dx = curX - lastX
                    val dy = curY - lastY
                    if (abs(curX - downX) > dragSlopPx || abs(curY - downY) > dragSlopPx) {
                        moved = true
                    }
                    if (!locked) {
                        val s = sensitivityScale()
                        val dYaw = dx * s
                        val dPitch = dy * s * 0.85f
                        glThread?.enqueue { renderer.orbitBy(dYaw, dPitch) }
                    }
                    lastX = curX
                    lastY = curY
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val pointerIdx = event.actionIndex
                val pointerId = event.getPointerId(pointerIdx)
                if (pointerId == activePointerId) {
                    val newIdx = if (pointerIdx == 0) 1 else 0
                    if (newIdx < event.pointerCount) {
                        activePointerId = event.getPointerId(newIdx)
                        lastX = event.getX(newIdx)
                        lastY = event.getY(newIdx)
                    }
                }
                velocityTracker?.clear()
            }
            MotionEvent.ACTION_UP -> {
                velocityTracker?.addMovement(event)
                if (moved && !locked && !wasMultiTouch && !scaleDetector.isInProgress) {
                    velocityTracker?.computeCurrentVelocity(1000)
                    val s = sensitivityScale()
                    val vx = ((velocityTracker?.getXVelocity(activePointerId) ?: 0f) * s).coerceIn(-280f, 280f)
                    val vy = ((velocityTracker?.getYVelocity(activePointerId) ?: 0f) * s * 0.7f).coerceIn(-180f, 180f)
                    if (abs(vx) > 12f || abs(vy) > 12f) {
                        glThread?.enqueue { renderer.addFlingVelocity(vx, vy) }
                    }
                } else if (!moved && !wasMultiTouch && !scaleDetector.isInProgress && holder.onSquareTap != null) {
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
                activePointerId = MotionEvent.INVALID_POINTER_ID
                velocityTracker?.clear()
            }
            MotionEvent.ACTION_CANCEL -> {
                activePointerId = MotionEvent.INVALID_POINTER_ID
                velocityTracker?.clear()
                glThread?.enqueue { renderer.cancelFling() }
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

    fun isReadyForCapture(): Boolean = isAlive && running && !paused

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
    private var uKeyColor = 0
    private var uFillColor = 0
    private var uAmbientScale = 0
    private var uNormInvSq = 0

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

    private var yawDeg = 0f
    private var pitchDeg = 46f
    private var distance = 12.2f
    private var lookX = 0f
    private var lookY = 0f
    private var lookZ = 0f
    private var targetYawDeg = 0f
    private var targetPitchDeg = 46f
    private var targetDistance = 12.2f
    private var targetLookX = 0f
    private var targetLookY = 0f
    private var targetLookZ = 0f
    private var velYaw = 0f
    private var velPitch = 0f
    private var animatingCamera = false
    private var viewportAspect = 1f
    private var viewportW = 1
    private var viewportH = 1
    private var lastFrameNs = System.nanoTime()

    private lateinit var boxMesh: Mesh
    private lateinit var discMesh: Mesh
    private lateinit var ringMesh: Mesh
    private val pieceMeshCache = mutableMapOf<PieceFamily, Map<PieceType, Mesh>>()
    private var pieceBaseSegs = 16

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
            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(it, GLES20.GL_LINK_STATUS, linkStatus, 0)
            if (linkStatus[0] == 0) {
                android.util.Log.e("Chess3DRenderer", "Program link failed: ${GLES20.glGetProgramInfoLog(it)}")
            }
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
        uKeyColor = GLES20.glGetUniformLocation(program, "uKeyColor")
        uFillColor = GLES20.glGetUniformLocation(program, "uFillColor")
        uAmbientScale = GLES20.glGetUniformLocation(program, "uAmbientScale")
        uNormInvSq = GLES20.glGetUniformLocation(program, "uNormInvSq")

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
        hdCtx = HdDrawContext(vpMat, aPos, aNorm, uMvp, uModel, uColor, uAlpha, uShininess, uMetallic, uTextureMode, uNormInvSq)
        pieceBaseSegs = segs
        pieceMeshCache.clear()
        // Pre-build active piece family immediately so first frame has zero hitch
        resolvePieceMeshes(holder.pieceTheme)
        if (holder.camInitialized && !holder.autoOrbit) {
            yawDeg = holder.camYaw
            pitchDeg = holder.camPitch.coerceIn(12f, 88f)
            distance = holder.camDistance.coerceIn(6.2f, 26.0f)
            lookX = holder.camLookX
            lookY = holder.camLookY
            lookZ = holder.camLookZ
        } else if (holder.autoOrbit) {
            yawDeg = 28f
            pitchDeg = 32f
            distance = if (holder.showTableAndRobot) 15.2f else 12.6f
            lookX = 0f; lookY = 0f; lookZ = 0f
        } else {
            yawDeg = if (holder.flipped) 180f else 0f
            pitchDeg = if (holder.showTableAndRobot) 36f else 46f
            distance = if (holder.showTableAndRobot) 14.8f else 12.2f
            lookX = 0f; lookY = 0f; lookZ = 0f
            persistCameraState()
        }
        targetYawDeg = yawDeg
        targetPitchDeg = pitchDeg
        targetDistance = distance
        targetLookX = lookX
        targetLookY = lookY
        targetLookZ = lookZ
        lastObservedHistorySize = holder.state.history.size
        lastFrameNs = System.nanoTime()
    }

    private fun persistCameraState() {
        holder.camInitialized = true
        holder.camYaw = yawDeg
        holder.camPitch = pitchDeg
        holder.camDistance = distance
        holder.camLookX = lookX
        holder.camLookY = lookY
        holder.camLookZ = lookZ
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
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportW, viewportH)
        viewportAspect = viewportW.toFloat() / viewportH.toFloat()
        // Slightly widen FOV on narrow portrait viewports so the full 8x8 frame stays unclipped
        val fov = if (viewportAspect < 1.0f) 46f else 42f
        Matrix.perspectiveM(projMat, 0, fov, viewportAspect, 0.8f, 70f)
    }

    fun captureCurrentFrameBitmap(): Bitmap? {
        val w = viewportW
        val h = viewportH
        if (w <= 1 || h <= 1) return null
        val buf = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder())
        GLES20.glFinish()
        GLES20.glReadPixels(0, 0, w, h, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf)
        buf.rewind()
        val raw = IntArray(w * h)
        val flipped = IntArray(w * h)
        buf.asIntBuffer().get(raw)
        for (y in 0 until h) {
            val srcRow = y * w
            val dstRow = (h - 1 - y) * w
            for (x in 0 until w) {
                val p = raw[srcRow + x]
                // GL RGBA (little-endian int: 0xAABBGGRR) -> Android ARGB (0xAARRGGBB)
                val r = p and 0xFF
                val g = (p shr 8) and 0xFF
                val b = (p shr 16) and 0xFF
                flipped[dstRow + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        return Bitmap.createBitmap(flipped, w, h, Bitmap.Config.ARGB_8888)
    }

    fun orbitBy(dx: Float, dy: Float) {
        animatingCamera = false
        velYaw = 0f
        velPitch = 0f
        yawDeg += dx
        pitchDeg = (pitchDeg + dy).coerceIn(12f, 88f)
        targetYawDeg = yawDeg
        targetPitchDeg = pitchDeg
        persistCameraState()
    }

    fun addFlingVelocity(vx: Float, vy: Float) {
        animatingCamera = false
        velYaw = vx
        velPitch = vy
    }

    fun cancelFling() {
        velYaw = 0f
        velPitch = 0f
    }

    fun zoomBy(scaleFactor: Float) {
        animatingCamera = false
        distance = (distance / scaleFactor).coerceIn(6.2f, 26.0f)
        targetDistance = distance
        persistCameraState()
    }

    fun resetCamera(flipped: Boolean) {
        cancelFling()
        targetYawDeg = if (flipped) 180f else 0f
        targetPitchDeg = if (holder.showTableAndRobot) 36f else 46f
        targetDistance = if (holder.showTableAndRobot) {
            if (viewportAspect < 1.0f) 15.8f else 14.0f
        } else {
            if (viewportAspect < 1.0f) 13.4f else 12.0f
        }
        targetLookX = 0f
        targetLookY = 0f
        targetLookZ = 0f
        animatingCamera = true
    }

    fun setTopDown(topDown: Boolean) {
        cancelFling()
        targetPitchDeg = if (topDown) 84f else if (holder.showTableAndRobot) 36f else 46f
        targetDistance = if (topDown) {
            if (viewportAspect < 1.0f) 13.6f else 12.4f
        } else {
            if (holder.showTableAndRobot) {
                if (viewportAspect < 1.0f) 15.8f else 14.0f
            } else {
                if (viewportAspect < 1.0f) 13.4f else 12.0f
            }
        }
        targetLookX = 0f
        targetLookY = 0f
        targetLookZ = 0f
        animatingCamera = true
    }

    fun setPitchPreset(degrees: Float) {
        cancelFling()
        val clamped = degrees.coerceIn(12f, 88f)
        targetPitchDeg = clamped
        targetDistance = when {
            clamped >= 80f -> if (viewportAspect < 1.0f) 13.6f else 12.4f
            clamped <= 30f -> if (holder.showTableAndRobot) (if (viewportAspect < 1.0f) 16.5f else 15.2f) else 13.2f
            else -> if (holder.showTableAndRobot) (if (viewportAspect < 1.0f) 15.4f else 13.8f) else (if (viewportAspect < 1.0f) 13.4f else 12.0f)
        }
        targetLookX = 0f
        targetLookY = 0f
        targetLookZ = 0f
        animatingCamera = true
    }

    fun focusRobot(flipped: Boolean) {
        cancelFling()
        val halfH = (holder.state.height - 1f) / 2f
        targetYawDeg = if (flipped) 188f else 8f
        targetPitchDeg = 16f
        targetDistance = if (viewportAspect < 1.0f) 10.6f else 9.2f
        targetLookX = 0f
        targetLookY = 1.45f
        targetLookZ = if (flipped) (halfH + 3.6f) else -(halfH + 3.6f)
        animatingCamera = true
    }

    fun focusCommander(flipped: Boolean) {
        cancelFling()
        val halfH = (holder.state.height - 1f) / 2f
        targetYawDeg = if (flipped) 10f else 190f
        targetPitchDeg = 16f
        targetDistance = if (viewportAspect < 1.0f) 10.6f else 9.2f
        targetLookX = 0f
        targetLookY = 1.45f
        targetLookZ = if (flipped) -(halfH + 3.6f) else (halfH + 3.6f)
        animatingCamera = true
    }

    fun focusSide() {
        cancelFling()
        targetYawDeg = 82f
        targetPitchDeg = 19f
        targetDistance = if (viewportAspect < 1.0f) 19.6f else 16.6f
        targetLookX = 0f
        targetLookY = 0.72f
        targetLookZ = 0f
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

    private fun resolvePieceMeshes(pieceTheme: PieceTheme): Map<PieceType, Mesh> {
        val family = PieceFamily.of(pieceTheme)
        return pieceMeshCache.getOrPut(family) {
            MeshBuilder.buildPieceSet(family, pieceBaseSegs)
        }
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

        val reduceAnim = holder.settings?.reduceAnimations == true
        if (holder.autoOrbit && !reduceAnim) {
            yawDeg += dt * 7.5f
            targetYawDeg = yawDeg
        } else if (abs(velYaw) > 0.5f || abs(velPitch) > 0.5f) {
            yawDeg += velYaw * dt
            pitchDeg = (pitchDeg + velPitch * dt).coerceIn(12f, 88f)
            val decay = exp((-dt * 6.5f).toDouble()).toFloat()
            velYaw *= decay
            velPitch *= decay
            if (abs(velYaw) <= 0.5f) velYaw = 0f
            if (abs(velPitch) <= 0.5f) velPitch = 0f
            targetYawDeg = yawDeg
            targetPitchDeg = pitchDeg
            persistCameraState()
        } else if (animatingCamera) {
            if (reduceAnim) {
                yawDeg = targetYawDeg
                pitchDeg = targetPitchDeg
                distance = targetDistance
                lookX = targetLookX
                lookY = targetLookY
                lookZ = targetLookZ
                animatingCamera = false
                persistCameraState()
            } else {
                val k = (1f - exp((-dt * 8.5f).toDouble()).toFloat()).coerceIn(0f, 1f)
                var dYaw = (targetYawDeg - yawDeg) % 360f
                if (dYaw > 180f) dYaw -= 360f
                if (dYaw < -180f) dYaw += 360f
                yawDeg += dYaw * k
                pitchDeg += (targetPitchDeg - pitchDeg) * k
                distance += (targetDistance - distance) * k
                lookX += (targetLookX - lookX) * k
                lookY += (targetLookY - lookY) * k
                lookZ += (targetLookZ - lookZ) * k
                if (abs(dYaw) < 0.2f &&
                    abs(targetPitchDeg - pitchDeg) < 0.15f &&
                    abs(targetDistance - distance) < 0.03f &&
                    abs(targetLookX - lookX) < 0.02f &&
                    abs(targetLookY - lookY) < 0.02f &&
                    abs(targetLookZ - lookZ) < 0.02f
                ) {
                    yawDeg = targetYawDeg
                    pitchDeg = targetPitchDeg
                    distance = targetDistance
                    lookX = targetLookX
                    lookY = targetLookY
                    lookZ = targetLookZ
                    animatingCamera = false
                }
                persistCameraState()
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
        val eyeX = lookX + (distance * cos(pitchRad) * sin(yawRad)).toFloat()
        val eyeY = (lookY + (distance * sin(pitchRad)).toFloat()).coerceAtLeast(-2.8f)
        val eyeZ = lookZ + (distance * cos(pitchRad) * cos(yawRad)).toFloat()

        Matrix.setLookAtM(viewMat, 0, eyeX, eyeY, eyeZ, lookX, lookY, lookZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMat, 0, projMat, 0, viewMat, 0)
        Matrix.invertM(invVpMat, 0, vpMat, 0)

        val tod = holder.settings?.timeOfDay ?: TimeOfDay.AUTO_VENUE
        GLES20.glUniform3f(uEyePos, eyeX, eyeY, eyeZ)
        when (tod) {
            TimeOfDay.MORNING -> {
                GLES20.glUniform3f(uLightDir, 0.58f, 0.72f, 0.42f)
                GLES20.glUniform3f(uKeyColor, 1.0f, 0.96f, 0.88f)
                GLES20.glUniform3f(uFillColor, 0.76f, 0.88f, 1.0f)
                GLES20.glUniform1f(uAmbientScale, 1.08f)
            }
            TimeOfDay.SUNSET -> {
                GLES20.glUniform3f(uLightDir, -0.72f, 0.44f, 0.52f)
                GLES20.glUniform3f(uKeyColor, 1.0f, 0.74f, 0.48f)
                GLES20.glUniform3f(uFillColor, 0.58f, 0.56f, 0.84f)
                GLES20.glUniform1f(uAmbientScale, 0.92f)
            }
            TimeOfDay.NIGHT -> {
                GLES20.glUniform3f(uLightDir, 0.28f, 0.90f, 0.34f)
                GLES20.glUniform3f(uKeyColor, 0.78f, 0.88f, 1.0f)
                GLES20.glUniform3f(uFillColor, 0.44f, 0.52f, 0.74f)
                GLES20.glUniform1f(uAmbientScale, 0.78f)
            }
            TimeOfDay.AUTO_VENUE -> {
                GLES20.glUniform3f(uLightDir, 0.45f, 0.85f, 0.55f)
                GLES20.glUniform3f(uKeyColor, 1.0f, 0.96f, 0.89f)
                GLES20.glUniform3f(uFillColor, 0.84f, 0.88f, 0.94f)
                GLES20.glUniform1f(uAmbientScale, 1.0f)
            }
        }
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

        // 0. V10.1 HD 3D Venue / Weather / Time-of-Day + Table, Props, AI Robot, Commander & Spectators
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
            val particleScale = when (holder.quality) {
                GraphicsQuality.LOW -> 0.4f
                GraphicsQuality.MEDIUM -> 0.75f
                GraphicsQuality.HIGH -> 1.0f
            }
            StageEnvironments3D.drawEnvironment(
                ctx = hdCtx,
                p = hdPrims,
                env = st.stageEnvironment,
                halfH = halfH,
                tStyle = tStyle,
                nowNs = now,
                weather = st.weatherMode,
                timeOfDay = st.timeOfDay,
                particleScale = particleScale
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
                    family = holder.robotSkin.family,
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
                    archetype = st.commanderSkin.archetype,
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
        val activeMeshes = resolvePieceMeshes(holder.pieceTheme)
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
            val mesh = activeMeshes[if (isDisguised) PieceType.PAWN else piece.type] ?: continue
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
        if (uNormInvSq >= 0) {
            val ix = 1f / (sx * sx).coerceAtLeast(1e-4f)
            val iy = 1f / (sy * sy).coerceAtLeast(1e-4f)
            val iz = 1f / (sz * sz).coerceAtLeast(1e-4f)
            GLES20.glUniform3f(uNormInvSq, ix, iy, iz)
        }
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
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            android.util.Log.e("Chess3DRenderer", "Shader compile error ($type): ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            uniform vec3 uNormInvSq;
            attribute vec3 aPos;
            attribute vec3 aNorm;
            varying vec3 vNorm;
            varying vec3 vWorldPos;
            void main() {
                vec4 world = uModel * vec4(aPos, 1.0);
                vWorldPos = world.xyz;
                vNorm = normalize(mat3(uModel) * (aNorm * uNormInvSq));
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
            uniform vec3 uKeyColor;
            uniform vec3 uFillColor;
            uniform float uAmbientScale;
            varying vec3 vNorm;
            varying vec3 vWorldPos;
            void main() {
                vec3 N = normalize(vNorm);
                vec3 Lkey = normalize(uLightDir);
                vec3 Lfill = normalize(vec3(-0.68, 0.44, -0.52));
                vec3 Lrim = normalize(vec3(0.0, 0.38, -0.92));
                vec3 V = normalize(uEyePos - vWorldPos);
                vec3 Hkey = normalize(Lkey + V);
                float diffKey = max(dot(N, Lkey), 0.0);
                float diffFill = max(dot(N, Lfill), 0.0) * 0.30;
                float wrapKey = clamp((dot(N, Lkey) + 0.25) / 1.25, 0.0, 1.0);
                float specPow = max(uShininess, 4.0);
                float spec = pow(max(dot(N, Hkey), 0.0), specPow);
                float ndotv = max(dot(N, V), 0.0);
                float fresnel = pow(1.0 - ndotv, 3.0);
                float rim = fresnel * (0.18 + uMetallic * 0.16) * (0.65 + 0.35 * max(dot(N, Lrim), 0.0));
                float hemi = mix(0.24, 0.45, clamp(N.y * 0.5 + 0.5, 0.0, 1.0)) * uAmbientScale;
                float floorAo = mix(0.84, 1.0, smoothstep(-4.36, -3.1, vWorldPos.y));
                float grain = 0.0;
                if (uTextureMode > 0.5 && uTextureMode < 1.5) {
                    // Wood grain with subtle organic ring variation
                    float warp = sin(vWorldPos.x * 4.5 + vWorldPos.y * 2.0) * 1.6;
                    grain = sin(vWorldPos.z * 26.0 + warp) * 0.032 + sin(vWorldPos.z * 7.5 + warp * 0.5) * 0.018;
                } else if (uTextureMode >= 1.5 && uTextureMode < 2.5) {
                    // Architectural panel / tile seam grid
                    float gx = step(0.955, abs(fract(vWorldPos.x) * 2.0 - 1.0));
                    float gz = step(0.955, abs(fract(vWorldPos.z) * 2.0 - 1.0));
                    grain = -max(gx, gz) * 0.055 + sin(vWorldPos.x * 16.0) * 0.012;
                } else if (uTextureMode >= 2.5 && uTextureMode < 3.5) {
                    // Anisotropic brushed metal micro-streaks
                    float streak = sin(vWorldPos.y * 62.0 + vWorldPos.x * 9.0) * 0.022;
                    grain = streak + sin(vWorldPos.z * 48.0) * 0.010;
                } else if (uTextureMode >= 3.5 && uTextureMode < 4.5) {
                    // Matte woven fabric texture
                    grain = sin(vWorldPos.x * 42.0) * sin(vWorldPos.y * 44.0) * 0.026;
                } else if (uTextureMode >= 4.5) {
                    // Stone & marble mineral veining
                    float vein = abs(sin(vWorldPos.x * 2.8 + sin(vWorldPos.z * 3.6) * 2.1 + vWorldPos.y * 1.9));
                    grain = (smoothstep(0.08, 0.28, vein) - 0.5) * 0.055;
                } else {
                    // Smooth ceramic / resin micro variation
                    grain = sin(vWorldPos.x * 14.0 + sin(vWorldPos.z * 9.0) * 1.2) * 0.014;
                }
                float topSheen = smoothstep(0.55, 1.0, N.y) * (0.045 - uMetallic * 0.015);
                vec3 baseCol = clamp(uColor + vec3(grain + topSheen), 0.0, 1.0);
                // Keep non-metals from looking like plastic & preserve dark piece silhouette readability
                float diffWeight = mix(0.68, 0.44, uMetallic * 0.55);
                vec3 diffuseTerm = baseCol * (hemi * floorAo + diffWeight * mix(diffKey, wrapKey, 0.22) * uKeyColor + diffFill * uFillColor);
                vec3 specTint = mix(uKeyColor, baseCol * 1.10 + vec3(0.16), uMetallic * 0.70);
                float specScale = mix(0.32, 0.64, uMetallic);
                vec3 col = diffuseTerm + specTint * (spec * specScale + rim);
                // Soft highlight compression prevents white piece blowout
                vec3 mapped = col / (vec3(1.0) + max(col - vec3(0.65), vec3(0.0)) * 0.42);
                gl_FragColor = vec4(clamp(mapped, 0.0, 1.0), uAlpha);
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

    private fun appendBoxRotated(
        v: MutableList<Float>,
        n: MutableList<Float>,
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        rotXDeg: Float = 0f,
        rotYDeg: Float = 0f
    ) {
        val rx = rotXDeg * PI / 180.0
        val ry = rotYDeg * PI / 180.0
        val rxCos = cos(rx).toFloat(); val rxSin = sin(rx).toFloat()
        val ryCos = cos(ry).toFloat(); val rySin = sin(ry).toFloat()
        var i = 0
        while (i < unitBoxVertices.size) {
            val lx = unitBoxVertices[i] * sx
            val ly = unitBoxVertices[i + 1] * sy
            val lz = unitBoxVertices[i + 2] * sz
            val x1 = lx
            val y1 = ly * rxCos - lz * rxSin
            val z1 = ly * rxSin + lz * rxCos
            v.add(cx + x1 * ryCos + z1 * rySin)
            v.add(cy + y1)
            v.add(cz - x1 * rySin + z1 * ryCos)
            val nx = unitBoxNormals[i]
            val ny = unitBoxNormals[i + 1]
            val nz = unitBoxNormals[i + 2]
            val ny1 = ny * rxCos - nz * rxSin
            val nz1 = ny * rxSin + nz * rxCos
            n.add(nx * ryCos + nz1 * rySin)
            n.add(ny1)
            n.add(-nx * rySin + nz1 * ryCos)
            i += 3
        }
    }

    fun buildPieceSet(family: PieceFamily, baseSegs: Int): Map<PieceType, Mesh> {
        val segs = when (family) {
            PieceFamily.MODERN_CYBER -> 6 // crisp faceted architectural glass/holo look
            PieceFamily.ROYAL_IMPERIAL -> baseSegs.coerceAtLeast(14)
            PieceFamily.CLASSIC -> baseSegs
        }
        return mapOf(
            PieceType.PAWN to createPawn(family, segs),
            PieceType.ROOK to createRook(family, segs),
            PieceType.KNIGHT to createKnight(family, segs),
            PieceType.BISHOP to createBishop(family, segs),
            PieceType.QUEEN to createQueen(family, segs),
            PieceType.KING to createKing(family, segs),
            PieceType.ARCHBISHOP to createArchbishop(family, segs),
            PieceType.CHANCELLOR to createChancellor(family, segs)
        )
    }

    fun createPawn(family: PieceFamily, segments: Int): Mesh {
        val profile = when (family) {
            PieceFamily.MODERN_CYBER -> listOf(
                0.0f to 0.31f, 0.08f to 0.31f, 0.14f to 0.24f, 0.48f to 0.10f,
                0.55f to 0.17f, 0.62f to 0.11f, 0.72f to 0.18f, 0.80f to 0.02f
            )
            PieceFamily.ROYAL_IMPERIAL -> listOf(
                0.0f to 0.32f, 0.07f to 0.33f, 0.13f to 0.26f, 0.19f to 0.22f,
                0.44f to 0.11f, 0.50f to 0.19f, 0.56f to 0.13f, 0.66f to 0.18f,
                0.76f to 0.14f, 0.83f to 0.02f
            )
            PieceFamily.CLASSIC -> listOf(
                0.0f to 0.30f, 0.08f to 0.30f, 0.13f to 0.25f, 0.18f to 0.20f,
                0.43f to 0.11f, 0.49f to 0.18f, 0.54f to 0.12f, 0.63f to 0.17f,
                0.72f to 0.13f, 0.78f to 0.02f
            )
        }
        return createLathe(profile, segments)
    }

    fun createRook(family: PieceFamily, segments: Int): Mesh {
        val heightScale = if (family == PieceFamily.ROYAL_IMPERIAL) 1.07f else 1.0f
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.35f, 0.09f to 0.35f, 0.15f to 0.28f, 0.22f to 0.24f,
                0.62f * heightScale to 0.19f, 0.69f * heightScale to 0.28f,
                0.76f * heightScale to 0.31f, 0.88f * heightScale to 0.31f,
                0.88f * heightScale to 0.21f, 0.80f * heightScale to 0.19f
            ),
            segments
        )
        // Distinct 6 crenelations (battlements) around the turret parapet
        val merlonCount = if (family == PieceFamily.MODERN_CYBER) 4 else 6
        val merlonW = if (family == PieceFamily.MODERN_CYBER) 0.14f else 0.11f
        val merlonH = if (family == PieceFamily.ROYAL_IMPERIAL) 0.16f else 0.13f
        val merlonY = 0.88f * heightScale + merlonH * 0.42f
        for (i in 0 until merlonCount) {
            val ang = 2.0 * PI * i / merlonCount.toDouble()
            val deg = (i * 360.0 / merlonCount.toDouble()).toFloat()
            val mx = (cos(ang) * 0.255).toFloat()
            val mz = (sin(ang) * 0.255).toFloat()
            appendBoxRotated(v, n, mx, merlonY, mz, merlonW, merlonH, 0.09f, rotYDeg = -deg + 90f)
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createBishop(family: PieceFamily, segments: Int): Mesh {
        val h = if (family == PieceFamily.ROYAL_IMPERIAL) 1.06f else 1.0f
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.33f, 0.09f to 0.33f, 0.16f to 0.24f, 0.22f to 0.20f,
                0.52f * h to 0.13f, 0.57f * h to 0.22f, 0.62f * h to 0.16f,
                0.76f * h to 0.23f, 0.92f * h to 0.16f, 1.02f * h to 0.06f, 1.05f * h to 0.02f
            ),
            segments
        )
        // Mitre finial orb / diamond spire
        val finialSize = if (family == PieceFamily.MODERN_CYBER) 0.075f else 0.09f
        appendBoxRotated(v, n, 0f, 1.09f * h, 0f, finialSize, finialSize, finialSize, rotXDeg = 45f, rotYDeg = 45f)
        // Subtle miter collar sash accent for classic/imperial recognition
        if (family != PieceFamily.MODERN_CYBER) {
            appendBoxRotated(v, n, 0.02f, 0.85f * h, 0.16f, 0.055f, 0.18f, 0.06f, rotXDeg = -28f)
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createKing(family: PieceFamily = PieceFamily.CLASSIC, segments: Int = 14): Mesh {
        val h = if (family == PieceFamily.ROYAL_IMPERIAL) 1.08f else 1.0f
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.38f, 0.10f to 0.38f, 0.17f to 0.30f, 0.24f to 0.24f,
                0.72f * h to 0.16f, 0.78f * h to 0.27f, 0.85f * h to 0.20f,
                0.98f * h to 0.28f, 1.10f * h to 0.24f, 1.19f * h to 0.14f, 1.24f * h to 0.06f
            ),
            segments
        )
        if (family == PieceFamily.MODERN_CYBER) {
            // Sleek geometric spire finial for modern/holo/glass sets
            appendBoxRotated(v, n, 0f, 1.38f * h, 0f, 0.09f, 0.32f, 0.09f, rotYDeg = 45f)
            appendBoxRotated(v, n, 0f, 1.40f * h, 0f, 0.22f, 0.06f, 0.22f, rotYDeg = 45f)
        } else {
            // Classic imperial orb + crisp beveled cross
            appendBox(v, n, 0f, 1.29f * h, 0f, 0.12f, 0.10f, 0.12f)
            appendBox(v, n, 0f, 1.44f * h, 0f, 0.085f, 0.28f, 0.085f)
            appendBox(v, n, 0f, 1.47f * h, 0f, 0.24f, 0.078f, 0.085f)
        }
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createQueen(family: PieceFamily = PieceFamily.CLASSIC, segments: Int = 14): Mesh {
        val h = if (family == PieceFamily.ROYAL_IMPERIAL) 1.07f else 1.0f
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.36f, 0.10f to 0.36f, 0.17f to 0.28f, 0.24f to 0.22f,
                0.66f * h to 0.15f, 0.72f * h to 0.25f, 0.78f * h to 0.19f,
                0.96f * h to 0.31f, 1.04f * h to 0.22f, 1.14f * h to 0.12f, 1.20f * h to 0.04f
            ),
            segments
        )
        val spikes = if (family == PieceFamily.MODERN_CYBER) 6 else 8
        for (i in 0 until spikes) {
            val ang = 2.0 * PI * i / spikes.toDouble()
            val fx = (cos(ang) * 0.275).toFloat()
            val fz = (sin(ang) * 0.275).toFloat()
            val deg = (i * 360.0 / spikes.toDouble()).toFloat()
            appendBoxRotated(v, n, fx, 1.06f * h, fz, 0.058f, 0.13f, 0.058f, rotYDeg = -deg)
            appendBox(v, n, fx * 1.04f, 1.15f * h, fz * 1.04f, 0.068f, 0.068f, 0.068f)
        }
        appendBoxRotated(v, n, 0f, 1.26f * h, 0f, 0.10f, 0.11f, 0.10f, rotXDeg = 45f, rotYDeg = 45f)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createKnight(family: PieceFamily = PieceFamily.CLASSIC, segments: Int = 12): Mesh {
        val h = if (family == PieceFamily.ROYAL_IMPERIAL) 1.06f else 1.0f
        val (v, n) = buildLatheArrays(
            listOf(0f to 0.35f, 0.09f to 0.35f, 0.16f to 0.29f, 0.24f to 0.23f),
            segments
        )
        // Sculpted layered horse-head silhouette: chest -> arched neck -> flared mane -> jaw -> tapered snout -> swept ears
        appendBox(v, n, 0f, 0.38f * h, 0.05f, 0.30f, 0.34f, 0.34f, rotXDeg = -14f)
        appendBox(v, n, 0f, 0.56f * h, 0.08f, 0.26f, 0.32f, 0.30f, rotXDeg = -22f)
        appendBox(v, n, 0f, 0.72f * h, 0.02f, 0.24f, 0.28f, 0.28f, rotXDeg = 18f)
        // Distinctive curved mane crest (swept fin for cyber, thick armor plates for imperial)
        val maneW = if (family == PieceFamily.MODERN_CYBER) 0.08f else 0.13f
        appendBox(v, n, 0f, 0.52f * h, 0.21f, maneW, 0.24f, 0.14f, rotXDeg = -10f)
        appendBox(v, n, 0f, 0.72f * h, 0.18f, maneW, 0.26f, 0.14f, rotXDeg = 14f)
        appendBox(v, n, 0f, 0.87f * h, 0.12f, maneW * 0.9f, 0.18f, 0.16f, rotXDeg = 32f)
        // Head, cheekbones & tapered snout/muzzle
        appendBox(v, n, 0f, 0.78f * h, -0.10f, 0.22f, 0.22f, 0.30f, rotXDeg = -14f)
        appendBox(v, n, 0f, 0.71f * h, -0.25f, 0.16f, 0.16f, 0.22f, rotXDeg = -26f)
        appendBox(v, n, 0f, 0.65f * h, -0.35f, 0.12f, 0.11f, 0.14f, rotXDeg = -32f)
        // Sculpted alert twin ears
        val earH = if (family == PieceFamily.ROYAL_IMPERIAL) 0.20f else 0.16f
        appendBoxRotated(v, n, -0.08f, 0.94f * h, 0.03f, 0.055f, earH, 0.08f, rotXDeg = 14f, rotYDeg = -12f)
        appendBoxRotated(v, n, 0.08f, 0.94f * h, 0.03f, 0.055f, earH, 0.08f, rotXDeg = 14f, rotYDeg = 12f)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createArchbishop(family: PieceFamily, segments: Int): Mesh {
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.35f, 0.10f to 0.35f, 0.18f to 0.23f, 0.56f to 0.16f,
                0.68f to 0.26f, 0.88f to 0.18f, 1.04f to 0.10f, 1.12f to 0.03f
            ),
            segments
        )
        appendBoxRotated(v, n, 0f, 1.18f, 0f, 0.10f, 0.14f, 0.10f, rotYDeg = 45f)
        appendBox(v, n, 0f, 0.82f, 0.16f, 0.07f, 0.24f, 0.12f, rotXDeg = -18f)
        return toMesh(v.toFloatArray(), n.toFloatArray())
    }

    fun createChancellor(family: PieceFamily, segments: Int): Mesh {
        val (v, n) = buildLatheArrays(
            listOf(
                0.0f to 0.36f, 0.11f to 0.36f, 0.19f to 0.25f, 0.64f to 0.21f,
                0.76f to 0.31f, 0.94f to 0.30f, 0.94f to 0.20f, 0.86f to 0.18f
            ),
            segments
        )
        for (i in 0 until 6) {
            val ang = 2.0 * PI * i / 6.0
            val deg = (i * 60.0).toFloat()
            appendBoxRotated(v, n, (cos(ang) * 0.255).toFloat(), 1.02f, (sin(ang) * 0.255).toFloat(), 0.11f, 0.16f, 0.09f, rotYDeg = -deg + 90f)
        }
        appendBox(v, n, 0f, 1.08f, 0f, 0.12f, 0.20f, 0.12f)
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

private enum class PieceFamily {
    CLASSIC, MODERN_CYBER, ROYAL_IMPERIAL;
    companion object {
        fun of(theme: PieceTheme): PieceFamily = when (theme) {
            PieceTheme.NEO_GLASS, PieceTheme.CYBER_HOLO, PieceTheme.EMERALD_GLASS,
            PieceTheme.ARCTIC_ICE, PieceTheme.CRYSTAL -> MODERN_CYBER
            PieceTheme.OBSIDIAN_METAL, PieceTheme.ROYAL_GOLD_SET,
            PieceTheme.ROSE_GOLD, PieceTheme.OBSIDIAN_CRIMSON -> ROYAL_IMPERIAL
            PieceTheme.CLASSIC_STAUNTON, PieceTheme.IVORY_EBONY,
            PieceTheme.BRONZE_ANTIQUE -> CLASSIC
        }
    }
}
