package com.tamrin.anim;

/**
 * The one stick figure every exercise is drawn on: fixed bone lengths in unit space
 * (a 100 x 100 box, y down) and the forward kinematics that turn a {@link Pose} into
 * joint positions.
 *
 * <p>Standing upright with {@code pelvisY = 51} the figure occupies roughly y = 12 (top of
 * the head) to y = 90 (feet), i.e. it fills the frame with a small margin, which is what keeps
 * it readable at phone size.
 */
public final class Rig {

    /** Head radius. */
    public static final float HEAD_R = 6.6f;
    /** Pelvis to chest. */
    public static final float SPINE = 22f;
    /** Chest to the base of the neck. */
    public static final float NECK = 3.4f;
    /** Half the distance between the shoulders. */
    public static final float SHOULDER_HALF = 6.6f;
    /** Half the distance between the hips. */
    public static final float HIP_HALF = 5.6f;
    public static final float UPPER_ARM = 15f;
    public static final float FOREARM = 14f;
    public static final float THIGH = 20f;
    public static final float SHIN = 19f;
    public static final float FOOT = 8f;

    /** Default stroke width, in unit space, for the bones. */
    public static final float BONE_WIDTH = 2.9f;
    /** The torso is drawn heavier than a limb, so the body carries weight at phone size. */
    public static final float TORSO_WIDTH = BONE_WIDTH * 1.4f;
    /** Far-side limbs are drawn a little thinner so depth reads without shading. */
    public static final float FAR_BONE_WIDTH = 2.2f;
    /** Radius of the joint dots that keep the elbows and knees from looking broken. */
    public static final float JOINT_DOT = 1.35f;

    private Rig() {}

    /** Unit vector for an angle in degrees: 0 = up, 90 = right, 180 = down. */
    static float dirX(float deg) { return (float) Math.sin(Math.toRadians(deg)); }

    static float dirY(float deg) { return (float) -Math.cos(Math.toRadians(deg)); }

    /** Resolves every joint of the rig for one pose. */
    public static Skeleton skeleton(Pose pose) {
        Skeleton s = new Skeleton();
        s.farLimbs = pose.farLimbs;

        float px = pose.pelvisX, py = pose.pelvisY;
        s.set(Joint.PELVIS, px, py);

        float cx = px + dirX(pose.torso) * SPINE;
        float cy = py + dirY(pose.torso) * SPINE;
        s.set(Joint.CHEST, cx, cy);

        float bx = cx + dirX(pose.torso) * NECK;
        float by = cy + dirY(pose.torso) * NECK;
        s.set(Joint.HEAD_BASE, bx, by);
        s.set(Joint.HEAD, bx + dirX(pose.head) * HEAD_R, by + dirY(pose.head) * HEAD_R);

        // Shoulders sit across the chest, perpendicular to the torso.
        float perp = pose.torso + 90f;
        float sx = dirX(perp) * SHOULDER_HALF * pose.spread, sy = dirY(perp) * SHOULDER_HALF * pose.spread;
        s.set(Joint.SHOULDER_NEAR, cx - sx, cy - sy);
        s.set(Joint.SHOULDER_FAR, cx + sx, cy + sy);

        float hx = dirX(perp) * HIP_HALF * pose.spread, hy = dirY(perp) * HIP_HALF * pose.spread;
        s.set(Joint.HIP_NEAR, px - hx, py - hy);
        s.set(Joint.HIP_FAR, px + hx, py + hy);

        arm(s, Joint.SHOULDER_NEAR, Joint.ELBOW_NEAR, Joint.WRIST_NEAR, pose.upperNear, pose.foreNear);
        arm(s, Joint.SHOULDER_FAR, Joint.ELBOW_FAR, Joint.WRIST_FAR, pose.upperFar, pose.foreFar);
        leg(s, Joint.HIP_NEAR, Joint.KNEE_NEAR, Joint.ANKLE_NEAR, Joint.TOE_NEAR,
                pose.thighNear, pose.shinNear, pose.footNear);
        leg(s, Joint.HIP_FAR, Joint.KNEE_FAR, Joint.ANKLE_FAR, Joint.TOE_FAR,
                pose.thighFar, pose.shinFar, pose.footFar);
        return s;
    }

    private static void arm(Skeleton s, Joint shoulder, Joint elbow, Joint wrist,
                            float upper, float fore) {
        float x = s.x(shoulder), y = s.y(shoulder);
        s.set(elbow, x + dirX(upper) * UPPER_ARM, y + dirY(upper) * UPPER_ARM);
        float ex = s.x(elbow), ey = s.y(elbow);
        s.set(wrist, ex + dirX(fore) * FOREARM, ey + dirY(fore) * FOREARM);
    }

    private static void leg(Skeleton s, Joint hip, Joint knee, Joint ankle, Joint toe,
                            float thigh, float shin, float foot) {
        float x = s.x(hip), y = s.y(hip);
        s.set(knee, x + dirX(thigh) * THIGH, y + dirY(thigh) * THIGH);
        float kx = s.x(knee), ky = s.y(knee);
        s.set(ankle, kx + dirX(shin) * SHIN, ky + dirY(shin) * SHIN);
        float ax = s.x(ankle), ay = s.y(ankle);
        s.set(toe, ax + dirX(foot) * FOOT, ay + dirY(foot) * FOOT);
    }
}
