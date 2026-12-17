package com.tamrin.anim;

/**
 * One keyframe of a figure: where the pelvis sits and which way every bone points.
 *
 * <p>Bones are stored as absolute angles in degrees, measured clockwise from straight up:
 * 0 = up, 90 = right, 180 = down, 270 = left. Absolute angles are used rather than
 * parent-relative ones so a keyframe reads like the movement it describes ("upper arm points
 * down = 180, forearm points up-forward = 30") and so a single wrong value does not silently
 * propagate down a chain.
 *
 * <p>Poses are immutable once built; {@link PoseBuilder} is the mutable authoring form.
 */
public final class Pose {
    final float pelvisX, pelvisY;
    /** 0..1: how far apart the shoulders and hips are held. Near 0 reads as a side view. */
    final float spread;
    /** Whether the far-side arm and leg are drawn. False in side views, true in front views. */
    final boolean farLimbs;
    final float torso, head;
    final float upperNear, foreNear, upperFar, foreFar;
    final float thighNear, shinNear, footNear;
    final float thighFar, shinFar, footFar;

    Pose(PoseBuilder b) {
        pelvisX = b.pelvisX; pelvisY = b.pelvisY;
        spread = b.spread;
        farLimbs = b.farLimbs;
        torso = b.torso; head = b.head;
        upperNear = b.upperNear; foreNear = b.foreNear;
        upperFar = b.upperFar; foreFar = b.foreFar;
        thighNear = b.thighNear; shinNear = b.shinNear; footNear = b.footNear;
        thighFar = b.thighFar; shinFar = b.shinFar; footFar = b.footFar;
    }

    /** Straight-line blend between two poses; angles are blended on the short arc. */
    public static Pose lerp(Pose a, Pose b, float t) {
        PoseBuilder p = new PoseBuilder();
        p.pelvisX = mix(a.pelvisX, b.pelvisX, t);
        p.pelvisY = mix(a.pelvisY, b.pelvisY, t);
        p.spread = mix(a.spread, b.spread, t);
        p.farLimbs = a.farLimbs || b.farLimbs;
        p.torso = mixAngle(a.torso, b.torso, t);
        p.head = mixAngle(a.head, b.head, t);
        p.upperNear = mixAngle(a.upperNear, b.upperNear, t);
        p.foreNear = mixAngle(a.foreNear, b.foreNear, t);
        p.upperFar = mixAngle(a.upperFar, b.upperFar, t);
        p.foreFar = mixAngle(a.foreFar, b.foreFar, t);
        p.thighNear = mixAngle(a.thighNear, b.thighNear, t);
        p.shinNear = mixAngle(a.shinNear, b.shinNear, t);
        p.footNear = mixAngle(a.footNear, b.footNear, t);
        p.thighFar = mixAngle(a.thighFar, b.thighFar, t);
        p.shinFar = mixAngle(a.shinFar, b.shinFar, t);
        p.footFar = mixAngle(a.footFar, b.footFar, t);
        return p.build();
    }

    private static float mix(float a, float b, float t) { return a + (b - a) * t; }

    /** Blends two angles the short way round the circle. */
    static float mixAngle(float a, float b, float t) {
        float d = ((b - a) % 360f + 540f) % 360f - 180f;
        return a + d * t;
    }
}
