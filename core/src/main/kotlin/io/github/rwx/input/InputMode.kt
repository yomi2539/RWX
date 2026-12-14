package io.github.rwx.input

import com.corrodinggames.rts.gameFramework.GameEngine
import com.corrodinggames.rts.gameFramework.SettingsEngine

/**
 * 键鼠输入模式的单一事实来源。
 *
 * 背景
 * ----
 * 引擎的 PC 交互逻辑（框选、右键指令、悬停、滚轮缩放、快捷键）统一由
 * `GameEngine.isPC()` / `isDesktopMouseInput()` 门控，而这两个判定绑定在
 * 编译期常量 `isPCOrIOSVersion` 上，安卓下恒为 false。
 *
 * 因此安卓端即使接上键鼠，那套交互也永不执行 —— 这不是"功能缺失"，
 * 而是"判定条件不适用"。
 *
 * 设计原则
 * ----
 * 1. **不改写 `isPC()`**。它还被性能、分辨率、侧边栏宽度、网络等
 *    非交互代码复用（全工程约 68 处），全局放宽会让平板按 PC 布局渲染。
 * 2. 交互层改用本类的 [isActive]，语义为"此刻是否应按桌面鼠标方式处理输入"。
 * 3. PC 构建下 [isActive] 恒为 true，与改造前的 `isPC()` **完全等价**，
 *    因此对桌面端零行为变化。
 * 4. 安卓默认 [Preference.AUTO]，未检测到键鼠时退化为触屏，同样零变化。
 *
 * 这样所有平台差异都收敛在这一个对象里，便于上游审查与回退。
 */
object InputMode {

    /**
     * 是否已接入过指针类设备（鼠标/触控板）。
     *
     * 与 [detected] 的区别：这个标志**只会被置 true，永不自动清除**。
     * 用于"单位动作快捷键字母"这类**界面静态展示**：
     * 只要用户用过鼠标，界面上就该显示快捷键提示，即使此刻鼠标静止、
     * 甚至临时断开，也不应让提示忽隐忽现。
     *
     * [detected] 表示"此刻确实有指针活动"，用于交互行为判定。
     */
    @JvmStatic
    @Volatile
    var pointerEverSeen: Boolean = false
        private set

    /** 记录曾观察到指针设备（幂等，只会从 false 变 true）。 */
    @JvmStatic
    fun markPointerSeen() {
        if (!pointerEverSeen) pointerEverSeen = true
    }

    /** 安卓端的输入模式偏好。PC 构建忽略此值。 */
    enum class Preference {
        /** 检测到键鼠时自动切换，拔出后自动回退。 */
        AUTO,

        /** 始终按触屏处理，忽略外接键鼠。 */
        TOUCH_ONLY,

        /** 始终按键鼠处理，即使当前未连接鼠标。 */
        MOUSE_ALWAYS,
        ;

        companion object {
            /** 持久化用的整数编码，与 [SettingsEngine] 中的常量对应。 */
            fun fromStored(value: Int): Preference = when (value) {
                1 -> TOUCH_ONLY
                2 -> MOUSE_ALWAYS
                else -> AUTO
            }

            fun toStored(preference: Preference): Int = when (preference) {
                TOUCH_ONLY -> 1
                MOUSE_ALWAYS -> 2
                AUTO -> 0
            }
        }
    }

    /** 当前偏好，由设置层写入。 */
    @JvmStatic
    @Volatile
    var preference: Preference = Preference.AUTO

    /**
     * 运行期"命中"状态：是否真的检测到键鼠并被用户接受。
     * 仅 [Preference.AUTO] 下有意义。
     */
    @JvmStatic
    @Volatile
    var detected: Boolean = false

    /**
     * 此刻是否应按桌面鼠标方式处理交互。
     *
     * - PC 构建：恒 true（与改造前的 `isPC()` 等价）
     * - 安卓 + 仅触屏：恒 false
     * - 安卓 + 始终键鼠：恒 true
     * - 安卓 + 自动：跟随 [detected]
     */
    @JvmStatic
    fun isActive(): Boolean {
        if (GameEngine.isDesktopMouseInput()) return true
        return when (preference) {
            Preference.TOUCH_ONLY -> false
            Preference.MOUSE_ALWAYS -> true
            Preference.AUTO -> detected
        }
    }

    /** 是否允许平台层自动进入键鼠模式。 */
    @JvmStatic
    fun allowsAutoDetect(): Boolean = preference == Preference.AUTO

    /**
     * 开发版兜底：确实观察到**真实鼠标指针活动**、偏好却停留在"仅触屏"时，
     * 自动恢复到默认的三档语义（AUTO）并让本次会话立即生效。
     *
     * 背景：`inputPreference` 会被持久化（弹窗"保持触屏"、设置页保存都可能
     * 写成 TOUCH_ONLY）。一旦如此，`allowsAutoMouseMode()` 恒 false，
     * `enableKeyboardMouseModeIfNeeded()` 直接返回，`isActive()` 恒 false，
     * 引擎的框选/右键指令/双击等 PC 交互分支全部关闭 —— 表现为
     * "游戏内鼠标完全失效"，且日志里不会再出现 `keyboard/mouse mode enabled`。
     *
     * 触发条件刻意做窄，避免覆盖用户意图：
     *  · 仅在平台层收到 SOURCE_MOUSE 事件时调用（纯触屏用户永不触发）
     *  · 只处理 TOUCH_ONLY，AUTO / MOUSE_ALWAYS 原样不动
     *  · PC 构建恒不处理
     *
     * @return 是否发生了偏好变更；调用方据此写回设置并输出诊断日志。
     */
    @JvmStatic
    fun recoverTouchOnlyForMouse(): Boolean {
        if (GameEngine.isDesktopMouseInput()) return false
        if (preference != Preference.TOUCH_ONLY) return false
        apply(Preference.AUTO)
        markPointerSeen()
        detected = true
        return true
    }

    /**
     * 是否应在界面上展示桌面风格的快捷键提示。
     *
     * 判据比 [isActive] 更宽松：
     *   · PC 构建恒 true
     *   · 用户主动选了"始终键鼠"→ true
     *   · 否则只要曾经接入过键鼠 → true
     *
     * 这样单位动作的快捷键字母不会因为鼠标暂时静止而消失。
     */
    @JvmStatic
    fun showsDesktopHints(): Boolean {
        if (GameEngine.isDesktopMouseInput()) return true
        return when (preference) {
            Preference.TOUCH_ONLY -> false
            Preference.MOUSE_ALWAYS -> true
            Preference.AUTO -> pointerEverSeen || detected
        }
    }

    /** 应用偏好并立即同步运行期状态。 */
    @JvmStatic
    fun apply(preference: Preference) {
        this.preference = preference
        if (preference != Preference.AUTO) {
            this.detected = preference == Preference.MOUSE_ALWAYS
        }
    }

    /**
     * 供 Java 调用的整数版本（引擎类继承自反编译代码，用整数持久化）。
     * 避免 Java 端直接依赖 Kotlin 枚举的伴生对象方法。
     */
    @JvmStatic
    fun applyStored(value: Int) {
        apply(Preference.fromStored(value))
    }

    /** 当前偏好的持久化整数编码。 */
    @JvmStatic
    fun storedPreference(): Int = Preference.toStored(preference)
}
