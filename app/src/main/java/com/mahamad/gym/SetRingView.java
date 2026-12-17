package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

/**
 * The set counter as a ring: one segment per set, filled as he records them, with the
 * count in the middle. When every set is in the ring is full and the page moves on by
 * itself after a beat; the middle stays the count, so no word ever covers the number.
 */
public final class SetRingView extends FrameLayout {

    private static final float START_ANGLE = -90f;
    /** The unit is a label, not a second number: about a third of the count's size. */
    private static final float UNIT_SIZE_RATIO = 0.34f;

    /** The ripple spreads to the far corner of the ring, fading as it goes. */
    private static final long RIPPLE_MS = 320L;
    private static final int RIPPLE_ALPHA = 40;
    /** The count lands slightly large and settles, so a new number is felt as well as read. */
    private static final float COUNT_POP_SCALE = 1.14f;
    private static final long COUNT_POP_MS = 160L;
    /** The gap between the two pulses that say a set is in. */
    private static final int PULSE_GAP_MS = 90;
    /** The last set: two pulses, a pause, then two more, so it reads longer than the rest. */
    private static final int[] LAST_SET_PATTERN_MS = {0, 90, 300, 390};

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
    /** The unit under the count: «مجموعة» or «مجموعات», so the number reads as a count. */
    private final android.widget.TextView unit;

    private final float countSizePx;
    private final float unitSizePx;

    private Runnable pendingStep;

    /** The ripple the finger starts, drawn from the point it touched. */
    private final Paint ripplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float rippleX;
    private float rippleY;
    /** 0 at the touch, 1 when the ripple has grown to the ring and faded out. */
    private float rippleProgress = 1f;
    private boolean rippleRunning;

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
        unitSizePx = Math.round(labelSizePx * UNIT_SIZE_RATIO);

        centre = new android.widget.TextView(context);
        centre.setGravity(Gravity.CENTER);
        centre.setTextColor(Design.TEXT_PRIMARY);
        centre.setTypeface(Design.MEDIUM);
        centre.setTextDirection(View.TEXT_DIRECTION_RTL);
        centre.setIncludeFontPadding(false);
        centre.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, countSizePx);

        unit = new android.widget.TextView(context);
        unit.setGravity(Gravity.CENTER);
        unit.setTextColor(Design.TEXT_MUTED);
        unit.setTypeface(Design.REGULAR);
        unit.setTextDirection(View.TEXT_DIRECTION_RTL);
        unit.setIncludeFontPadding(false);
        unit.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, unitSizePx);

        // The number and its unit as one block, centred in the ring both ways.
        android.widget.LinearLayout middle = new android.widget.LinearLayout(context);
        middle.setOrientation(android.widget.LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER);
        middle.addView(centre, new android.widget.LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        middle.addView(unit, new android.widget.LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(middle, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT));
        setLayoutParams(new android.widget.LinearLayout.LayoutParams(sizePx, sizePx));
        ripplePaint.setStyle(Paint.Style.FILL);
        ripplePaint.setColor(Design.TEXT_PRIMARY);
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
        unit.setText(done == 0 ? "" : setUnit(getContext(), done));
        fillFrom(fromSets);
        if (fromSets >= 0 && fromSets != done) popCount();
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

    /** «مجموعة» for one, «مجموعتين» for two, «مجموعات» for the rest. */
    private static String setUnit(android.content.Context context, int sets) {
        int string = sets == 1 ? R.string.set_unit_one
                : sets == 2 ? R.string.set_unit_two : R.string.set_unit_many;
        return context.getString(string);
    }

    /** True while the ripple the finger started is still spreading, for the tests. */
    boolean rippleRunningForTest() {
        return rippleRunning;
    }

    float rippleXForTest() {
        return rippleX;
    }

    float rippleYForTest() {
        return rippleY;
    }

    /** How many pulses the last-set pattern is made of, for the tests. */
    int lastSetPulseCountForTest() {
        return LAST_SET_PATTERN_MS.length;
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

    /**
     * The ring answers the finger where it landed: a ripple from the touch point and a
     * short vibration, both before the screen changes. Called for every touch on the
     * ring, so a tap he aborts still feels handled.
     */
    private void touchDown(float x, float y) {
        performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
        if (Motion.off(getContext())) return;
        rippleX = x;
        rippleY = y;
        rippleRunning = true;
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(RIPPLE_MS);
        animator.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(android.animation.ValueAnimator running) {
                rippleProgress = (Float) running.getAnimatedValue();
                if (rippleProgress >= 1f) rippleRunning = false;
                invalidate();
            }
        });
        animator.start();
    }

    @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
            touchDown(event.getX(), event.getY());
        }
        return super.dispatchTouchEvent(event);
    }

    /**
     * Two quick pulses: a set is in. Posted rather than chained, because the platform
     * plays each haptic on its own.
     */
    public void hapticSetDone() {
        performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM);
        postDelayed(new Runnable() {
            @Override public void run() {
                performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM);
            }
        }, PULSE_GAP_MS);
    }

    /**
     * A longer broken pattern: the last set is in, so the ring is about to move on by
     * itself and the finger should know before the screen changes under it.
     */
    public void hapticLastSet() {
        for (int delay : LAST_SET_PATTERN_MS) {
            postDelayed(new Runnable() {
                @Override public void run() {
                    performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM);
                }
            }, delay);
        }
    }

    /** Grows the count in the middle once, for the count that just arrived. */
    private void popCount() {
        if (Motion.off(getContext())) return;
        centre.setScaleX(COUNT_POP_SCALE);
        centre.setScaleY(COUNT_POP_SCALE);
        centre.animate().scaleX(1f).scaleY(1f).setDuration(COUNT_POP_MS).start();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (rippleRunning) drawRipple(canvas);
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

    /** A soft disc from the touch point, spreading to the ring and fading as it goes. */
    private void drawRipple(Canvas canvas) {
        float radius = (float) Math.hypot(getWidth(), getHeight()) / 2f * rippleProgress;
        if (radius <= 0f) return;
        ripplePaint.setAlpha(Math.round(RIPPLE_ALPHA * (1f - rippleProgress)));
        canvas.drawCircle(rippleX, rippleY, radius, ripplePaint);
        ripplePaint.setAlpha(255);
    }

}
