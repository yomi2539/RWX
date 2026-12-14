package io.github.rwx.input

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * [MouseButtonTracker] 的单元测试。
 *
 * 覆盖要点：不同 Android ROM 在鼠标事件里 `buttonState` 的三种真实行为
 *   1. 标准行为：PRESS 时 buttonState 已含新键
 *   2. 滞后行为：PRESS 时 buttonState 仍是按下前的值
 *   3. 复用行为：右键报成 ACTION_DOWN 且 buttonState 带 SECONDARY
 *
 * 这些场景来自对 Android 文档与厂商实现的推断，把它们固化成测试，
 * 后续改动若破坏任一场景会立刻失败。
 */
class MouseButtonTrackerTest {

    private val primary = MouseButtonTracker.ButtonMask.PRIMARY      // 1
    private val secondary = MouseButtonTracker.ButtonMask.SECONDARY  // 2
    private val tertiary = MouseButtonTracker.ButtonMask.TERTIARY    // 4

    // ---------------------------------------------------------------
    // 位掩码 ↔ 按钮编号
    // ---------------------------------------------------------------

    @Test
    fun `mask maps to engine button code`() {
        val t = MouseButtonTracker()
        assertEquals(MouseButtonTracker.ButtonCode.PRIMARY, t.maskToCode(primary))
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, t.maskToCode(secondary))
        assertEquals(MouseButtonTracker.ButtonCode.TERTIARY, t.maskToCode(tertiary))
        assertNull(t.maskToCode(0))
    }

    @Test
    fun `combined mask prefers primary`() {
        // 左+右同时按住时取左键（与原引擎 findTouchPointerIndex 的遍历顺序一致）
        val t = MouseButtonTracker()
        assertEquals(MouseButtonTracker.ButtonCode.PRIMARY, t.maskToCode(primary or secondary))
    }

    // ---------------------------------------------------------------
    // 场景 1：标准 ROM —— PRESS 时 buttonState 已含新键
    // ---------------------------------------------------------------

    @Test
    fun `right press reports secondary when state already updated`() {
        val t = MouseButtonTracker()
        val press = t.onButtonPress(buttonState = secondary)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, press.buttonCode)
        assertTrue(press.isDown)
        assertTrue(t.hasAnyButtonDown())
    }

    @Test
    fun `right release reports secondary when state already cleared`() {
        val t = MouseButtonTracker()
        t.onButtonPress(buttonState = secondary)
        // 释放事件里 buttonState 已经不含右键
        val release = t.onButtonRelease(buttonState = 0)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, release.buttonCode)
        assertFalse(release.isDown)
        assertFalse(t.hasAnyButtonDown())
    }

    // ---------------------------------------------------------------
    // 场景 2：滞后 ROM —— PRESS 时 buttonState 仍是旧值（蓝牙鼠标常见）
    // ---------------------------------------------------------------

    @Test
    fun `right press still detected when state lags behind`() {
        val t = MouseButtonTracker()
        // 关键：PRESS 事件的 buttonState 仍为 0（还没算上新键）
        val press = t.onButtonPress(buttonState = 0, eventButtonMask = secondary)
        assertEquals(
            MouseButtonTracker.ButtonCode.SECONDARY, press.buttonCode,
            "滞后 ROM 下必须靠 getButton() 识别出右键，否则会被误判成左键"
        )
    }

    @Test
    fun `press uses diff when both lag and no getButton`() {
        val t = MouseButtonTracker()
        // 先左键按下
        t.onActionDown(buttonState = primary)
        // 右键 PRESS：buttonState 变成 左|右，差集可识别出右键
        val press = t.onButtonPress(buttonState = primary or secondary, eventButtonMask = 0)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, press.buttonCode)
    }

    // ---------------------------------------------------------------
    // 场景 3：澎湃OS 风格 —— 右键复用 ACTION_DOWN 且带 SECONDARY 位
    // ---------------------------------------------------------------

    @Test
    fun `action down with secondary bit reports right button`() {
        val t = MouseButtonTracker()
        val down = t.onActionDown(buttonState = secondary)
        assertEquals(
            MouseButtonTracker.ButtonCode.SECONDARY, down.buttonCode,
            "不能把带 SECONDARY 位的 ACTION_DOWN 无条件当左键"
        )
    }

    @Test
    fun `action down without bits falls back to primary`() {
        val t = MouseButtonTracker()
        val down = t.onActionDown(buttonState = 0)
        assertEquals(MouseButtonTracker.ButtonCode.PRIMARY, down.buttonCode)
    }

    @Test
    fun `action up after right down releases right`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = secondary)
        val up = t.onActionUp(buttonState = 0)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, up.buttonCode)
    }

    // ---------------------------------------------------------------
    // 组合操作：左键按住 + 右键点击
    // ---------------------------------------------------------------

    @Test
    fun `left hold then right click keeps both buttons`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)
        assertEquals(primary, t.lastButtonState)

        // 按住左键时右键点击
        t.onButtonPress(buttonState = primary or secondary)
        assertTrue(t.lastButtonState and secondary != 0, "右键应被记录")
        assertTrue(t.lastButtonState and primary != 0, "左键不应丢失")

        // 右键松开，左键应仍在
        t.onButtonRelease(buttonState = primary)
        assertTrue(t.lastButtonState and primary != 0, "松开右键不能影响左键")
        assertTrue(t.lastButtonState and secondary == 0)
    }

    @Test
    fun `move syncs newly pressed and released buttons`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)

        // 移动事件里 buttonState 变为 左|右 —— 应上报右键按下
        val changes = t.onMove(primary or secondary)
        assertEquals(1, changes.size)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, changes[0].buttonCode)
        assertTrue(changes[0].isDown)

        // 再移动到只有左键 —— 应上报右键松开
        val changes2 = t.onMove(primary)
        assertEquals(1, changes2.size)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, changes2[0].buttonCode)
        assertFalse(changes2[0].isDown)
    }

    @Test
    fun `move without change reports nothing`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)
        assertTrue(t.onMove(primary).isEmpty())
    }

    // ---------------------------------------------------------------
    // 中键
    // ---------------------------------------------------------------

    @Test
    fun `middle button maps to tertiary code`() {
        val t = MouseButtonTracker()
        val press = t.onButtonPress(buttonState = tertiary)
        assertEquals(MouseButtonTracker.ButtonCode.TERTIARY, press.buttonCode)
    }

    // ---------------------------------------------------------------
    // 复位
    // ---------------------------------------------------------------

    @Test
    fun `reset releases all held buttons`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)
        t.onButtonPress(buttonState = primary or secondary)
        val released = t.reset()
        assertEquals(2, released.size)
        assertTrue(released.all { !it.isDown })
        assertFalse(t.hasAnyButtonDown())
    }

    @Test
    fun `reset on clean state releases nothing`() {
        val t = MouseButtonTracker()
        assertTrue(t.reset().isEmpty())
    }

    // ---------------------------------------------------------------
    // 释放后状态一致性（防止"按键卡住"）
    // ---------------------------------------------------------------

    @Test
    fun `repeated press release cycles leave clean state`() {
        val t = MouseButtonTracker()
        repeat(5) {
            t.onButtonPress(buttonState = secondary)
            t.onButtonRelease(buttonState = 0)
        }
        assertFalse(t.hasAnyButtonDown(), "反复按放后不应残留按下状态")
    }

    @Test
    fun `release without prior press does not corrupt state`() {
        val t = MouseButtonTracker()
        // 从未按过就收到释放：不应抛异常，也不应留下按下状态
        t.onButtonRelease(buttonState = 0)
        assertFalse(t.hasAnyButtonDown())
    }

    // ---------------------------------------------------------------
    // 回归：多键并存时单键松开必须能归零
    //
    // 真实故障：曾把 isDown 写成 `z || hasAnyButtonDown()`，
    // 右键松开时因左键槽位残留而保持 true，
    // 导致 isTouchDown() 永不结束 —— 表现为双击才能建造、右键拖不动视角。
    // ---------------------------------------------------------------

    @Test
    fun `releasing right while left held still reports release for right`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)
        t.onButtonPress(buttonState = primary or secondary)

        val release = t.onButtonRelease(buttonState = primary)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, release.buttonCode)
        assertFalse(release.isDown)
        // 左键仍在按住，这是正确的：状态机不应因一个键松开就全部归零
        assertTrue(t.lastButtonState and primary != 0)
    }

    @Test
    fun `state reaches zero once every button is released`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)
        t.onButtonPress(buttonState = primary or secondary)
        t.onButtonRelease(buttonState = primary)
        // 真机释放走 BUTTON_RELEASE（ACTION_UP 是同一次松开的双路径冗余，
        // 会被状态机吞掉），因此用 BUTTON_RELEASE 释放最后一个键才符合实际。
        t.onButtonRelease(buttonState = 0)
        assertFalse(
            t.hasAnyButtonDown(),
            "所有键都松开后必须回到零状态，否则引擎会认为鼠标一直按着"
        )
    }

    // ---------------------------------------------------------------
    // 回归：澎湃OS 双路径去重（来自 2026-12-14 真机 DEVLOG 回放）
    //
    // 真机每次点击/释放都成对上报：
    //   按下  ACTION_DOWN(bs=2) + ACTION_BUTTON_PRESS(bs=2)
    //   释放  ACTION_BUTTON_RELEASE(bs=0) + ACTION_UP(bs=0)
    // 首轮日志回放统计出 83 次重复同向下发、42 次误判的左键释放。
    // 去重后引擎应当只收到 1 次 down + 1 次 release。
    // ---------------------------------------------------------------

    @Test
    fun `hyperos right click dispatches exactly one down and one release`() {
        val t = MouseButtonTracker()
        val sequence = listOf(
            t.onActionDown(buttonState = secondary),
            t.onButtonPress(buttonState = secondary),
            t.onButtonRelease(buttonState = 0),
            t.onActionUp(buttonState = 0),
        )
        val effective = sequence.filter { !it.isNoOp }
        assertEquals(2, effective.size, "一次右键单击只能下发 1 次按下 + 1 次释放")
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, effective[0].buttonCode)
        assertTrue(effective[0].isDown)
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, effective[1].buttonCode)
        assertFalse(effective[1].isDown)
        assertEquals(0, t.lastButtonState)
    }

    @Test
    fun `hyperos left click dispatches exactly one down and one release`() {
        val t = MouseButtonTracker()
        val sequence = listOf(
            t.onActionDown(buttonState = primary),
            t.onButtonPress(buttonState = primary),
            t.onButtonRelease(buttonState = 0),
            t.onActionUp(buttonState = 0),
        )
        val effective = sequence.filter { !it.isNoOp }
        assertEquals(2, effective.size)
        assertTrue(effective.all { it.buttonCode == MouseButtonTracker.ButtonCode.PRIMARY })
        assertEquals(0, t.lastButtonState)
    }

    @Test
    fun `ghost action up must not release a still held left button`() {
        val t = MouseButtonTracker()
        t.onActionDown(buttonState = primary)
        t.onButtonPress(buttonState = primary)                     // 按下双路径，noOp
        assertFalse(t.onButtonPress(buttonState = primary or secondary).isNoOp)
        assertFalse(t.onButtonRelease(buttonState = primary).isNoOp) // 右键松开，左键仍在

        val ghost = t.onActionUp(buttonState = 0)
        assertTrue(ghost.isNoOp, "双路径的 ACTION_UP 不能再下发左键释放")
        assertTrue(t.lastButtonState and primary != 0, "左键必须仍然按着")
        assertTrue(t.lastButtonState and secondary == 0)

        // 随后真正松开左键，状态必须归零
        assertFalse(t.onButtonRelease(buttonState = 0).isNoOp)
        assertTrue(t.onActionUp(buttonState = 0).isNoOp)
        assertFalse(t.hasAnyButtonDown())
    }

    @Test
    fun `single path rom without button release still works`() {
        // 没有 BUTTON_RELEASE、只有 ACTION_UP 的 ROM 不能被误吞
        val t = MouseButtonTracker()
        val down = t.onActionDown(buttonState = secondary)
        assertFalse(down.isNoOp)
        val up = t.onActionUp(buttonState = 0)
        assertFalse(up.isNoOp, "单路径 ROM 的 ACTION_UP 必须是有效释放")
        assertEquals(MouseButtonTracker.ButtonCode.SECONDARY, up.buttonCode)
        assertFalse(t.hasAnyButtonDown())
    }

    @Test
    fun `repeated dual path click cycles leave clean state`() {
        val t = MouseButtonTracker()
        var effective = 0
        repeat(10) {
            listOf(
                t.onActionDown(buttonState = secondary),
                t.onButtonPress(buttonState = secondary),
                t.onButtonRelease(buttonState = 0),
                t.onActionUp(buttonState = 0),
            ).filter { !it.isNoOp }.let { effective += it.size }
        }
        assertEquals(20, effective, "10 次点击应恰好 20 次下发")
        assertFalse(t.hasAnyButtonDown())
    }
}
