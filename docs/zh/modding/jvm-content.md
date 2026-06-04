# 内容 API

`api.units` 用来声明自定义单位。单位声明由原生 INI Section 和 RWX 扩展组成，常见入口包括 `core`、`graphics`、`movement`、
`attack`、`ai`、`resource`、`action`、`turret`、`projectile`、`effect`、`attachment`、`leg`、`arm`、`placementRule`、`animation`、
`canBuild`、`template`、`rawSection`、`extension`、`on` 和 `listen`。

- `unitTemplate { }` 可复用单位模板。
- `extension { }` 放 RWX 专属数据，例如渲染绑定、受击判定和伤害覆盖。
- `on(...)` / `listen(...)` 绑定单位事件；`unitCondition { }` 描述事件条件。

具体字段、枚举和 DSL 规则以源码为准：

- [UnitDsl.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/UnitDsl.kt)
- [IniSpecDsl.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/IniSpecDsl.kt)
- [specs 目录](https://github.com/yomi2539/RWX/tree/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/specs)
- [UnitEvents.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/UnitEvents.kt)
- [UnitConditions.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/UnitConditions.kt)

武器通常由 `attack`、`turret` 和 `projectile` Section 组合；自定义渲染和观察器通过 `extension`
绑定，见[渲染与效果](jvm-rendering.md)。
