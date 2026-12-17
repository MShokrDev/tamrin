package com.mahamad.gym;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/** A still picture drawn as a figure: one frame, no animation. */
final class BitmapFigure implements ExerciseFigure {

    private static final int ONE_FRAME = 1;
    private static final int FOREVER = 0;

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

    @Override public void drawFrame(Canvas canvas, int frameIndex, Rect bounds) {
        if (bitmap == null) return;
        Rect target = fitted(bounds, bitmap.getWidth(), bitmap.getHeight());
        canvas.drawBitmap(bitmap, null, target, paint);
    }

    /** The picture inside the bounds, keeping its shape and centred. */
    private static Rect fitted(Rect bounds, int width, int height) {
        if (width <= 0 || height <= 0) return bounds;
        float scale = Math.min(bounds.width() / (float) width, bounds.height() / (float) height);
        int drawnWidth = Math.round(width * scale);
        int drawnHeight = Math.round(height * scale);
        int left = bounds.left + (bounds.width() - drawnWidth) / 2;
        int top = bounds.top + (bounds.height() - drawnHeight) / 2;
        return new Rect(left, top, left + drawnWidth, top + drawnHeight);
    }
}
