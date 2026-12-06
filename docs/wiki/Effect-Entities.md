# 脚本特效实体

`0.6.2` 起，服务端脚本可生成定时消失的 GeckoLib 动画实体。NPC 和世界包装器各提供四个 `spawnEffect` 重载，详见 [在线 API](https://sweda666.github.io/CNPC-ImmersiveBoss/)。

## 播放特效

```javascript
function interact(e) {
    var npc = e.npc;
    var model = "example:geo/arc.geo.json";
    var effectId = npc.spawnEffect(model, "sweep", 0, 0, 0, 12, 0, null);
    var world = npc.getWorld();
    world.spawnEffect(model, "sweep", npc.getX(), npc.getY(), npc.getZ(),
                      90, 0, 12, 0, null);
}
```

- `example:geo/arc.geo.json` 对应 `example:textures/entity/arc.png` 和 `example:animations/arc.animation.json`。动画名取自动画文件中的定义。
- NPC 入口的 `x, y, z` 是相对 NPC 包围盒中心、沿世界轴的偏移。世界入口使用绝对坐标。
- 可在 `model` 前传入实体包装器 `owner` 来指定归属。省略时，NPC 入口使用调用者，世界入口无归属。归属不影响放置位置。
- 完整参数顺序为 `owner, model, animation, x, y, z, rotation, pitch, duration, repeatDelay, onCollision`。可同时省略 `rotation` 和 `pitch`。默认使用归属实体的 yaw（无归属时为 `0`）与 `0` pitch。角度用度，yaw `0` 朝南（`+Z`），pitch 为正时向下。时长与接触间隔均用 tick。
- 返回值为 Java `long` 特效 ID。生成失败返回 `-1`。脚本可用 `String(effectId)` 比较 ID，保留整数精度。

## 接触回调

将服务器的 `config/cnpc_immersiveboss-common.toml` 中 `[effect]` 的 `enableCollisionDetection` 设为 `true`，并在调用时传入 `function(owner, target, hitboxName, effectId) { ... }`。纯视觉特效可传 `null`。

沿用 [碰撞箱建模](Hitbox-Modeling) 中的骨骼命名。特效的碰撞箱按放置位置和朝向生成静态传感器。视觉动画播放时传感器保持静态。接触由回调处理，传感器本身只做重叠检测。归属实体和其他特效会被排除，世界特效的 `owner` 也可能为 `null`。

`repeatDelay = 0` 时，每次进入接触触发一次，离开再接触可重新触发。正值允许在持续接触中按该 tick 数再次触发。`hitboxName` 是最先匹配的特效碰撞箱名称。
