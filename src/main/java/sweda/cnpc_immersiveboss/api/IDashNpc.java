package sweda.cnpc_immersiveboss.api;

/**
 * 从服务端脚本的 {@code e.npc} 调用，冲向启动时采样的位置，不跟踪移动目标。
 * <p>时长用秒，{@code startDash} 的速度用格/秒；{@code startDashTo} 根据距离和时长计算速度。
 * 目标可用 CNPC 实体或坐标；仅 {@code startDash} 可传 {@code null}，表示沿当前朝向冲刺。</p>
 * <p>默认水平冲刺、线性曲线。三维冲刺包含高度差；遇阻可能提前结束。启动成功返回 {@code true}。</p>
 * <pre>{@code e.npc.startDashTo(e.npc.getAttackTarget(), 0.8, "sineIn");}</pre>
 */
public interface IDashNpc {
    /** 按指定速度水平冲刺，使用线性曲线。速度必须为正数，单位为格/秒。 */
    boolean startDash(Object target, Object durationSeconds, Object speed);
    /** 最后一个参数可传曲线名，也可传布尔值指定是否三维冲刺。 */
    boolean startDash(Object target, Object durationSeconds, Object speed, Object option);
    /** 最后两个参数可传 {@code (threeDimensional, curve)} 或 {@code (curve, animation)}。 */
    boolean startDash(Object target, Object durationSeconds, Object speed,
                      Object first, Object second);
    /** 按指定速度冲刺。三维模式、曲线和动画的默认值与 {@link #startDashTo(Object, Object, Object, Object, Object)} 相同。 */
    boolean startDash(Object target, Object durationSeconds, Object speed,
                      Object threeDimensional, Object curve, Object animation);

    /** 水平冲向目标，使用线性曲线。目标和时长同五参数版。 */
    boolean startDashTo(Object target, Object durationSeconds);

    /**
     * 冲向目标，并指定曲线或三维模式。
     * @param target 目标实体或坐标，在开始时采样
     * @param durationSeconds 正数，单位为秒
     * @param option 曲线名，或控制三维模式的布尔值。传 {@code null} 使用默认设置。
     * @return 成功启动时为 {@code true}
     */
    boolean startDashTo(Object target, Object durationSeconds, Object option);

    /**
     * 冲向目标，最后两项可传 {@code (threeDimensional, curve)} 或 {@code (curve, animation)}。
     * 选择曲线加动画的形式时，使用水平冲刺。目标、时长及各选项同五参数版。
     */
    boolean startDashTo(Object target, Object durationSeconds,
                        Object first, Object second);

    /**
     * 按目标距离和时长计算速度，并以指定曲线冲向目标。
     * @param target CNPC 实体、CNPC 坐标或原生实体，在开始时采样
     * @param durationSeconds 正数，单位为秒
     * @param threeDimensional {@code true} 时包含高度差。省略或传 {@code null} 时仅水平冲刺。
     * @param curve 速度曲线名，例如 {@code sineIn}。省略或传 {@code null} 时使用线性曲线。
     * @param animation 冲刺期间播放的动画名。省略或传 {@code null} 时沿用现有动画。
     * @return 成功启动时为 {@code true}
     */
    boolean startDashTo(Object target, Object durationSeconds,
                        Object threeDimensional, Object curve, Object animation);

    /** @return 有正在进行的冲刺且成功停止时为 {@code true} */
    boolean stopDash();
    /** @return NPC 当前是否正在冲刺 */
    boolean isDashing();
}
