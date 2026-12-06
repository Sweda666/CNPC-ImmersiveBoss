package sweda.cnpc_immersiveboss.api;

import noppes.npcs.api.entity.IEntity;

/**
 * 从 CNPC 的世界包装器生成短时 GeckoLib 特效（0.6.2）。与 {@link IEffectNpc} 不同，坐标为世界绝对位置，
 * 省略 {@code owner} 时无归属。时长和重复间隔用 tick；返回特效 ID，生成失败返回 {@code -1}。
 * <pre>{@code e.npc.getWorld().spawnEffect("example:geo/arc.geo.json", "sweep", 100, 64, 200, 12, 0, null);}</pre>
 */
public interface IEffectWorld {
    /**
     * 在世界绝对坐标生成特效，并显式指定朝向。
     * @param owner 用于归属判定的实体，传 {@code null} 时无归属
     * @param model GeckoLib 模型资源位置，例如 {@code example:geo/arc.geo.json}
     * @param animation 模型配套动画文件中的动画名
     * @param x 世界 X 坐标，单位为格
     * @param y 世界 Y 坐标，单位为格
     * @param z 世界 Z 坐标，单位为格
     * @param rotation Minecraft yaw，单位为度。0 朝南，90 朝西。
     * @param pitch Minecraft pitch，单位为度。正值朝下。
     * @param duration 生存时长，单位为 tick，必须大于 0
     * @param repeatDelay 连续接触时两次回调的间隔，单位为 tick。0 时只在每次进入接触时回调。
     * @param onCollision {@link EffectCollisionCallback} 对应的脚本函数，传 {@code null} 仅显示特效
     * @return 特效 ID，生成失败时返回 -1
     */
    long spawnEffect(IEntity owner, String model, String animation,
                     double x, double y, double z, float rotation, float pitch,
                     int duration, int repeatDelay, Object onCollision);

    /** 显式指定 yaw 和 pitch，生成无归属的特效。 */
    long spawnEffect(String model, String animation, double x, double y, double z,
                     float rotation, float pitch, int duration, int repeatDelay, Object onCollision);

    /** 默认沿用 owner 的 yaw，无 owner 时为 0 度。pitch 为 0 度。 */
    long spawnEffect(IEntity owner, String model, String animation,
                     double x, double y, double z, int duration,
                     int repeatDelay, Object onCollision);

    /** 生成无归属的特效，yaw 和 pitch 都为 0 度。 */
    long spawnEffect(String model, String animation, double x, double y, double z,
                     int duration, int repeatDelay, Object onCollision);
}
