package io.github.rwx

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.InputController
import com.corrodinggames.rts.gameFramework.InputHandler
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes

/**
 * 安卓端按键名称解析器。
 *
 * 背景
 * ----
 * `InputHandler.c(int, int)` 负责把「键码 + 修饰键」翻译成界面显示的按键名。
 * 基类实现直接返回字面量 `<abstract>`，因此**必须由平台层覆盖**，
 * 否则所有快捷键提示都会显示成 `<abstract>`。
 *
 * 桌面端通过 `DesktopInputHandler` 覆盖了它，并在
 * `DesktopMain` / `SlickGame` / `HeadlessGameSession` 三处注册；
 * 安卓端此前**从未注册**，于是单位动作按钮上的快捷键字母一直显示 `<abstract>` ——
 * 按键本身是通的（点击有效），只是显示层缺失。
 *
 * 与桌面端实现完全一致：修饰键前缀 + 键码名称。
 * 键码表 `SlickToAndroidKeycodes` 已包含完整映射，无需另建。
 */
class AndroidInputHandler : InputHandler() {
    override fun c(i: Int, i2: Int): String =
        GameEngine.getModifierString(i2) + SlickToAndroidKeycodes.a(i)

    companion object {
        /**
         * 安装到引擎。幂等：重复调用不会重复包装。
         *
         * 必须在对局开始前调用（引擎读取 `InputController.b` 是静态字段）。
         */
        @JvmStatic
        fun install() {
            if (InputController.b is AndroidInputHandler) return
            InputController.b = AndroidInputHandler()
        }
    }
}
