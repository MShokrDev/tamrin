package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * The app's buttons, as one closed set. Every button on every screen is one of these
 * four, so the radius, the height, the type size, the disabled state and the press
 * feedback are decided here once and never per screen.
 *
 * <ul>
 *   <li>{@link #primary} — the one action on a page, blue.</li>
 *   <li>{@link #secondary} — a real action that must not compete, grey card.</li>
 *   <li>{@link #destructive} — the action that takes something away, red.</li>
 *   <li>{@link #icon} — a square with a glyph in it, for a row's own controls.</li>
 * </ul>
 */
public final class Buttons {

    /** How far a button shrinks under the finger. */
    private static final float PRESS_SCALE = 0.96f;
    /** How much it dims while pressed, which is the tint on a dark page. */
    private static final float PRESS_ALPHA = 0.86f;
    private static final int PRESS_IN_MS = 100;
    private static final int PRESS_OUT_MS = 140;

    public static TextView primary(Activity activity, CharSequence label) {
        return filled(activity, label, Design.ACTION, Design.TEXT_ON_LIGHT,
                Dimens.BUTTON_HEIGHT, Dimens.BUTTON_TEXT_SIZE);
    }

    public static TextView secondary(Activity activity, CharSequence label) {
        return filled(activity, label, Design.SURFACE_CARD, Design.TEXT_PRIMARY,
                Dimens.BUTTON_HEIGHT, Dimens.BUTTON_TEXT_SIZE);
    }

    public static TextView destructive(Activity activity, CharSequence label) {
        return filled(activity, label, Design.DANGER, Design.TEXT_ON_LIGHT,
                Dimens.BUTTON_HEIGHT, Dimens.BUTTON_TEXT_SIZE);
    }

    /** A square button with a glyph in it, the size of a row's control. */
    public static TextView icon(Activity activity, String glyph, int background, int glyphColor,
                                CharSequence description, View.OnClickListener listener) {
        TextView button = UiKit.text(activity, glyph, Dimens.PLAN_ICON_BUTTON_GLYPH_SIZE,
                glyphColor, Design.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_ICON_BUTTON_RADIUS,
                background));
        button.setContentDescription(description);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        button.setLayoutParams(UiKit.layoutParams(
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE),
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE)));
        press(button);
        return button;
    }

    private static TextView filled(Activity activity, CharSequence label, int background,
                                   int textColor, int heightDp, float textSize) {
        TextView button = UiKit.text(activity, label, textSize, textColor, Design.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.BUTTON_RADIUS, background));
        button.setClickable(true);
        button.setFocusable(true);
        button.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, heightDp)));
        press(button);
        return button;
    }

    /**
     * Press feedback: a quick shrink with a dim, then back out. The touch listener does
     * not consume the event, so the click itself is untouched. With animations off on
     * the phone, nothing moves.
     */
    public static void press(final View view) {
        final boolean still = Motion.off(view.getContext());
        if (still) return;
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View pressed, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        pressed.animate().scaleX(PRESS_SCALE).scaleY(PRESS_SCALE)
                                .alpha(PRESS_ALPHA).setDuration(PRESS_IN_MS).start();
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        pressed.animate().scaleX(1f).scaleY(1f).alpha(1f)
                                .setDuration(PRESS_OUT_MS).start();
                        return false;
                    default:
                        return false;
                }
            }
        });
    }

    private Buttons() {}
}
