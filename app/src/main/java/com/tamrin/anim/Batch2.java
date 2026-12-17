package com.tamrin.anim;

import java.util.Map;

/**
 * Batch 2: vertical pulls (pull-up variants) and horizontal pulls (row variants).
 *
 * <p>Every entry is a keyframe sequence on the shared rig; the family helpers below differ only in
 * the equipment drawn around the same movement, so variants of one exercise stay consistent.
 */
final class Batch2 {

    private Batch2() {}

    static void install(Map<String, ExerciseAnimation> m) {
        verticalPull(m, "assisted-pull-up");
        verticalPull(m, "lat-pulldown-alt-asst");
        verticalPull(m, "assisted-pull-up-alt-latpulldown");
        seatedRow(m, "seated-cable-row", false);
        seatedRow(m, "seated-cable-row-alt-onearmrow", false);
        seatedRow(m, "one-arm-cable-row", true);
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Front view hanging from a bar: both arms drive the body up. */
    private static void verticalPull(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.thickBar(21, 79, 8.2f),            // chin-up bar, drawn heavy so it reads as a bar
                Prop.line(79, 8.2f, 79, 92),            // frame upright
        };
        Pose hang = Poses.standingAt(50, 56).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(325, 335).armFar(35, 25).legs(178, 178, 88).build();
        Pose up = Poses.standingAt(50, 45).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(275, 355).armFar(85, 5).legs(178, 178, 88).build();
        Prop[] front = {
                Prop.fist(Joint.WRIST_NEAR, 2.8f),      // hands closed round the bar
                Prop.fist(Joint.WRIST_FAR, 2.8f),
        };
        put(m, id, behind, front, Keyframe.of(hang, 1.0f), Keyframe.of(up, 0.55f));
    }

    /** Seated at a low pulley, feet braced, handle pulled to the waist. */
    private static void seatedRow(Map<String, ExerciseAnimation> m, String id, boolean oneArm) {
        Prop[] behind = {
                Prop.line(16, 82, 94, 82),              // floor
                Prop.line(90, 44, 90, 82),              // stack column
                Prop.line(87, 50, 93, 50),              // plate
                Prop.line(87, 60, 93, 60),              // plate
                Prop.pulley(90, 72),
                Prop.cable(90, 72, Joint.WRIST_NEAR),
                Prop.line(38, 65, 60, 65),              // seat pad
                Prop.line(74, 82, 74, 64),              // foot plate
        };
        Prop[] front = oneArm
                ? new Prop[] {Prop.handle(Joint.WRIST_NEAR, 3f, 0f)}
                : new Prop[] {Prop.handle(Joint.WRIST_NEAR, 5f, 0f)};
        PoseBuilder reach = Poses.seated(44, 62).torso(-2).head(-2).armNear(100, 100);
        PoseBuilder pull = Poses.seated(44, 62).torso(4).head(3).armNear(165, 30);
        if (oneArm) {
            // Single-arm row: the free arm hangs at the side and never touches the handle, and the
            // trunk turns a little toward the working side as the handle comes back.
            reach = Poses.seated(44, 62).farLimbs(true).torso(-6).head(-6)
                    .armNear(100, 100).armFar(168, 124);
            pull = Poses.seated(44, 62).farLimbs(true).torso(8).head(6)
                    .armNear(168, 22).armFar(172, 120);
        }
        put(m, id, behind, front, Keyframe.of(reach.build(), 1.0f),
                Keyframe.of(pull.build(), 0.55f));
    }
}
