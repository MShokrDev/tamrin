package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Line-art icons drawn as paths, so they stay crisp at any density. */
public final class Icons {

    private static final float CHEVRON_ARM = 0.45f;
    private static final float HOME_ROOF_DROP = 0.42f;
    private static final float HOME_SIDE_INSET = 0.22f;
    private static final float BAR_HEIGHTS[] = {0.42f, 0.66f, 0.52f};
    private static final float BAR_SPACING = 0.22f;
    private static final float CLOCK_RADIUS = 0.44f;
    private static final float CLOCK_HAND = 0.55f;
    private static final float CLOCK_HAND_SIDE = 0.42f;
    private static final float PERSON_HEAD_RADIUS = 0.19f;
    private static final float PERSON_HEAD_CENTER = 0.28f;
    private static final float SHOULDER_ARC_START = 200f;
    private static final float SHOULDER_ARC_SWEEP = 140f;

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

    public static void home(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        float roofTop = bounds.top + height * 0.08f;
        Path roof = new Path();
        roof.moveTo(bounds.left + width * 0.12f, roofTop + height * HOME_ROOF_DROP);
        roof.lineTo(bounds.centerX(), roofTop);
        roof.lineTo(bounds.right - width * 0.12f, roofTop + height * HOME_ROOF_DROP);
        canvas.drawPath(roof, paint);

        Path body = new Path();
        body.moveTo(bounds.left + width * HOME_SIDE_INSET, roofTop + height * 0.36f);
        body.lineTo(bounds.left + width * HOME_SIDE_INSET, bounds.bottom - height * 0.06f);
        body.lineTo(bounds.right - width * HOME_SIDE_INSET, bounds.bottom - height * 0.06f);
        body.lineTo(bounds.right - width * HOME_SIDE_INSET, roofTop + height * 0.36f);
        canvas.drawPath(body, paint);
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

    public static void person(Canvas canvas, RectF bounds, Paint paint) {
        float width = bounds.width();
        float height = bounds.height();
        canvas.drawCircle(bounds.centerX(), bounds.top + height * PERSON_HEAD_CENTER,
                width * PERSON_HEAD_RADIUS, paint);
        RectF shoulders = new RectF(bounds.left + width * 0.18f, bounds.top + height * 0.52f,
                bounds.right - width * 0.18f, bounds.top + height * 1.12f);
        canvas.drawArc(shoulders, SHOULDER_ARC_START, SHOULDER_ARC_SWEEP, false, paint);
    }
}
