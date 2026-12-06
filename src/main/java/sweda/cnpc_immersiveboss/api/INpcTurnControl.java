package sweda.cnpc_immersiveboss.api;

/**
 * 转向限速和导航速度下限直接从 {@code e.npc} 调用。
 * <pre>{@code e.npc.setTurnSpeedLimit(3);}</pre>
 * <p>转向上限用度/tick，{@code 0} 冻结水平转向。</p>
 */
public interface INpcTurnControl {
    /**
     * 设置并启用每 tick 的最大水平转角，设置会随 NPC 保存。
     * @param degreesPerTick 有限的角度值，范围为 0 到 180 度/tick。0 冻结水平转向。
     * @return 设置成功时为 {@code true}
     */
    boolean setTurnSpeedLimit(float degreesPerTick);

    /** @return 当前启用的限速，单位为度/tick。限速未启用时返回 -1。 */
    float getTurnSpeedLimit();

    /** @return 水平转向限速是否已启用 */
    boolean hasTurnSpeedLimit();

    /**
     * 启用或停用限速，保留已配置的速度。未设置速度时默认使用 10 度/tick。
     * @param enabled 是否启用限速
     * @return 设置成功时为 {@code true}
     */
    boolean setTurnSpeedLimitEnabled(boolean enabled);

    /**
     * 停用限速并清除等待中的渐进转向。
     * @return 调用前限速已启用时为 {@code true}
     */
    boolean clearTurnSpeedLimit();

    /** @return 导航速度倍率下限，默认 0.2 */
    float getMinimumNavigationSpeedScale();

    /**
     * 设置 NPC 在导航时因转向而减速的速度下限。
     * @param scale 导航速度倍率，范围为 0 到 1
     * @return 设置成功时为 {@code true}
     */
    boolean setMinimumNavigationSpeedScale(float scale);

    /**
     * 绕过限速，立即设置实体、身体和头部的水平朝向。
     * @param rotation Minecraft yaw，单位为度
     */
    void setRotationImmediate(float rotation);
}
