# AI

`api.ai` 用来配置 AI
玩家、读取观察帧和提交单位命令。接口和数据类型见 [AiBehavior.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/AiBehavior.kt)。

使用方式：

- `registerAgent` / `bindAgent` 注册 AI Agent 并绑定控制范围。
- `configurePlayer` / `setPlayerEnabled` 配置玩家模式和启用状态。
- `currentObservation` 返回指定范围内的队伍、资源、地图和单位快照。
- `submitActions` 提交命令，并应用 AI 控制范围、Action Space 和观察过滤。

`submitActions` 与 `api.commands` 的命令含义一致，区别只在 AI 限制。这个接口只提供进程内数据和命令契约，不负责连接外部进程。
