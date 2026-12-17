package com.mahamad.gym;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/** A still picture drawn as a figure: one frame, no animation. */
final class BitmapFigure implements ExerciseFigure {

    private static final int ONE_FRAME = 1;
    private static final int FOREVER = 0;

    /** The margin the picture keeps from the tile's edge, as a share of its side. */
    private static final float MARGIN_RATIO = 0.04f;
    /** The tile's corners, as a share of its side: the picture is cut to the same shape. */
    private static final float CORNER_RATIO = 0.18f;

    private final Bitmap bitmap;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    BitmapFigure(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    @Override public int frameCount() {
        return ONE_FRAME;
    }

    @Override public int frameDurationMs(int frameIndex) {
        return FOREVER;
    }

    /**
     * The picture fills the tile, a small margin in from its edges, with the tile's
     * own rounded corners: it reads as the tile rather than a picture inside one.
     */
    @Override public void drawFrame(Canvas canvas, int frameIndex, Rect bounds) {
        if (bitmap == null || bounds.width() <= 0 || bounds.height() <= 0) return;
        int margin = Math.round(bounds.width() * MARGIN_RATIO);
        Rect inner = new Rect(bounds.left + margin, bounds.top + margin,
                bounds.right - margin, bounds.bottom - margin);
        Rect target = covered(inner, bitmap.getWidth(), bitmap.getHeight());
        float radius = Math.min(inner.width(), inner.height()) * CORNER_RATIO;
        canvas.save();
        android.graphics.Path clip = new android.graphics.Path();
        clip.addRoundRect(new android.graphics.RectF(target), radius, radius,
                android.graphics.Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.drawBitmap(bitmap, null, target, paint);
        canvas.restore();
    }

    /** The picture stretched to cover the bounds, centred: no empty band at the edges. */
    private static Rect covered(Rect bounds, int width, int height) {
        if (width <= 0 || height <= 0) return bounds;
        float scale = Math.max(bounds.width() / (float) width, bounds.height() / (float) height);
        int drawnWidth = Math.round(width * scale);
        int drawnHeight = Math.round(height * scale);
        int left = bounds.left + (bounds.width() - drawnWidth) / 2;
        int top = bounds.top + (bounds.height() - drawnHeight) / 2;
        return new Rect(left, top, left + drawnWidth, top + drawnHeight);
    }
}
