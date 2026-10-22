# NPC 移动与空中俯冲

本文对应 0.6.1。所有调用均在 NPC 服务端脚本执行，使用 Nashorn ES5 的 `var` 和普通 `function`。投技时长使用 tick；本文的绕圈和冲刺时长使用秒。

## 转向限速

```javascript
function init(e) {
    e.npc.setTurnSpeedLimit(3); // 每 tick 最多转 3 度
    e.npc.setRotation(180);    // 逐渐转到指定角度
}
```

限速对无目标、未进入战斗的 NPC 同样有效。`setTurnSpeedLimit(0)` 冻结水平旋转；`clearTurnSpeedLimit()` 移除限制；需要立即设置角度时使用 `setRotationImmediate(angle)`。绕圈和冲刺期间移动技能控制朝向，结束后继续使用已保存的限制。

## 绕目标运动

```javascript
var target = e.npc.getAttackTarget();
e.npc.startOrbit(4, 1.5, 7.5, 6.5, target, null);
// e.npc.isOrbiting();
// e.npc.stopOrbit();
```

参数顺序为 `durationSeconds, speedMultiplier, maxDistance, minDistance, target, animation`。速度是 NPC 步行速度的倍率，负数反转方向。距离单位为格，上下界顺序相反时自动归一化。身体朝切线方向运动，头部看向目标。

参数可为 `null`：默认持续 3 秒、距离范围 5～8 格、随机方向；空目标使用当前索敌目标，空动画使用模型配置的行走动画。无有效目标时启动返回 `false`。仅有一个距离的兼容重载会按固定半径绕圈。

绕圈只控制水平运动，不自动升空或保持高度。停止时释放绕圈动画；开始绕圈会停止正在执行的冲刺。

## 直线冲刺

```javascript
// 朝目标启动时的位置冲刺：0.8 秒、平均速度每秒 14 格。
e.npc.startDash(e.npc.getAttackTarget(), 0.8, 14, false, "sineIn", null);

// 冲向启动时采样的目标坐标，包含高度差。
e.npc.startDashTo(e.npc.getAttackTarget(), 0.8, true, "sineIn", null);
// e.npc.isDashing();
// e.npc.stopDash();
```

完整参数为：

```text
startDash(target, durationSeconds, speed, threeDimensional, curve, animation)
startDashTo(target, durationSeconds, threeDimensional, curve, animation)
```

- `target` 支持 CNPC 实体包装器、`IPos` 和原生实体；`startDash` 的空目标使用当前朝向，`startDashTo` 需要明确目标。
- `speed` 为平均格/秒；`startDashTo` 根据距离与时长计算速度。
- `threeDimensional` 默认 `false`，水平模式忽略目标 Y 并保留正常重力；`true` 包含 Y，冲刺期间暂停重力，结束时恢复。
- 曲线支持 `linear`、`sineIn`、`sineOut`、`sineInOut`、`smoothstep`、`cubicIn`、`cubicOut`。
- `animation` 填模型中的真实动画名；`null` 保留当前技能动画。

目标位置仅在启动时采样，之后玩家可以移动躲避。冲刺使用 Minecraft 碰撞移动，遇阻可能提前结束；伤害由脚本另行处理。开始冲刺会停止绕圈。

## 自动空中俯冲示例

完整脚本：[npc_air_dive_attack.js](https://github.com/Sweda666/CNPC-ImmersiveBoss/blob/ce-addon/tools/scripts/npc_air_dive_attack.js)。

1. 将完整脚本放入同一个 NPC 脚本页，启用脚本并选择 `ECMAScript`。
2. 保留同页的 `init`、`timer`、`meleeAttack`、`died` 函数；让 NPC 阵营主动索敌玩家，关闭原生远程攻击。
3. 在开阔场地用可被索敌的游戏模式接近 NPC。进入战斗后自动升空、绕圈 4 秒、俯冲、回升并重复，无需右键交互。

默认巡航半径 7 格；进战时的巡航高度固定为 `max(NPC 当前 Y, 玩家 Y + 8)`，之后每轮回到该世界 Y。俯冲 0.8 秒、回升 1.2 秒，命中范围 1.8 格，每轮最多造成 6 点伤害，并取消技能期间的原生近战伤害。

可在脚本开头调整 `HEIGHT`、`RADIUS`、`ORBIT_SECONDS`、`DIVE_SECONDS`、`RETURN_SECONDS`、`DAMAGE`、`HIT_RADIUS`。`FLY_ANIMATION` 与 `DIVE_ANIMATION` 可填模型动画名；`DEBUG = true` 会输出阶段提示。失去目标或死亡时恢复之前的导航、重力等设置，回升连续受阻则恢复设置并等待 3 秒重试。

脚本保存后需要重新初始化 NPC；通过 `load(File)` 加载的文件不会在磁盘修改后自动重载。复制时保留整个文件，遇到 `Expected } but found eof` 应检查是否漏掉后半段。

## 定时器计时

当前使用的 CustomNPCs `20260711` 版按 `ticks-- <= 0` 触发定时器，`forceStart(id, 1, true)` 每 2 个游戏 tick 回调，`forceStart(id, 0, true)` 每 tick 回调。示例用后者更新，并以 `npc.getWorld().getTotalTime()` 的差值计算阶段时间。

绕圈结束后若需要重新启动运动，应保留原俯冲截止时间；重置整个绕圈阶段会反复推迟攻击。其他 CNPC 版本的定时器行为应按对应版本验证。

[返回脚本 API](Scripting-API) · [返回首页](Home)
