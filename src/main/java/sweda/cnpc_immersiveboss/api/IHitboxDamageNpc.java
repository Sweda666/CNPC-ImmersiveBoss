package sweda.cnpc_immersiveboss.api;

/**
 * 从服务端脚本的 {@code e.npc} 为指定骨骼开启碰撞伤害窗口。
 * <pre>{@code e.npc.activateHitboxDamage("hs_sword", 0, 12, 6.0);}</pre>
 * <p>延迟、窗口时长和重复间隔均用 tick。省略时默认持续 20 tick、伤害 1、每个目标最多受伤 1 次、
 * 重复间隔 10 tick、不限目标数。非正数的 {@code repeatCount} 或 {@code maxTargets} 表示该项不设上限。</p>
 * <p>{@link HitboxDamageCallback} 只在伤害实际成功后触发。</p>
 */
public interface IHitboxDamageNpc {
    boolean activateHitboxDamage(String hitboxName, int startDelayTicks);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 HitboxDamageCallback callback);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, HitboxDamageCallback callback);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage,
                                 HitboxDamageCallback callback);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage, int repeatCount);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage, int repeatCount,
                                 HitboxDamageCallback callback);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage, int repeatCount,
                                 int repeatIntervalTicks);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage, int repeatCount,
                                 int repeatIntervalTicks, HitboxDamageCallback callback);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage, int repeatCount,
                                 int repeatIntervalTicks, int maxTargets);

    boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                 int durationTicks, float damage, int repeatCount,
                                 int repeatIntervalTicks, int maxTargets,
                                 HitboxDamageCallback callback);

    boolean cancelHitboxDamageWindow(String hitboxName);

    int cancelAllHitboxDamageWindows();

    boolean isHitboxDamageWindowActive(String hitboxName);

    int getHitboxDamageWindowRemainingTicks(String hitboxName);

    String[] getActiveHitboxDamageWindows();
}
