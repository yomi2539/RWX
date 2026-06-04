# 区域控制

区域控制由内置 JVM 模组提供：双方争夺 **控制区域（control zone）**。单位占领区域后，区域按计分间隔持续加分，先达到分数上限的一方获胜。

内置示例地图：[Circle Control (4p)](https://github.com/yomi2539/RWX/blob/main/assets/maps/skirmish/%5Bp4%5DCircle%20Control%20%284p%29.tmx)。

## 游玩流程

1. 单位进入区域并开始占领。
2. 完全占领后，区域持续给所属阵营加分。
3. 区域被另一阵营单位进入时进入争夺；争夺期间不计分。
4. 已占领区域可被攻击方削弱并夺取。
5. 某一方达到地图配置的胜利分数后结束。


## 地图制作

地图通过 `map_info` 的 `game_mode` 属性启用 `areaControl`，控制区域使用 `control_zone` 对象。属性名、默认值和编辑器行为以示例地图及源码为准：

- [AreaControlMod.kt](https://github.com/yomi2539/RWX/blob/main/builtin-mods/area-control/src/main/kotlin/io/github/mods/areacontrol/AreaControlMod.kt)
- [AreaControlState.kt](https://github.com/yomi2539/RWX/blob/main/builtin-mods/area-control/src/main/kotlin/io/github/mods/areacontrol/AreaControlState.kt)
- [AreaControlEditor.kt](https://github.com/yomi2539/RWX/blob/main/builtin-mods/area-control/src/main/kotlin/io/github/mods/areacontrol/AreaControlEditor.kt)

区域控制地图至少需要一个 `control_zone`。

## 联机注意

- 地图会声明 `mode:areacontrol` 特性。
- 加入者客户端需要启用支持该模式的内置 JVM 模组，否则无法加载地图。
- 非支持该模式的客户端无法正确进入对局。

## 相关文档

- [P2P 联机](./p2p.md)
- [JVM 模组](../modding/jvmMod.md)
