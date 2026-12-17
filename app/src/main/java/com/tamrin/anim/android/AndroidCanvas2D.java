package com.tamrin.anim.android;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

import com.tamrin.anim.Canvas2D;

/**
 * Bridges the pure-Java renderer to {@code android.graphics.Canvas}.
 *
 * <p>The renderer works in a 100 x 100 unit box; {@link #bind} maps that box onto the view's
 * rectangle. One {@link Paint} is reused for every call, and no object is allocated while drawing,
 * so this is safe to call from {@code onDraw}.
 */
public final class AndroidCanvas2D implements Canvas2D {

    /** The app's page colour, used when no other surface colour is given. */
    public static final int BACKGROUND = 0xFF0E1116;

    private static final float UNIT = 100f;

    /**
     * Shrinks the vector figure so it sits at the same apparent size as the gif pack in the same
     * tile. Measured from the app's own screens: the median drawn height of five gifs is 0.88 of
     * the code figure's, so one factor for the whole catalog keeps the two modes looking alike.
     */
    private static final float FIGURE_SCALE = 0.88f;

    private final Paint paint;
    private final int background;
    private final Rect bounds = new Rect();
    private Canvas canvas;
    private float scale;
    private float vx0, vy0, vspan = UNIT;

    public AndroidCanvas2D(Paint paint) {
        this(paint, BACKGROUND);
    }

    /**
     * @param background the colour of the surface the figure is drawn on; the halos and
     *                   {@link #clear()} paint in it, so it must match what sits behind the figure
     */
    public AndroidCanvas2D(Paint paint, int background) {
        this.paint = paint;
        this.background = background;
        this.paint.setAntiAlias(true);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
    }

    /**
     * Narrows the drawn area to a square box in unit space, so one figure can be scaled up to fill
     * the tile. Call before {@link #bind}; the default is the whole 100 x 100 frame.
     */
    void setViewport(float minX, float minY, float maxX, float maxY) {
        float span = Math.max(maxX - minX, maxY - minY);
        if (span <= 0f) return;
        this.vx0 = (minX + maxX) * 0.5f - span * 0.5f;
        this.vy0 = (minY + maxY) * 0.5f - span * 0.5f;
        this.vspan = span;
    }

    /** Points this surface at a canvas and the rectangle the figure must fill. */
    void bind(Canvas canvas, Rect target) {
        this.canvas = canvas;
        this.scale = Math.min(target.width(), target.height()) / vspan * FIGURE_SCALE;
        // Centre the square box inside the target rect so the figure never hugs one corner when
        // the view is not square.
        float side = vspan * scale;
        int left = target.left + Math.round((target.width() - side) / 2f);
        int top = target.top + Math.round((target.height() - side) / 2f);
        this.bounds.set(left, top, Math.round(left + side), Math.round(top + side));
    }

    private float x(float u) { return bounds.left + (u - vx0) * scale; }

    private float y(float u) { return bounds.top + (u - vy0) * scale; }

    private float w(float units) { return Math.max(1f, units * scale); }

    @Override public void line(float x1, float y1, float x2, float y2, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFFFFFFFF);
        paint.setStrokeWidth(w(width));
        canvas.drawLine(x(x1), y(y1), x(x2), y(y2), paint);
    }

    @Override public void circle(float cx, float cy, float radius, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFFFFFFFF);
        paint.setStrokeWidth(w(width));
        canvas.drawCircle(x(cx), y(cy), radius * scale, paint);
    }

    @Override public void dot(float cx, float cy, float radius) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(x(cx), y(cy), radius * scale, paint);
    }

    @Override public void haloLine(float x1, float y1, float x2, float y2, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(background);
        paint.setStrokeWidth(w(width));
        canvas.drawLine(x(x1), y(y1), x(x2), y(y2), paint);
    }

    @Override public void haloDisk(float cx, float cy, float radius) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(background);
        canvas.drawCircle(x(cx), y(cy), radius * scale, paint);
    }

    @Override public void clear() {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(background);
        canvas.drawRect(bounds, paint);
    }
}
