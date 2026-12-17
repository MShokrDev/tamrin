package com.tamrin.anim;

/** Easing curves. Every exercise uses the same one, so no movement looks faster than another. */
public final class Easing {
    private Easing() {}

    /** Smooth acceleration in and out; the default for every keyframe segment. */
    public static float smooth(float t) {
        t = clamp(t);
        return t * t * (3f - 2f * t);
    }

    public static float linear(float t) { return clamp(t); }

    private static float clamp(float t) { return t < 0f ? 0f : (t > 1f ? 1f : t); }
}
