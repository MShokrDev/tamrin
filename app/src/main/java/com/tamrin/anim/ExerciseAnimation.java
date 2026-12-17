package com.tamrin.anim;

/**
 * One exercise's looping movement: a keyframe sequence played on the shared {@link Rig}, plus the
 * equipment drawn behind and in front of the figure.
 *
 * <p>This is the single mechanism every exercise goes through: {@link #poseAt(float)} resolves the
 * current pose and {@link StickFigure#draw} renders it. There is no per-exercise drawing code.
 *
 * <p>Timing convention: {@code keys[0]} is the starting pose of the rep, and each keyframe's
 * {@code seconds} is how long the movement takes to travel <em>to</em> that keyframe. So
 * {@code keys[0].seconds} is the return leg from the last keyframe back to the start, which makes
 * the loop seamless.
 */
public final class ExerciseAnimation {

    public final String id;
    private final Keyframe[] keys;
    private final float[] segmentEnd;
    public final float cycleSeconds;
    public final Prop[] behind;
    public final Prop[] front;

    ExerciseAnimation(String id, Keyframe[] keys, Prop[] behind, Prop[] front) {
        if (keys.length < 2) throw new IllegalArgumentException(id + ": needs at least 2 keyframes");
        this.id = id;
        this.keys = keys;
        this.behind = behind;
        this.front = front;
        this.segmentEnd = new float[keys.length];
        float t = 0f;
        for (int i = 0; i < keys.length; i++) {
            t += keys[(i + 1) % keys.length].seconds;
            segmentEnd[i] = t;
        }
        this.cycleSeconds = t;
    }

    /** Pose at an arbitrary time in seconds; the animation loops forever. */
    public Pose poseAt(float seconds) {
        float t = seconds % cycleSeconds;
        if (t < 0f) t += cycleSeconds;
        float start = 0f;
        for (int i = 0; i < keys.length; i++) {
            if (t <= segmentEnd[i]) {
                Pose from = keys[i].pose;
                Pose to = keys[(i + 1) % keys.length].pose;
                float span = segmentEnd[i] - start;
                float local = span <= 0f ? 1f : (t - start) / span;
                return Pose.lerp(from, to, Easing.smooth(local));
            }
            start = segmentEnd[i];
        }
        return keys[0].pose;
    }
}
