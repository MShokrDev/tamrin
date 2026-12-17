package com.tamrin.anim;

import java.util.Map;

/**
 * Batch 11: the two barbell movements from the gym photos.
 *
 * <p>Both are a standing side view with a straight bar through both hands, so the two are kept
 * apart by what moves: in the curl the elbows stay pinned at the sides and only the forearms
 * travel, in the upright row the elbows lead up above the hands and the bar rides to the chin.
 */
final class Batch11 {

    private Batch11() {}

    static void install(Map<String, ExerciseAnimation> m) {
        barbellCurl(m, "barbell-curl");
        uprightRow(m, "upright-row");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Straight bar at the hips, elbows pinned, forearms curling it to the chest. */
    private static void barbellCurl(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {Prop.line(10, 90, 92, 90)};    // floor
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 5.0f, 90f)};  // the bar
        Pose down = Poses.standingAt(48, 50).torso(0).head(0)
                .armNear(178, 178).legs(178, 182, 90).build();
        Pose up = Poses.standingAt(48, 50).torso(-3).head(-2)
                .armNear(178, 55).legs(178, 182, 90).build();
        put(m, id, behind, front, Keyframe.of(down, 1.1f), Keyframe.of(up, 0.9f));
    }

    /** Same bar at the hips, hands close, pulled straight up with the elbows leading high. */
    private static void uprightRow(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {Prop.line(10, 90, 92, 90)};    // floor
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4.2f, 90f)};  // the bar
        Pose down = Poses.standingAt(46, 50).torso(0).head(0)
                .armNear(178, 178).legs(178, 182, 90).build();
        Pose up = Poses.standingAt(46, 50).torso(-2).head(6)
                .armNear(45, 228).legs(178, 182, 90).build();
        put(m, id, behind, front, Keyframe.of(down, 1.0f), Keyframe.of(up, 0.8f));
    }
}
