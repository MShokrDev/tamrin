package com.tamrin.anim;

import java.util.Map;

/** Batch 5: arm work - curls, pushdowns and overhead extensions. */
final class Batch5 {

    private Batch5() {}

    static void install(Map<String, ExerciseAnimation> m) {
        preacherCurl(m, "machine-preacher-curl");
        preacherCurl(m, "machine-preacher-curl-alt-cablecurl");
        preacherCurl(m, "cable-curl-alt-preachercurl");
        hammerCurl(m, "rope-hammer-curl");
        hammerCurl(m, "rope-hammer-curl-day-2");
        hammerCurl(m, "dumbbell-hammer-curl-alt-ropehammercurl");
        hammerCurl(m, "dumbbell-hammer-curl-alt-ropehammer");
        overheadExtension(m, "overhead-cable-extension");
        overheadExtension(m, "dumbbell-overhead-extension-alt-overheadtri");
        pushdown(m, "bar-pushdown-alt-ropepushdown");
        pushdown(m, "bar-pushdown-alt-ropepushdownd4");
        pushdown(m, "rope-pushdown-day-4");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Seated at a preacher pad, upper arm resting on the pad, forearm curling up. */
    private static void preacherCurl(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 90, 88),              // floor
                Prop.line(34, 62, 60, 48),              // preacher pad
                Prop.line(30, 66, 44, 66),              // seat
                Prop.line(86, 44, 86, 88),              // stack column
                Prop.line(83, 54, 89, 54),              // plate
                Prop.pulley(86, 74),
                Prop.cable(86, 74, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3f, 0f)};
        Pose low = Poses.seated(36, 62).torso(14).head(10)
                .armNear(120, 130).build();
        Pose high = Poses.seated(36, 62).torso(14).head(10)
                .armNear(120, 40).build();
        put(m, id, behind, front, Keyframe.of(low, 1.0f), Keyframe.of(high, 0.55f));
    }

    /** Standing hammer curl: elbow pinned at the side, forearm up, neutral grip. */
    private static void hammerCurl(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 88, 88),              // floor
                Prop.line(84, 44, 84, 88),              // stack column
                Prop.line(81, 54, 87, 54),              // plate
                Prop.pulley(84, 82),
                Prop.cable(84, 82, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.5f, 90)};
        Pose low = Poses.standingAt(44, 52).torso(0).head(0)
                .armNear(172, 172).build();
        Pose high = Poses.standingAt(44, 52).torso(0).head(0)
                .armNear(172, 30).build();
        put(m, id, behind, front, Keyframe.of(low, 1.0f), Keyframe.of(high, 0.55f));
    }

    /** Standing overhead extension: upper arm beside the head, forearm folding back. */
    private static void overheadExtension(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 88, 88),              // floor
                Prop.line(84, 40, 84, 88),              // stack column
                Prop.line(81, 50, 87, 50),              // plate
                Prop.pulley(84, 44),
                Prop.cable(84, 44, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.5f, 90)};
        Pose bent = Poses.standingAt(44, 52).torso(0).head(0)
                .armNear(35, 115).build();
        Pose straight = Poses.standingAt(44, 52).torso(0).head(0)
                .armNear(25, 20).build();
        put(m, id, behind, front, Keyframe.of(bent, 1.0f), Keyframe.of(straight, 0.55f));
    }

    /** Standing pushdown with a straight bar: upper arm pinned, forearm drives down. */
    private static void pushdown(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 90, 88),              // floor
                Prop.line(86, 12, 86, 88),              // stack column
                Prop.line(86, 12, 74, 12),              // top beam
                Prop.pulley(74, 12),
                Prop.cable(74, 12, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 5f, 0f)};
        Pose bent = Poses.standingAt(44, 52).torso(2).head(2)
                .armNear(172, 84).build();
        Pose down = Poses.standingAt(44, 52).torso(6).head(5)
                .armNear(172, 168).build();
        put(m, id, behind, front, Keyframe.of(bent, 1.0f), Keyframe.of(down, 0.55f));
    }
}
