package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * The app's own on/off switch: a track in the app's blue and a white knob that slides
 * to the far side. Drawn here rather than taken from the platform, so it looks the same
 * on every phone and on every Android version, and so it reads right to left like the
 * rest of the page: on is the far end of the reading direction.
 */
public final class ToggleView extends View {

    private static final float KNOB_RATIO = 0.78f;
    private static final int SLIDE_MS = 140;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();

    private boolean on;
    /** Where the knob sits now, 0 at the off end and 1 at the on end. */
    private float knobAt;

    public ToggleView(Context context, boolean startOn) {
        super(context);
        on = startOn;
        knobAt = on ? 1f : 0f;
        knobPaint.setColor(Design.TEXT_PRIMARY);
        trackPaint.setColor(on ? Design.ACTION : Design.SURFACE_CHIP);
        setClickable(true);
        setFocusable(true);
        setLayoutParams(UiKit.layoutParams(Design.dp(context, Dimens.TOGGLE_WIDTH),
                Design.dp(context, Dimens.TOGGLE_HEIGHT)));
    }

    /** Flips the switch and tells the listener what it now reads. */
    public void setOn(boolean newValue) {
        if (on == newValue) return;
        on = newValue;
        animateKnob();
        invalidate();
    }

    public boolean isOn() {
        return on;
    }

    /** Flips itself, so a tap on the switch or on its row does the same thing. */
    public void flip() {
        setOn(!on);
    }

    private void animateKnob() {
        float target = on ? 1f : 0f;
        if (Motion.off(getContext())) {
            knobAt = target;
            return;
        }
        animate().cancel();
        android.animation.ValueAnimator animator = android.animation.ValueAnimator
                .ofFloat(knobAt, target);
        animator.setDuration(SLIDE_MS);
        animator.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(android.animation.ValueAnimator running) {
                knobAt = (Float) running.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float height = getHeight();
        float width = getWidth();
        float radius = height / 2f;
        track.set(0f, 0f, width, height);
        trackPaint.setColor(blend(Design.SURFACE_CHIP, Design.ACTION, knobAt));
        canvas.drawRoundRect(track, radius, radius, trackPaint);

        float knobRadius = radius * KNOB_RATIO;
        float padding = radius - knobRadius;
        // On is the far end of the reading direction, which is the left of the screen in
        // a right-to-left page.
        float travel = width - 2f * padding - 2f * knobRadius;
        float centreX = getLayoutDirection() == LAYOUT_DIRECTION_RTL
                ? width - padding - knobRadius - travel * knobAt
                : padding + knobRadius + travel * knobAt;
        canvas.drawCircle(centreX, radius, knobRadius, knobPaint);
    }

    /** A colour partway between the two, for the moment the knob is sliding. */
    private static int blend(int from, int to, float share) {
        float clamped = Math.max(0f, Math.min(1f, share));
        int alpha = android.graphics.Color.alpha(from);
        int red = Math.round(android.graphics.Color.red(from)
                + (android.graphics.Color.red(to) - android.graphics.Color.red(from)) * clamped);
        int green = Math.round(android.graphics.Color.green(from)
                + (android.graphics.Color.green(to) - android.graphics.Color.green(from)) * clamped);
        int blue = Math.round(android.graphics.Color.blue(from)
                + (android.graphics.Color.blue(to) - android.graphics.Color.blue(from)) * clamped);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }
}
