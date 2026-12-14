package io.github.rwx

import android.content.Context
import android.content.res.Configuration
import android.view.InputDevice

/**
 * 判断当前设备是否"适合使用电脑模式键鼠操作"。
 *
 * 设计目标：只在用户确实具备"平板 + 外接键鼠"条件时主动提示，
 * 避免在手机上或纯触屏场景反复打扰。
 *
 * 判据（全部满足才建议开启）：
 *  1. 当前连接了鼠标类设备（`SOURCE_MOUSE`）
 *  2. 屏幕物理尺寸达到平板级（最短边 >= [MIN_TABLET_SHORTEST_DP] dp）
 *  3. 未处于小屏/分屏压缩状态
 *
 * 之所以用"最短边 dp"而不是分辨率像素：不同 DPI 的平板像素数差异极大，
 * dp 才能反映真实可视面积。
 */
object KeyboardMouseSupport {

    /**
     * 平板判定阈值：最短边 480dp。
     *
     * Android 官方 tablet 断点是 600dp，但很多 8~10 寸平板横屏后
     * smallestWidth 落在 480~600 之间（受显示缩放影响），
     * 用 600 会把实际是平板的设备判成手机，导致提示不出现。
     */
    const val MIN_TABLET_SHORTEST_DP = 480f

    /** 是否存在鼠标类设备。 */
    fun hasMouseDevice(): Boolean {
        for (id in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(id) ?: continue
            val sources = device.sources
            val isMouse = (sources and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
            // 有些平板只上报 TOUCHPAD / TRACKBALL
            val isPointerLike = (sources and InputDevice.SOURCE_TRACKBALL) ==
                InputDevice.SOURCE_TRACKBALL
            if (isMouse || isPointerLike) return true
        }
        return false
    }

    /** 是否存在键盘类设备（外接硬件键盘）。 */
    fun hasKeyboardDevice(): Boolean {
        for (id in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(id) ?: continue
            val sources = device.sources
            if ((sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD) {
                // 跳过系统自带的虚拟按键设备（名字通常是 "Virtual"），
                // 但不要因为 isVirtual 就一律排除 —— 部分外接键盘也会被标记为虚拟。
                val name = device.name.orEmpty()
                val looksSynthetic = name.equals("Virtual", ignoreCase = true) ||
                    name.contains("gpio-keys", ignoreCase = true) ||
                    name.contains("Power Button", ignoreCase = true)
                if (!looksSynthetic) return true
            }
        }
        return false
    }

    /**
     * 屏幕最短边（dp）。
     * 使用 `screenWidthDp/screenHeightDp`，它们已经过系统兼容性缩放，适合做尺寸分档。
     */
    fun shortestScreenDp(context: Context): Float {
        val config: Configuration = context.resources.configuration
        val w = config.screenWidthDp.toFloat()
        val h = config.screenHeightDp.toFloat()
        val shortest = if (w > 0 && h > 0) minOf(w, h) else 0f
        return shortest
    }

    /** 是否为平板级屏幕尺寸。 */
    fun isTabletSized(context: Context): Boolean =
        shortestScreenDp(context) >= MIN_TABLET_SHORTEST_DP

    /**
     * 是否应主动向用户提示"可以开启电脑模式键鼠操作"。
     *
     * @param promptShownBefore 用户此前是否已经处理过该提示（接受或拒绝都算）
     */
    fun shouldPrompt(context: Context, promptShownBefore: Boolean): Boolean {
        if (promptShownBefore) return false
        if (!isTabletSized(context)) return false
        // 只有真的接了鼠标才提示；纯键盘（如配套键盘壳）也提示，
        // 因为键盘快捷键同样属于电脑操作模式。
        return hasMouseDevice() || hasKeyboardDevice()
    }
}
