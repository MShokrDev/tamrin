package com.tamrin.anim;

/**
 * Mutable authoring form for a {@link Pose}.
 *
 * <p>Every setter returns {@code this} and takes degrees, so an exercise keyframe reads as a
 * short chain of adjustments on top of {@link Poses#standing()}:
 *
 * <pre>
 * Poses.standing().torso(8).armNear(150, 120).armFar(150, 120).build()
 * </pre>
 */
public final class PoseBuilder {
    float pelvisX = 50f, pelvisY = 51f;
    float spread = 0.55f;
    boolean farLimbs = false;
    float torso = 0f, head = 0f;
    float upperNear = 180f, foreNear = 180f, upperFar = 180f, foreFar = 180f;
    float thighNear = 180f, shinNear = 180f, footNear = 90f;
    float thighFar = 180f, shinFar = 180f, footFar = 90f;

    public PoseBuilder at(float x, float y) { pelvisX = x; pelvisY = y; return this; }

    /** How far apart the shoulders and hips are held: 0.55 for a side view, 1 for a front view. */
    public PoseBuilder spread(float s) { spread = s; return this; }

    /**
     * Draws the far-side arm and leg as well. Needed only where the two sides differ visibly
     * (front views, one-arm movements); in a plain side view a second limb on the same line
     * just thickens the first.
     */
    public PoseBuilder farLimbs(boolean show) { farLimbs = show; return this; }

    public PoseBuilder torso(float deg) { torso = deg; return this; }

    public PoseBuilder head(float deg) { head = deg; return this; }

    /** Near-side arm: shoulder-to-elbow and elbow-to-wrist angles. */
    public PoseBuilder armNear(float upper, float fore) { upperNear = upper; foreNear = fore; return this; }

    /** Far-side arm. */
    public PoseBuilder armFar(float upper, float fore) { upperFar = upper; foreFar = fore; return this; }

    /** Both arms at once, for symmetric movements. */
    public PoseBuilder arms(float upper, float fore) { armNear(upper, fore); return armFar(upper, fore); }

    public PoseBuilder legNear(float thigh, float shin, float foot) {
        thighNear = thigh; shinNear = shin; footNear = foot; return this;
    }

    public PoseBuilder legFar(float thigh, float shin, float foot) {
        thighFar = thigh; shinFar = shin; footFar = foot; return this;
    }

    /** Both legs at once, for symmetric movements. */
    public PoseBuilder legs(float thigh, float shin, float foot) {
        legNear(thigh, shin, foot); return legFar(thigh, shin, foot);
    }

    public Pose build() { return new Pose(this); }
}
