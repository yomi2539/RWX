package io.github.rwx.input

/**
 * 「快速集结点」（quick rally）的启用策略 —— 把 PC 基线的默认手感带到安卓键鼠模式，
 * 同时不改动纯触屏与 PC 的任何行为。
 *
 * 背景
 * ----
 * PC 基线的 `GameUI.issueMoveCommand(float, float, Point)` 在
 * 「没有可移动单位被选中」时，若 `settingsEngine.quickRally && canSetRallyPoint()`
 * 成立，就把这次 move 命令转成 `issueRallyPointCommand()`：即选中生产建筑后
 * 右键地图，直接指定新生产单位的集结位置（集结点）。
 *
 * 但 `SettingsEngine` 的默认值是 `GameEngine.isPC()`：
 *
 * ```
 * boolean z = GameEngine.isPC();
 * this.quickRally = getBooleanPref("quickRally", z);
 * if (settingVersion <= 1 && !GameEngine.isPC()) this.quickRally = z;
 * ```
 *
 * PC 上默认 true；安卓上默认 false，且老配置迁移分支会在非 PC 平台把它
 * 强制成 false。于是安卓（即便已处于键鼠模式）右键指令会在
 * `issueMoveCommand()` 里静默 `return`，集结点功能整体不生效。
 * 基线链路的其余部分都是完好的：`canSetRallyPoint()` 会筛出带
 * `ActionType.setRally` 动作的生产建筑；`Command.setRallyPoint()` 在命令
 * 执行时经 `FactoryQueueInterface.a(PointF)` 写入 `queueManager.b`；
 * `FactoryWithQueue.drawRallyPoint()` 负责画线。
 *
 * 策略
 * ----
 * - PC：`isDesktopMouseInput()` 为 true —— 完全尊重设置项（默认 true），零变化；
 * - 纯触屏：`isMouseInputMode()` 为 false —— 完全尊重设置项（默认 false），零变化；
 * - 安卓键鼠：`isMouseInputMode() && !isDesktopMouseInput()` —— 补上 PC 语义，
 *   让右键与桌面版一致（这类用户的操作模型本来就是桌面 RTS）。
 *
 * 已知取舍：安卓键鼠模式下设置界面的 `quickRally` 开关会被本策略覆盖为开启。
 * 这是「按平台默认对齐 PC」的代价；若后续 PR 需要完整保留开关，可在
 * `InputMode` 进入键鼠态时再把用户显式偏好同步进来，而不是在这里猜测偏好。
 * 本对象不依赖 Android / GameEngine，可直接单元测试。
 */
object RallyPolicy {

    /**
     * @param settingsQuickRally 设置项原值（PC 默认 true，安卓默认 false）
     * @param mouseInputMode     `GameEngine.isMouseInputMode()`：是否按桌面鼠标语义处理
     * @param desktopMouseInput  `GameEngine.isDesktopMouseInput()`：是否为桌面构建（PC）
     */
    @JvmStatic
    fun isQuickRallyEnabled(
        settingsQuickRally: Boolean,
        mouseInputMode: Boolean,
        desktopMouseInput: Boolean
    ): Boolean = settingsQuickRally || (mouseInputMode && !desktopMouseInput)
}
