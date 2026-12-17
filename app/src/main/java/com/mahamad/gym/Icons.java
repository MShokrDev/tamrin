package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Line-art icons drawn as paths, so they stay crisp at any density. */
public final class Icons {

    private static final float CHEVRON_ARM = 0.45f;
    private static final float BAR_HEIGHTS[] = {0.42f, 0.66f, 0.52f};
    private static final float BAR_SPACING = 0.22f;
    private static final float CLOCK_RADIUS = 0.44f;
    private static final float CLOCK_HAND = 0.55f;
    private static final float CLOCK_HAND_SIDE = 0.42f;

    private Icons() {}

    public static Paint strokePaint(Context context, float widthDp, int color) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Design.dp(context, widthDp));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
        return paint;
    }

    /** A left-pointing chevron, the "next" affordance in right-to-left lists. */
    public static void chevronLeft(Canvas canvas, float centerX, float centerY, float size,
                                   float strokeWidthDp, int color, Context context) {
        Paint paint = strokePaint(context, strokeWidthDp, color);
        float half = size / 2f;
        Path path = new Path();
        path.moveTo(centerX + half * CHEVRON_ARM, centerY - half);
        path.lineTo(centerX - half * CHEVRON_ARM, centerY);
        path.lineTo(centerX + half * CHEVRON_ARM, centerY + half);
        canvas.drawPath(path, paint);
    }

    /** The same chevron mirrored: the way back on a right-to-left page. */
    public static void chevronRight(Canvas canvas, float centerX, float centerY, float size,
                                    float strokeWidthDp, int color, Context context) {
        canvas.save();
        canvas.scale(-1f, 1f, centerX, centerY);
        chevronLeft(canvas, centerX, centerY, size, strokeWidthDp, color, context);
        canvas.restore();
    }

    /** A calendar page: the plans tab. */
    public static void calendar(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        RectF page = new RectF(bounds.left + width * 0.08f, bounds.top + height * 0.16f,
                bounds.right - width * 0.08f, bounds.bottom - height * 0.06f);
        canvas.drawRoundRect(page, width * 0.14f, width * 0.14f, paint);
        canvas.drawLine(page.left, page.top + height * 0.26f, page.right,
                page.top + height * 0.26f, paint);
        canvas.drawLine(page.left + width * 0.26f, bounds.top + height * 0.06f,
                page.left + width * 0.26f, page.top + height * 0.12f, paint);
        canvas.drawLine(page.right - width * 0.26f, bounds.top + height * 0.06f,
                page.right - width * 0.26f, page.top + height * 0.12f, paint);
    }

    /** A dumbbell: the exercise catalogue. */
    public static void dumbbell(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        float middle = bounds.centerY();
        float barLeft = bounds.left + width * 0.24f;
        float barRight = bounds.right - width * 0.24f;
        canvas.drawLine(barLeft, middle, barRight, middle, paint);
        // Two plates each side, the outer one taller than the inner one.
        canvas.drawLine(bounds.left + width * 0.18f, middle - height * 0.22f,
                bounds.left + width * 0.18f, middle + height * 0.22f, paint);
        canvas.drawLine(bounds.left + width * 0.07f, middle - height * 0.13f,
                bounds.left + width * 0.07f, middle + height * 0.13f, paint);
        canvas.drawLine(bounds.right - width * 0.18f, middle - height * 0.22f,
                bounds.right - width * 0.18f, middle + height * 0.22f, paint);
        canvas.drawLine(bounds.right - width * 0.07f, middle - height * 0.13f,
                bounds.right - width * 0.07f, middle + height * 0.13f, paint);
    }

    /** Three sliders: the settings page. */
    public static void sliders(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        float[] rows = {bounds.top + height * 0.24f, bounds.centerY(),
                bounds.bottom - height * 0.24f};
        float[] knobs = {bounds.left + width * 0.66f, bounds.left + width * 0.34f,
                bounds.left + width * 0.58f};
        for (int i = 0; i < rows.length; i++) {
            canvas.drawLine(bounds.left + width * 0.08f, rows[i], bounds.right - width * 0.08f,
                    rows[i], paint);
            canvas.drawCircle(knobs[i], rows[i], width * 0.11f, paint);
        }
    }

}
