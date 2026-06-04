# 渲染与效果

`api.graphics` 负责纹理、单位/投射物/炮塔/效果/地形渲染器、地形 Shader、动画、Shader
和渲染通道。具体接口见 [Graphics.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Graphics.kt)。

使用方式：

1. 通过 `api.graphics` 注册纹理、渲染器或 Shader。
2. 在单位、投射物、炮塔、效果或地形覆盖的扩展配置中绑定渲染器，见[内容 API](jvm-content.md)。
3. 地形覆盖先注册渲染器，再通过 `api.maps.addOverlay` 放到瓦片上。

渲染回调运行在绘制阶段，`RenderCanvas` 只在回调内有效。上下文提供的是屏幕坐标快照；需要世界状态时回到模拟回调查询。具体上下文字段见
`Graphics.kt`
和 [Terrain.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Terrain.kt)。

`api.game` 还提供投射物和炮塔开火周期观察器，用于播放声音、切换动画或触发一次性逻辑；对象 ID
可能复用，需要区分实例时结合实例代次。类型定义见 [Projectiles.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/Projectiles.kt)
和 [TurretFireCycle.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/TurretFireCycle.kt)。
