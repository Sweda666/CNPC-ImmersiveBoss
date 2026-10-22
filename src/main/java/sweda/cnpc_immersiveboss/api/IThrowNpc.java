package sweda.cnpc_immersiveboss.api;

import noppes.npcs.api.entity.IEntity;

/** Script-facing throw-animation shortcuts mixed into CNPC's NPC wrapper. */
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
