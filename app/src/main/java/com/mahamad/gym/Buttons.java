package com.mahamad.gym;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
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
 *   <li>{@link #floatingPlus} — the action that floats over a list, in the corner.</li>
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
        return filled(activity, label, Design.ACTION, Design.TEXT_PRIMARY,
                Dimens.BUTTON_HEIGHT, Dimens.BUTTON_TEXT_SIZE);
    }

    public static TextView secondary(Activity activity, CharSequence label) {
        return filled(activity, label, Design.SURFACE_CARD, Design.TEXT_PRIMARY,
                Dimens.BUTTON_HEIGHT, Dimens.BUTTON_TEXT_SIZE);
    }

    public static TextView destructive(Activity activity, CharSequence label) {
        return filled(activity, label, Design.DANGER, Design.TEXT_PRIMARY,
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

    /**
     * The floating action: a rounded square with a + in it, the one control that sits
     * over a list rather than in it. Same action blue, same corner radius and same
     * press as the rest of the app; it lifts off the page with a shadow because the
     * list scrolls underneath it.
     */
    public static View floatingPlus(Activity activity, CharSequence description,
                                    View.OnClickListener listener) {
        PlusView button = new PlusView(activity);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_FAB_RADIUS,
                Design.ACTION));
        button.setContentDescription(description);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        button.setElevation(Design.dp(activity, Dimens.PLANS_FAB_ELEVATION));
        press(button);
        return button;
    }

    /** The + inside the floating button, drawn so it stays centred at every size. */
    public static final class PlusView extends View {
        private final Paint paint;

        public PlusView(Context context) {
            super(context);
            paint = Icons.strokePaint(context, Dimens.PLANS_FAB_GLYPH_STROKE, Design.TEXT_PRIMARY);
        }

        @Override protected void onDraw(Canvas canvas) {
            Icons.plus(canvas, getWidth() / 2f, getHeight() / 2f,
                    Design.dp(getContext(), Dimens.PLANS_FAB_GLYPH_ARM), paint);
        }
    }

    /** The drawn icons a page's top bar can carry. */
    public static final int ICON_CLOSE = 0;
    public static final int ICON_EDIT = 1;
    public static final int ICON_DELETE = 2;
    public static final int ICON_SEARCH = 3;

    /**
     * A square button with one of the drawn icons in it, the size of a row's control.
     * The ✕, the pencil and the bin are paths rather than characters, so they draw the
     * same on every phone and at the same weight as the rest of the app's icons.
     */
    public static View drawnIcon(Activity activity, int icon, int background, int glyphColor,
                                 CharSequence description, View.OnClickListener listener) {
        DrawnIcon button = new DrawnIcon(activity, icon, glyphColor);
        // No background means a bare icon: the square is only the touch target then.
        if (background != android.graphics.Color.TRANSPARENT) {
            button.setBackground(UiKit.roundedBackground(activity,
                    Dimens.PLAN_ICON_BUTTON_RADIUS, background));
        }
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

    /** One of the drawn icons, inside the square its button gives it. */
    public static final class DrawnIcon extends View {
        private final int icon;
        private final Paint paint;

        public DrawnIcon(Context context, int icon, int color) {
            super(context);
            this.icon = icon;
            this.paint = Icons.strokePaint(context,
                    icon == ICON_SEARCH ? Dimens.LIBRARY_SEARCH_LENS_STROKE
                            : Dimens.PLAN_BAR_GLYPH_STROKE, color);
        }

        /** The colour this icon is drawn in, so a test can read it. */
        public int glyphColor() {
            return paint.getColor();
        }

        @Override protected void onDraw(Canvas canvas) {
            float inset = getWidth() * Dimens.PLAN_BAR_GLYPH_INSET;
            RectF bounds = new RectF(inset, inset, getWidth() - inset, getHeight() - inset);
            switch (icon) {
                case ICON_EDIT: Icons.pencil(canvas, bounds, paint); break;
                case ICON_DELETE: Icons.trash(canvas, bounds, paint); break;
                case ICON_SEARCH: Icons.magnifier(canvas, bounds, paint); break;
                default:
                    // The cross is drawn at the share the pencil and the bin fill, so the
                    // three read as one weight; only the drawn glyph shrinks.
                    Icons.cross(canvas, bounds.centerX(), bounds.centerY(),
                            Math.min(bounds.width(), bounds.height()) * Dimens.PLAN_BAR_CROSS_SHARE,
                            paint);
                    break;
            }
        }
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
