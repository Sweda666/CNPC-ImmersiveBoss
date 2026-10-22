// CNPC ImmersiveBoss dash smoke test (Nashorn ES5).
// Paste into a dedicated NPC and enable init/interact/timer events.
// Keep the NPC out of combat. Place a wall in front of it to check collision.
// Interact once for a forward dash; interact while dashing to stop it.
// After a dash finishes, interact again to dash toward the interacting player.

var DASH_TIMER = 32002;
var DASH_SECONDS = 0.8;
var DASH_SPEED = 12.0;
var sampleTicks = 0;
var startX = 0, startY = 0, startZ = 0;
var dashCount = 0;

function log(npc, text) {
    var message = "[IBDashTest] " + text;
    Java.type("java.lang.System").out.println(message);
    npc.say(message);
}

function distanceFromStart(npc) {
    var dx = npc.getX() - startX;
    var dy = npc.getY() - startY;
    var dz = npc.getZ() - startZ;
    return Math.sqrt(dx * dx + dy * dy + dz * dz);
}

function rememberStart(npc) {
    startX = npc.getX();
    startY = npc.getY();
    startZ = npc.getZ();
    sampleTicks = 0;
}

function startForwardDash(npc) {
    rememberStart(npc);
    var started = npc.startDash(null, DASH_SECONDS, DASH_SPEED,
        false, "linear", null);
    log(npc, "forward started=" + started + " duration=" + DASH_SECONDS
        + "s speed=" + DASH_SPEED + " blocks/s yaw=" + npc.getRotation());
}

function startTargetDash(npc, player) {
    if (player == null) {
        log(npc, "No interacting player was found.");
        return;
    }
    rememberStart(npc);
    var started = npc.startDash(player, DASH_SECONDS, DASH_SPEED,
        false, "sineInOut", null);
    log(npc, "target started=" + started + " target sampled at start");
}

function init(e) {
    e.npc.clearTurnSpeedLimit();
    e.npc.getTimers().stop(DASH_TIMER);
    dashCount = 0;
    log(e.npc, "ready; attackTarget=" + (e.npc.getAttackTarget() != null)
        + "; face the dash direction, then interact");
}

function interact(e) {
    var npc = e.npc;
    if (npc.getAttackTarget() != null) {
        log(npc, "ABORT: clear the attack target before testing dash");
        return;
    }
    if (npc.isDashing()) {
        var stopped = npc.stopDash();
        log(npc, "stopped=" + stopped + " distance=" + distanceFromStart(npc));
        return;
    }
    // Alternate between current-facing movement and a sampled player target.
    dashCount++;
    if (dashCount % 2 == 0) {
        startTargetDash(npc, e.player);
    } else {
        startForwardDash(npc);
    }
    npc.getTimers().forceStart(DASH_TIMER, 1, true);
}

function timer(e) {
    if (e.id != DASH_TIMER) return;
    var npc = e.npc;
    if (!npc.isDashing()) {
        npc.getTimers().stop(DASH_TIMER);
        log(npc, "finished distance=" + distanceFromStart(npc)
            + " finalPos=" + npc.getX() + "," + npc.getY() + "," + npc.getZ());
        return;
    }
    sampleTicks++;
    if (sampleTicks % 4 == 0) {
        log(npc, "tick=" + sampleTicks + " distance="
            + distanceFromStart(npc) + " dashing=" + npc.isDashing());
    }
}

function died(e) {
    e.npc.stopDash();
    e.npc.getTimers().stop(DASH_TIMER);
}
