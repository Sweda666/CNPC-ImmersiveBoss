# 0.6.2 更新说明

[下载 0.6.2](https://github.com/Sweda666/CNPC-ImmersiveBoss/releases/tag/v0.6.2) · [安装指南](Installation-and-Quick-Start) · [脚本 API 查询](https://sweda666.github.io/CNPC-ImmersiveBoss/)

## 脚本特效实体

- `e.npc.spawnEffect(...)` 以 NPC 包围盒中心为坐标原点。`e.npc.getWorld().spawnEffect(...)` 使用绝对世界坐标。
- 可指定归属、动画、持续时间及 yaw/pitch。碰撞检测默认关闭。启用 `effect.enableCollisionDetection` 并传入回调后，静态传感器才会检查实体接触。
- 完整参数与示例见 [脚本特效实体](Effect-Entities)。

## 碰撞箱性能和脚本修复

- 客户端至多每个游戏 tick 采样一次 NPC 的动画 OBB，几何变化时发送快照。服务端缓存骨骼名称和物理碰撞分类。
- DEBUG 日志可通过 `[HitboxPerf]` 查看采样、同步、候选实体和 SAT 检测计数。
- 实现了 `startThrow(target, animation, durationTicks, struggleMode, difficulty, onEscape)` 的数字挣扎模式重载。仅需要挣脱回调的脚本可省略 `onFinish`。

多人游戏请同时更新客户端与服务端。依赖版本见 [安装与快速开始](Installation-and-Quick-Start)。
