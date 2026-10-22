# Throw scripting

Throw animations are server authoritative. Call them from a server side
CustomNPCs script with a player `IEntity` target. Durations use ticks (`20`
ticks = one second).

Only the NPC, player, animation, and duration are required. Omitted options
default to no struggle (`none`), difficulty `5`, no return-to-start, and no
callbacks. Both option orders are accepted: `duration, mode, difficulty,
returnToStart` and the script-friendly `duration, returnToStart, mode,
difficulty`.

```javascript
function meleeAttack(a) {
    var hitboxes = ["hdb_body", "hdb_head"];
    for (var i in hitboxes) {
        a.npc.activateHitboxDamage(hitboxes[i], 0, 40, 1.0, 1, 10, 0,
            function(source, target) {
                source.cancelAllHitboxDamageWindows();
                source.startThrow(target, "attack_grab", 90, true, "ad", 5);
            });
    }
}
```

The static API supports escape and finish callbacks:

```javascript
var BossAPI = Java.type("sweda.cnpc_immersiveboss.api.ImmersiveBossAPI");
BossAPI.startThrow(npc, target, "attack_grab", 90, true, "ad", 5,
    function(npc, player) { /* escaped */ },
    function(npc, player) { /* finished */ });
```

Each callback may also be an animation name. When the corresponding outcome
occurs, the NPC plays that GeckoLib animation after the throw state is restored:

```javascript
BossAPI.startThrow(npc, target, "attack_grab", 90, true, "ad", 5,
    "throw_escape_reaction", "throw_finish_reaction");
```

The same string form is available on `npc.startThrow`. A string in the first
position only handles escape, and a string in the second position only handles
normal completion; the other callback can remain a function or `null`.

For example, the following direct wrapper call is valid and uses all defaults
after the two callbacks:

```javascript
e.npc.startThrow(e.player, "attack_grab", 120, false, "ad", 5,
    "throw_escape_reaction", "throw_finish_reaction");
```

Struggle modes are `none`, `ad`, `space`, and `shift`. The static API also
accepts numeric modes `0`–`3`. Callback arguments may be functions, animation
names, or `null`; `null` installs no callback and performs no follow-up action.
`stopThrow(target)` cancels and restores the player;
`isThrowActive(target)` checks the current state.

Players cannot attack while controlled by a throw by default. Configure this
in `config/cnpc_immersiveboss-common.toml`:

```toml
[throw]
disableTargetAttack = true
```

Set it to `false` to allow attacks during throws. The server's common config
value controls multiplayer behavior.
