// Nashorn ES5. Paste into a dedicated test NPC's script tab and enable scripts.
// init runs the test; interact repeats it. Keep init/interact/timer together.
// The NPC stays out of combat. Results appear in chat and latest.log.
var TEST_TIMER = 32001;
var stage = 0, ticks = 0, previous = 0, startYaw = 0;
var maxStep = 0, failures = 0;

function log(npc, text) {
    var message = "[IBTurnTest] " + text;
    Java.type("java.lang.System").out.println(message);
    npc.say(message);
}

function difference(a, b) {
    return ((a - b + 540) % 360 + 360) % 360 - 180;
}

function begin(npc) {
    if (npc.getAttackTarget() != null) {
        log(npc, "Please use an idle NPC without an attack target.");
        return;
    }
    npc.getTimers().stop(TEST_TIMER);
    npc.getAi().setMovingType(0);
    npc.getAi().setStandingType(1);
    npc.clearTurnSpeedLimit();
    npc.setRotationImmediate(0);
    stage = 0;
    failures = 0;
    next(npc);
    npc.getTimers().forceStart(TEST_TIMER, 1, true);
}

function next(npc) {
    stage++;
    ticks = 0;
    maxStep = 0;
    previous = startYaw = npc.getRotation();
    if (stage == 1) npc.setTurnSpeedLimit(3);
    if (stage == 2) npc.setTurnSpeedLimit(0);
    if (stage == 3) npc.clearTurnSpeedLimit();
    log(npc, "stage=" + stage + " limit=" + npc.getTurnSpeedLimit()
        + " start=" + startYaw + " target=" + (startYaw + 120)
        + " attackTarget=" + (npc.getAttackTarget() != null));
    npc.setRotation(startYaw + 120);
}

function init(e) { begin(e.npc); }
function interact(e) { begin(e.npc); }

function timer(e) {
    if (e.id != TEST_TIMER) return;
    var npc = e.npc;
    var yaw = npc.getRotation();
    maxStep = Math.max(maxStep, Math.abs(difference(yaw, previous)));
    previous = yaw;
    ticks++;
    if (npc.getAttackTarget() != null) {
        npc.getTimers().stop(TEST_TIMER);
        log(npc, "ABORT: NPC entered combat; repeat with an idle NPC.");
        return;
    }
    if (ticks % 20 == 0) {
        log(npc, "stage=" + stage + " tick=" + ticks + " yaw=" + yaw
            + " maxStep=" + maxStep);
    }
    if (ticks < 80) return;
    var expected = stage == 2 ? startYaw : startYaw + 120;
    var passed = Math.abs(difference(yaw, expected)) < 0.1;
    if (stage == 1) passed = passed && maxStep <= 3.01;
    if (stage == 2) passed = passed && maxStep < 0.01;
    if (!passed) failures++;
    log(npc, "stage=" + stage + " " + (passed ? "PASS" : "FAIL"));
    if (stage < 3) {
        next(npc);
    } else {
        npc.getTimers().stop(TEST_TIMER);
        npc.setTurnSpeedLimit(3);
        log(npc, "DONE failures=" + failures + "; interact to repeat.");
    }
}
