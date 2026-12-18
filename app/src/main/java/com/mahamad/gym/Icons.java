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

    /** A plus: the floating way into a new plan. */
    public static void plus(Canvas canvas, float centerX, float centerY, float arm, Paint paint) {
        canvas.drawLine(centerX - arm, centerY, centerX + arm, centerY, paint);
        canvas.drawLine(centerX, centerY - arm, centerX, centerY + arm, paint);
    }

    /** A close mark: leaving the page without changing anything. */
    public static void cross(Canvas canvas, float centerX, float centerY, float size, Paint paint) {
        float half = size / 2f;
        canvas.drawLine(centerX - half, centerY - half, centerX + half, centerY + half, paint);
        canvas.drawLine(centerX + half, centerY - half, centerX - half, centerY + half, paint);
    }

    /** A pencil: the way into editing what the page is showing. */
    public static void pencil(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        float left = bounds.left;
        float top = bounds.top;
        Path body = new Path();
        body.moveTo(left + width * 0.16f, top + height * 0.84f);   // the point
        body.lineTo(left + width * 0.26f, top + height * 0.54f);   // up one side
        body.lineTo(left + width * 0.60f, top + height * 0.16f);   // to the eraser end
        body.lineTo(left + width * 0.84f, top + height * 0.40f);   // across the end
        body.lineTo(left + width * 0.50f, top + height * 0.74f);   // down the other side
        body.close();
        canvas.drawPath(body, paint);
        // The band near the end, where the pencil is held.
        canvas.drawLine(left + width * 0.52f, top + height * 0.24f,
                left + width * 0.76f, top + height * 0.48f, paint);
    }

    /** A magnifier: the search this field is for. */
    public static void magnifier(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        float radius = Math.min(width, height) * 0.34f;
        float centerX = bounds.left + width * 0.42f;
        float centerY = bounds.top + height * 0.42f;
        canvas.drawCircle(centerX, centerY, radius, paint);
        float reach = radius * 0.72f;
        canvas.drawLine(centerX + reach, centerY + reach,
                bounds.right - width * 0.04f, bounds.bottom - height * 0.04f, paint);
    }

    /** A bin: the action that takes a plan away. */
    public static void trash(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        float left = bounds.left;
        float top = bounds.top;
        // The lid, its handle, and the body under them.
        canvas.drawLine(left + width * 0.16f, top + height * 0.28f,
                left + width * 0.84f, top + height * 0.28f, paint);
        Path handle = new Path();
        handle.moveTo(left + width * 0.36f, top + height * 0.28f);
        handle.lineTo(left + width * 0.36f, top + height * 0.16f);
        handle.lineTo(left + width * 0.64f, top + height * 0.16f);
        handle.lineTo(left + width * 0.64f, top + height * 0.28f);
        canvas.drawPath(handle, paint);
        Path body = new Path();
        body.moveTo(left + width * 0.24f, top + height * 0.36f);
        body.lineTo(left + width * 0.30f, top + height * 0.84f);
        body.lineTo(left + width * 0.70f, top + height * 0.84f);
        body.lineTo(left + width * 0.76f, top + height * 0.36f);
        canvas.drawPath(body, paint);
        canvas.drawLine(left + width * 0.42f, top + height * 0.46f,
                left + width * 0.44f, top + height * 0.74f, paint);
        canvas.drawLine(left + width * 0.58f, top + height * 0.46f,
                left + width * 0.56f, top + height * 0.74f, paint);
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
