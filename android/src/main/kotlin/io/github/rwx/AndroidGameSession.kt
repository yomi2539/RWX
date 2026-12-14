package io.github.rwx

import android.app.Activity
import android.view.KeyEvent
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.isVisible
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.corrodinggames.rts.game.GameLogic
import com.corrodinggames.rts.game.map.TileMap
import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.MusicManager
import com.corrodinggames.rts.gameFramework.SettingsEngine
import io.github.rwx.app.launchOnIO
import io.github.rwx.audio.AndroidMediaMusicFactory
import io.github.rwx.geometry.Point
import io.github.rwx.geometry.Viewport
import io.github.rwx.input.InputMode
import io.github.rwx.input.MouseButtonTracker
import io.github.rwx.input.MultiTouchPointerState
import io.github.rwx.platform.CoreGameView
import io.github.rwx.session.GameSession
import io.github.rwx.ui.BattleRoomUiBridge
import io.github.rwx.ui.InGameMenuController
import kotlin.math.roundToInt

internal class AndroidGameSession(
    override var renderBackend: AndroidRenderBackend,
) : GameSession() {

    private val view = AndroidCoreGameView(inGameMenuController)
    private var activity: ComponentActivity? = null
    private var host: FrameLayout? = null
    private var composeView: ComposeView? = null
    private var attachmentObserver: DefaultLifecycleObserver? = null
    private var resumed = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var visibilityUpdate: Runnable? = null
    private var framePresenter: AndroidFramePresenter? = null
    private var graphicsEngine: AndroidGraphicsEngine? = null
    private var appliedViewport: Viewport = Viewport(0, 0)
    private var appliedRenderSurfaceScale: Float = 0f

    @Volatile
    private var visibilityRequestInitialized = false

    @Volatile
    private var requestedGameVisible = false

    @Volatile
    private var requestedOverlay = false

    @Volatile
    private var requestedPausedBackground = false

    private var pausedForResumeBackground = false
    private var resumeBackgroundFrameReady = false


    fun attach(activity: ComponentActivity, host: FrameLayout, composeView: ComposeView) {
        checkMainThread()
        if (this.activity === activity && this.host === host && this.composeView === composeView) return
        detach()
        this.activity = activity
        this.host = host
        this.composeView = composeView
        val presenter = createPresenter(activity)
        if (graphicsEngine == null) {
            graphicsEngine = AndroidGraphicsEngine(activity.applicationContext, renderBackend)
        }
        host.addView(presenter.view, 0, matchParentLayoutParams())
        (composeView.parent as? ViewGroup)?.removeView(composeView)
        host.addView(composeView, matchParentLayoutParams())
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) = this@AndroidGameSession.onResume()
            override fun onPause(owner: LifecycleOwner) = this@AndroidGameSession.onPause()
            override fun onDestroy(owner: LifecycleOwner) {
                if (this@AndroidGameSession.activity === activity) detach()
            }
        }
        attachmentObserver = observer
        activity.lifecycle.addObserver(observer)
    }

    fun viewport(): Viewport =
        Viewport(framePresenter?.view?.width ?: 0, framePresenter?.view?.height ?: 0)

    private fun matchParentLayoutParams() = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT,
        FrameLayout.LayoutParams.MATCH_PARENT,
    )

    private fun checkMainThread() {
        check(Looper.myLooper() === Looper.getMainLooper()) { "Native views must be owned by the main thread" }
    }

    fun switchRenderBackend(renderBackend: AndroidRenderBackend) {
        checkMainThread()
        val activity = activity ?: return
        val host = host ?: return
        if (this.renderBackend == renderBackend) return
        synchronized(gameLock) {
            if (this.renderBackend == renderBackend) return

            val oldPresenter = framePresenter
            visibilityUpdate?.let(mainHandler::removeCallbacks)
            visibilityUpdate = null
            oldPresenter?.view?.setOnTouchListener(null)
            oldPresenter?.pause()
            oldPresenter?.view?.let { oldView ->
                (oldView.parent as? ViewGroup)?.removeView(oldView)
            }

            this.renderBackend = renderBackend
            graphicsEngine = graphicsEngine?.recreateForRenderBackend(renderBackend)
            graphicsEngine?.let { replacement ->
                GameEngine.graphicsEngine = replacement
                gameEngine?.let { engine ->
                    engine.renderGraphicsEngine = replacement
                    engine.minimap?.bindGraphicsBackend(replacement)
                    TileMap.layerBufferManager.bindGraphicsBackend(replacement)
                    TileMap.bindGraphicsBackend(replacement)
                }
            }
            appliedViewport = Viewport(0, 0)
            appliedRenderSurfaceScale = 0f

            val presenter = createPresenter(activity)
            host.addView(
                presenter.view,
                0,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT,
                ),
            )
            if (visibilityRequestInitialized) {
                presenter.view.visibility = if (requestedGameVisible) View.VISIBLE else View.GONE
                presenter.setVisible(requestedGameVisible && resumed)
                if (requestedGameVisible && requestedOverlay) {
                    composeView?.bringToFront()
                }
            }
            logger.info { "Switched Android game renderer to ${renderBackend.name}" }
        }
    }

    private fun createPresenter(activity: Activity): AndroidFramePresenter =
        renderBackend.createPresenter(activity).also { createdPresenter ->
            createdPresenter.view.apply {
                visibility = View.VISIBLE
                isFocusableInTouchMode = true
                // 键鼠支持：必须可获取焦点，硬件键盘事件才能送达
                isFocusable = true
                // 关键：仅设置 isFocusable 不会自动获得焦点，
                // 必须显式 requestFocus()，否则 setOnKeyListener 永远不触发。
                requestFocus()
                // -----------------------------------------------------------------
                // 阻止 Android 接管鼠标右键。
                //
                // 不设置 contextClickListener 时，系统会把右键解释为"上下文单击"，
                // 弹出文本选择/上下文菜单（就是实测看到的"全选"），事件因此根本
                // 到不了游戏引擎。这里显式消费它，并把按键交给游戏。
                // -----------------------------------------------------------------
                isLongClickable = false
                setOnLongClickListener { false }
                // 右键（context click）交给游戏：由于回调不提供 MotionEvent，
                // 这里只负责"消费"，避免系统弹出文本选择菜单。
                // 真正的右键按下由 setOnGenericMotionListener 的
                // ACTION_BUTTON_PRESS 路径投递给引擎。
                setOnContextClickListener { true }
                setOnTouchListener { _, event ->
                    handleMotionEvent(event)
                    true
                }
                setOnGenericMotionListener { _, event ->
                    handleGenericMotionEvent(event)
                }
                setOnKeyListener { _, keyCode, event ->
                    val isDown = event.action == KeyEvent.ACTION_DOWN
                    if (event.action == KeyEvent.ACTION_UP || isDown) {
                        handleKeyEvent(keyCode, isDown, event.repeatCount)
                    } else {
                        false
                    }
                }
                // 视图真正挂到窗口后再请求一次焦点。
                // SurfaceView 在未 attach 时 requestFocus() 会失败，
                // 而键盘事件依赖视图持有焦点才会经过 setOnKeyListener。
                addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                    override fun onViewAttachedToWindow(v: View) {
                        v.requestFocus()
                        v.isFocusableInTouchMode = true
                    }

                    override fun onViewDetachedFromWindow(v: View) = Unit
                })
            }
            framePresenter = createdPresenter
            if (!resumed) createdPresenter.pause()
        }

    fun detach() {
        checkMainThread()
        attachmentObserver?.let { activity?.lifecycle?.removeObserver(it) }
        attachmentObserver = null
        visibilityUpdate?.let(mainHandler::removeCallbacks)
        visibilityUpdate = null
        synchronized(gameLock) {
            onPause()
            framePresenter?.view?.let { nativeView ->
                nativeView.setOnTouchListener(null)
                (nativeView.parent as? ViewGroup)?.removeView(nativeView)
            }
            // Never reuse a View whose Context is the previous Activity.
            framePresenter = null
            composeView?.let { overlay ->
                overlay.disposeComposition()
                (overlay.parent as? ViewGroup)?.removeView(overlay)
            }
            activity = null
            host = null
            composeView = null
            visibilityRequestInitialized = false
            appliedViewport = Viewport(0, 0)
            appliedRenderSurfaceScale = 0f
            resumeBackgroundFrameReady = false
            view.clearTouchSnapshot()
        }
    }

    fun onPause() {
        resumed = false
        framePresenter?.pause()
        view.pause()
        view.clearTouchSnapshot()
        suspendMusicPlayback()
    }

    fun onResume() {
        resumed = true
        resumeBackgroundFrameReady = false
        view.onResume()
        framePresenter?.takeIf { it.view.isVisible }?.resume()
        resumeMusicPlayback()
    }

    private fun suspendMusicPlayback() {
        (MusicManager.musicFactory as? AndroidMediaMusicFactory)?.suspendPlayback()
    }

    private fun resumeMusicPlayback() {
        (MusicManager.musicFactory as? AndroidMediaMusicFactory)?.resumePlayback()
    }

    override fun submitPointer(screenX: Float, screenY: Float, isDown: Boolean, pointerId: Int) {
        view.submitPointer(screenX, screenY, isDown, pointerId)
    }

    override fun movePointer(screenX: Float, screenY: Float) {
        view.movePointer(screenX, screenY)
    }

    override fun updateFrame(
        viewport: Viewport,
        deltaSeconds: Float,
        drainVisibleLayerBuffers: Boolean,
    ) {
        tickInputMode()
        if (loadState.asyncMapLoadInProgress || modReloadInProgress) {
            return
        }
        if (loadState.menuBackgroundActive && (!requestedGameVisible || !requestedOverlay)) {
            setGameVisible(true, viewport, uiOverlay = true)
        }
        synchronized(gameLock) {
            lastViewport = viewport
            val engine = ensureStarted(viewport)
            applyViewport(engine, viewport)
            loadPendingMap(engine)

            val presenter = framePresenter
            val androidGraphics = graphicsEngine
            if (presenter == null || androidGraphics == null || !presenter.isReady()) {
                if (pausedForResumeBackground) {
                    return
                }
                runGameLoop(engine, deltaSeconds, skipDraw = true)
                return
            }

            if (pausedForResumeBackground && resumeBackgroundFrameReady) {
                return
            }

            val frame = presenter.acquireFrame()
            if (frame == null) {
                if (pausedForResumeBackground) {
                    return
                }
                runGameLoop(engine, deltaSeconds, skipDraw = true)
                return
            }
            var submitFrame = false
            try {
                androidGraphics.beginFrame(frame.graphics, engine.screenWidth.toInt(), engine.screenHeight.toInt())
                if (pausedForResumeBackground) {
                    renderPausedBackgroundFrame(engine)
                } else {
                    runGameLoop(engine, deltaSeconds)
                }
                if (drainVisibleLayerBuffers && engine.hasLoadedLevel) {
                    TileMap.layerBufferManager.renderVisiblePendingRedrawsNow()
                }
                androidGraphics.endFrame()
                submitFrame = true
            } finally {
                if (submitFrame) {
                    frame.submit()
                } else {
                    frame.cancel()
                }
            }
            if (pausedForResumeBackground) {
                resumeBackgroundFrameReady = true
            }
        }
    }

    private fun runGameLoop(engine: GameEngine, deltaSeconds: Float, skipDraw: Boolean = false) {
        if (skipDraw) {
            engine.shouldSkipNextDraw = true
        }
        try {
            runCatching {
                engine.gameLoop(
                    deltaSeconds.toGameSpeedDelta(),
                    (deltaSeconds * 1000f).roundToInt().coerceAtLeast(0),
                )
            }.onFailure { error ->
                logger.error(error) { " game loop failed" }
            }
        } finally {
            if (skipDraw) {
                engine.shouldSkipNextDraw = false
            }
        }
    }

    private fun renderPausedBackgroundFrame(engine: GameEngine) {
        runCatching {
            (engine as GameLogic).drawWorldOnlyThreadSafe(0f)
        }.onFailure { error ->
            logger.error(error) { " paused background render failed" }
        }
    }

    override fun prepareMenuBackgroundAsync(viewport: Viewport) {
        val state = loadState
        if (state.menuBackgroundActive) {
            return
        }
        if (state.runningMapPath != null && gameEngine?.hasLoadedLevel == true) {
            return
        }
        var generation: Long? = null
        updateLoadState { current ->
            if (current.asyncMapLoadInProgress || current.menuBackgroundActive) {
                generation = null
                current
            } else {
                current.copy(
                    mapLoadGeneration = current.mapLoadGeneration + 1,
                    asyncMapLoadPath = MENU_BACKGROUND_REQUEST,
                    asyncMapLoadInProgress = true,
                    asyncMapLoadError = null,
                ).also { generation = it.mapLoadGeneration }
            }
        }
        val issuedGeneration = generation ?: return
        logger.info { "Preparing Android Canvas RW menu background asynchronously" }
        launchOnIO("${renderBackend.name.lowercase()}-menu-background-loader") {
            loadMenuBackgroundInBackground(viewport, issuedGeneration)
        }
    }

    override fun isMenuBackgroundActive(): Boolean {
        val state = loadState
        return state.menuBackgroundActive ||
                (state.asyncMapLoadInProgress && state.asyncMapLoadPath == MENU_BACKGROUND_REQUEST)
    }

    override fun adoptStartedGameFromEngine(viewport: Viewport): Boolean =
        synchronized(gameLock) {
            val engine = gameEngine ?: GameEngine.getInstance() ?: return@synchronized false
            if (engine.networkEngine?.gameHasBeenStarted != true) return@synchronized false

            lastViewport = viewport
            if (gameEngine == null) {
                gameEngine = engine
            }
            applyViewport(engine, viewport)

            // The original Android battleroom runs startGameCommon() before opening
            // InGameActivity. Android has no renderer callback equivalent to SlickGame's, so
            // complete that load here before exposing the GameView.
            BattleRoomUiBridge.setupGame()
            val activeMapPath = activeRunningMapPath(engine) ?: return@synchronized false

            updateLoadState {
                it.copy(
                    pendingMapPath = null,
                    asyncMapLoadPath = null,
                    asyncMapLoadInProgress = false,
                    asyncMapLoadError = null,
                    menuBackgroundActive = false,
                    runningMapPath = activeMapPath,
                )
            }
            engine.isStopped = false
            engine.isPaused = false
            true
        }

    override fun clearInputState() {
        view.submitPointer(0f, 0f, false, -1)
    }

    override fun loadPendingMapNow() = updateFrame(lastViewport, 0f)

    override fun setGameVisible(
        visible: Boolean,
        viewport: Viewport,
        uiOverlay: Boolean,
        pausedBackground: Boolean,
    ) {
        val presenter = framePresenter ?: return
        val view = presenter.view
        if (visibilityRequestInitialized &&
            requestedGameVisible == visible &&
            requestedOverlay == uiOverlay &&
            requestedPausedBackground == pausedBackground
        ) {
            return
        }
        visibilityRequestInitialized = true
        requestedGameVisible = visible
        requestedOverlay = uiOverlay
        requestedPausedBackground = pausedBackground
        synchronized(gameLock) {
            val engine = gameEngine
            val shouldPauseForBackground = pausedBackground &&
                engine?.hasLoadedLevel == true &&
                !engine.isMenuBackgroundMap &&
                !engine.isNetworkGameActive()
            if (pausedForResumeBackground != shouldPauseForBackground) {
                pausedForResumeBackground = shouldPauseForBackground
                resumeBackgroundFrameReady = false
            }
        }
        visibilityUpdate?.let(mainHandler::removeCallbacks)
        val update = Runnable {
            if (framePresenter !== presenter) return@Runnable
            visibilityUpdate = null
            view.visibility = if (visible) View.VISIBLE else View.GONE
            if (visible) {
                if (uiOverlay) {
                    composeView?.bringToFront()
                } else {
                    view.bringToFront()
                }
                presenter.setVisible(resumed)
            } else {
                presenter.setVisible(false)
            }
        }
        visibilityUpdate = update
        mainHandler.post(update)
    }

    private fun handleMotionEvent(event: MotionEvent) {
        // 鼠标/触控板走"逐键"路径（与桌面端 SkiaGameView 一致），
        // 触摸屏走"多指快照"路径。二者语义不同，不能混用：
        // processTouchSnapshot 会用 event.buttonState 整体覆盖按键位，
        // 而鼠标移动事件的 buttonState 为 0，会把已按下的右键立即清掉。
        if (event.isFromMouse()) {
            handleMouseEvent(event)
            return
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN,
            MotionEvent.ACTION_MOVE -> {
                view.submitTouchSnapshot(event, true)
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP -> {
                view.submitTouchSnapshot(event, false)
            }

            MotionEvent.ACTION_CANCEL -> {
                view.clearTouchSnapshot()
            }
        }
    }

    // -----------------------------------------------------------------
    // 键鼠模式（安卓平板 + 外接键盘 / 鼠标）
    //
    // 原实现只处理触摸：setOnTouchListener 之外既没有 onGenericMotionEvent，
    // 也没有任何 KeyEvent 转发，因此硬件键鼠完全进不了引擎。
    // 下面补齐"鼠标悬停 / 滚轮 / 按键"三条链路，并让 key 事件直达 GameEngine。
    // -----------------------------------------------------------------

    /** 该事件是否来自鼠标/触控板类指针设备。 */
    private fun MotionEvent.isFromMouse(): Boolean {
        val s = source
        if ((s and android.view.InputDevice.SOURCE_MOUSE) == android.view.InputDevice.SOURCE_MOUSE) {
            return true
        }
        if ((s and android.view.InputDevice.SOURCE_TOUCHPAD) ==
            android.view.InputDevice.SOURCE_TOUCHPAD
        ) {
            return true
        }
        if ((s and android.view.InputDevice.SOURCE_STYLUS) == android.view.InputDevice.SOURCE_STYLUS) {
            return false
        }
        // 部分蓝牙鼠标上报 SOURCE_TOUCHSCREEN，但有真实的按键掩码
        return buttonState != 0 ||
            actionMasked == MotionEvent.ACTION_BUTTON_PRESS ||
            actionMasked == MotionEvent.ACTION_BUTTON_RELEASE ||
            actionMasked == MotionEvent.ACTION_HOVER_MOVE ||
            actionMasked == MotionEvent.ACTION_HOVER_ENTER ||
            actionMasked == MotionEvent.ACTION_HOVER_EXIT ||
            actionMasked == MotionEvent.ACTION_SCROLL
    }

    /**
     * 鼠标事件：按"一个按键一个事件"的方式投递给引擎。
     *
     * 与桌面端 `SkiaGameView` 的模型保持一致：
     *   Press   → submitPointer(x, y, down = true,  button)
     *   Release → submitPointer(x, y, down = false, button)
     *   Move    → movePointer(x, y)      // 只更新位置，不清按键位
     *
     * 引擎侧 `GameEngine.isMouseButtonPressed(1|2|3)` 依赖
     * `MultiTouchPointerState.pointerIndices`，而该数组会被 `processEvent` 重置，
     * 因此**每次按键状态变化都必须重新下发**，且移动只能用 `movePointer`，
     * 否则右键会被随后的移动事件清掉。
     */
    private fun handleMouseEvent(event: MotionEvent) {
        val x = event.x
        val y = event.y
        // 按键识别全部交给 MouseButtonTracker（纯逻辑，已有 17 个单元测试覆盖各 ROM 行为）。
        // 这里只负责把结果翻译成引擎调用。
        val eventButtonMask = readEventButton(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN ->
                dispatch(tracker.onActionDown(event.buttonState), x, y)

            MotionEvent.ACTION_UP ->
                dispatch(tracker.onActionUp(event.buttonState), x, y)

            MotionEvent.ACTION_BUTTON_PRESS ->
                dispatch(tracker.onButtonPress(event.buttonState, eventButtonMask), x, y)

            MotionEvent.ACTION_BUTTON_RELEASE ->
                dispatch(tracker.onButtonRelease(event.buttonState, eventButtonMask), x, y)

            MotionEvent.ACTION_MOVE,
            MotionEvent.ACTION_HOVER_MOVE -> {
                view.movePointer(x, y)
                tracker.onMove(event.buttonState).forEach { dispatch(it, x, y) }
            }

            MotionEvent.ACTION_CANCEL -> {
                tracker.reset().forEach { dispatch(it, x, y) }
                view.submitPointer(x, y, false, -1)
            }

            MotionEvent.ACTION_HOVER_EXIT -> {
                tracker.reset().forEach { dispatch(it, x, y) }
            }
        }
    }

    /** 把一次按钮状态变化下发给引擎。 */
    private fun dispatch(press: MouseButtonTracker.Press, x: Float, y: Float) {
        // 澎湃OS 把一次点击报成 DOWN + BUTTON_PRESS（释放同理），
        // 状态机已标记重复项为 noOp，这里必须跳过，否则引擎会收到
        // 2 次 down + 2 次 up 以及一条误判的左键释放。
        if (press.isNoOp) return
        view.submitPointer(x, y, press.isDown, press.buttonCode)
    }

    /**
     * 读取 `MotionEvent.getButton()` —— API 33+ 提供，返回「本次事件对应的那个键」。
     *
     * 直接调用会因 minSdk 28 而需要版本判断，这里用反射做**惰性、可选**访问：
     * 低版本返回 0，由 MouseButtonTracker 用差集推导兜底。
     */
    private fun readEventButton(event: MotionEvent): Int = runCatching {
        GET_BUTTON?.invoke(event) as? Int ?: 0
    }.getOrDefault(0)

    /** 鼠标按键状态机（无 Android 依赖，可单元测试）。 */
    private val tracker = MouseButtonTracker()

    /** 每帧从游戏循环调用：同步鼠标设备数量，全部拔出时回退到触屏模式。 */
    fun tickInputMode() {
        if (!GameEngine.isMouseInputMode()) return
        // 用户选择了"仅触屏"或"始终键鼠"时以偏好为准，不跟随设备热插拔
        if (!GameEngine.allowsAutoMouseMode()) return
        val remaining = countMouseDevices()
        if (remaining == mouseDeviceCount) return
        // 插入与拔出都要同步，否则重新插回鼠标后计数会一直停在旧值
        mouseDeviceCount = remaining
        if (remaining == 0) {
            InputMode.detected = false
            logger.info { "Android mouse removed, falling back to touch mode" }
        }
    }

    /**
     * 处理鼠标类通用运动事件（悬停移动、滚轮、摇杆/滚轮轴）。
     * 返回 true 表示已消费。
     */
    fun handleGenericMotionEvent(event: MotionEvent): Boolean {
        // 只要有指针类设备在动，就说明用户在用鼠标 —— 自动进入键鼠模式。
        // isFromSource 与 (source and SOURCE_MOUSE) == SOURCE_MOUSE 等价，无需重复判断。
        if (event.isFromSource(android.view.InputDevice.SOURCE_MOUSE)) {
            enableKeyboardMouseModeIfNeeded(mouseActivity = true)
        }

        when (event.actionMasked) {
            // -------------------------------------------------------------
            // 鼠标非主键按下/松开走 GenericMotion 而不是 Touch。
            // Android 只把主键送进 onTouchEvent，右键/中键一律从这里派发。
            // 之前这里没有分支，右键事件被整体丢弃 —— 这是"右键无反应"的根因。
            // -------------------------------------------------------------
            MotionEvent.ACTION_BUTTON_PRESS -> {
                enableKeyboardMouseModeIfNeeded(mouseActivity = true)
                handleMouseEvent(event)
                return true
            }

            MotionEvent.ACTION_BUTTON_RELEASE -> {
                handleMouseEvent(event)
                return true
            }

            MotionEvent.ACTION_HOVER_MOVE,
            MotionEvent.ACTION_HOVER_ENTER -> {
                // 悬停移动：不按下也要更新指针位置，否则 tooltip / 建造预览不跟随
                view.movePointer(event.x, event.y)
                return true
            }

            MotionEvent.ACTION_HOVER_EXIT -> {
                // 光标移出视图：结束长按/悬停态，避免残留按下
                view.submitPointer(event.x, event.y, false, -1)
                return true
            }

            MotionEvent.ACTION_SCROLL -> {
                val vScroll = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                val hScroll = event.getAxisValue(MotionEvent.AXIS_HSCROLL)
                if (vScroll != 0f) {
                    // 引擎按 120 单位 = 1 格（notch）换算，这里保持同口径
                    val amount = (vScroll * WHEEL_UNITS_PER_NOTCH).roundToInt()
                    if (amount != 0) {
                        submitMouseWheelInternal(amount)
                        return true
                    }
                }
                if (hScroll != 0f) {
                    val amount = (hScroll * WHEEL_UNITS_PER_NOTCH).roundToInt()
                    if (amount != 0) {
                        submitMouseWheelInternal(amount)
                        return true
                    }
                }
                return false
            }
        }
        return false
    }

    /**
     * 转发硬件键盘按键到引擎。
     * 返回 true 表示已消费（避免系统再处理）。
     */
    fun handleKeyEvent(keyCode: Int, isDown: Boolean, repeatCount: Int): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_POWER
        ) {
            return false
        }
        enableKeyboardMouseModeIfNeeded()
        // 长按重复无需重复下发按下状态
        if (isDown && repeatCount > 0) return true
        submitKeyInternal(keyCode, isDown)
        return true
    }

    private fun submitKeyInternal(androidKeyCode: Int, isDown: Boolean) {
        val engine = gameEngine ?: return
        try {
            engine.setKeyState(androidKeyCode, isDown)
        } catch (error: Throwable) {
            logger.warn(error) { "Unable to forward key state $androidKeyCode" }
        }
    }

    private fun submitMouseWheelInternal(amount: Int) {
        val engine = gameEngine ?: return
        try {
            engine.queueMouseWheelDelta(amount)
        } catch (error: Throwable) {
            logger.warn(error) { "Unable to forward mouse wheel" }
        }
    }

    /**
     * 首次检测到键鼠后切到键鼠模式，并让 GameEngine 的交互判定放行 PC 操作逻辑。
     * 已处于键鼠模式时无操作。
     *
     * @param mouseActivity 本次调用是否由真实的 SOURCE_MOUSE 指针事件触发。
     *        只有这种情况才允许把误设的"仅触屏"偏好自动恢复。
     */
    private fun enableKeyboardMouseModeIfNeeded(mouseActivity: Boolean = false) {
        if (GameEngine.isMouseInputMode()) {
            return
        }
        if (!GameEngine.allowsAutoMouseMode()) {
            // inputPreference 被持久化成 TOUCH_ONLY 后键鼠模式永远不会启用；
            // 此刻用户确实用着真实鼠标，说明该偏好是误设/过期状态，恢复为默认 AUTO。
            if (mouseActivity && InputMode.recoverTouchOnlyForMouse()) {
                val settings = currentSettings()
                settings?.apply {
                    applyInputPreference(SettingsEngine.INPUT_PREFERENCE_AUTO)
                    save()
                }
            }
            return
        }
        // 记录"曾见过指针设备"：用于界面静态提示（快捷键字母），不会随拔出清除
        InputMode.markPointerSeen()
        InputMode.detected = true
        mouseDeviceCount = countMouseDevices()
        logger.info { "Android keyboard/mouse mode enabled" }
    }

    private fun currentSettings(): SettingsEngine? = runCatching {
        gameEngine?.settingsEngine ?: SettingsEngine.getInstance()
    }.getOrNull()

    /** 最近一次已知的鼠标设备数量，用于判断鼠标是否被拔出。 */
    private var mouseDeviceCount = 0

    /**
     * 统计当前接入的鼠标类设备数量。
     * 使用全限定名，避免与 java.util.InputDevice 之类的同名符号冲突。
     */
    private fun countMouseDevices(): Int {
        var count = 0
        for (id in android.view.InputDevice.getDeviceIds()) {
            val device = android.view.InputDevice.getDevice(id) ?: continue
            val sources = device.sources
            val isMouse = (sources and android.view.InputDevice.SOURCE_MOUSE) ==
                android.view.InputDevice.SOURCE_MOUSE
            if (isMouse) count++
        }
        return count
    }

    override fun ensureStarted(viewport: Viewport): GameEngine {
        gameEngine?.let { return it }
        val androidGraphics = graphicsEngine
            ?: throw IllegalStateException("Android Canvas session is not attached")
        val width = viewport.width
        val height = viewport.height
        GameEngine.screenSize = Point(width, height)
        GameEngine.graphicsEngine = androidGraphics
        GameEngine.externalGameLoopDriver = true
        val engine = GameEngine.createGameEngine(null)
        engine.renderGraphicsEngine = androidGraphics
        engine.colorizeLogMessage(view, false)
        view.onResume()
        gameEngine = engine
        return engine
    }

    override fun applyViewport(engine: GameEngine, viewport: Viewport) {
        val physicalWidth = viewport.width
        val physicalHeight = viewport.height
        val doubleScale = engine.settingsEngine.renderDoubleScale
        val renderSurfaceScale = if (doubleScale) 2f else 1f
        val logicalWidth = if (doubleScale) (physicalWidth / 2).coerceAtLeast(1) else physicalWidth
        val logicalHeight = if (doubleScale) (physicalHeight / 2).coerceAtLeast(1) else physicalHeight
        if (appliedViewport.width == physicalWidth &&
            appliedViewport.height == physicalHeight &&
            appliedRenderSurfaceScale == renderSurfaceScale
        ) {
            return
        }
        engine.updateWindowResolution(logicalWidth, logicalHeight, renderSurfaceScale)
        graphicsEngine?.a(logicalWidth, logicalHeight)
        view.onSizeChanged()
        appliedViewport = Viewport(physicalWidth, physicalHeight)
        appliedRenderSurfaceScale = renderSurfaceScale
    }

    private fun loadMenuBackgroundInBackground(requestedViewport: Viewport, generation: Long) {
        val startedAt = System.nanoTime()
        var loadedCurrentRequest = false
        runCatching {
            synchronized(gameLock) {
                if (generation != loadState.mapLoadGeneration) {
                    return@synchronized
                }
                val viewport = requestedViewport.takeIf { it.width > 0 && it.height > 0 }
                    ?: defaultPreloadViewport
                lastViewport = viewport
                val engine = ensureStarted(viewport)
                applyViewport(engine, viewport)
                engine.isStopped = true
                engine.isPaused = true
                engine.loadMenuBackground()
                if (!engine.hasLoadedLevel || !engine.isMenuBackgroundMap) {
                    error("RW menu background map did not load")
                }
                engine.targetZoom *= MENU_BACKGROUND_ZOOM_MULTIPLIER
                engine.zoom = engine.targetZoom * engine.densityZoomScale
                engine.updateWindowResolution(
                    engine.screenWidth.toInt(),
                    engine.screenHeight.toInt(),
                    engine.renderSurfaceScale,
                )
                val currentMapPath = engine.currentMapPath
                updateLoadState { current ->
                    if (current.mapLoadGeneration == generation) {
                        current.copy(runningMapPath = currentMapPath, menuBackgroundActive = true)
                            .also { loadedCurrentRequest = true }
                    } else {
                        current
                    }
                }
            }
            if (loadedCurrentRequest) {
                logger.info {
                    "Prepared Android Canvas RW menu background: ${loadState.runningMapPath ?: "<unknown>"} " +
                            "(${elapsedMs(startedAt)}ms)"
                }
            } else {
                logger.info { "Discarded stale Android Canvas RW menu background preparation" }
            }
        }.onFailure { error ->
            if (loadState.mapLoadGeneration == generation) {
                updateLoadState { current ->
                    if (current.mapLoadGeneration == generation) {
                        current.copy(menuBackgroundActive = false, asyncMapLoadError = error)
                    } else {
                        current
                    }
                }
                logger.error(error) { "Android Canvas RW menu background load failed" }
            }
        }.also {
            updateLoadState { current ->
                if (current.mapLoadGeneration == generation) {
                    current.copy(asyncMapLoadInProgress = false, asyncMapLoadPath = null)
                } else {
                    current
                }
            }
        }
    }

    private class AndroidCoreGameView(
        private val menuController: InGameMenuController,
    ) : CoreGameView {
        private val pointerState = MultiTouchPointerState()
        private val pointerXs = FloatArray(MAX_TOUCH_POINTERS)
        private val pointerYs = FloatArray(MAX_TOUCH_POINTERS)
        private var surfaceActive = true
        private var rendering = true

        override fun pause() {
            surfaceActive = false
        }

        override fun isActive(): Boolean = surfaceActive

        override fun isContinuousRendering(): Boolean = true

        override fun isRendering(): Boolean = rendering

        override fun getInGameMenuController(): InGameMenuController = menuController

        override fun onResume() {
            surfaceActive = true
            rendering = true
        }

        override fun getSettings(): MultiTouchPointerState = pointerState

        fun submitPointer(screenX: Float, screenY: Float, isDown: Boolean, pointerId: Int) {
            pointerState.processEvent(screenX, screenY, isDown, pointerId)
        }

        fun submitTouchSnapshot(event: MotionEvent, isDown: Boolean) {
            val count = minOf(event.pointerCount, MAX_TOUCH_POINTERS)
            for (index in 0 until count) {
                pointerXs[index] = event.getX(index)
                pointerYs[index] = event.getY(index)
            }
            // event.buttonState 是位掩码（左=1/右=2/中=4），引擎期望按钮编号（1/2/3）。
            // MultiTouchPointerState 内部已做位掩码 -> 按钮编号的拆分，这里原样传递即可。
            pointerState.processTouchSnapshot(
                pointerXs,
                pointerYs,
                count,
                isDown,
                event.buttonState,
            )
        }

        fun clearTouchSnapshot() {
            pointerState.processTouchSnapshot(pointerXs, pointerYs, 0, false, 0)
        }

        fun movePointer(screenX: Float, screenY: Float) {
            pointerState.setStart(screenX, screenY)
        }

        override fun onSizeChanged() = Unit

        override fun stopRender() {
            rendering = false
        }

        private companion object {
            const val MAX_TOUCH_POINTERS = 10
        }
    }

    private companion object {
        const val MENU_BACKGROUND_REQUEST = "<menu-background>"
        const val MENU_BACKGROUND_ZOOM_MULTIPLIER = 2f

        /** 引擎中 120 单位 = 滚轮一格（notch），与桌面端 OverlayGameInputSink 保持一致。 */
        const val WHEEL_UNITS_PER_NOTCH = 120f

        /**
         * `MotionEvent.getButton()` 的反射句柄（API 33+）。
         * 低版本为 null，调用方自动回退到差集推导。
         */
        private val GET_BUTTON: java.lang.reflect.Method? = runCatching {
            MotionEvent::class.java.getMethod("getButton")
        }.getOrNull()
    }
}
