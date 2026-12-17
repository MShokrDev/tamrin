package com.tamrin.anim;

import java.util.Map;

/**
 * Batch 12: one movement, drawn on the leg press setup that already exists.
 *
 * <p>The single-leg press is the seated press done with one foot on the platform: the
 * working leg travels through the same path as the two-legged press while the other leg
 * stays tucked on the seat, which is the difference the picture has to show.</p>
 */
final class Batch12 {

    private Batch12() {}

    static void install(Map<String, ExerciseAnimation> m) {
        singleLegPress(m, "single-leg-press");
    }

    /** Seated press, one foot on the platform: the working leg drives, the other rests. */
    private static void singleLegPress(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 58, 33, 69),              // back rest
                Prop.line(33, 69, 50, 72),              // seat
                Prop.line(24, 78, 82, 78),              // floor
        };
        Prop[] front = {Prop.barThrough(Joint.ANKLE_NEAR, Joint.KNEE_NEAR, 8f)};
        Pose start = Poses.standingAt(36, 66).torso(300).head(300)
                .armNear(150, 110)
                .legNear(27, 115, 25)                   // working leg, knee well bent
                .legFar(48, 96, 40)                     // the other leg stays folded back
                .build();
        Pose end = Poses.standingAt(36, 66).torso(300).head(300)
                .armNear(150, 110)
                .legNear(70, 70, 340)                   // working leg, pushed away
                .legFar(48, 96, 40)
                .build();
        m.put(id, new ExerciseAnimation(id,
                new Keyframe[]{Keyframe.of(start, 1.05f), Keyframe.of(end, 0.55f)},
                behind, front));
    }
}
