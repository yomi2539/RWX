package io.github.rwx.input

/**
 * 鼠标按键状态机 —— 纯逻辑，不依赖 Android 类型，可在 JVM 上直接单元测试。
 *
 * 背景
 * ----
 * Android 的鼠标按键事件有两个著名陷阱，且**不同厂商 ROM 行为不一致**：
 *
 * 1. `MotionEvent.getButtonState()` 是**位掩码**（左=1/右=2/中=4），
 *    而游戏引擎期望的是**按钮编号**（1=左/2=右/3=中）。
 *
 * 2. `ACTION_BUTTON_PRESS / ACTION_BUTTON_RELEASE` 事件里，
 *    `getButtonState()` 反映的是**事件之后**的状态：
 *      · 按下时可能是「按下前」（新键还没算进去）
 *      · 释放时一定是「释放后」（被松开的键已经不在）
 *    因此不能单靠它反查"这次是哪个键"。
 *
 * 3. 部分 ROM（实测澎湃OS）会把右键的 `ACTION_DOWN` 直接送来，
 *    并在 `buttonState` 里带上 SECONDARY 位。
 *
 * 这个类把这些不确定性收敛成一套确定的状态迁移，便于：
 *   · 单元测试覆盖各种 ROM 行为
 *   · 上游审查时一眼看清规则
 *
 * 用法：事件到达时调用对应方法，得到应下发给引擎的 `(buttonCode, isDown)`。
 */
class MouseButtonTracker {

    /** 引擎使用的按钮编号。 */
    object ButtonCode {
        const val PRIMARY = 1
        const val SECONDARY = 2
        const val TERTIARY = 3
    }

    /** Android `MotionEvent` 的按钮位掩码。 */
    object ButtonMask {
        const val PRIMARY = 1
        const val SECONDARY = 2
        const val TERTIARY = 4
    }

    /** 上一次已知的按键位掩码。 */
    var lastButtonState: Int = 0
        private set

    /**
     * 最近一次 [onButtonRelease] 是否刚成功释放过键。
     *
     * 澎湃OS 的释放是「BUTTON_RELEASE + ACTION_UP」双路径，
     * 且 ACTION_UP 的 buttonState=0、兜底会选中当前仍按着的另一个键
     * （组合键场景下就是左键），单靠幂等判定无法识别。
     * 用这个标志把紧跟其后的 ACTION_UP 精确吞掉；
     * 只有 ACTION_UP、没有 BUTTON_RELEASE 的 ROM 不受影响。
     */
    private var releaseAlreadyHandled = false

    /** 位掩码 → 引擎按钮编号；无有效位时返回 null。 */
    fun maskToCode(mask: Int): Int? = when {
        mask and ButtonMask.PRIMARY != 0 -> ButtonCode.PRIMARY
        mask and ButtonMask.SECONDARY != 0 -> ButtonCode.SECONDARY
        mask and ButtonMask.TERTIARY != 0 -> ButtonCode.TERTIARY
        else -> null
    }

    /** 引擎按钮编号 → 位掩码。 */
    fun codeToMask(code: Int): Int = when (code) {
        ButtonCode.SECONDARY -> ButtonMask.SECONDARY
        ButtonCode.TERTIARY -> ButtonMask.TERTIARY
        else -> ButtonMask.PRIMARY
    }

    /**
     * 一次按键动作的结果：应下发给引擎的按钮编号与按下状态。
     *
     * [isNoOp] 为 true 表示「本次事件与当前状态重复，不应下发」。
     * 澎湃OS 等 ROM 会把一次点击同时报成 ACTION_DOWN 和 ACTION_BUTTON_PRESS，
     * 释放同理（BUTTON_RELEASE + ACTION_UP）。若不去重，引擎会收到
     * 2 次 down + 2 次 up，且 ACTION_UP 的兜底会误报成左键释放
     * （真机首轮日志回放统计出 83 次重复同向下发、42 次幽灵左键释放）。
     */
    data class Press(
        val buttonCode: Int,
        val isDown: Boolean,
        val isNoOp: Boolean = false,
    )

    /**
     * 处理 `ACTION_DOWN`。
     *
     * 注意：不能无条件视为左键 —— 某些 ROM 会把右键也报成 DOWN，
     * 此时 `buttonState` 里会带 SECONDARY 位。
     */
    fun onActionDown(buttonState: Int): Press {
        val code = maskToCode(buttonState) ?: ButtonCode.PRIMARY
        val mask = codeToMask(code)
        if (lastButtonState and mask != 0) return Press(code, isDown = true, isNoOp = true)
        lastButtonState = lastButtonState or mask
        releaseAlreadyHandled = false
        return Press(code, isDown = true)
    }

    /**
     * 处理 `ACTION_UP`。
     *
     * 与 DOWN 同理：先看按钮位，否则回退到「上次按下的是哪个键」。
     */
    fun onActionUp(buttonState: Int): Press {
        val code = maskToCode(buttonState)
            ?: if (lastButtonState and ButtonMask.SECONDARY != 0) {
                ButtonCode.SECONDARY
            } else if (lastButtonState and ButtonMask.TERTIARY != 0) {
                ButtonCode.TERTIARY
            } else {
                ButtonCode.PRIMARY
            }
        // 双路径的第二条：BUTTON_RELEASE 已经处理过本次松开，直接吞掉。
        if (releaseAlreadyHandled) {
            releaseAlreadyHandled = false
            return Press(code, isDown = false, isNoOp = true)
        }
        val mask = codeToMask(code)
        // 所有键都松开后仍收到 ACTION_UP 时，兜底会误判成 PRIMARY 释放，
        // 此时不能下发，否则会清掉组合键里的左键槽位。
        if (lastButtonState and mask == 0) return Press(code, isDown = false, isNoOp = true)
        lastButtonState = lastButtonState and mask.inv()
        return Press(code, isDown = false)
    }

    /**
     * 处理 `ACTION_BUTTON_PRESS`。
     *
     * @param buttonState    事件携带的位掩码（可能是按下前的值）
     * @param eventButtonMask 若可用，`getButton()` 返回的"本次事件的键"；不可用传 0
     *
     * 判定优先级：
     *   1. 差集 `buttonState & ~lastButtonState` —— 新按下的键
     *   2. `getButton()` —— 系统明确告知的键
     *   3. `buttonState` 本身 —— 有些 ROM 已经更新
     *   4. 兜底左键
     */
    fun onButtonPress(buttonState: Int, eventButtonMask: Int = 0): Press {
        val diff = buttonState and lastButtonState.inv()
        val mask = when {
            diff != 0 -> diff
            eventButtonMask != 0 -> eventButtonMask
            else -> buttonState
        }
        val code = maskToCode(mask) ?: ButtonCode.PRIMARY
        val codeMask = codeToMask(code)
        if (lastButtonState and codeMask != 0) {
            return Press(code, isDown = true, isNoOp = true)
        }
        lastButtonState = lastButtonState or codeMask
        releaseAlreadyHandled = false
        return Press(code, isDown = true)
    }

    /**
     * 处理 `ACTION_BUTTON_RELEASE`。
     *
     * 释放事件的 `buttonState` 一定**不含**被松开的键，
     * 因此主要靠差集 `lastButtonState & ~buttonState` 推导。
     */
    fun onButtonRelease(buttonState: Int, eventButtonMask: Int = 0): Press {
        val diff = lastButtonState and buttonState.inv()
        val mask = when {
            diff != 0 -> diff
            eventButtonMask != 0 -> eventButtonMask
            else -> 0
        }
        val code = maskToCode(mask) ?: inferReleasedCode()
        val codeMask = codeToMask(code)
        if (lastButtonState and codeMask == 0) {
            return Press(code, isDown = false, isNoOp = true)
        }
        lastButtonState = lastButtonState and codeMask.inv()
        releaseAlreadyHandled = true
        return Press(code, isDown = false)
    }

    /** 差集无法确定时的兜底：优先推断右键（最常见的非主键操作）。 */
    private fun inferReleasedCode(): Int = when {
        lastButtonState and ButtonMask.SECONDARY != 0 -> ButtonCode.SECONDARY
        lastButtonState and ButtonMask.TERTIARY != 0 -> ButtonCode.TERTIARY
        else -> ButtonCode.PRIMARY
    }

    /**
     * 处理移动事件时同步按键组合。
     *
     * 返回「本次相对上次发生变化」的按键列表，调用方需逐键下发。
     * 这样「左键按住 + 右键点击」这类组合不会被单键事件覆盖。
     */
    fun onMove(buttonState: Int): List<Press> {
        if (buttonState == lastButtonState) return emptyList()
        val previous = lastButtonState
        lastButtonState = buttonState
        val changes = mutableListOf<Press>()
        for (mask in intArrayOf(ButtonMask.PRIMARY, ButtonMask.SECONDARY, ButtonMask.TERTIARY)) {
            val wasDown = previous and mask != 0
            val isDown = buttonState and mask != 0
            if (wasDown == isDown) continue
            val code = maskToCode(mask) ?: continue
            changes += Press(code, isDown)
        }
        return changes
    }

    /** 全部释放（`ACTION_CANCEL` / 视图失焦）。 */
    fun reset(): List<Press> {
        val previous = lastButtonState
        lastButtonState = 0
        releaseAlreadyHandled = false
        return intArrayOf(ButtonMask.PRIMARY, ButtonMask.SECONDARY, ButtonMask.TERTIARY)
            .filter { previous and it != 0 }
            .mapNotNull { mask -> maskToCode(mask)?.let { Press(it, isDown = false) } }
    }

    /** 当前是否有任一按键处于按下状态。 */
    fun hasAnyButtonDown(): Boolean = lastButtonState != 0
}
