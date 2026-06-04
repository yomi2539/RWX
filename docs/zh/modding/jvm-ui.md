# Compose UI 与 HUD

`api.ui` 提供游戏内菜单、HUD、模组窗口、设置面板、提示消息、表单和世界坐标选择。内容使用 Compose `@Composable`
，具体接口见 [Graphics.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Graphics.kt)。

使用方式：

- `registerHud` 把 Compose 图层叠到战场上；多个图层按顺序绘制，未消费的输入继续传给游戏。
- `setNativeHudVisible(false)` 可隐藏原生资源栏、Action 栏和迷你地图，世界渲染、镜头和框选仍保留。
- `registerWindow` 注册完整窗口，`openWindow` 打开；窗口上下文提供 `api`、当前 `locale`、`refresh()` 和 `close()`。
- `registerSettingsPanel` 在模组设置页显示自定义 Compose 面板。
- `showGameMessage` 在战场/战报中显示消息；`showForm` 弹出表单。
- `requestWorldPosition` 让玩家在地图上选择一个世界坐标。

模组卸载时，RWX 会自动清理该模组注册的菜单项、HUD、窗口、设置面板、表单和坐标选择。

注意：

- HUD、窗口和菜单回调运行在 UI 线程，不要直接修改模拟。
- 需要同步的操作走队伍动作或 `api.commands`，状态通过 Compose state 流入界面。
- `selectedUnits()` 返回本机玩家当前选中的单位快照，只反映本机 UI 状态，不用于联机同步决策。
