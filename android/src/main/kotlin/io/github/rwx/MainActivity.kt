package io.github.rwx

import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.hardware.input.InputManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.view.*
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.lifecycleScope
import io.github.rwx.app.*
import io.github.rwx.di.selectedAndroidRenderBackend
import io.github.rwx.p2p.P2PLobbyService
import io.github.rwx.session.GameSession
import io.github.rwx.settings.KEY_ANDROID_OPENGL_RENDERER
import io.github.rwx.ui.AndroidComposeOverlay
import io.github.rwx.ui.AppScreen
import io.github.rwx.ui.AppUiState
import io.github.rwx.ui.model.LoadingUiState
import io.github.rwx.ui.platform.createAndroidComposeHost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.get
import org.koin.core.component.KoinComponent
import java.io.File
import java.util.*

class MainActivity : ComponentActivity(), PlatformFilePickerHost, KoinComponent {

    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    private var frameScheduler: AndroidFrameScheduler? = null
    private var appSession: AppSession? = null
    private var composeView: ComposeView? = null
    private var composeOverlay: AndroidComposeOverlay? = null
    private var nativeGameSession: AndroidGameSession? = null
    private var rendererPreferenceListener: SharedPreferences.OnSharedPreferenceChangeListener? = null
    private var pendingStoragePickerResult: ((ExternalStorageSelection?) -> Unit)? = null
    private var pendingFilePickerResult: ((PlatformFileSelection?) -> Unit)? = null
    private var applicationExitRequested: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bridge = get<PlatformBridge>()
        bridge.filePickerHost = this
        val selectedGameSession = get<GameSession>()
        val gameSession = requireNotNull(selectedGameSession as? AndroidGameSession) {
            "Android requires a native game session"
        }
        nativeGameSession = gameSession
        observeNativeRendererPreference()
        val root = FrameLayout(this)
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            visibility = View.GONE
        }
        composeOverlay = AndroidComposeOverlay(
            initialState = AppUiState(composeEnabled = true, loading = LoadingUiState()),
            hostFactory = { onDispose -> createAndroidComposeHost(composeView, onDispose) },
        )
        gameSession.attach(this, root, composeView)
        this.composeView = composeView
        setContentView(root)
        enterImmersiveMode()

        val scheduler = AndroidFrameScheduler(lifecycle)
        frameScheduler = scheduler
        val session = installApp(
            viewportProvider = gameSession::viewport,
            scheduler = scheduler,
            // updateFrame records and submits directly to the native Canvas/OpenGL presenter.
            presenter = GameFramePresenter { },
            options = AppOptions(isDesktop = false),
            onQuit = ::exitApplication,
        )
        appSession = session
        composeOverlay?.attach(session)
        // 延后提示：onCreate 阶段 Compose 覆盖层尚未就绪，此时写入的对话框状态
        // 会被随后加载的初始界面状态覆盖，用户看不到。这里等主菜单稳定后再弹。
        scheduleKeyboardMouseModePrompt(session)
        launchOnIO(exceptionHandler = { _, error ->
            logger.warn(error) { "Unable to prewarm RWX P2P during startup" }
        }) {
            P2PLobbyService.getInstance().startIfNeeded()
        }
    }

    /**
     * 平板 + 外接键鼠时，主动询问是否开启"电脑模式键鼠操作"。
     *
     * 只在首次提示（用户接受或拒绝后都不再打扰），
     * 并且要求屏幕达到平板尺寸，避免在小屏手机上误触发。
     */
    private fun maybePromptKeyboardMouseMode(session: AppSession) {
        val prefs = getSharedPreferences(PREFERENCE_NAME, MODE_PRIVATE)
        val alreadyShown = prefs.getBoolean(KEY_KEYBOARD_MOUSE_PROMPT_SHOWN, false)
        if (!KeyboardMouseSupport.shouldPrompt(this, alreadyShown)) return

        prefs.edit().putBoolean(KEY_KEYBOARD_MOUSE_PROMPT_SHOWN, true).apply()
        session.showKeyboardMouseModePrompt()
    }

    /**
     * 轮询等待界面进入可交互状态后再弹提示。
     *
     * 直接用 post() 仍可能与初始 Loading 状态的写入竞争，导致对话框被覆盖。
     * 这里等待 `screen` 不再是 Loading（即主菜单/对局已稳定）再提示。
     */
    private fun scheduleKeyboardMouseModePrompt(session: AppSession, attempt: Int = 0) {
        if (isFinishing || applicationExitRequested) return
        val state = session.uiState.value
        val settled = state.screen != AppScreen.Loading && state.dialog == null
        if (settled) {
            maybePromptKeyboardMouseMode(session)
            return
        }
        if (attempt > PROMPT_MAX_ATTEMPTS) return
        mainHandler.postDelayed(
            { scheduleKeyboardMouseModePrompt(session, attempt + 1) },
            PROMPT_POLL_INTERVAL_MS,
        )
    }

    private fun exitApplication() {
        runOnUiThread {
            if (applicationExitRequested) return@runOnUiThread
            applicationExitRequested = true
            finishAndRemoveTask()
        }
    }

    /**
     * 硬件键盘转发入口。
     *
     * 原实现只拦了返回键，其余按键一律交给系统 —— 游戏内的快捷键（A/S/G/P、
     * Ctrl+数字编组、Space 取消选择等）因此全部失效。这里把按键状态直接下发给引擎。
     *
     * 注意：**只有在对局进行中、且没有模态 UI 抢焦点时才转发**。
     * 否则会把 Compose 对话框（聊天、密码、房间名等）里的打字一并吞掉。
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val session = nativeGameSession
        if (session != null && shouldForwardKeysToGame()) {
            val handled = when (event.action) {
                KeyEvent.ACTION_DOWN -> session.handleKeyEvent(
                    event.keyCode, true, event.repeatCount
                )
                KeyEvent.ACTION_UP -> session.handleKeyEvent(
                    event.keyCode, false, 0
                )
                else -> false
            }
            if (handled) return true
        }
        return super.dispatchKeyEvent(event)
    }

    /**
     * 兜底拦截：`dispatchKeyEvent` 在部分输入法/Compose 场景下可能先被内层消费。
     * 这里再拦一层，确保对局中的按键一定到达引擎。
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            appSession?.navigateBack() ?: return super.onKeyDown(keyCode, event)
            return true
        }
        val session = nativeGameSession
        if (session != null && shouldForwardKeysToGame()) {
            if (session.handleKeyEvent(keyCode, true, event.repeatCount)) return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        val session = nativeGameSession
        if (session != null && shouldForwardKeysToGame()) {
            if (session.handleKeyEvent(keyCode, false, 0)) return true
        }
        return super.onKeyUp(keyCode, event)
    }

    /**
     * 当前是否应把硬件按键转发给游戏引擎。
     *
     * 判据（刻意保持简单，不复用 AppUiState 的转发属性）：
     *   · 必须处于对局中（screen == InGame）
     *   · 且没有模态对话框 / 加载框抢占输入
     *
     * 不能用 `forwardsInputToGame` / `canInteractWithScreen`：这两个属性要求
     * `showComposeOverlay` 为真，而正常对局（无 modHud、无 dialog）时该值为 false，
     * 会导致按键永远不被转发 —— 这正是早期版本快捷键失效的原因。
     */
    private fun shouldForwardKeysToGame(): Boolean {
        val state = appSession?.uiState?.value ?: return false
        if (state.screen != AppScreen.InGame) return false
        if (state.dialog != null || state.loadingDialog != null) return false
        if (state.legacyOverlayVisible) return false
        // 暂停菜单/设置等覆盖层打开时，按键应交由 UI 处理
        return state.pauseMenuItems.isEmpty()
    }

    override fun onResume() {
        super.onResume()
        enterImmersiveMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveMode()
        }
    }

    override fun onDestroy() {
        val terminateProcess = applicationExitRequested
        frameScheduler?.close()
        frameScheduler = null
        val bridge = get<PlatformBridge>()
        if (bridge.filePickerHost === this) bridge.filePickerHost = null
        pendingStoragePickerResult?.invoke(null)
        pendingStoragePickerResult = null
        pendingFilePickerResult?.invoke(null)
        pendingFilePickerResult = null
        composeOverlay?.dispose()
        composeOverlay = null
        composeView = null
        appSession?.close()
        appSession = null
        nativeGameSession?.detach()
        rendererPreferenceListener?.let { listener ->
            getSharedPreferences(PREFERENCE_NAME, MODE_PRIVATE)
                .unregisterOnSharedPreferenceChangeListener(listener)
        }
        rendererPreferenceListener = null
        nativeGameSession = null
        super.onDestroy()
        if (terminateProcess) {
            Process.killProcess(Process.myPid())
        }
    }

    private fun observeNativeRendererPreference() {
        if (nativeGameSession == null) return
        val preferences = getSharedPreferences(PREFERENCE_NAME, MODE_PRIVATE)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key != KEY_ANDROID_OPENGL_RENDERER) return@OnSharedPreferenceChangeListener
            val backend = selectedAndroidRenderBackend(
                useOpenGlPreference = prefs.getBoolean(KEY_ANDROID_OPENGL_RENDERER, false),
                incompleteLoadAttempts = prefs.getInt("numIncompleteLoadAttempts", 0),
                loadsSinceNormalExit = prefs.getInt("numLoadsSinceRunningGameOrNormalExit", 0),
            )
            runOnUiThread {
                nativeGameSession?.switchRenderBackend(backend)
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        rendererPreferenceListener = listener
    }

    override fun requestExternalStorage(onResult: (ExternalStorageSelection?) -> Unit) {
        runOnUiThread {
            pendingStoragePickerResult?.invoke(null)
            pendingStoragePickerResult = onResult
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                            Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
                )
            }
            startActivityForResult(intent, EXTERNAL_STORAGE_TREE_REQUEST_CODE)
        }
    }

    override fun openFilePicker(
        title: String,
        allowedExtensions: Set<String>,
        allowDirectories: Boolean,
        onResult: (PlatformFileSelection?) -> Unit,
    ) {
        runOnUiThread {
            pendingFilePickerResult?.invoke(null)
            pendingFilePickerResult = onResult
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivityForResult(Intent.createChooser(intent, title), FILE_PICKER_REQUEST_CODE)
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            EXTERNAL_STORAGE_TREE_REQUEST_CODE -> {
                val callback = pendingStoragePickerResult ?: return
                pendingStoragePickerResult = null
                val uri = data?.data?.takeIf { resultCode == RESULT_OK }
                val selection = uri?.let(::persistExternalStorageSelection)
                callback(selection)
            }

            FILE_PICKER_REQUEST_CODE -> {
                val callback = pendingFilePickerResult ?: return
                pendingFilePickerResult = null
                val uri = data?.data?.takeIf { resultCode == RESULT_OK }
                lifecycleScope.launch {
                    val selection = uri?.let {
                        withContext(Dispatchers.IO) { stageSelectedFile(it) }
                    }
                    callback(selection)
                }
            }
        }
    }

    private fun persistExternalStorageSelection(uri: Uri): ExternalStorageSelection? = runCatching {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
        )
        ExternalStorageSelection(
            uri = uri.toString(),
            displayPath = DocumentsContract.getTreeDocumentId(uri),
        )
    }.getOrNull()

    private fun stageSelectedFile(uri: Uri): PlatformFileSelection? {
        var stagingDirectory: File? = null
        return runCatching {
            val displayPath = documentDisplayName(uri) ?: "selected-file"
            val safeName = File(displayPath).name
                .takeIf { it.isNotBlank() && it != "." && it != ".." }
                ?: "selected-file"
            val cacheRoot = File(cacheDir, FILE_PICKER_CACHE_DIRECTORY).apply {
                check(isDirectory || mkdirs()) { "Unable to create file picker cache" }
            }
            val selectionDirectory = File(cacheRoot, UUID.randomUUID().toString()).apply {
                check(mkdirs()) { "Unable to create selection cache" }
            }
            stagingDirectory = selectionDirectory
            val selectedFile = File(selectionDirectory, safeName)
            contentResolver.openInputStream(uri)?.buffered().use { input ->
                checkNotNull(input) { "Unable to open selected file" }
                selectedFile.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            PlatformFileSelection(
                path = selectedFile.absolutePath,
                displayPath = displayPath,
                release = { selectionDirectory.deleteRecursively() },
            )
        }.onFailure {
            stagingDirectory?.deleteRecursively()
        }.getOrNull()
    }

    private fun documentDisplayName(uri: Uri): String? =
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val displayNameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (displayNameColumn >= 0 && cursor.moveToFirst()) cursor.getString(displayNameColumn) else null
        }

    private fun enterImmersiveMode() {
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.decorView.windowInsetsController?.apply {
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }
}

private const val EXTERNAL_STORAGE_TREE_REQUEST_CODE: Int = 9124
private const val FILE_PICKER_REQUEST_CODE: Int = 9125
private const val FILE_PICKER_CACHE_DIRECTORY: String = "file-picker"
/** 是否已经向用户展示过"开启键鼠模式"的提示，避免重复打扰。 */
private const val KEY_KEYBOARD_MOUSE_PROMPT_SHOWN: String = "keyboardMousePromptShown"
/** 等待界面稳定的轮询间隔。 */
private const val PROMPT_POLL_INTERVAL_MS: Long = 400L
/** 最多轮询次数（约 20 秒），超时则放弃提示。 */
private const val PROMPT_MAX_ATTEMPTS: Int = 50
