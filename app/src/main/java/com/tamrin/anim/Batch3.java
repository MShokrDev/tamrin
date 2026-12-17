package com.tamrin.anim;

import java.util.Map;

/** Batch 3: supported rows, shrugs, face pulls and reverse flyes. */
final class Batch3 {

    private Batch3() {}

    static void install(Map<String, ExerciseAnimation> m) {
        chestSupportedRow(m, "chest-supported-machine-row");
        chestSupportedRow(m, "chest-supported-row-alt-cablerow");
        oneArmRow(m, "one-arm-dumbbell-row-alt-chestsupportedrow");
        shrug(m, "machine-shrug");
        shrug(m, "dumbbell-shrug-alt-machineshrug");
        facePull(m, "face-pull");
        facePull(m, "face-pull-alt-reversefly");
        reverseFly(m, "reverse-pec-deck");
        reverseFly(m, "reverse-pec-deck-alt-facepull");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Leaning on a chest pad, elbows driven back past the ribs. */
    private static void chestSupportedRow(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 86, 92, 86),              // floor
                Prop.line(48, 46, 34, 64),              // chest pad
                Prop.line(88, 40, 88, 86),              // stack column
                Prop.line(85, 50, 91, 50),              // plate
                Prop.line(85, 62, 91, 62),              // plate
                Prop.pulley(88, 72),
                Prop.cable(88, 72, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3f, 0f)};
        Pose reach = Poses.standingAt(42, 66).torso(46).head(42)
                .armNear(186, 186).legs(180, 180, 90).build();
        Pose pull = Poses.standingAt(42, 66).torso(46).head(42)
                .armNear(238, 326).legs(180, 180, 90).build();
        put(m, id, behind, front, Keyframe.of(reach, 1.0f), Keyframe.of(pull, 0.55f));
    }

    /** Bent over a bench, one dumbbell rowed to the hip. */
    private static void oneArmRow(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 86, 92, 86),              // floor
                Prop.line(56, 62, 78, 62),              // bench top
                Prop.line(56, 62, 56, 86),              // bench leg
                Prop.line(78, 62, 78, 86),              // bench leg
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3f, 0f)};
        Pose reach = Poses.standingAt(38, 68).torso(62).head(58)
                .armNear(186, 186).armFar(60, 60).legs(178, 178, 90).build();
        Pose pull = Poses.standingAt(38, 68).torso(62).head(58)
                .armNear(250, 330).armFar(60, 60).legs(178, 178, 90).build();
        put(m, id, behind, front, Keyframe.of(reach, 1.0f), Keyframe.of(pull, 0.55f));
    }

    /** Standing, shoulders lifted toward the ears. */
    private static void shrug(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 88, 84, 88),              // floor
                Prop.line(78, 44, 78, 88),              // machine column
                Prop.line(74, 58, 82, 58),              // plate
                Prop.pulley(78, 62),
                Prop.cable(78, 62, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 5f, 0f)};
        Pose down = Poses.standingAt(44, 52).torso(0).head(0)
                .armNear(166, 166).build();
        Pose up = Poses.standingAt(44, 46).torso(0).head(8)
                .armNear(166, 166).build();
        put(m, id, behind, front, Keyframe.of(down, 1.0f), Keyframe.of(up, 0.5f));
    }

    /** High pulley, elbows driven out and back, hands to the face. */
    private static void facePull(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 88, 92, 88),              // floor
                Prop.line(88, 16, 88, 88),              // stack column
                Prop.line(88, 16, 76, 16),              // top beam
                Prop.pulley(76, 16),
                Prop.cable(76, 16, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3f, 90)};
        Pose reach = Poses.standingAt(44, 52).torso(2).head(2)
                .armNear(84, 84).build();
        Pose pull = Poses.standingAt(44, 52).torso(6).head(6)
                .armNear(118, 262).build();
        put(m, id, behind, front, Keyframe.of(reach, 1.0f), Keyframe.of(pull, 0.55f));
    }

    /** Front view, arms out to the sides and swept back. */
    private static void reverseFly(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 88, 82, 88),              // floor
                Prop.line(30, 54, 30, 70),              // left pad
                Prop.line(70, 54, 70, 70),              // right pad
        };
        Prop[] front = new Prop[0];
        Pose in = Poses.standingAt(50, 54).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(80, 80).armFar(280, 280).legs(178, 178, 88).build();
        Pose out = Poses.standingAt(50, 54).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(118, 118).armFar(242, 242).legs(178, 178, 88).build();
        put(m, id, behind, front, Keyframe.of(in, 1.0f), Keyframe.of(out, 0.55f));
    }
}
