package com.tamrin.anim;

import java.util.Map;

/** Batch 7: core and bodyweight holds. */
final class Batch7 {

    private Batch7() {}

    static void install(Map<String, ExerciseAnimation> m) {
        plank(m, "plank");
        deadBug(m, "dead-bug-alt-plank");
        machineCrunch(m, "machine-crunch-alt-cablecrunch");
        backExtension(m, "back-extension-alt-pullthrough");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Forearm plank: elbows under the shoulders on the floor, body one straight line, breathing. */
    private static void plank(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(4, 85.5f, 96, 85.5f),         // floor
        };
        Prop[] front = new Prop[0];
        // Hip anchor, then torso and legs almost level: shoulders at y 69, ankles at y 78, both
        // elbows and both forearms resting on the floor line at y 84.
        Pose hold = Poses.standingAt(48, 77.3f).farLimbs(false).torso(280).head(280)
                .armNear(180, 270).legs(92, 90, 175).build();
        Pose rise = Poses.standingAt(48, 75.8f).farLimbs(false).torso(280).head(280)
                .armNear(180, 270).legs(92, 90, 175).build();
        put(m, id, behind, front, Keyframe.of(hold, 1.4f), Keyframe.of(rise, 1.4f));
    }

    /** On the back, arms and legs lowering slowly toward the floor. */
    private static void deadBug(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(10, 84, 92, 84),              // floor
        };
        Prop[] front = new Prop[0];
        Pose tucked = Poses.supine(50, 66).torso(270).head(270)
                .armNear(0, 0).legs(90, 350, 350).build();
        Pose open = Poses.supine(50, 66).torso(270).head(270)
                .armNear(30, 30).legs(90, 320, 320).build();
        put(m, id, behind, front, Keyframe.of(tucked, 1.2f), Keyframe.of(open, 1.2f));
    }

    /** Seated machine crunch: the trunk folds down against the pad. */
    private static void machineCrunch(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 92, 88),              // floor
                Prop.line(34, 66, 58, 66),              // seat
                Prop.line(58, 66, 58, 88),              // seat post
                Prop.line(74, 30, 74, 60),              // chest pad post
        };
        Prop[] front = new Prop[0];
        Pose up = Poses.seated(46, 64).torso(-6).head(-6)
                .armNear(120, 40).build();
        Pose down = Poses.seated(46, 64).torso(34).head(30)
                .armNear(120, 40).build();
        put(m, id, behind, front, Keyframe.of(up, 1.0f), Keyframe.of(down, 0.55f));
    }

    /** Back extension bench: trunk hinges from horizontal down past the pad. */
    private static void backExtension(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 86, 92, 86),              // floor
                Prop.line(30, 62, 60, 62),              // hip pad
                Prop.line(34, 62, 34, 86),              // bench leg
                Prop.line(56, 62, 56, 86),              // bench leg
                Prop.line(26, 74, 26, 86),              // ankle pad
        };
        Prop[] front = new Prop[0];
        Pose down = Poses.standingAt(48, 60).torso(112).head(110)
                .armNear(150, 150).legs(268, 268, 268).build();
        Pose up = Poses.standingAt(48, 60).torso(86).head(84)
                .armNear(150, 150).legs(268, 268, 268).build();
        put(m, id, behind, front, Keyframe.of(down, 1.0f), Keyframe.of(up, 0.55f));
    }
}
