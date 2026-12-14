package io.github.rwx.input

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * [RallyPolicy] 的单元测试。
 *
 * 核心回归：安卓键鼠模式下 `quickRally` 默认 false 不能让集结点功能失效；
 * 同时 PC 与纯触屏必须保持基线行为（尤其 PC 上用户显式关闭开关仍要生效）。
 */
class RallyPolicyTest {

    // ---- PC：isMouseInputMode=true, isDesktopMouseInput=true ----

    @Test
    fun `PC default enabled stays enabled`() {
        assertTrue(RallyPolicy.isQuickRallyEnabled(true, mouseInputMode = true, desktopMouseInput = true))
    }

    @Test
    fun `PC explicit opt-out is respected`() {
        // 关键：桌面构建绝不能被策略强行覆盖，否则等于架空设置项。
        assertFalse(RallyPolicy.isQuickRallyEnabled(false, mouseInputMode = true, desktopMouseInput = true))
    }

    // ---- 安卓键鼠：isMouseInputMode=true, isDesktopMouseInput=false ----

    @Test
    fun `android keyboard-mouse enables quick rally despite false setting default`() {
        // 用户反馈的核心场景：选中生产建筑后右键地图应指定集结点。
        assertTrue(RallyPolicy.isQuickRallyEnabled(false, mouseInputMode = true, desktopMouseInput = false))
    }

    @Test
    fun `android keyboard-mouse stays enabled when setting already true`() {
        assertTrue(RallyPolicy.isQuickRallyEnabled(true, mouseInputMode = true, desktopMouseInput = false))
    }

    // ---- 纯触屏：isMouseInputMode=false, isDesktopMouseInput=false ----

    @Test
    fun `pure touch keeps baseline disabled`() {
        // 纯触屏没有右键，不能改变基线交互。
        assertFalse(RallyPolicy.isQuickRallyEnabled(false, mouseInputMode = false, desktopMouseInput = false))
    }

    @Test
    fun `pure touch honors explicitly enabled setting`() {
        // 用户在设置里主动打开 quickRally（或点 Set Rally 动作按钮）仍应生效。
        assertTrue(RallyPolicy.isQuickRallyEnabled(true, mouseInputMode = false, desktopMouseInput = false))
    }

    // ---- 边界 ----

    @Test
    fun `enabled setting wins on every platform combination`() {
        for (mouse in booleanArrayOf(false, true)) {
            for (desktop in booleanArrayOf(false, true)) {
                assertTrue(
                    RallyPolicy.isQuickRallyEnabled(true, mouse, desktop),
                    "mouse=$mouse desktop=$desktop"
                )
            }
        }
    }

    @Test
    fun `only android keyboard-mouse is force-enabled`() {
        val combos = listOf(
            Triple(false, false, false), // 纯触屏
            Triple(false, true, true),  // PC 且显式关闭
            Triple(false, false, true)  // 不会发生但保持保守
        )
        for ((setting, mouse, desktop) in combos) {
            assertFalse(
                RallyPolicy.isQuickRallyEnabled(setting, mouse, desktop),
                "setting=$setting mouse=$mouse desktop=$desktop"
            )
        }
    }
}
