package com.tamrin.anim;

import java.util.Map;

/** Batch 6: legs - hinges, extensions, curls, squats, hips and adduction. */
final class Batch6 {

    private Batch6() {}

    static void install(Map<String, ExerciseAnimation> m) {
        pullThrough(m, "cable-pull-through");
        legExtension(m, "leg-extension");
        squat(m, "light-full-range-squat-alt-legextension", 0);
        squat(m, "sumo-squat-alt-adductor", 1);
        seatedLegCurl(m, "seated-leg-curl");
        lyingLegCurl(m, "lying-leg-curl-alt-seatedlegcurl");
        hipThrust(m, "hip-thrust-machine");
        hipThrust(m, "barbell-hip-thrust-alt-hipthrustm");
        hackSquat(m, "hack-squat-alt-legpress");
        legPressCalf(m, "leg-press-calf-raise-alt-calfraise");
        adduction(m, "adductor-machine", true);
        adduction(m, "abductor-machine", false);
        bandWalk(m, "band-lateral-walk-alt-abductor");
    }

    private static void put(Map<String, ExerciseAnimation> m, String id, Prop[] behind,
                            Prop[] front, Keyframe... keys) {
        m.put(id, new ExerciseAnimation(id, keys, behind, front));
    }

    /** Hinge at the hips with a low cable running between the legs. */
    private static void pullThrough(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 90, 92, 90),              // floor
                Prop.line(14, 56, 14, 90),              // stack column
                Prop.line(11, 66, 17, 66),              // plate
                Prop.pulley(14, 84),
                Prop.cable(14, 84, Joint.WRIST_NEAR),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4f, 0f)};
        Pose up = Poses.standingAt(48, 52).torso(14).head(10)
                .armNear(186, 186).build();
        Pose hinged = Poses.standingAt(48, 56).torso(72).head(66)
                .armNear(196, 196).build();
        put(m, id, behind, front, Keyframe.of(up, 1.0f), Keyframe.of(hinged, 0.55f));
    }

    /** Seated knee extension: the shin swings from down to straight ahead. */
    private static void legExtension(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 92, 88),              // floor
                Prop.line(30, 64, 54, 64),              // seat
                Prop.line(54, 64, 54, 88),              // seat post
                Prop.line(80, 40, 80, 88),              // machine column
        };
        Prop[] front = new Prop[0];
        Pose bent = Poses.seated(46, 62).legs(90, 180, 90).build();
        Pose straight = Poses.seated(46, 62).legs(90, 88, 88).build();
        put(m, id, behind, front, Keyframe.of(bent, 1.0f), Keyframe.of(straight, 0.55f));
    }

    /** Standing squat: hips drop and the knees bend (sumo adds a wide stance). */
    private static void squat(Map<String, ExerciseAnimation> m, String id, int wide) {
        float spread = wide == 1 ? 1.2f : 0.6f;
        Prop[] behind = {
                Prop.line(14, 91, 92, 91),              // floor
        };
        Prop[] front = new Prop[0];
        Pose up = Poses.standingAt(46, 52).spread(spread).torso(4).head(2)
                .armNear(60, 60).armFar(120, 120).legs(178, 178, 88).build();
        Pose down = Poses.standingAt(46, 66).spread(spread).torso(26).head(22)
                .armNear(60, 60).armFar(120, 120).legs(115, 205, 85).build();
        put(m, id, behind, front, Keyframe.of(up, 1.0f), Keyframe.of(down, 0.55f));
    }

    /** Seated leg curl: the shin folds back under the seat. */
    private static void seatedLegCurl(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(16, 88, 92, 88),              // floor
                Prop.line(30, 64, 54, 64),              // seat
                Prop.line(54, 64, 54, 88),              // seat post
                Prop.line(74, 60, 74, 80),              // shin pad post
        };
        Prop[] front = new Prop[0];
        Pose out = Poses.seated(46, 62).legs(90, 88, 88).build();
        Pose curled = Poses.seated(46, 62).legs(90, 250, 250).build();
        put(m, id, behind, front, Keyframe.of(out, 1.0f), Keyframe.of(curled, 0.55f));
    }

    /** Face down on a bench, heels curling up toward the hips. */
    private static void lyingLegCurl(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 86, 92, 86),              // floor
                Prop.line(22, 64, 74, 64),              // bench pad
                Prop.line(28, 64, 28, 86),              // bench leg
                Prop.line(68, 64, 68, 86),              // bench leg
        };
        Prop[] front = new Prop[0];
        Pose flat = Poses.standingAt(52, 58).torso(92).head(92)
                .armNear(120, 120).legs(270, 290, 290).build();
        Pose curled = Poses.standingAt(52, 58).torso(92).head(92)
                .armNear(120, 120).legs(270, 340, 340).build();
        put(m, id, behind, front, Keyframe.of(flat, 1.0f), Keyframe.of(curled, 0.55f));
    }

    /** Shoulders on a bench, feet planted, hips driving up. */
    private static void hipThrust(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 88, 92, 88),              // floor
                Prop.line(18, 54, 44, 54),              // bench pad
                Prop.line(22, 54, 22, 88),              // bench leg
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 6f, 0f)};
        Pose low = Poses.standingAt(52, 72).torso(300).head(300)
                .armNear(150, 150).legs(34, 178, 86).build();
        Pose high = Poses.standingAt(52, 62).torso(300).head(300)
                .armNear(150, 150).legs(34, 178, 86).build();
        put(m, id, behind, front, Keyframe.of(low, 1.0f), Keyframe.of(high, 0.55f));
    }

    /** Machine hack squat: a sled on the shoulders, hips dropping. */
    private static void hackSquat(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 91, 92, 91),              // floor
                Prop.line(76, 20, 76, 91),              // sled rail
                Prop.line(70, 20, 76, 20),              // sled top
        };
        Prop[] front = {Prop.handle(Joint.SHOULDER_NEAR, 7f, 0f)};
        Pose up = Poses.standingAt(46, 54).torso(10).head(8)
                .armNear(80, 80).legs(178, 178, 88).build();
        Pose down = Poses.standingAt(46, 68).torso(22).head(18)
                .armNear(80, 80).legs(115, 205, 85).build();
        put(m, id, behind, front, Keyframe.of(up, 1.0f), Keyframe.of(down, 0.55f));
    }

    /** On the leg press, only the ankles move: toes push the platform away. */
    private static void legPressCalf(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(14, 58, 33, 69),              // back rest
                Prop.line(33, 69, 50, 72),              // seat
                Prop.line(24, 80, 82, 80),              // floor
        };
        Prop[] front = {Prop.barThrough(Joint.ANKLE_NEAR, Joint.KNEE_NEAR, 8f)};
        Pose flat = Poses.standingAt(36, 66).torso(300).head(300)
                .armNear(150, 110).legs(70, 70, 60).build();
        Pose pointed = Poses.standingAt(36, 66).torso(300).head(300)
                .armNear(150, 110).legs(70, 70, 130).build();
        put(m, id, behind, front, Keyframe.of(flat, 1.0f), Keyframe.of(pointed, 0.55f));
    }

    /** Front view seated machine: thighs open (abduct) or close (adduct). */
    private static void adduction(Map<String, ExerciseAnimation> m, String id, boolean close) {
        Prop[] behind = {
                Prop.line(18, 88, 82, 88),              // floor
                Prop.line(34, 66, 66, 66),              // seat
                Prop.line(40, 66, 40, 88),              // seat leg
                Prop.line(60, 66, 60, 88),              // seat leg
        };
        Prop[] front = new Prop[0];
        Pose wide = Poses.seated(50, 58).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(150, 150).armFar(210, 210)
                .legNear(212, 182, 92).legFar(148, 178, 88).build();
        Pose narrow = Poses.seated(50, 58).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(150, 150).armFar(210, 210)
                .legNear(180, 180, 90).legFar(180, 180, 90).build();
        put(m, id, behind, front, Keyframe.of(close ? wide : narrow, 1.0f),
                Keyframe.of(close ? narrow : wide, 0.55f));
    }

    /** Front view stepping sideways against a band. */
    private static void bandWalk(Map<String, ExerciseAnimation> m, String id) {
        Prop[] behind = {
                Prop.line(18, 90, 82, 90),              // floor
                Prop.line(26, 78, 26, 84),              // band anchor
        };
        Prop[] front = {Prop.between(Joint.ANKLE_NEAR, Joint.ANKLE_FAR)};   // the band
        Pose together = Poses.standingAt(46, 52).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(172, 172).armFar(188, 188)
                .legNear(188, 188, 92).legFar(172, 172, 88).build();
        Pose apart = Poses.standingAt(46, 52).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(172, 172).armFar(188, 188)
                .legNear(204, 204, 96).legFar(156, 156, 84).build();
        put(m, id, behind, front, Keyframe.of(together, 1.0f), Keyframe.of(apart, 0.55f));
    }
}
