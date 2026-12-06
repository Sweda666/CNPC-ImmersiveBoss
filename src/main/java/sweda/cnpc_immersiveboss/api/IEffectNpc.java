package sweda.cnpc_immersiveboss.api;

import noppes.npcs.api.entity.IEntity;

/**
 * 从 {@code e.npc} 生成短时 GeckoLib 特效（0.6.2）。坐标是从 NPC 包围盒中心出发、沿世界轴的偏移。
 * <p>可选的 {@code owner} 只改变归属，不改变位置原点；省略时使用调用者。
 * 时长和重复间隔用 tick，省略角度时使用 owner 的 yaw（无 owner 时为 0）和 0 pitch。</p>
 * <p>返回特效 ID，生成失败返回 {@code -1}。传 {@code null} 回调可只播放动画。
 * 有回调且开启 {@code effect.enableCollisionDetection} 时，静态传感器才会检测接触。</p>
 * <pre>{@code e.npc.spawnEffect("example:geo/arc.geo.json", "sweep", 0, 0, 0, 12, 0, null);}</pre>
 */
public interface IEffectNpc {
    /** 显式指定朝向，并使用调用者作为 owner。其余参数同带 owner 的完整重载。 */
    long spawnEffect(String model, String animation, double x, double y, double z,
                     float rotation, float pitch, int duration, int repeatDelay, Object onCollision);

    /**
     * 在调用者包围盒中心的指定偏移处生成特效，并显式指定朝向。
     * @param owner 用于归属判定的实体，显式传 {@code null} 时无归属
     * @param model GeckoLib 模型资源位置，例如 {@code example:geo/arc.geo.json}
     * @param animation 模型配套动画文件中的动画名
     * @param x 沿世界 X 轴的偏移，单位为格
     * @param y 沿世界 Y 轴的偏移，单位为格
     * @param z 沿世界 Z 轴的偏移，单位为格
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

    /** 使用调用者作为 owner，默认沿用其 yaw，pitch 为 0 度。 */
    long spawnEffect(String model, String animation, double x, double y, double z,
                     int duration, int repeatDelay, Object onCollision);

    /** 默认沿用 owner 的 yaw，显式传 {@code null} 时 yaw 为 0 度。pitch 为 0 度。 */
    long spawnEffect(IEntity owner, String model, String animation,
                     double x, double y, double z, int duration,
                     int repeatDelay, Object onCollision);
}
