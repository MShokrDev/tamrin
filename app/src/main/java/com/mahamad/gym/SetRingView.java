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

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ringBounds = new RectF();
    private final android.widget.TextView centre;

    private final float countSizePx;
    private final float wordSizePx;

    private int done;
    private int total;
    private String centreLabel = "";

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
     * The count: sets done of the sets in total, written as «٠/٤» so a single zero is
     * never mistaken for a dot, and large enough to read at a glance.
     */
    public void showCount(int doneSets, int totalSets) {
        done = Math.max(0, doneSets);
        total = Math.max(1, totalSets);
        centreLabel = ArabicText.digits(done) + "/" + ArabicText.digits(total);
        centre.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, countSizePx);
        centre.setText(centreLabel);
        invalidate();
    }

    /** The step the full ring offers: the next exercise, or إنهاء on the last one. */
    public void showStep(int doneSets, int totalSets, CharSequence label) {
        done = Math.max(0, doneSets);
        total = Math.max(1, totalSets);
        centreLabel = label == null ? "" : label.toString();
        centre.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, wordSizePx);
        centre.setText(centreLabel);
        invalidate();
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
            ringPaint.setColor(segment < done ? Design.ACTION : Design.SURFACE_CHIP);
            canvas.drawArc(ringBounds, START_ANGLE + segment * sweep,
                    sweep - SEGMENT_GAP_DEGREES, false, ringPaint);
        }
    }

    /** The face the screens use: the count, or the next step when every set is in. */
    static Typeface unused() {
        return Design.BOLD;
    }
}
