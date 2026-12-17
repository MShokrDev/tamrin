package com.tamrin.anim;

/** Joint positions for one instant of an animation, in unit space (100 x 100, y down). */
public final class Skeleton {
    boolean farLimbs = true;

    private final float[] xs = new float[Joint.values().length];
    private final float[] ys = new float[Joint.values().length];

    void set(Joint j, float x, float y) {
        xs[j.ordinal()] = x;
        ys[j.ordinal()] = y;
    }

    public float x(Joint j) { return xs[j.ordinal()]; }

    public float y(Joint j) { return ys[j.ordinal()]; }
}
