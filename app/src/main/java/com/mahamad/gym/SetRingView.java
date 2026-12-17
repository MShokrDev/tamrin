package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

/**
 * The set counter as a ring: one segment per set, filled as he records them, with the
 * count in the middle. When every set is in, the middle becomes the next step — the
 * next exercise, or إنهاء on the last one — and the next tap takes it.
 */
public final class SetRingView extends FrameLayout {

    private static final float START_ANGLE = -90f;
    /** The word in the middle is drawn smaller than the count so it fits the ring. */
    private static final float WORD_SIZE_RATIO = 0.45f;
    private static final float SEGMENT_GAP_DEGREES = 6f;
    /** How long the arc takes to reach a new value. */
    private static final int FILL_MS = 220;
    /** The beat after the last set, long enough to see the ring complete. */
    public static final int STEP_BEAT_MS = 1000;
    private static final float PULSE_SCALE = 0.96f;
    private static final int PULSE_IN_MS = 90;
    private static final int PULSE_OUT_MS = 140;

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ringBounds = new RectF();
    private final android.widget.TextView centre;

    private final float countSizePx;
    private final float wordSizePx;

    private Runnable pendingStep;

    private int done;
    private int total;
    private String centreLabel = "";
    /** The arc as it is drawn right now, which lags behind {@link #done} while it fills. */
    private float shownDone;

    public SetRingView(Context context, int sizePx, int strokePx, float labelSizePx) {
        super(context);
        setWillNotDraw(false);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(strokePx);
        ringPaint.setStrokeCap(Paint.Cap.BUTT);

        countSizePx = labelSizePx;
        wordSizePx = Math.round(labelSizePx * WORD_SIZE_RATIO);

        centre = new android.widget.TextView(context);
        centre.setGravity(Gravity.CENTER);
        centre.setTextColor(Design.TEXT_PRIMARY);
        centre.setTypeface(Design.BOLD);
        centre.setTextDirection(View.TEXT_DIRECTION_RTL);
        centre.setIncludeFontPadding(false);
        centre.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, countSizePx);
        addView(centre, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT));
        setLayoutParams(new android.widget.LinearLayout.LayoutParams(sizePx, sizePx));
        setClickable(true);
        setFocusable(true);
    }

    /**
     * The count of sets done, and nothing else: the ring itself already shows how many
     * there are in total. {@code fromSets} is the count the ring was showing before this
     * screen was built, so the arc fills from there; give -1 for no fill.
     */
    public void showCount(int doneSets, int totalSets, int fromSets) {
        done = Math.max(0, doneSets);
        total = Math.max(1, totalSets);
        // At zero the middle stays empty: the Arabic zero is a single dot, and on an
        // empty ring it reads as a glyph that failed to draw rather than as a count.
        centreLabel = done == 0 ? "" : ArabicText.digits(done);
        centre.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, countSizePx);
        centre.setText(centreLabel);
        fillFrom(fromSets);
    }

    /** The step the full ring offers: the next exercise, or إنهاء on the last one. */
    public void showStep(int doneSets, int totalSets, CharSequence label, int fromSets) {
        done = Math.max(0, doneSets);
        total = Math.max(1, totalSets);
        centreLabel = label == null ? "" : label.toString();
        centre.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, wordSizePx);
        centre.setText(centreLabel);
        fillFrom(fromSets);
    }

    /**
     * Fills the arc from the count it was showing to the count it shows now. With
     * animations off, or with nothing to fill from, the arc is simply drawn.
     */
    private void fillFrom(int fromSets) {
        boolean animate = fromSets >= 0 && fromSets != done && !Motion.off(getContext());
        if (!animate) {
            shownDone = done;
            invalidate();
            return;
        }
        shownDone = Math.max(0, Math.min(fromSets, total));
        final float start = shownDone;
        final float end = done;
        android.animation.ValueAnimator animator = android.animation.ValueAnimator
                .ofFloat(start, end);
        animator.setDuration(FILL_MS);
        animator.setInterpolator(new android.view.animation.DecelerateInterpolator());
        animator.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(android.animation.ValueAnimator running) {
                shownDone = (Float) running.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    /**
     * Runs {@code action} after the beat that lets the completed ring be seen. Any other
     * tap on the page, or the page being replaced, cancels it.
     */
    public void stepAfterBeat(Runnable action) {
        cancelPendingStep();
        pendingStep = action;
        postDelayed(pendingStep, STEP_BEAT_MS);
    }

    /** Drops the pending step, so a tap of his own wins over the automatic one. */
    public void cancelPendingStep() {
        if (pendingStep == null) return;
        removeCallbacks(pendingStep);
        pendingStep = null;
    }

    @Override protected void onDetachedFromWindow() {
        cancelPendingStep();
        super.onDetachedFromWindow();
    }

    /** A short squash and release, for the tap that recorded a set. */
    public void pulse() {
        if (Motion.off(getContext())) return;
        animate().scaleX(PULSE_SCALE).scaleY(PULSE_SCALE).setDuration(PULSE_IN_MS)
                .withEndAction(new Runnable() {
                    @Override public void run() {
                        animate().scaleX(1f).scaleY(1f).setDuration(PULSE_OUT_MS).start();
                    }
                }).start();
    }

    /** The arc as currently drawn, for the tests to read while it fills. */
    float shownForTest() {
        return shownDone;
    }

    /** Sets recorded so far, for the tests to read. */
    int doneForTest() {
        return done;
    }

    /** Sets in total, for the tests to read. */
    int totalForTest() {
        return total;
    }

    /** True when the middle is a step rather than a count. */
    public boolean isAtAStep() {
        return done >= total;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float inset = ringPaint.getStrokeWidth() / 2f;
        ringBounds.set(inset, inset, getWidth() - inset, getHeight() - inset);
        float sweep = 360f / total;
        for (int segment = 0; segment < total; segment++) {
            // A segment fills in proportion to how much of it the animated count covers,
            // so the arc grows smoothly inside the segment it is filling.
            float filled = Math.max(0f, Math.min(1f, shownDone - segment));
            ringPaint.setColor(Design.SURFACE_CHIP);
            canvas.drawArc(ringBounds, START_ANGLE + segment * sweep,
                    sweep - SEGMENT_GAP_DEGREES, false, ringPaint);
            if (filled > 0f) {
                ringPaint.setColor(Design.ACTION);
                canvas.drawArc(ringBounds, START_ANGLE + segment * sweep,
                        (sweep - SEGMENT_GAP_DEGREES) * filled, false, ringPaint);
            }
        }
    }

    /** The face the screens use: the count, or the next step when every set is in. */
    static Typeface unused() {
        return Design.BOLD;
    }
}
