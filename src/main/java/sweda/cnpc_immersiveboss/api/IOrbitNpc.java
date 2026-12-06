package sweda.cnpc_immersiveboss.api;

/**
 * 从服务端脚本的 {@code e.npc} 调用，开始水平绕圈；启动成功返回 {@code true}。
 * <p>时长用秒，速度使用步行速度的倍率（负数反转方向），距离用格。
 * 缺省时长为 3 秒、距离为 5～8 格；传 {@code null} 目标时使用当前攻击目标。</p>
 * <p>双距离重载顺序为上限、下限，反传也会自动归一化。单距离重载使用固定半径。</p>
 * <pre>{@code e.npc.startOrbit(4, 1.5, 8, 6, e.npc.getAttackTarget(), null);}</pre>
 */
public interface IOrbitNpc {
    boolean startOrbit();
    boolean startOrbit(Object durationSeconds);
    boolean startOrbit(Object durationSeconds, Object speedMultiplier);
    boolean startOrbit(Object durationSeconds, Object speedMultiplier,
                       Object distance, Object target, Object animation);
    boolean startOrbit(Object durationSeconds, Object speedMultiplier,
                       Object maxDistance, Object minDistance,
                       Object target, Object animation);
    boolean stopOrbit();
    boolean isOrbiting();
}
