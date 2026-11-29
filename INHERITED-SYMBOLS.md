# 继承符号对照账本（RWX-original → RWX）

本文件记录 **RWX 从 RWX-original 继承来的符号，在 fork 中发生过的改名、换包或签名变更**，
便于反查“original 里叫 A 的东西，在 fork 里叫什么”，也便于判断某处差异是历史遗留还是有意为之。

> **核对基准**：`RWX` 本地 `main` @ `67b6e2e2`，`RWX-original` @ `937b926d`（2026-11-29）。

## 使用说明

- **什么事情该记一条**：original 与 fork 指向同一 jar 符号（同混淆类 / 同混淆成员），但两侧名字、包或签名不同。
  包括：包名迁移、类改名、字段/方法改名、方法签名（参数）变化。
- **什么不该记**：fork 自己新写的类、fork 尚未重命名仍在用混淆名的成员（属于待办，不是改名；
  签名变化例外，记在第二节）、original 独有的 Android 专用类。
- **判定依据**（必须至少满足一项，不凭猜测）：
    1. 两个文件头部的 `loaded from: game-lib.jar:...` 混淆类相同；
    2. `/* JADX INFO: renamed from: x */` 注释相同；
    3. `javap -p -s -classpath game-lib.jar <混淆类>` 的描述符一致；
    4. 调用点/方法体语义能够唯一对上。
- **怎么加**：在对应表格追加一行，`依据` 列写明判定方式；如属“某次审计批量改名”，注明批次提交号。
- **什么时候加**：每批审计/改名完成后立刻追加，避免下次又要重新推导。

### 统计口径

- **共享类**：两侧同相对路径、且 `loaded from: game-lib.jar:` 混淆类相同的 Java 文件，共 **683** 个。
- **“N 个共享类”**：original 显式 `import` 左侧类型、fork 显式 `import` 右侧类型的共享类数量。
  使用 `.*` 通配导入的文件单独注明，不计入 N。
- 本节数字均可用 `RWX-original/desktop/src/main/java` 与 `RWX/core/src/main/java` 的 import 直接复核。

## 一、包名与类名

| 种类         | original                                                           | fork                                                         | 依据                                                                                                                                                        |
|--------------|--------------------------------------------------------------------|--------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 平台替身     | `android.graphics.Paint`                                           | `io.github.rwx.render.canvas.Paint`                          | 68 个共享类（67 个显式导入，`OrderableUnit` 走 `canvas.*`）；fork 为平台无关实现，桌面端由 Skia 后端绘制                                                    |
| 平台替身     | `android.graphics.Typeface`                                        | `io.github.rwx.render.canvas.Typeface`                       | 6 个共享类同位置显式替换                                                                                                                                    |
| 平台替身     | `android.graphics.Color`                                           | `io.github.rwx.render.canvas.ArgbColor`                      | 50 个共享类（49 个显式导入，`OrderableUnit` 走 `canvas.*`）；`a/b/c/d` 依次取 alpha/red/green/blue，与 original 一致                                        |
| 平台替身     | `android.graphics.ColorFilter`                                     | `io.github.rwx.render.canvas.ColorFilter`                    | fork 为 `open class` 基类（非接口），`OrderableUnit` 经 `canvas.*` 使用；实际构造使用其子类 `BlendColorFilter`                                              |
| 平台替身     | `android.graphics.PorterDuffColorFilter`                           | `io.github.rwx.render.canvas.BlendColorFilter`               | 1 个共享类（`OrderableUnit` 走 `canvas.*`）；`new PorterDuffColorFilter(color, Mode)` 对应 `new BlendColorFilter(color, CanvasBlendMode)`                   |
| 平台替身     | `android.graphics.LightingColorFilter`                             | `io.github.rwx.render.canvas.MultiplyAddColorFilter`         | 3 个共享类同位置显式替换；构造参数同为 `(multiply, add)`                                                                                                    |
| 平台替身     | `android.graphics.PorterDuff`（含 `PorterDuff.Mode`）              | `io.github.rwx.render.canvas.CanvasBlendMode`                | 3 个共享类同位置显式替换；`TileMap` 中 `new PorterDuffXfermode(Mode.CLEAR)` 改为 `Paint.a(CanvasBlendMode.Clear)`                                           |
| 平台替身     | `android.graphics.Point`                                           | `io.github.rwx.geometry.Point`                               | 16 个共享类同位置显式替换                                                                                                                                   |
| 平台替身     | `android.graphics.PointF`                                          | `io.github.rwx.geometry.PointF`                              | 91 个共享类同位置显式替换                                                                                                                                   |
| 平台替身     | `android.graphics.Rect`                                            | `io.github.rwx.geometry.Rect`                                | 70 个共享类同位置显式替换                                                                                                                                   |
| 平台替身     | `android.graphics.RectF`                                           | `io.github.rwx.geometry.RectF`                               | 31 个共享类同位置显式替换                                                                                                                                   |
| 平台替身     | `android.util.Log`                                                 | `com.corrodinggames.rts.gameFramework.utility.Log`           | 8 个共享类同位置显式替换；另有 2 个共享类经 `utility.*` 通配导入                                                                                            |
| 平台替身     | `android.os.Build`                                                 | `com.corrodinggames.rts.gameFramework.utility.Build`         | 4 个共享类同位置显式替换；fork 通过反射读取 `android.os.Build` 字段，桌面端回退到系统属性                                                                   |
| 平台替身     | `android.os.Debug`                                                 | `com.corrodinggames.rts.gameFramework.utility.Debug`         | 1 个共享类同位置显式替换；另有 2 个共享类经 `utility.*` 通配导入                                                                                            |
| 换包（兼容） | `com.corrodinggames.rts.appFramework.MultiTouchController`         | `io.github.rwx.input.MultiTouchController`                   | original 侧为 jar 类 `appFramework/l`；仅保留 `pointerIndices` / `isSupported` 兼容占位，指针索引由 `MultiTouchPointerState` 共用                           |
| 换包（兼容） | `com.corrodinggames.rts.appFramework.MultiTouchPointerState`       | `io.github.rwx.input.MultiTouchPointerState`                 | original 侧为 jar 类 `appFramework/m`；由桌面 `SkiaGameSession` / `SlickGame` 经 `processEvent` / `setStart` 驱动，并通过 `CoreGameView.getSettings()` 暴露 |
| 类改名       | `com.corrodinggames.rts.gameFramework.ui.MinimapGraphicsOperation` | `com.corrodinggames.rts.gameFramework.ui.MinimapTrackedUnit` | 同为 jar 类 `gameFramework/f/u`，成员与构造器一一对应（`unit` + 外部 `Minimap`），仅类名不同                                                                |

## 二、方法与签名

### 1. `Context` 参数移除

fork 为脱离 `android.content.Context`，把下列方法的 `Context` 参数去掉；资源/路径改由
`LegacyAssetBridge`、`CoreFileSystem` 等平台层提供。**方法名保持不变**：

| 类（jar 类）                             | original                                       | fork                                  | 混淆 id  |
|------------------------------------------|------------------------------------------------|---------------------------------------|----------|
| `GameStateManager`（`gameFramework/be`） | `a(Context)`（存档）                           | `a()`                                 | `a`      |
| `GameStateManager`                       | `b(Context)`（读档）                           | `b()`                                 | `b`      |
| `GameStateManager`                       | `c(Context)`（单例入口）                       | `c()`                                 | `c`      |
| `GameStateManager`                       | `GameStateManager(Context)`（构造）            | `GameStateManager()`                  | `<init>` |
| `GameEngine`（`gameFramework/l`）        | `init(Context)`                                | `init()`                              | `a`      |
| `GameEngine`                             | `createGameEngine(Context, PlatformCallbacks)` | `createGameEngine(PlatformCallbacks)` | `a`      |
| `GameEngine`                             | `detectDemoPackage(Context)`                   | `detectDemoPackage()`                 | `b`      |
| `GameEngine`                             | `isBlueStacks(Context)`                        | `isBlueStacks()`                      | `d`      |
| `GameLogic`（`game/i`）                  | `init(Context)`                                | `init()`                              | `a`      |
| `SoundEngine`（`gameFramework/a/e`）     | `loadSounds(Context)`                          | `loadSounds()`                        | `a`      |
| `MusicManager`（`gameFramework/am`）     | `init(Context)`                                | `init()`                              | `a`      |
| `EffectManager`（`gameFramework/d/c`）   | `loadContent(Context)`                         | `loadContent()`                       | `a`      |
| `GameUI`（`gameFramework/f/g`）          | `initializeUIResources(Context)`               | `initializeUIResources()`             | `a`      |
| `Minimap`（`gameFramework/f/o`）         | `init(Context)`                                | `init()`                              | `a`      |
| `GameEngineFactory`（`gameFramework/o`） | `createGameEngine(Context)`                    | `createGameEngine()`                  | `a`      |
| `GameLogicFactory`（`gameFramework/v`）  | `createGameEngine(Context)`                    | `createGameEngine()`                  | `a`      |

### 2. `Activity` + `GameView` 合并为 `CoreGameView`

fork 用平台无关的 `io.github.rwx.platform.CoreGameView` 取代 original 的
`android.app.Activity` + `com.corrodinggames.rts.appFramework.GameView` 两个参数。

| 类（jar 类）                      | original                                          | fork                                        | 混淆 id |
|-----------------------------------|---------------------------------------------------|---------------------------------------------|---------|
| `GameEngine`（`gameFramework/l`） | `colorizeLogMessage(Activity, GameView, boolean)` | `colorizeLogMessage(CoreGameView, boolean)` | `a`     |
| `GameLogic`（`game/i`）           | `colorizeLogMessage(Activity, GameView, boolean)` | `colorizeLogMessage(CoreGameView, boolean)` | `a`     |