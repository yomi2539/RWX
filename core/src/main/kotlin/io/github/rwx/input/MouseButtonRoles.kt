package io.github.rwx.input

/**
 * 键鼠模式下两个逻辑鼠标键的分工 —— PC 基线的**互补语义**，也是本轮修复的契约。
 *
 * 背景
 * ----
 * [com.corrodinggames.rts.gameFramework.ui.GameUI.isMouseInputActive] 与
 * [com.corrodinggames.rts.gameFramework.ui.GameUI.isMouseSelectionActive]
 * 在 PC 基线里靠两个「空 if」形成互补：
 *
 * - **确认键**（默认左键 1）：选中/框选、确认建筑放置、记录 Shift 连建起点；
 * - **指令键**（默认右键 2）：取消当前动作、退出建造预设、单位行进/进军。
 *
 * 一个按键不可能同时属于两者。反编译产物里的空 `if` 不是缺陷，而是
 * 「这个键不归我管」；早前把它当成 bug 补上 `return true`，等于让右键
 * 同时充当确认键 —— 建造预设态下 `handleBuildingPlacement()` 会把右键
 * 松开误判成「确认放置」，在右键位置生成单个建筑，并用一条非排队命令
 * 覆盖掉 Shift 连建排好的整条建造路径（用户反馈的「预设消失、改为右键
 * 位置建造一个当前选项」）。
 *
 * 设计
 * ----
 * 把分工收敛到这个纯函数对象里：调用方只问「确认键是几号 / 指令键是几号」，
 * 不再各自复制 `i / i2` 与 `mousePlacement` 交换逻辑，避免两个方法再次漂移。
 * 本对象不依赖 Android / GameEngine，可直接单元测试。
 *
 * `mousePlacement == 2` 是 PC 版已有的「左右键对调」设置，必须保留；
 * 对调后物理右键成为确认键，这是用户显式选择，不属于本契约要防的误判。
 */
object MouseButtonRoles {

    /** 引擎按钮编号：主键（左键）。 */
    const val BUTTON_PRIMARY = 1

    /** 引擎按钮编号：次键（右键）。 */
    const val BUTTON_SECONDARY = 2

    /** PC 设置里「左右键对调」的取值。 */
    private const val MOUSE_PLACEMENT_SWAPPED = 2

    /** 确认键（放置/选中）——默认左键；对调设置下为右键。 */
    @JvmStatic
    fun confirmButton(mousePlacement: Int): Int =
        if (mousePlacement == MOUSE_PLACEMENT_SWAPPED) BUTTON_SECONDARY else BUTTON_PRIMARY

    /** 指令键（取消/行进/进军）——默认右键；对调设置下为左键。 */
    @JvmStatic
    fun orderButton(mousePlacement: Int): Int =
        if (mousePlacement == MOUSE_PLACEMENT_SWAPPED) BUTTON_PRIMARY else BUTTON_SECONDARY

    /** 两个角色必须严格互补：任何设置下都不重合。 */
    @JvmStatic
    fun areComplementary(mousePlacement: Int): Boolean =
        confirmButton(mousePlacement) != orderButton(mousePlacement)
}
