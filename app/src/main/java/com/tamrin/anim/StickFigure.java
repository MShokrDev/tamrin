package com.tamrin.anim;

/**
 * Draws a pose on the shared rig. This is the only renderer; both the Android view and the
 * desktop PNG tool call it, so a change here changes the app and the verification renders alike.
 *
 * <p>Drawing order: equipment behind, far limbs (thinner), torso, head, near leg, near arm,
 * equipment in front (handles). That order is what makes a two-armed figure read clearly in a
 * side view instead of collapsing into one line.
 */
public final class StickFigure {

    private StickFigure() {}

    public static void draw(Canvas2D c, Pose pose, Prop[] behind, Prop[] front) {
        Skeleton s = Rig.skeleton(pose);
        c.clear();
        if (behind != null) for (Prop p : behind) p.draw(c, s);
        drawFigure(c, s);
        if (front != null) for (Prop p : front) p.draw(c, s);
    }

    /** Draws only the body, for when the caller has already cleared and drawn its props. */
    public static void drawFigure(Canvas2D c, Skeleton s) {
        float far = Rig.FAR_BONE_WIDTH;
        float near = Rig.BONE_WIDTH;

        boolean showFar = s.farLimbs;
        if (showFar) {
            bone(c, s, Joint.SHOULDER_FAR, Joint.ELBOW_FAR, far);
            bone(c, s, Joint.ELBOW_FAR, Joint.WRIST_FAR, far);
            bone(c, s, Joint.HIP_FAR, Joint.KNEE_FAR, far);
            bone(c, s, Joint.KNEE_FAR, Joint.ANKLE_FAR, far);
            bone(c, s, Joint.ANKLE_FAR, Joint.TOE_FAR, far);
        }

        // Torso: heavier than a limb, so the body reads at phone size.
        bone(c, s, Joint.PELVIS, Joint.CHEST, Rig.TORSO_WIDTH);

        // One bar across the chest, before the arms, so shoulders plus arms stop reading as a wedge.
        bone(c, s, Joint.SHOULDER_NEAR, Joint.SHOULDER_FAR, near);

        bone(c, s, Joint.PELVIS, Joint.HIP_NEAR, near);
        if (showFar) bone(c, s, Joint.PELVIS, Joint.HIP_FAR, near);

        // The halo goes down before the neck, so it clears what sits behind the head but not the neck.
        c.haloDisk(s.x(Joint.HEAD), s.y(Joint.HEAD), Rig.HEAD_R + HALO * 0.5f);
        neck(c, s, near);

        // The arm is drawn over the halo, then the ring closes the head on top of both.
        bone(c, s, Joint.SHOULDER_NEAR, Joint.ELBOW_NEAR, near);
        bone(c, s, Joint.ELBOW_NEAR, Joint.WRIST_NEAR, near);
        c.circle(s.x(Joint.HEAD), s.y(Joint.HEAD), Rig.HEAD_R, near);

        // Near side on top.
        bone(c, s, Joint.HIP_NEAR, Joint.KNEE_NEAR, near);
        bone(c, s, Joint.KNEE_NEAR, Joint.ANKLE_NEAR, near);
        bone(c, s, Joint.ANKLE_NEAR, Joint.TOE_NEAR, near);

        // Joint dots keep elbows, knees and shoulders from looking like broken lines.
        c.dot(s.x(Joint.ELBOW_NEAR), s.y(Joint.ELBOW_NEAR), Rig.JOINT_DOT);
        c.dot(s.x(Joint.KNEE_NEAR), s.y(Joint.KNEE_NEAR), Rig.JOINT_DOT);
        c.dot(s.x(Joint.WRIST_NEAR), s.y(Joint.WRIST_NEAR), Rig.JOINT_DOT);
        if (showFar) c.dot(s.x(Joint.WRIST_FAR), s.y(Joint.WRIST_FAR), Rig.JOINT_DOT);
    }

    /** The neck, stopped at the edge of the head circle so it never cuts into the head. */
    private static void neck(Canvas2D c, Skeleton s, float width) {
        float cx = s.x(Joint.CHEST), cy = s.y(Joint.CHEST);
        float hx = s.x(Joint.HEAD), hy = s.y(Joint.HEAD);
        float dx = hx - cx, dy = hy - cy;
        float len = (float) Math.hypot(dx, dy);
        if (len <= Rig.HEAD_R) return;
        float stop = len - Rig.HEAD_R;
        c.line(cx, cy, cx + dx / len * stop, cy + dy / len * stop, width);
    }

    /** One bone: a background-coloured halo, then the white line on top of it. */
    private static void bone(Canvas2D c, Skeleton s, Joint a, Joint b, float width) {
        c.haloLine(s.x(a), s.y(a), s.x(b), s.y(b), width + HALO);
        c.line(s.x(a), s.y(a), s.x(b), s.y(b), width);
    }

    /** How much wider than the bone its background halo is drawn, in unit space. */
    static final float HALO = 1.3f;
}
