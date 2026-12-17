package com.tamrin.anim;

import java.util.Map;

/** Batch 4: chest pressing and flyes. */
final class Batch4 {

    private Batch4() {}

    static void install(Map<String, ExerciseAnimation> m) {
        pecDeck(m, "pec-deck");
        pecDeck(m, "machine-chest-press-alt-pecdeck");
        inclinePress(m, "incline-machine-press");
        benchPress(m, "dumbbell-bench-press-alt-chestpressm", 0);
        benchPress(m, "incline-dumbbell-press-alt-inclinepressm", 1);
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Front view flye: arms wide at shoulder height, sweeping in and up. */
    private static void pecDeck(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 88, 82, 88),              // floor
                Prop.line(26, 62, 74, 62),              // seat
                Prop.line(40, 40, 40, 62),              // back pad
                Prop.line(60, 40, 60, 62),              // back pad
        };
        Prop[] front = new Prop[0];
        Pose wide = Poses.seated(50, 54).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(78, 78).armFar(282, 282).build();
        Pose in = Poses.seated(50, 54).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(52, 52).armFar(308, 308).build();
        put(m, id, behind, front, Keyframe.of(wide, 1.0f), Keyframe.of(in, 0.55f));
    }

    /** Reclined press on a machine: handles driven up and forward. */
    private static void inclinePress(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 86, 92, 86),              // floor
                Prop.line(30, 68, 46, 46),              // incline back pad
                Prop.line(46, 68, 64, 68),              // seat
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.4f, 90)};
        Pose low = Poses.seated(48, 66).torso(-24).head(-24)
                .armNear(170, 45).build();
        Pose high = Poses.seated(48, 66).torso(-24).head(-24)
                .armNear(85, 85).build();
        put(m, id, behind, front, Keyframe.of(low, 1.0f), Keyframe.of(high, 0.55f));
    }

    /** Lying press: flat (0) or incline (1) bench, dumbbells driven straight up. */
    private static void benchPress(Map<String, ExerciseAnimation> m, String id, int incline) {
        float torso = incline == 0 ? 270f : 300f;
        Prop[] behind = {
                Prop.line(18, 84, 92, 84),              // floor
                Prop.line(30, 62, 72, 62),              // bench pad
                Prop.line(36, 62, 36, 84),              // bench leg
                Prop.line(66, 62, 66, 84),              // bench leg
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4f, 0f)};
        Pose down = Poses.supine(54, 58).torso(torso).head(torso)
                .armNear(255, 25).legs(90, 180, 90).build();
        Pose up = Poses.supine(54, 58).torso(torso).head(torso)
                .armNear(5, 5).legs(90, 180, 90).build();
        put(m, id, behind, front, Keyframe.of(down, 1.0f), Keyframe.of(up, 0.55f));
    }
}
