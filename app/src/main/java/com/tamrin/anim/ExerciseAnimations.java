package com.tamrin.anim;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The catalog of code-drawn movements, keyed by the same exercise {@code id} that
 * {@code exercises.json} uses. Each entry is a keyframe sequence on the shared {@link Rig};
 * adding an exercise means adding one method here, never new drawing code.
 *
 * <p>Pose conventions (degrees, 0 = up, 90 = right, 180 = down, 270 = left):
 * <ul>
 *   <li>Side view, figure facing right: a hanging upper arm is 180, an overhead one near 0,
 *       a forward reach near 90.</li>
 *   <li>Front view (lateral movements only): the near arm is 90, the far arm 270, and
 *       {@code spread(1f)} holds the limbs apart.</li>
 *   <li>Seated: thighs 90, shins 180, feet 90. Kneeling: thighs 180, shins folded back.</li>
 * </ul>
 */
public final class ExerciseAnimations {

    /** Every authored drawing, keyed by the entry id it was authored for. */
    private static final Map<String, ExerciseAnimation> ALL = new LinkedHashMap<>();

    /** One drawing per movement, keyed by movement name. */
    private static final Map<String, ExerciseAnimation> BY_MOVEMENT = new LinkedHashMap<>();

    static {
        // Batch 1.
        add(latPulldown());
        add(machineChestPress());
        add(cableCurl());
        add(ropePushdown());
        add(legPress());
        add(standingCalfRaise());
        add(cableCrunch());
        add(cableLateralRaise());
        Batch2.install(ALL);
        Batch3.install(ALL);
        Batch4.install(ALL);
        Batch5.install(ALL);
        Batch6.install(ALL);
        Batch7.install(ALL);
        Batch8.install(ALL);
        Batch9.install(ALL);
        Batch10.install(ALL);
        Batch11.install(ALL);
        Batch12.install(ALL);

        // One drawing per movement: several entries are alternatives that show the same picture,
        // so they share one animation. See Movements for the grouping.
        for (String movement : Movements.names()) {
            ExerciseAnimation a = ALL.get(movement);
            if (a == null) throw new IllegalStateException("no drawing authored for " + movement);
            BY_MOVEMENT.put(movement, a);
        }
    }

    private ExerciseAnimations() {}

    private static void add(ExerciseAnimation a) { ALL.put(a.id, a); }

    /** One animation per movement, in catalog order. */
    public static Map<String, ExerciseAnimation> all() { return BY_MOVEMENT; }

    /** Every authored entry, including alternatives that share a drawing. */
    public static Map<String, ExerciseAnimation> allEntries() { return ALL; }

    /** Looks up the drawing for an exercise id (or a movement name), or null when unknown. */
    public static ExerciseAnimation get(String id) {
        String movement = Movements.of(id);
        return movement == null ? null : BY_MOVEMENT.get(movement);
    }

    private static ExerciseAnimation build(String id, Prop[] behind, Prop[] front, Keyframe... keys) {
        return new ExerciseAnimation(id, keys, behind, front);
    }

    // ---------------------------------------------------------------- batch 1

    /** Seated at a lat pulldown: bar overhead, pulled down to the upper chest. */
    private static ExerciseAnimation latPulldown() {
        Prop[] behind = {
                Prop.line(38, 63, 58, 63),              // seat pad
                Prop.weightStack(88, 44, 84, 7),        // weight stack
                Prop.line(88, 6, 56, 6),                // top beam
                Prop.cable(56, 6, Joint.WRIST_NEAR),    // cable from the overhead pulley
                Prop.pulley(56, 6),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 4.5f, 0f)};
        Pose start = Poses.seated(48, 61).torso(-4).head(-8)
                .armNear(60, 50).armFar(66, 56).build();
        Pose mid = Poses.seated(48, 61).torso(2).head(-1)
                .armNear(108, 60).armFar(103, 55).build();
        Pose end = Poses.seated(48, 61).torso(10).head(8)
                .armNear(158, 78).armFar(153, 72).build();
        return build("lat-pulldown", behind, front,
                Keyframe.of(start, 0.95f), Keyframe.of(mid, 0.3f), Keyframe.of(end, 0.35f));
    }

    /** Seated chest press: handles start at the chest and are pushed forward. */
    private static ExerciseAnimation machineChestPress() {
        Prop[] behind = {
                Prop.line(44, 64, 62, 64),              // seat pad
                Prop.line(43, 42, 43, 64),              // back pad
                Prop.line(28, 82, 84, 82),              // floor
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3.4f, 90)};
        Pose start = Poses.seated(48, 62).torso(0).head(0)
                .armNear(191, 63).build();
        Pose mid = Poses.seated(48, 62).torso(0).head(0)
                .armNear(140, 76).build();
        Pose end = Poses.seated(48, 62).torso(0).head(0)
                .armNear(92, 92).build();
        return build("machine-chest-press", behind, front,
                Keyframe.of(start, 1.0f), Keyframe.of(mid, 0.28f), Keyframe.of(end, 0.32f));
    }

    /** Standing cable curl: elbows stay at the sides, forearms sweep up to the shoulders. */
    private static ExerciseAnimation cableCurl() {
        Prop[] behind = {
                Prop.weightStack(82, 44, 88, 7),        // weight stack
                Prop.cable(82, 84, Joint.WRIST_NEAR),
                Prop.pulley(82, 84),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3f, 0f)};
        Pose start = Poses.standingAt(44, 51).torso(-2).head(-2)
                .armNear(165, 160).armFar(177, 172).build();
        Pose mid = Poses.standingAt(44, 51).torso(-3).head(-3)
                .armNear(165, 100).armFar(177, 112).build();
        Pose end = Poses.standingAt(44, 51).torso(-5).head(-5)
                .armNear(163, 34).armFar(175, 46).build();
        return build("cable-curl", behind, front,
                Keyframe.of(start, 0.95f), Keyframe.of(mid, 0.3f), Keyframe.of(end, 0.35f));
    }

    /** Standing rope pushdown: upper arms pinned to the sides, forearms drive down. */
    private static ExerciseAnimation ropePushdown() {
        Prop[] behind = {
                Prop.weightStack(84, 40, 88, 7),        // weight stack
                Prop.line(84, 6, 74, 6),                // top beam
                Prop.cable(74, 6, Joint.WRIST_NEAR),
                Prop.pulley(74, 6),
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 3f, 0f)};
        Pose start = Poses.standingAt(44, 51).torso(3).head(2)
                .armNear(172, 85).armFar(184, 97).build();
        Pose end = Poses.standingAt(44, 51).torso(6).head(5)
                .armNear(172, 158).armFar(184, 170).build();
        return build("rope-pushdown", behind, front,
                Keyframe.of(start, 1.05f), Keyframe.of(end, 0.55f));
    }

    /** Reclined leg press: the knees straighten and the platform travels away. */
    private static ExerciseAnimation legPress() {
        Prop[] behind = {
                Prop.line(14, 58, 33, 69),              // back rest
                Prop.line(33, 69, 50, 72),              // seat
                Prop.line(24, 78, 82, 78),              // floor
        };
        Prop[] front = {Prop.barThrough(Joint.ANKLE_NEAR, Joint.KNEE_NEAR, 8f)};
        Pose start = Poses.standingAt(36, 66).torso(300).head(300)
                .armNear(150, 110).legs(27, 115, 25).build();
        Pose end = Poses.standingAt(36, 66).torso(300).head(300)
                .armNear(150, 110).legs(70, 70, 340).build();
        return build("leg-press", behind, front,
                Keyframe.of(start, 1.05f), Keyframe.of(end, 0.55f));
    }

    /** Standing calf raise on a step: heels drop below the step, then the body lifts. */
    private static ExerciseAnimation standingCalfRaise() {
        Prop[] behind = {
                Prop.rect(44, 88, 24, 8),               // the step block
                Prop.line(16, 96, 86, 96),              // floor
        };
        Prop[] front = new Prop[0];
        Pose start = Poses.standingAt(42, 53).armNear(150, 146)
                .legs(180, 180, 68).build();
        Pose mid = Poses.standingAt(42, 48).armNear(150, 146)
                .legs(180, 180, 95).build();
        Pose end = Poses.standingAt(42, 45).armNear(150, 146)
                .legs(180, 180, 122).build();
        return build("standing-calf-raise", behind, front,
                Keyframe.of(start, 1.0f), Keyframe.of(mid, 0.3f), Keyframe.of(end, 0.3f));
    }

    /** Kneeling cable crunch: hands behind the head, the trunk folds toward the floor. */
    private static ExerciseAnimation cableCrunch() {
        Prop[] behind = {
                Prop.line(16, 80, 74, 80),              // floor
                Prop.weightStack(94, 5, 80, 7),         // stack on the right
                Prop.line(94, 5, 72, 5),                // beam over the athlete
                Prop.cable(72, 5, Joint.WRIST_NEAR),
                Prop.pulley(72, 5),
        };
        Prop[] front = new Prop[0];
        Pose start = Poses.kneeling(50, 60).torso(4).head(2)
                .armNear(148, 108).build();
        Pose end = Poses.kneeling(50, 60).torso(52).head(48)
                .armNear(148, 108).build();
        return build("cable-crunch", behind, front,
                Keyframe.of(start, 1.05f), Keyframe.of(end, 0.55f));
    }

    /** Front view between two stacks: both arms lift straight out to the sides. */
    private static ExerciseAnimation cableLateralRaise() {
        Prop[] behind = {
                Prop.weightStack(90, 52, 88, 7),        // one stack, one cable: less to read
                Prop.cable(90, 86, Joint.WRIST_NEAR),
                Prop.pulley(90, 86),
                Prop.line(24, 90, 92, 90),              // floor
        };
        Prop[] front = {Prop.handle(Joint.WRIST_NEAR, 2.8f, 90)};
        Pose start = Poses.standingAt(46, 51).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(152, 156).armFar(208, 204)
                .legNear(176, 176, 84).legFar(184, 184, 96).build();
        Pose end = Poses.standingAt(46, 51).spread(1f).farLimbs(true).torso(0).head(0)
                .armNear(88, 88).armFar(272, 272)
                .legNear(176, 176, 84).legFar(184, 184, 96).build();
        return build("cable-lateral-raise", behind, front,
                Keyframe.of(start, 1.05f), Keyframe.of(end, 0.55f));
    }
}
