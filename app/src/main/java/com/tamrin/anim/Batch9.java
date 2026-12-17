package com.tamrin.anim;

import java.util.Map;

/**
 * Batch 9: the sixteen additions that fill the gaps in the muscle list - calves from both angles,
 * wrists and forearms, neck, hip rotation, and the isometric holds.
 *
 * <p>Several of these are small ranges or genuinely static. For those the keyframes show the one
 * honest thing that changes: the wrist turning, the breath lifting the chest, the shoulders rising
 * a couple of units. Nothing here fakes a swing the movement does not have.
 */
final class Batch9 {

    private Batch9() {}

    static void install(Map<String, ExerciseAnimation> m) {
        cableFly(m, "standing-cable-fly");
        pushUpPlus(m, "push-up-plus");
        backExtensionMachine(m, "back-extension-machine");
        cableExternalRotation(m, "cable-external-rotation");
        cableWristCurl(m, "cable-wrist-curl", false);
        cableWristCurl(m, "cable-reverse-wrist-curl", true);
        dumbbellTurn(m, "dumbbell-pronation", false);
        dumbbellTurn(m, "dumbbell-supination", true);
        hangingLegRaise(m, "hanging-leg-raise");
        seatedCalfRaise(m, "seated-calf-raise");
        reverseCalfRaise(m, "reverse-calf-raise");
        hipExternalRotation(m, "cable-hip-external-rotation");
        sidePlank(m, "side-plank");
        abdominalVacuum(m, "abdominal-vacuum");
        neckMachine(m, "machine-neck-flexion", false);
        neckMachine(m, "machine-neck-extension", true);
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Front view between two low pulleys: arms wide, then brought together in front. */
    private static void cableFly(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 90, 90, 90),              // floor
                Prop.line(10, 90, 10, 34),              // left post
                Prop.line(90, 90, 90, 34),              // right post
                Prop.pulley(10, 38),
                Prop.pulley(90, 38),
                Prop.cable(10, 38, Joint.WRIST_NEAR),
                Prop.cable(90, 38, Joint.WRIST_FAR),
        };
        Prop[] front = {
                Prop.fist(Joint.WRIST_NEAR, 2.4f),
                Prop.fist(Joint.WRIST_FAR, 2.4f),
        };
        Pose wide = Poses.standingAt(50, 50).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(104, 100).armFar(256, 260).legs(178, 182, 90).build();
        Pose together = Poses.standingAt(50, 50).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(128, 120).armFar(232, 240).legs(178, 182, 90).build();
        put(m, id, behind, front, Keyframe.of(wide, 1.1f), Keyframe.of(together, 0.7f));
    }

    /** Top of a push-up, then the extra push that lifts the chest a little higher. */
    private static void pushUpPlus(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(4, 86, 96, 86),               // floor
        };
        // The hands stay planted: the chest rises, the elbows straighten under it.
        Pose down = Poses.standingAt(52, 79).farLimbs(false).torso(80).head(80)
                .armNear(180, 90).legs(268, 270, 175).build();
        Pose up = Poses.standingAt(52, 74.5f).farLimbs(false).torso(80).head(80)
                .armNear(180, 110).legs(268, 270, 175).build();
        put(m, id, behind, new Prop[0], Keyframe.of(down, 1.0f), Keyframe.of(up, 0.7f));
    }

    /** Prone on a back-extension bench: the trunk hangs over the end, then lifts to level. */
    private static void backExtensionMachine(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(8, 88, 96, 88),               // floor
                Prop.line(44, 56, 88, 56),              // pad
                Prop.line(58, 56, 58, 88),              // pad leg
                Prop.line(78, 56, 78, 88),              // pad leg
                Prop.line(88, 56, 88, 44),              // ankle brace
                Prop.line(84, 44, 92, 44),              // brace bar
        };
        Pose folded = Poses.standingAt(46, 52).farLimbs(false).torso(214).head(214)
                .armNear(34, 34).legs(88, 92, 350).build();
        Pose lifted = Poses.standingAt(46, 52).farLimbs(false).torso(274).head(274)
                .armNear(94, 94).legs(88, 92, 350).build();
        put(m, id, behind, new Prop[0], Keyframe.of(folded, 1.1f), Keyframe.of(lifted, 0.8f));
    }

    /** Elbow pinned to the side, forearm sweeping from across the body to straight out. */
    private static void cableExternalRotation(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 90, 92, 90),              // floor
                Prop.line(84, 90, 84, 56),              // stack column
                Prop.line(80, 60, 88, 60),              // plate
                Prop.line(80, 68, 88, 68),              // plate
                Prop.pulley(84, 74),
                Prop.cable(84, 74, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.2f, 90f)};
        Pose across = Poses.standingAt(46, 52).torso(0).head(0)
                .armNear(178, 22).legs(178, 180, 90).build();
        Pose out = Poses.standingAt(46, 52).torso(0).head(0)
                .armNear(178, 104).legs(178, 180, 90).build();
        put(m, id, behind, front, Keyframe.of(across, 1.1f), Keyframe.of(out, 0.9f));
    }

    /**
     * Forearm on a bench, the hand curling the weight up ({@code reverse} curls it the other way).
     * The bar is drawn square to the forearm, so it turns as the wrist turns.
     */
    private static void cableWristCurl(Map<String, ExerciseAnimation> m, String id, boolean reverse) {
        Prop[] behind = {
                Prop.line(10, 88, 92, 88),              // floor
                Prop.line(46, 70, 76, 70),              // bench pad
                Prop.line(50, 70, 50, 88),              // bench leg
                Prop.line(72, 70, 72, 88),              // bench leg
                Prop.line(12, 88, 12, 62),              // stack column
                Prop.pulley(12, 66),
                Prop.cable(12, 66, Joint.WRIST_NEAR),
        };
        // The hand is the whole movement here, so the forearm carries it: a plain curl lifts the
        // hand well above the bench, the reverse grip starts with the hand hanging off the edge
        // and comes up only to level. The bar sits across the wrist in both.
        float down = reverse ? 124f : 100f;
        float up = reverse ? 82f : 52f;
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.4f, reverse ? 90f : 0f)};
        Pose start = Poses.seated(34, 68).torso(-6).head(-6).armNear(96, down).build();
        Pose curl = Poses.seated(34, 68).torso(-6).head(-6).armNear(96, up).build();
        put(m, id, behind, front, Keyframe.of(start, 1.0f), Keyframe.of(curl, 1.0f));
    }

    /** Dumbbell in the hand, forearm turning over ({@code supinate} turns it back). */
    private static void dumbbellTurn(Map<String, ExerciseAnimation> m, String id, boolean supinate) {
        Prop[] behind = {
                Prop.line(10, 90, 92, 90),              // floor
                Prop.line(30, 64, 56, 64),              // bench
                Prop.line(38, 64, 38, 90),              // bench leg
                Prop.line(50, 64, 50, 90),              // bench leg
        };
        // Pronation and supination are one rotation in opposite directions, so the two strips run
        // opposite ways: the hand turns over from palm up to palm down, and back.
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4.2f, supinate ? 90f : 0f)};
        float from = supinate ? 92f : 15f;
        float to = supinate ? 15f : 92f;
        Pose start = Poses.seated(42, 62).torso(-4).head(-4).armNear(178, from).build();
        Pose end = Poses.seated(42, 62).torso(-4).head(-4).armNear(178, to).build();
        put(m, id, behind, front, Keyframe.of(start, 1.1f), Keyframe.of(end, 1.1f));
    }

    /** Hanging from a bar, legs straight down then lifted to level. */
    private static void hangingLegRaise(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.thickBar(21, 79, 10),
                Prop.line(79, 10, 79, 92),              // frame upright
        };
        Prop[] front = {
                Prop.fist(Joint.WRIST_NEAR, 2.8f),
                Prop.fist(Joint.WRIST_FAR, 2.8f),
        };
        Pose hang = Poses.standingAt(50, 52).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(322, 338).armFar(38, 22).legs(178, 178, 88).build();
        Pose raised = Poses.standingAt(50, 52).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(322, 338).armFar(38, 22).legs(96, 92, 88).build();
        put(m, id, behind, front, Keyframe.of(hang, 1.0f), Keyframe.of(raised, 1.1f));
    }

    /** Seated calf raise: pad on the knees, heels lifting under it. */
    private static void seatedCalfRaise(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 88, 92, 88),              // floor
                Prop.line(30, 64, 56, 64),              // seat
                Prop.line(36, 64, 36, 88),              // seat leg
                Prop.line(62, 42, 62, 57),              // knee pad arm
                Prop.line(60, 81, 82, 81),              // toe platform
                Prop.line(80, 81, 80, 88),              // platform leg
        };
        Prop[] front = {Prop.line(53, 58, 71, 58)};     // knee pad, resting on the knees
        Pose low = Poses.seated(44, 62).torso(-2).head(-2).armNear(152, 96)
                .legs(90, 180, 90).build();
        Pose high = Poses.seated(44, 61).torso(-2).head(-2).armNear(152, 96)
                .legs(88, 176, 104).build();
        put(m, id, behind, front, Keyframe.of(low, 1.0f), Keyframe.of(high, 0.9f));
    }

    /** Standing reverse calf raise: heels down, toes lift and the whole body rises. */
    private static void reverseCalfRaise(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(12, 90, 92, 90),              // floor
                Prop.line(58, 59, 58, 90),              // support post
                Prop.line(44, 59, 58, 59),              // handle, under the hand
        };
        Prop[] front = new Prop[0];
        Pose down = Poses.standingAt(50, 49).torso(-2).head(-2)
                .armNear(185, 182).legs(180, 180, 90).build();
        Pose up = Poses.standingAt(50, 48).torso(-2).head(-2)
                .armNear(185, 182).legs(178, 178, 45).build();
        put(m, id, behind, front, Keyframe.of(down, 1.0f), Keyframe.of(up, 0.9f));
    }

    /** Front view, ankle in a low cable: the thigh turns the whole leg outward. */
    private static void hipExternalRotation(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 90, 90, 90),              // floor
                Prop.line(14, 90, 14, 60),              // stack column
                Prop.pulley(14, 78),
                Prop.cable(14, 78, Joint.ANKLE_NEAR),
        };
        Prop[] front = {Prop.line(14, 78, 14, 74)};     // cable cuff
        Pose in = Poses.standingAt(52, 52).spread(1f).farLimbs(true).torso(0).head(0)
                .arms(178, 178).legs(182, 182, 92).build();
        Pose out = Poses.standingAt(52, 52).spread(1f).farLimbs(true).torso(0).head(0)
                .arms(178, 178).legs(214, 206, 100).build();
        put(m, id, behind, front, Keyframe.of(in, 1.0f), Keyframe.of(out, 1.0f));
    }

    /** Side plank: held on one forearm, body in one line, breathing lifting the hips. */
    private static void sidePlank(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(4, 86, 96, 86),               // floor
        };
        Prop[] front = new Prop[0];
        Pose hold = Poses.standingAt(46, 74).farLimbs(false).torso(282).head(282)
                .armNear(178, 268).legs(96, 92, 8).build();
        Pose breathe = Poses.standingAt(46, 72.5f).farLimbs(false).torso(282).head(282)
                .armNear(178, 268).legs(96, 92, 8).build();
        put(m, id, behind, front, Keyframe.of(hold, 1.5f), Keyframe.of(breathe, 1.5f));
    }

    /** Abdominal vacuum: standing, the only visible change is the slow breath. */
    private static void abdominalVacuum(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 90, 86, 90),              // floor
        };
        Prop[] front = new Prop[0];
        Pose drawn = Poses.standingAt(50, 53).torso(0).head(0)
                .arms(176, 176).legs(179, 181, 90).build();
        Pose breath = Poses.standingAt(50, 50.5f).torso(-2).head(-3)
                .arms(170, 168).legs(179, 181, 90).build();
        put(m, id, behind, front, Keyframe.of(drawn, 1.6f), Keyframe.of(breath, 1.6f));
    }

    /**
     * Neck machine: the head nods forward against the pad ({@code extend} tips it back). The range
     * is small, so the pad is drawn close to the head to show what it is pushing against.
     */
    private static void neckMachine(Map<String, ExerciseAnimation> m, String id, boolean extend) {
        Prop[] behind = {
                Prop.line(12, 90, 92, 90),              // floor
                Prop.line(26, 62, 58, 62),              // seat
                Prop.line(32, 62, 32, 90),              // seat leg
                Prop.line(34, 44, 34, 62),              // back pad
        };
        // The pad sits against the side of the head that the neck presses into: in front of the
        // face for flexion, behind the skull for extension. The head only moves by its own radius,
        // so the range is the full turn of the neck rather than a token nod.
        Prop[] padFront = {Prop.line(55, 22, 55, 40), Prop.line(55, 40, 67, 40)};
        Prop[] padBehind = {Prop.line(29, 22, 29, 40), Prop.line(17, 40, 29, 40)};
        float turn = extend ? -62f : 68f;
        Pose start = Poses.seated(44, 58).torso(-4).head(8).armNear(152, 96).build();
        Pose end = Poses.seated(44, 58).torso(-4).head(turn).armNear(152, 96).build();
        Prop[] front = extend ? new Prop[0] : padFront;
        Prop[] back = extend ? concat(behind, padBehind) : behind;
        put(m, id, back, front, Keyframe.of(start, 1.2f), Keyframe.of(end, 1.2f));
    }

    private static Prop[] concat(Prop[] a, Prop[] b) {
        Prop[] r = new Prop[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }
}
