# 电影黑边

0.6.1 提供按玩家播放的电影黑边效果，由服务端命令控制，客户端绘制。客户端和服务端应安装相同版本。

## 启用客户端效果

`config/cnpc_immersiveboss-client.toml` 中的效果默认关闭。启用基础黑边：

```toml
[cinematicBars]
enable = true
enableFramebufferFilter = false
preserveParticles = true
disableFilterWithShaders = true
```

`enableFramebufferFilter` 用于实体/粒子透出合成，按需开启。`preserveParticles` 允许粒子透出；`disableFilterWithShaders` 默认在 Fabulous 或着色器渲染管线下关闭过滤合成。基础黑边与过滤合成是独立选项。

## 命令

需要权限等级 2：

```text
/cinematicbars <player> <mode> <fadeIn> <hold> <fadeOut> <width> [filter]
/cinematicbars clear <player>
```

| 参数 | 含义 |
| --- | --- |
| `player` | 单个玩家名或单人选择器，如 `@p` |
| `mode` | `transparent` 淡入淡出；`vertical` 上下滑动；`horizontal` 水平展开 |
| `fadeIn` / `fadeOut` | 淡入/淡出的 tick 数，范围 0～1200 |
| `hold` | 停留 tick 数，范围 0～72000；20 tick 为 1 秒 |
| `width` | 单侧黑边尺寸，按实际绘制区域的半高限制，范围 0～10000 |
| `filter` | `none`（默认）、`entities`、`particles` 或 `both`，指定透出的内容 |

例如淡入 1 秒、停留 5 秒、淡出 1 秒：

```mcfunction
/cinematicbars @p transparent 20 100 20 80 none
/cinematicbars @p vertical 20 100 20 80 both
/cinematicbars clear @p
```

尺寸为 `0` 时不显示黑边。再次执行命令会替换当前时间线；关闭客户端 `enable` 后不会启动效果。过滤效果还取决于客户端合成设置和渲染管线。

[返回首页](Home)
