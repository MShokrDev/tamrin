package com.tamrin.anim;

/**
 * Starting points for keyframes. Every exercise is authored by taking one of these bases and
 * adjusting the joints the movement actually uses, so proportions and stance stay consistent
 * across all 60 animations.
 */
public final class Poses {

    private Poses() {}

    /** Upright, arms hanging, feet flat. */
    public static PoseBuilder standing() {
        return new PoseBuilder();
    }

    /** Upright with the pelvis moved, for figures that sit lower or stand on a platform. */
    public static PoseBuilder standingAt(float x, float y) {
        return new PoseBuilder().at(x, y);
    }

    /** Seated, facing right: thighs forward, shins down, feet flat. */
    public static PoseBuilder seated(float x, float y) {
        return new PoseBuilder().at(x, y).legs(90f, 180f, 90f);
    }

    /**
     * Kneeling on the floor, facing right: thighs straight down, shins folded back along the
     * ground so the knee and shin both rest on it.
     */
    public static PoseBuilder kneeling(float x, float y) {
        return new PoseBuilder().at(x, y).legs(180f, 270f, 270f);
    }

    /** Lying on the back, head to the left, feet to the right. */
    public static PoseBuilder supine(float x, float y) {
        return new PoseBuilder().at(x, y).torso(270f).head(270f).legs(90f, 90f, 90f);
    }
}
