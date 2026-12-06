package sweda.cnpc_immersiveboss.api;

import noppes.npcs.api.entity.IEntity;

/**
 * 从服务端脚本的 {@code e.npc} 调用，对玩家执行 GeckoLib 投技。目标传玩家的 CNPC 实体包装器，时长用 tick。
 * <pre>{@code e.npc.startThrow(player, "grab", 60);}</pre>
 * <p>挣扎模式：{@code none}、{@code ad}、{@code space}、{@code shift}，也可分别用 {@code 0}～{@code 3}。
 * 缺省无挣扎、难度 5、不恢复起始位置。{@code returnToStart} 为真时，结束或挣脱后恢复玩家起始位置。</p>
 * <p>{@code onEscape} 和 {@code onFinish} 可传接收 {@code (npc, player)} 的函数、后续动画名或 {@code null}。
 * 回调在服务器恢复玩家状态后执行；手动取消不触发这两个回调。</p>
 */
public interface IThrowNpc {
    /** Starts a throw against a player using the NPC's GeckoLib animation. */
    boolean startThrow(IEntity target, String animation, int durationTicks);
    boolean startThrow(IEntity target, String animation, int durationTicks, int struggleMode);
    boolean startThrow(IEntity target, String animation, int durationTicks, int struggleMode, int difficulty);
    boolean startThrow(IEntity target, String animation, int durationTicks, int struggleMode, int difficulty,
                       boolean returnToStart);
    boolean startThrow(IEntity target, String animation, int durationTicks, boolean returnToStart);
    boolean startThrow(IEntity target, String animation, int durationTicks, boolean returnToStart,
                       String struggleMode);
    boolean startThrow(IEntity target, String animation, int durationTicks, boolean returnToStart,
                       String struggleMode, Integer difficulty);
    boolean startThrow(IEntity target, String animation, int durationTicks, boolean returnToStart,
                       String struggleMode, int difficulty);
    boolean startThrow(IEntity target, String animation, int durationTicks, boolean returnToStart,
                       int struggleMode);
    boolean startThrow(IEntity target, String animation, int durationTicks, boolean returnToStart,
                       int struggleMode, int difficulty);
    /** Nashorn arithmetic expressions are represented as doubles. */
    boolean startThrow(IEntity target, String animation, double durationTicks, boolean returnToStart,
                       int struggleMode, int difficulty);
    boolean startThrow(IEntity target, String animation, Double durationTicks, Boolean returnToStart,
                       Integer struggleMode, Integer difficulty, Object onEscape,
                       Object onFinish);
    boolean startThrow(IEntity target, String animation, int durationTicks, Integer struggleMode,
                       Integer difficulty, Object onEscape);
    boolean startThrow(IEntity target, String animation, int durationTicks, Integer struggleMode,
                       Integer difficulty, Object onEscape, Object onFinish);

    boolean startThrow(IEntity target, String animation, int durationTicks, Integer struggleMode,
                       Integer difficulty, Boolean returnToStart, Object onEscape,
                       Object onFinish);
    boolean startThrow(IEntity target, String animation, int durationTicks, Boolean returnToStart,
                       String struggleMode, Integer difficulty, Object onEscape,
                       Object onFinish);

    boolean startThrow(IEntity target, String animation, int durationTicks, Boolean returnToStart,
                       String struggleMode, Integer difficulty, Object onEscape);

    boolean startThrow(IEntity target, String animation, int durationTicks, Boolean returnToStart,
                       Integer struggleMode, Integer difficulty, Object onEscape,
                       Object onFinish);

    boolean startThrow(IEntity target, String animation, int durationTicks, Boolean returnToStart,
                       Integer struggleMode, Integer difficulty, Object onEscape);

    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode);

    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       Integer difficulty);
    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       int difficulty);

    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       Integer difficulty, Object onEscape);

    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       Integer difficulty, Object onEscape, Object onFinish);

    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       Integer difficulty, Boolean returnToStart, Object onEscape,
                       Object onFinish);
    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       Integer difficulty, boolean returnToStart);
    boolean startThrow(IEntity target, String animation, int durationTicks, String struggleMode,
                       boolean returnToStart);
    boolean startThrow(IEntity target, String animation, int durationTicks, int struggleMode,
                       boolean returnToStart);

    /** Stops the throw currently controlled by the supplied player. */
    boolean stopThrow(IEntity target);

    /** Returns whether the supplied player is currently controlled by a throw. */
    boolean isThrowActive(IEntity target);
}
