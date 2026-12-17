package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * A short message at the bottom of the page that shows itself and goes away again:
 * the app's own answer to "nothing to report", so it never needs a dialog with a
 * button whose only job is to close it.
 */
public final class Flash {

    /** How long the message stays readable. */
    private static final int SHOW_MS = 1800;
    private static final int FADE_IN_MS = 140;
    private static final int FADE_OUT_MS = 240;

    /** The last message the app asked for, for the tests to read. */
    static String lastMessageForTest = "";

    /** Forgets the last message, so a test sees only what its own step asked for. */
    static void resetForTest() {
        lastMessageForTest = "";
    }

    public static void show(Activity activity, CharSequence message) {
        lastMessageForTest = message == null ? "" : message.toString();
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;

        final TextView flash = UiKit.text(activity, message, Dimens.FLASH_TEXT_SIZE,
                Design.TEXT_PRIMARY, Design.REGULAR);
        flash.setGravity(Gravity.CENTER);
        int padding = Design.dp(activity, Dimens.FLASH_PADDING);
        flash.setPadding(padding, padding, padding, padding);
        flash.setBackground(UiKit.roundedBackground(activity, Dimens.FLASH_RADIUS,
                Design.SURFACE_CARD));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = Design.dp(activity, Dimens.FLASH_BOTTOM_GAP);
        root.addView(flash, params);

        if (Motion.off(activity)) {
            flash.postDelayed(new Runnable() {
                @Override public void run() {
                    root.removeView(flash);
                }
            }, SHOW_MS);
            return;
        }
        flash.setAlpha(0f);
        flash.animate().alpha(1f).setDuration(FADE_IN_MS).withEndAction(new Runnable() {
            @Override public void run() {
                flash.animate().alpha(0f).setDuration(FADE_OUT_MS)
                        .setStartDelay(SHOW_MS)
                        .withEndAction(new Runnable() {
                            @Override public void run() {
                                root.removeView(flash);
                            }
                        }).start();
            }
        }).start();
    }

    private Flash() {}
}
