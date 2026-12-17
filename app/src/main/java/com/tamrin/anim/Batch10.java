package com.tamrin.anim;

import java.util.Map;

/**
 * Batch 10: the last seven movements that had no drawing - the small stabiliser and
 * single-joint work from the muscle list.
 *
 * <p>Two of these are the opposite of a movement already drawn, so they are authored on their
 * own setups rather than mirrored from the existing file: internal rotation sweeps the forearm
 * across the belly from a pulley in front, while the external rotation sweeps out from a stack
 * at the side; the prone Y is face down on the floor while the full can is standing.
 */
final class Batch10 {

    private Batch10() {}

    static void install(Map<String, ExerciseAnimation> m) {
        proneYRaise(m, "prone-y-raise");
        fullCanRaise(m, "full-can-raise");
        cableInternalRotation(m, "cable-internal-rotation");
        assistedChestDip(m, "assisted-chest-dip");
        stiffLegDeadlift(m, "stiff-leg-deadlift");
        cableSeatedTwist(m, "cable-seated-twist");
        dumbbellSideBend(m, "dumbbell-side-bend");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Face down on the floor, arms lifting from the sides to overhead in a Y. */
    private static void proneYRaise(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {Prop.line(8, 86, 92, 86)};     // floor
        Pose low = Poses.standingAt(54, 80).farLimbs(false).torso(88).head(88)
                .armNear(268, 262).legs(272, 264, 262).build();
        Pose high = Poses.standingAt(54, 80).farLimbs(false).torso(88).head(84)
                .armNear(62, 58).legs(272, 264, 262).build();
        put(m, id, behind, new Prop[0], Keyframe.of(low, 1.3f), Keyframe.of(high, 1.3f));
    }

    /** Front view, one arm at a time, thumb up, lifting just past shoulder height. */
    private static void fullCanRaise(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {Prop.line(20, 90, 92, 90)};    // floor
        Prop[] front = {
                Prop.handle(Joint.WRIST_NEAR, 4.0f, 0f),    // the can, held thumb up
                Prop.fist(Joint.WRIST_NEAR, 2.2f),
        };
        Pose down = Poses.standingAt(50, 50).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(176, 176).armFar(184, 184)
                .legNear(176, 176, 84).legFar(184, 184, 96).build();
        Pose up = Poses.standingAt(50, 50).spread(1f).farLimbs(true).torso(-2).head(-2)
                .armNear(78, 76).armFar(184, 184)
                .legNear(176, 176, 84).legFar(184, 184, 96).build();
        put(m, id, behind, front, Keyframe.of(down, 1.1f), Keyframe.of(up, 0.7f));
    }

    /** Elbow pinned at the side, forearm sweeping from out in front to across the belly. */
    private static void cableInternalRotation(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 90, 92, 90),              // floor
                Prop.line(86, 90, 86, 40),              // stack column
                Prop.pulley(86, 44),
                Prop.cable(86, 44, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.2f, 0f)};
        Pose out = Poses.standingAt(46, 52).torso(0).head(0)
                .armNear(178, 30).legs(178, 180, 90).build();
        Pose across = Poses.standingAt(46, 52).torso(4).head(4)
                .armNear(178, 200).legs(178, 180, 90).build();
        put(m, id, behind, front, Keyframe.of(out, 1.1f), Keyframe.of(across, 0.9f));
    }

    /** Knees on the assist pad, hands on the bars, the body sinking and pressing back up. */
    private static void assistedChestDip(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 88, 92, 88),              // floor
                Prop.line(27, 40, 27, 88),              // near dip bar
                Prop.line(23, 88, 33, 88),              // bar foot
                Prop.line(27, 40, 34, 40),              // bar top
                Prop.line(58, 58, 80, 58),              // knee pad
                Prop.line(76, 58, 76, 88),              // pad leg
                Prop.line(84, 88, 84, 44),              // assist column
        };
        Prop[] front = new Prop[0];
        Pose top = Poses.standingAt(52, 50).torso(0).head(0)
                .armNear(228, 228).legs(117, 190, 90).build();
        Pose bottom = Poses.standingAt(52, 55).torso(0).head(0)
                .armNear(215, 245).legs(117, 190, 90).build();
        put(m, id, behind, front, Keyframe.of(top, 1.1f), Keyframe.of(bottom, 0.9f));
    }

    /** Straight legs, hips back, trunk folding until the bar is at the knees. */
    private static void stiffLegDeadlift(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {Prop.line(10, 90, 92, 90)};    // floor
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 5.5f, 90f)};  // the bar
        Pose up = Poses.standingAt(48, 50).torso(0).head(0)
                .armNear(180, 180).legs(180, 180, 90).build();
        Pose down = Poses.standingAt(44, 54).torso(62).head(58)
                .armNear(180, 180).legs(182, 178, 90).build();
        put(m, id, behind, front, Keyframe.of(up, 1.1f), Keyframe.of(down, 0.9f));
    }

    /** Seated, both hands on the handle, the trunk turning from one side to the other. */
    private static void cableSeatedTwist(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 88, 92, 88),              // floor
                Prop.line(28, 66, 74, 66),              // bench
                Prop.line(34, 66, 34, 88),              // bench leg
                Prop.line(68, 66, 68, 88),              // bench leg
                Prop.line(12, 88, 12, 56),              // stack column
                Prop.pulley(12, 60),
                Prop.cable(12, 60, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.0f, 90f)};
        Pose left = Poses.seated(50, 64).spread(0.6f).farLimbs(true).torso(-12).head(-14)
                .armNear(214, 224).armFar(214, 224).legs(100, 172, 90).build();
        Pose centre = Poses.seated(50, 64).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(172, 150).armFar(172, 150).legs(100, 172, 90).build();
        Pose right = Poses.seated(50, 64).spread(0.6f).farLimbs(true).torso(12).head(14)
                .armNear(132, 120).armFar(132, 120).legs(100, 172, 90).build();
        put(m, id, behind, front, Keyframe.of(left, 1.1f), Keyframe.of(centre, 1.1f),
                Keyframe.of(right, 1.1f));
    }

    /** Front view, the trunk bending over the loaded side and coming back up. */
    private static void dumbbellSideBend(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {Prop.line(20, 90, 92, 90)};    // floor
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4.5f, 0f)};
        Pose up = Poses.standingAt(52, 50).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(178, 178).armFar(196, 232)
                .legNear(176, 176, 84).legFar(184, 184, 96).build();
        Pose bend = Poses.standingAt(52, 50).spread(1f).farLimbs(true).torso(-21).head(-17)
                .armNear(172, 172).armFar(200, 236)
                .legNear(176, 176, 84).legFar(184, 184, 96).build();
        put(m, id, behind, front, Keyframe.of(up, 1.2f), Keyframe.of(bend, 1.2f));
    }
}
