# 游戏运行时

`api.game`
提供版本、Tick、无头模式、日志、调度、队伍状态、队伍动作、结束对局和投射物/炮塔生命周期观察。具体接口见 [Api.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Api.kt)。

使用要点：

- 影响模拟的逻辑使用 `schedule`、`repeat` 或 Tick 回调，不要依赖系统时间、线程 sleep 或不可复现的随机数。
- 队伍动作由模组声明、由本地队伍请求执行，适合需要联机同步的开关、技能或购买。
- `endMatch` 由游戏模式或规则逻辑调用，用于结束当前对局。
- 投射物和炮塔观察器适合播放声音、切换动画或触发一次性逻辑；实例 ID 可能复用，需要区分实例时结合实例代次。

## 单位世界

`api.unitWorld`
用于查询和修改实时单位，支持状态查询、条件查询、轻量存在性查询、传送、创建和更新。类型定义见 [UnitWorld.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/UnitWorld.kt)。

使用要点：

- `state(ref)` 返回当前实时状态，单位销毁或失效时返回空。
- `query` / `presence` 用于按队伍、类型、范围等条件筛选单位。
- `spawn` 只创建当前模组声明的单位。
- 单位引用可能失效，使用前用 `state(ref)` 重新确认。
- 查询和修改应在事件回调、调度任务或队伍动作等模拟回调中执行，不要从渲染器或 Compose 组合中调用。

## 地图、地形与游戏模式

`api.maps` 提供地图信息、触发对象、地图属性、瓦片查询和地形覆盖；`api.rules` 提供 Game
Mode、编辑器动作和当前模式访问。类型定义见 [Content.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Content.kt)、[GameModes.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/GameModes.kt)
和 [Terrain.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Terrain.kt)。

使用要点：

- 地图通过 `map_info` 的 `game_mode` 属性选择 JVM Game Mode。
- `GameModeContext` 提供地图属性、触发对象和编辑器状态；`GameMode` 负责更新、渲染、快照和清理。
- 编辑器动作通过 `registerEditorAction` 添加，回调收到选择结果。
- `api.maps.updateGameModeMap` 只允许更新当前 Game Mode 声明的对象类型和属性。
- `registerMap`、`registerTileset` 目前只记录数据，不会直接改变当前对局。

参考实现：[Area Control](https://github.com/yomi2539/RWX/tree/main/builtin-mods/area-control/src/main/kotlin/io/github/mods/areacontrol)。

## 偏好与联机特性

- `api.preferences`
  提供按模组隔离的本地偏好读写，见 [Preferences.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Preferences.kt)。
- `api.network.declareFeature` 声明联机特性，房主会把声明的特性用于 P2P
  房间协商，见 [Network.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Network.kt)
  和 [FeatureMessages.kt](https://github.com/yomi2539/RWX/blob/main/core/src/main/kotlin/io/github/rwx/p2p/FeatureMessages.kt)。

## Audio

`api.audio` 注册并播放音效；`registerMusic`
目前只保存数据。接口见 [Content.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Content.kt)。

## Localization

`api.localization` 注册运行时词条并按 locale
翻译。接口见 [Content.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Content.kt)。

## Assets

`api.assets` 读取 JAR 内 `assets/` 资源或已挂载的外部目录。普通路径相对 `assets/`；`挂载名:路径`
优先从挂载目录读取。挂载目录只在本机可读，不会被联机同步。接口见 [Api.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Api.kt)。

## 资源加密

模组 JAR 中的 `assets/`
可以选择性加密，避免被随意解包。可用模式和命令以 [ModAssetTool.kt](https://github.com/yomi2539/RWX/blob/main/mod-tools/src/main/kotlin/io/github/rwx/mod/tools/ModAssetTool.kt)
为准。
