package io.github.rwx.input

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * [MultiTouchPointerState] 的按钮槽位 / 坐标槽位一致性测试。
 *
 * 回归背景（真机实测「左键选中、框选、右键单击、双击全部失效」的根因）：
 * 键鼠模式改造后把按钮编号写进 pointerIndices[按钮编号]，
 * 但坐标仍只写 x[0]/y[0]。引擎用
 *
 *   slot = GameEngine.findTouchPointerIndex(buttonCode)
 *   x = GameEngine.getTouchX(slot)
 *
 * 取坐标，于是拿到构造默认值 40.0f，点选/框选/右键指令全部落在错误位置。
 * 这里固化「槽位编号与坐标数组下标必须同步」这一约束。
 */
class MultiTouchPointerStateTest {

    private val originalPreference = InputMode.preference
    private val originalDetected = InputMode.detected

    @BeforeTest
    fun setUp() {
        clearPointerIndices()
        InputMode.apply(InputMode.Preference.MOUSE_ALWAYS)
    }

    @AfterTest
    fun tearDown() {
        clearPointerIndices()
        InputMode.apply(originalPreference)
        InputMode.detected = originalDetected
    }

    private fun clearPointerIndices() {
        for (i in MultiTouchController.pointerIndices.indices) {
            MultiTouchController.pointerIndices[i] = -1
        }
    }

    private fun indices() = MultiTouchController.pointerIndices

    // ---------------------------------------------------------------
    // 按下：槽位与坐标必须同时写入
    // ---------------------------------------------------------------

    @Test
    fun `press writes button code and coordinates into the same slot`() {
        val state = MultiTouchPointerState()
        state.processEvent(320f, 480f, true, 1)

        assertEquals(1, indices()[1], "左键应占用槽位 1")
        assertEquals(1, indices()[0], "槽位 0 应镜像当前主键")
        assertEquals(320f, state.getX()[1], "槽位 1 的 X 必须是本次事件坐标")
        assertEquals(480f, state.getY()[1], "槽位 1 的 Y 必须是本次事件坐标")
        assertEquals(320f, state.getX()[0])
        assertEquals(480f, state.getY()[0])
    }

    @Test
    fun `right button uses slot 2 with matching coordinates`() {
        val state = MultiTouchPointerState()
        state.processEvent(900f, 700f, true, 2)

        assertEquals(2, indices()[2])
        assertEquals(2, indices()[0])
        assertEquals(900f, state.getX()[2], "右键槽位坐标不能停在默认 40")
        assertEquals(700f, state.getY()[2])
    }

    // ---------------------------------------------------------------
    // 移动：激活槽位的坐标必须跟随指针
    // ---------------------------------------------------------------

    @Test
    fun `move updates active button slot coordinates`() {
        val state = MultiTouchPointerState()
        state.processEvent(100f, 100f, true, 1)
        state.setStart(640f, 360f)

        assertEquals(640f, state.getX()[1], "拖动时框选终点必须跟随鼠标")
        assertEquals(360f, state.getY()[1])
        assertEquals(640f, state.getX()[0])
        assertEquals(360f, state.getY()[0])
    }

    @Test
    fun `move only updates slots that are actually held`() {
        val state = MultiTouchPointerState()
        state.processEvent(100f, 100f, true, 1)
        state.setStart(640f, 360f)
        // 槽位 2 未按下，不应被移动事件写入
        assertEquals(40f, state.getY()[2], "未按下槽位必须保持初始值")
    }

    // ---------------------------------------------------------------
    // 释放时序：反编译基线的「延迟一帧清除」语义
    //
    // 引擎每帧顺序：updateInput → handleTouchGestures(指令判定) → 帧末 updateState。
    // isTouchDown() 读 wasDown，所以指令判定发生在「松开后的下一帧」
    // （isSelectionBoxActive=true）。那一帧必须还能用
    // isMouseButtonPressed(code) 读到本次释放的键，才能算出 z3/z4。
    //
    // 回归背景：11.7 曾在 processEvent 松开时立即清空槽位，导致判定帧
    // z3/z4 恒 false —— 右键单击、左键点选、双击全失效（框选走拖拽路径不受影响）。
    // ---------------------------------------------------------------

    @Test
    fun `right release keeps button code through the order-decision frame`() {
        val state = MultiTouchPointerState()
        state.processEvent(100f, 100f, true, 2)
        state.updateState()                        // 按下帧末

        state.processEvent(120f, 130f, false, 2)  // 松开帧
        assertEquals(2, indices()[2], "松开帧必须保留按键编号")
        assertEquals(2, indices()[0], "释放时把按钮编号镜像到槽位 0")
        assertTrue(containsCode(2), "松开帧 GameUI 已可判定 z4")
        state.updateState()                        // 松开帧末：previousWasDown=true，不清

        assertEquals(2, indices()[2], "判定帧（松开后一帧）仍须读到释放的右键")
        assertTrue(containsCode(2), "z4 在这一帧被读到，右键下令才会触发")
        state.updateState()                        // 判定帧末：真正清除

        assertFalse(containsCode(2), "判定帧之后必须清除，否则引擎认为一直按着")
        assertEquals(-1, indices()[0])
        assertEquals(-1, indices()[2])
    }

    @Test
    fun `primary release keeps code for click selection and double click`() {
        val state = MultiTouchPointerState()
        state.processEvent(100f, 100f, true, 1)
        state.updateState()
        state.processEvent(100f, 100f, false, 1)
        assertTrue(containsCode(1), "z3 需要左键编号：点选与双击的前提")
        state.updateState()
        assertTrue(containsCode(1), "判定帧仍可读到左键")
        state.updateState()
        assertFalse(containsCode(1))
        assertEquals(-1, indices()[0])
        assertEquals(-1, indices()[1])
    }

    @Test
    fun `delayed clear removes only released button and keeps others held`() {
        val state = MultiTouchPointerState()
        state.processEvent(100f, 100f, true, 1)   // 左键按住
        state.updateState()
        state.processEvent(200f, 250f, true, 2)   // + 右键点击
        state.updateState()
        state.processEvent(200f, 250f, false, 2)  // 右键松开
        state.updateState()                        // 松开帧末
        state.updateState()                        // 判定帧末 → 清

        assertEquals(1, indices()[1], "仍按着的左键不能被误清")
        assertEquals(-1, indices()[2], "释放的右键槽位已清")
        assertEquals(1, indices()[0], "主键镜像回落到仍按着的左键")
    }

    @Test
    fun `explicit release-all clears immediately without waiting`() {
        val state = MultiTouchPointerState()
        state.processEvent(100f, 100f, true, 2)
        state.updateState()
        // ACTION_CANCEL / ACTION_HOVER_EXIT / clearInputState
        state.processEvent(100f, 100f, false, -1)
        assertFalse(containsCode(2), "显式释放全部必须立即清空")
        assertEquals(-1, indices()[0])
        state.updateState()
        assertFalse(containsCode(2))
    }

    private fun containsCode(code: Int) = indices().any { it == code }

    // ---------------------------------------------------------------
    // 最小干扰：纯触屏用户保持基线语义
    // ---------------------------------------------------------------

    @Test
    fun `touch mode keeps baseline semantics`() {
        InputMode.apply(InputMode.Preference.TOUCH_ONLY)
        val state = MultiTouchPointerState()
        state.processEvent(320f, 480f, true, 1)

        assertEquals(1, indices()[0], "非键鼠模式只在槽位 0 记按钮编号")
        assertEquals(-1, indices()[1])
        assertEquals(40f, state.getY()[1], "触屏路径不应改动其它槽位坐标")
    }
}
