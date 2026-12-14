package io.github.rwx.input

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * [MouseButtonRoles] 的单元测试。
 *
 * 核心回归：默认设置下「右键（2）绝不能成为确认键」—— 这正是
 * Shift 连建预设被右键打断、并在右键位置生成单个建筑的根因。
 */
class MouseButtonRolesTest {

    @Test
    fun `default placement uses left to confirm and right to order`() {
        assertEquals(1, MouseButtonRoles.confirmButton(1))
        assertEquals(2, MouseButtonRoles.orderButton(1))
    }

    @Test
    fun `right button is never the confirm button under default settings`() {
        // 用户要求：右键没有任何建造功能，只用于行进/进军。
        assertFalse(MouseButtonRoles.confirmButton(1) == MouseButtonRoles.BUTTON_SECONDARY)
        assertTrue(MouseButtonRoles.orderButton(1) == MouseButtonRoles.BUTTON_SECONDARY)
    }

    @Test
    fun `left button is never the order button under default settings`() {
        assertFalse(MouseButtonRoles.orderButton(1) == MouseButtonRoles.BUTTON_PRIMARY)
        assertTrue(MouseButtonRoles.confirmButton(1) == MouseButtonRoles.BUTTON_PRIMARY)
    }

    @Test
    fun `swapped placement keeps PC setting compatible`() {
        assertEquals(2, MouseButtonRoles.confirmButton(2))
        assertEquals(1, MouseButtonRoles.orderButton(2))
    }

    @Test
    fun `unknown placement values fall back to default roles`() {
        for (placement in intArrayOf(0, 1, 3, -1, 99)) {
            if (placement == 2) continue
            assertEquals(1, MouseButtonRoles.confirmButton(placement), "placement=$placement")
            assertEquals(2, MouseButtonRoles.orderButton(placement), "placement=$placement")
        }
    }

    @Test
    fun `roles are strictly complementary for every placement value`() {
        for (placement in -2..100) {
            assertTrue(MouseButtonRoles.areComplementary(placement), "placement=$placement")
        }
    }
}
