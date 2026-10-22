# 0.6.1 更新说明

适用于 Minecraft 1.20.1、Forge 47.x、Java 17。当前构建使用 GeckoLib 4.8.4、CustomNPCs GBPort `20260711` 与 CNPC Gecko Addon CE 1.2.5。

## NPC 移动与脚本

- 新增 `startOrbit`、`stopOrbit`、`isOrbiting`，支持时长、速度倍率、距离范围、目标和动画。
- 新增 `startDash`、`startDashTo`、`stopDash`、`isDashing`，支持水平/三维移动、缓动曲线和动画；冲刺与绕圈互斥。
- 转向限速在无目标、未进入战斗时生效，并同步客户端渲染。
- 提供自动空中俯冲脚本：索敌后升空、绕圈、俯冲攻击并回升，无需右键。阶段计时使用世界 tick，修复绕圈不断重启、俯冲未触发的问题。

使用方法见 [NPC 移动与空中俯冲](NPC-Movement) 和 [脚本 API](Scripting-API)。

## 投技、渲染与工具

- 投技支持省略默认选项，兼容两种尾部参数顺序；挣脱/完成回调可用动画名字符串、函数或 `null`。
- 修复投技相机更新的递归问题，并调整玩家碰撞与位置恢复处理。
- 新增按玩家控制的[电影黑边命令](Cinematic-Bars)，客户端默认关闭，可选择实体/粒子透出。
- 更新 Gecko Addon CE 依赖到 1.2.5，并调整 OBB 渲染、碰撞、粒子反馈和兼容处理。
- 更新 Blockbench 碰撞箱预览工具。

## 升级与验证

客户端和服务端一起更新模组与依赖。NPC 自动战斗脚本与 JAR 分开配置，替换示例后重新初始化 NPC。

0.6.1 已通过 Java 17 下的 Gradle `build`，输出正式混淆 JAR；空中脚本计时已通过 Nashorn ES5 模拟，覆盖自动循环、不同回调频率、绕圈中断、失去目标与死亡清理。游戏中的路径、动画与伤害表现仍需结合模型和场地实测。

[返回首页](Home)
