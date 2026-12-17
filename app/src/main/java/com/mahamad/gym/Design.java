package com.mahamad.gym;

import android.content.Context;
import android.graphics.Typeface;

/**
 * Colours and type from the design. Every value here was measured from the
 * 412x892 design at 2x, so the UI is built from these tokens rather than
 * inline literals.
 */
public final class Design {

    // Surfaces
    public static final int BACKGROUND = 0xFF0E1116;
    public static final int SURFACE_CARD = 0xFF151B24;   // list tiles and cards
    public static final int SURFACE_STAT = 0xFF12171F;   // stat cards
    public static final int SURFACE_CHIP = 0xFF191F28;   // day chips
    public static final int DIVIDER = 0xFF191F28;

    // Ink
    public static final int TEXT_PRIMARY = 0xFFF2F5F9;
    public static final int TEXT_MUTED = 0xFF7C8593;
    public static final int TEXT_ON_LIGHT = 0xFF0E1116;
    public static final int CHEVRON = 0xFF4A525F;

    /** The action colour: the one filled control that starts something (a plan, now). */
    public static final int ACTION = 0xFF2F6BFF;

    /** The one destructive control in the app: deleting a plan. */
    public static final int DANGER = 0xFFE5484D;

    // Line-art accent, matching the colour of the exercise gifs.
    public static final int ART_TINT = 0x00F2F5F9;

    public static final Typeface REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);
    public static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    public static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private static float density;

    private Design() {}

    public static float density(Context context) {
        if (density <= 0) {
            density = context.getResources().getDisplayMetrics().density;
        }
        return density;
    }

    public static int dp(Context context, float value) {
        return Math.round(value * density(context));
    }
}
