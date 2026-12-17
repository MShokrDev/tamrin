package com.tamrin.anim;

import java.util.Map;

/** Batch 8: overhead pressing and the machine lateral raise. */
final class Batch8 {

    private Batch8() {}

    static void install(Map<String, ExerciseAnimation> m) {
        shoulderPress(m, "machine-shoulder-press");
        shoulderPress(m, "seated-dumbbell-press-alt-shoulderpressm");
        lateralMachine(m, "lateral-raise-machine-alt-cablelateral");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Seated press: hands at the ears, then straight overhead. */
    private static void shoulderPress(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 92, 88),              // floor
                Prop.line(32, 64, 56, 64),              // seat
                Prop.line(56, 64, 56, 88),              // seat post
                Prop.line(34, 40, 34, 64),              // back pad
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4f, 0f)};
        Pose low = Poses.seated(46, 62).torso(-4).head(-4)
                .armNear(158, 18).build();
        Pose high = Poses.seated(46, 62).torso(-4).head(-4)
                .armNear(24, 20).build();
        put(m, id, behind, front, Keyframe.of(low, 1.0f), Keyframe.of(high, 0.55f));
    }

    /** Seated machine lateral raise: both arms lift out to shoulder height. */
    private static void lateralMachine(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 88, 82, 88),              // floor
                Prop.line(36, 66, 64, 66),              // seat
                Prop.line(40, 66, 40, 88),              // seat leg
                Prop.line(60, 66, 60, 88),              // seat leg
        };
        Prop[] front = new Prop[0];
        Pose down = Poses.seated(50, 56).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(150, 156).armFar(210, 204).build();
        Pose up = Poses.seated(50, 56).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(86, 86).armFar(274, 274).build();
        put(m, id, behind, front, Keyframe.of(down, 1.0f), Keyframe.of(up, 0.55f));
    }
}
