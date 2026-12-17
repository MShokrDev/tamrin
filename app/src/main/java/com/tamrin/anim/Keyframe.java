package com.tamrin.anim;

/** A pose plus how long the animation takes to reach it from the previous keyframe. */
public final class Keyframe {
    public final Pose pose;
    /** Seconds spent travelling from the previous keyframe to this one. */
    public final float seconds;

    public Keyframe(Pose pose, float seconds) {
        this.pose = pose;
        this.seconds = seconds;
    }

    public static Keyframe of(Pose pose, float seconds) {
        return new Keyframe(pose, seconds);
    }
}
