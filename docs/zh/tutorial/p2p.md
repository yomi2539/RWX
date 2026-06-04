# P2P 联机

P2P 联机用于在没有传统房间服务器转发游戏流量的情况下建立多人游戏连接。游戏数据走 WebRTC DataChannel；房间公告、房间列表、能力查询和信令发送走
HTTP 大厅服务，WebRTC 信令与模组传输信令的接收走大厅服务的 WebSocket 长连接。

## 当前状态

P2P 联机仍属于实验性功能。它的目标是提高公网环境下的直连成功率，但不能保证所有网络都能连通。

主要特性：

- 游戏流量走 WebRTC DataChannel。
- WebRTC 使用 ICE/STUN/TURN 进行 NAT 穿透。
- 房间公告、房间列表和能力查询通过 HTTP 大厅服务交换；信令由客户端 HTTP PUT 提交、经 WebSocket 推送接收；
- 房间公告包含地图、房间状态、人数、模组状态和所需特性。
- 加入者可自动下载房主允许传输的旧版 INI/rwmod 模组。

## 连接流程

1. 房主开启多人房间，P2P 服务发布房间公告并启动 WebRTC host。
2. 加入者从大厅服务拉取房间列表，选择房间后校验版本、密码、状态和能力。
3. 双方经由大厅服务交换 WebRTC offer/answer/ICE candidate。
4. 若房间启用模组传输，先通过 `transfer-v1` 通道补齐旧版模组。
5. 游戏客户端连接本地 `127.0.0.1` 转发端口，P2P 层在本地 TCP socket 和 DataChannel 之间转发游戏字节流。

```mermaid
flowchart TB
    subgraph Lobby[大厅服务 HTTP + WebSocket]
        Store[房间公告与信令存储]
        Ws[WebSocket 信令推送]
        Store --> Ws
    end

    subgraph Host[房主]
        H1[开启多人房间]
        H2[发布房间公告]
        H3[启动 WebRTC Host]
        H1 --> H2 --> H3
    end

    subgraph Client[加入者]
        C1[拉取房间列表]
        C2[校验版本/密码/能力]
        C3[交换 WebRTC 信令]
        C4[可选模组传输]
        C5[连接本地转发端口]
        C1 --> C2 --> C3 --> C4 --> C5
    end

    H2 --> Store
    C1 --> Store
    C3 -->|HTTP PUT 信令| Store
    H3 -->|HTTP PUT 信令| Store
    Ws -.->|offer/answer/ICE| C3
    Ws -.->|offer/answer/ICE| H3
```

## 本地配置

所有 P2P 设置都从游戏工作目录下的 `p2p.toml` 读取；

配置项以源码为准：[P2PConfig.kt](https://github.com/yomi2539/RWX/blob/main/core/src/main/kotlin/io/github/rwx/p2p/P2PConfig.kt)。

常用调整：

- `webrtc.iceServers`：STUN/TURN 地址；TURN 可用于严格 NAT、对称 NAT 或 CGNAT。
- `discovery.service.urls`：大厅服务地址，可配置多个冗余服务；HTTP 基址同时用于派生 WebSocket 地址。
- `discovery.service.enable` / `timeoutMs` / `maxBytes` / `maxRoomsPerUrl`：服务发现开关、超时、响应大小与单服务房间数上限。
- `discovery.service.refreshIntervalMs`：房间列表刷新间隔。
- `discovery.roomAnnounceIntervalMs`：大厅服务定时 tick 间隔（房间公告刷新、能力广播与发现刷新）。
- `discovery.service.publish.updateIntervalMs` / `roomTtlMs` / `deleteOnClose`：房间公告刷新、有效期与关闭时是否删除。
- `webrtc.proxy`：本地 TCP/DataChannel 转发的缓冲区、超时和线程数。

## 模组传输

P2P 房间可携带旧版 INI/rwmod 模组的传输广告。房主创建 P2P 房间时可选择是否允许分享模组；加入者确认房间需要模组后，通过独立的
`transfer-v1` WebRTC 信令通道下载并安装。

当前限制：

- 只传输旧版 RW 风格 INI/rwmod 模组。
- JVM 模组不通过该通道传输，加入者需本地已安装相同 JVM 模组。
-
大小、文件数和缓存限制见 [TransferProtocol.kt](https://github.com/yomi2539/RWX/blob/main/core/src/main/kotlin/io/github/rwx/p2p/transfer/TransferProtocol.kt)。
- 房间密码错误会触发短暂锁定；传输可断点续传。

## 与传统联机的区别

传统联机通常需要玩家手动输入 IP，或依赖服务器列表。P2P 联机会自动发现大厅房间，并尝试用 WebRTC 穿透 NAT。一旦 NAT
穿透成功，游戏数据就直接在玩家之间传输，不经过服务器转发，理论上可以降低延迟和服务器成本。大厅服务只存房间公告与信令包、并把信令推送给
WebSocket 订阅方，不转发游戏流量。

但 P2P 不等于 100% 可连接：

- 双方都是普通家用 NAT 时，STUN 通常有机会成功。
- 一方或双方处于严格 NAT、对称 NAT 或运营商 CGNAT 时，纯 STUN 可能失败。
- 没有 TURN 时，WebRTC 打洞失败就没有可靠兜底。

## 故障排查

看不到房间：

- 确认双方使用相同版本的游戏（版本或房间 schema 不匹配会被丢弃）。
- 等待几秒后刷新列表。
- 检查防火墙是否阻止游戏的网络访问。
- 公网环境下房间发现依赖大厅服务；如果大厅服务不可达，或 `discovery.service.enable` 被关闭导致服务发现被禁用，房间不会出现。

能看到房间但连接失败：

- 尝试配置 TURN server。
- 检查系统防火墙是否拦截 UDP。
- 如果只配置 STUN，严格 NAT 或 CGNAT 下可能无法连接。
- 查看日志中的大厅服务、信令 WebSocket、和 WebRTC 初始化错误。

模组传输失败：

- 房间公告显示 `preparing` 时等待打包完成；显示 `unsupported` 表示包含不支持传输的包，需手动安装。
- JVM 模组或地图缺失时需手动安装/补齐。
- 反复校验失败时检查磁盘剩余空间。

## 限制

- 当前没有内置免费的 TURN 中继服务。
- 默认 STUN 节点不转发流量，只提供地址发现。
- 大厅服务不可用时无法发现房间、发送与接收信令。
- P2P 功能仍在迭代中，建议遇到问题时保留日志便于排查。
