package com.mahamad.gym;

import android.content.Context;
import android.provider.Settings;

/**
 * Whether this phone wants movement. When the system's animation scale is off, every
 * animation in the app lands on its end state at once instead of playing.
 */
public final class Motion {

    /** True when the phone has animations switched off. */
    public static boolean off(Context context) {
        try {
            return Settings.Global.getFloat(context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (RuntimeException e) {
            // An unreadable setting is not a reason to stop drawing.
            return false;
        }
    }

    private Motion() {}
}
