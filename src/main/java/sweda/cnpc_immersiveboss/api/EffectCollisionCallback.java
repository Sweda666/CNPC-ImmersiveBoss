package sweda.cnpc_immersiveboss.api;

import noppes.npcs.api.entity.IEntity;

@FunctionalInterface
public interface EffectCollisionCallback {
    void onCollision(IEntity owner, IEntity target, String hitboxName, long effectId);
}
