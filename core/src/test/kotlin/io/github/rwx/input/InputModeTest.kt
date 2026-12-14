package io.github.rwx.input

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * [InputMode] 的单元测试。
 *
 * 重点验证**最小干扰**：PC 构建与安卓触屏用户的行为都必须与改造前一致。
 * 这些断言若失败，说明改动会波及既有平台。
 */
class InputModeTest {

    private val original = InputMode.preference

    @AfterTest
    fun restore() {
        InputMode.apply(original)
        InputMode.detected = false
    }

    // ---------------------------------------------------------------
    // 三档偏好的语义
    // ---------------------------------------------------------------

    @Test
    fun `touch only never activates mouse input`() {
        InputMode.apply(InputMode.Preference.TOUCH_ONLY)
        // 即使检测到鼠标，也应坚持触屏语义
        InputMode.detected = true
        assertFalse(InputMode.isActive())
        assertFalse(InputMode.showsDesktopHints())
    }

    @Test
    fun `mouse always activates without detection`() {
        InputMode.apply(InputMode.Preference.MOUSE_ALWAYS)
        InputMode.detected = false
        assertTrue(InputMode.isActive(), "强制键鼠模式下不该依赖设备检测")
    }

    @Test
    fun `auto follows detection flag`() {
        InputMode.apply(InputMode.Preference.AUTO)
        InputMode.detected = false
        assertFalse(InputMode.isActive())

        InputMode.detected = true
        assertTrue(InputMode.isActive())
    }

    // ---------------------------------------------------------------
    // 最小干扰：安卓触屏用户必须保持原行为
    // ---------------------------------------------------------------

    @Test
    fun `default state leaves android touch users untouched`() {
        // 新建的 InputMode 默认 AUTO + 未检测到设备
        InputMode.apply(InputMode.Preference.AUTO)
        InputMode.detected = false
        assertFalse(
            InputMode.isActive(),
            "未接入键鼠的安卓设备必须沿用触屏逻辑，行为与改造前一致"
        )
    }

    // ---------------------------------------------------------------
    // 界面提示比交互判定更宽松
    // ---------------------------------------------------------------

    @Test
    fun `hints stay visible after mouse goes idle`() {
        InputMode.apply(InputMode.Preference.AUTO)
        InputMode.markPointerSeen()
        // 鼠标静止：交互判定为 false
        InputMode.detected = false
        assertFalse(InputMode.isActive())
        assertTrue(
            InputMode.showsDesktopHints(),
            "快捷键字母属于静态提示，不该因鼠标静止而消失"
        )
    }

    @Test
    fun `hints hidden in touch only mode`() {
        InputMode.apply(InputMode.Preference.TOUCH_ONLY)
        InputMode.markPointerSeen()
        assertFalse(InputMode.showsDesktopHints())
    }

    // ---------------------------------------------------------------
    // 自动检测开关
    // ---------------------------------------------------------------

    @Test
    fun `only auto preference allows auto detection`() {
        InputMode.apply(InputMode.Preference.AUTO)
        assertTrue(InputMode.allowsAutoDetect())

        InputMode.apply(InputMode.Preference.TOUCH_ONLY)
        assertFalse(InputMode.allowsAutoDetect())

        InputMode.apply(InputMode.Preference.MOUSE_ALWAYS)
        assertFalse(InputMode.allowsAutoDetect())
    }

    // ---------------------------------------------------------------
    // 持久化编码往返
    // ---------------------------------------------------------------

    @Test
    fun `stored encoding round trips`() {
        for (pref in InputMode.Preference.entries) {
            val stored = InputMode.Preference.toStored(pref)
            assertEquals(pref, InputMode.Preference.fromStored(stored))
        }
    }

    @Test
    fun `unknown stored value falls back to auto`() {
        assertEquals(InputMode.Preference.AUTO, InputMode.Preference.fromStored(99))
        assertEquals(InputMode.Preference.AUTO, InputMode.Preference.fromStored(-1))
    }

    @Test
    fun `apply stored updates preference`() {
        InputMode.applyStored(2) // MOUSE_ALWAYS
        assertEquals(InputMode.Preference.MOUSE_ALWAYS, InputMode.preference)
        assertTrue(InputMode.isActive())

        InputMode.applyStored(1) // TOUCH_ONLY
        assertEquals(InputMode.Preference.TOUCH_ONLY, InputMode.preference)
        assertFalse(InputMode.isActive())
    }

    // ---------------------------------------------------------------
    // 手动选定后立即同步运行期状态
    // ---------------------------------------------------------------

    @Test
    fun `applying explicit preference syncs detected flag`() {
        InputMode.apply(InputMode.Preference.MOUSE_ALWAYS)
        assertTrue(InputMode.detected, "强制键鼠应同步 detected，避免其他判定不一致")

        InputMode.apply(InputMode.Preference.TOUCH_ONLY)
        assertFalse(InputMode.detected)
    }

    // ---------------------------------------------------------------
    // 开发版兜底：真实鼠标活动可解开 TOUCH_ONLY 死锁
    // ---------------------------------------------------------------

    @Test
    fun `touch only deadlock recovers when a real mouse is active`() {
        InputMode.applyStored(1) // 误设/过期的 TOUCH_ONLY
        InputMode.detected = false
        assertFalse(InputMode.isActive())

        assertTrue(InputMode.recoverTouchOnlyForMouse(), "检测到真实鼠标时应发生一次恢复")
        assertEquals(InputMode.Preference.AUTO, InputMode.preference, "应回到默认自动档，而非永久强制")
        assertTrue(InputMode.isActive(), "本次会话必须立即生效")
        assertTrue(InputMode.allowsAutoDetect(), "恢复后自动检测应重新可用")
        assertTrue(InputMode.pointerEverSeen)
    }

    @Test
    fun `recovery is idempotent and does not touch other preferences`() {
        InputMode.apply(InputMode.Preference.AUTO)
        InputMode.detected = false
        assertFalse(InputMode.recoverTouchOnlyForMouse(), "AUTO 不该被改动")
        assertFalse(InputMode.isActive())
        assertEquals(InputMode.Preference.AUTO, InputMode.preference)

        InputMode.apply(InputMode.Preference.MOUSE_ALWAYS)
        assertFalse(InputMode.recoverTouchOnlyForMouse(), "MOUSE_ALWAYS 不该被改动")
        assertEquals(InputMode.Preference.MOUSE_ALWAYS, InputMode.preference)
        assertTrue(InputMode.isActive())
    }

    @Test
    fun `recovered mode is not re-triggered on a second call`() {
        InputMode.applyStored(1)
        assertTrue(InputMode.recoverTouchOnlyForMouse())
        assertFalse(InputMode.recoverTouchOnlyForMouse(), "恢复后不应再次变更，避免反复写盘")
        assertEquals(InputMode.Preference.AUTO, InputMode.preference)
    }
}
