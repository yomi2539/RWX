package com.corrodinggames.rts.gameFramework

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 快捷键默认键位测试。
 *
 * 目的：把「预设建造快捷键到底是什么键」固化成断言。
 *
 * 背景：实测反馈"预设建造快捷键无效"，实际排查发现用户按的是数字键 1~9，
 * 而数字键是**选择编组**，预设建造是字母键。这类误解很容易反复发生，
 * 用测试把真实键位记录下来，也方便上游审查与文档生成。
 */
class DefaultKeyBindingsTest {

    private fun controller() = InputController()

    /** 取出某个 KeyBinding 第一个绑定的 keyCode（未设置时为 0）。 */
    private fun keyCodeOf(binding: KeyBinding): Int {
        val first = binding.a(0) ?: return 0
        val field = first.javaClass.getDeclaredField("keyCode")
        field.isAccessible = true
        return field.getInt(first)
    }

    @Test
    fun `unit action slots use letter keys not digits`() {
        val c = controller()
        // Android 键码：Z=54 X=52 C=31 V=50 B=30 N=42 M=41 J=38 K=39 L=40 O=43
        val expected = intArrayOf(54, 52, 31, 50, 30, 42, 41, 38, 39, 40)
        for (i in 0 until 10) {
            assertEquals(
                expected[i], keyCodeOf(c.ag[i]),
                "unit action ${i + 1} should bind to Android keyCode ${expected[i]}"
            )
        }
    }

    @Test
    fun `digit keys select unit groups`() {
        val c = controller()
        // 数字键 1~9 是"选择编组"，键码 8..16；第 10 个槽位是 0 键(7)
        for (i in 0 until 9) {
            assertEquals(
                8 + i, keyCodeOf(c.ai[i]),
                "select group ${i + 1} should bind to digit key ${i + 1}"
            )
        }
        assertEquals(7, keyCodeOf(c.ai[9]), "select group 10 should bind to key 0")
    }

    @Test
    fun `common command shortcuts are bound`() {
        val c = controller()
        // A=29 attack-move, S=47 stop, G=35 guard, P=44 patrol
        assertEquals(29, keyCodeOf(c.N), "attack move should be A")
        assertEquals(47, keyCodeOf(c.O), "stop should be S")
        assertEquals(35, keyCodeOf(c.P), "guard should be G")
        assertEquals(44, keyCodeOf(c.Q), "patrol should be P")
        // SPACE=62 deselect
        assertEquals(62, keyCodeOf(c.y), "deselect should be SPACE")
    }

    @Test
    fun `camera keys are bound`() {
        val c = controller()
        // UP=19 DOWN=20 LEFT=21 RIGHT=22
        assertEquals(19, keyCodeOf(c.n), "camera up")
        assertEquals(20, keyCodeOf(c.o), "camera down")
        assertEquals(21, keyCodeOf(c.p), "camera left")
        assertEquals(22, keyCodeOf(c.q), "camera right")
    }

    @Test
    fun `enter opens chat`() {
        val c = controller()
        // ENTER=66 send chat
        assertEquals(66, keyCodeOf(c.t), "chat should open with ENTER")
    }

    @Test
    fun `chat send key differs from camera keys`() {
        // 防止未来改动把 ENTER 与某个相机键绑到一起
        val c = controller()
        val chat = keyCodeOf(c.t)
        val cameraKeys = listOf(c.n, c.o, c.p, c.q).map { keyCodeOf(it) }
        assertTrue(chat !in cameraKeys, "chat key must not collide with camera keys")
    }
}
