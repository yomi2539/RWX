# 单位命令

`api.commands`
向实时单位提交原生命令。请求、命令类型、目标类型和结果定义见 [UnitCommands.kt](https://github.com/yomi2539/RWX/blob/main/mod-api/src/main/kotlin/io/github/rwx/mod/api/UnitCommands.kt)。

使用要点：

- `accepted` 表示请求已进入交付队列，不代表单位一定能完成命令。
- 列表提交按顺序执行，前面的请求不会因后面的失败而回滚。
- 命令影响模拟，应在事件回调、调度任务或队伍动作中提交，不要从渲染器或 Compose 组合中提交。
- 保存的单位引用可能失效，使用前通过 `api.unitWorld.state(ref)` 重新确认。
- 联机时各端要从相同的同步事件生成相同的命令。
- `api.commands` 不应用 AI 控制范围和 Action Space；需要限制时使用 `api.ai.submitActions`，见 [AI](jvm-ai.md)。
