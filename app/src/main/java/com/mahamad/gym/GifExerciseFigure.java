package com.mahamad.gym;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.Log;
import android.util.LruCache;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * The gif implementation of {@link ExerciseFigure}: reads the pack's gif, keys
 * its flat background out so the art sits on any card colour, and sizes the
 * frames for the box they are drawn in.
 */
public final class GifExerciseFigure implements ExerciseFigure {

    private static final String TAG = "GymFigure";
    private static final Paint BITMAP_PAINT = new Paint(Paint.FILTER_BITMAP_FLAG);

    /** Background colour baked into every gif in the pack. */
    private static final int GIF_BACKGROUND_RED = 14;
    private static final int GIF_BACKGROUND_GREEN = 17;
    private static final int GIF_BACKGROUND_BLUE = 22;
    private static final float MIN_VISIBLE_ALPHA = 0.04f;
    private static final int FULL_ALPHA = 255;

    private static final int CACHE_BYTES = 12 * 1024 * 1024;

    private static final LruCache<String, GifExerciseFigure> CACHE =
            new LruCache<String, GifExerciseFigure>(CACHE_BYTES) {
                @Override protected int sizeOf(String key, GifExerciseFigure figure) {
                    int bytes = 0;
                    for (Bitmap frame : figure.frames) bytes += frame.getByteCount();
                    return Math.max(bytes, 1);
                }
            };

    private final Bitmap[] frames;
    private final int[] durationsMs;

    private GifExerciseFigure(Bitmap[] frames, int[] durationsMs) {
        this.frames = frames;
        this.durationsMs = durationsMs;
    }

    /**
     * Builds the figure for one exercise, or null when the gif cannot be read.
     *
     * @param targetPx the pixel box the art is drawn in; small boxes are rebuilt
     *                 by block-max so thin strokes survive the downscale
     */
    public static GifExerciseFigure create(DataStore data, String imageFile, int targetPx) {
        if (imageFile == null || imageFile.isEmpty()) return null;
        String cacheKey = imageFile + "@" + targetPx;
        GifExerciseFigure cached = CACHE.get(cacheKey);
        if (cached != null) return cached;

        GifAnimation animation = GifAnimation.decode(readBytes(data, imageFile));
        if (animation == null) {
            Log.w(TAG, "could not read " + imageFile);
            return null;
        }
        Bitmap[] frames = new Bitmap[animation.frames.length];
        for (int i = 0; i < frames.length; i++) {
            frames[i] = scaleForLineArt(keyOutBackground(animation.frames[i]), targetPx);
        }
        GifExerciseFigure figure = new GifExerciseFigure(frames, animation.frameDurationsMs);
        CACHE.put(cacheKey, figure);
        return figure;
    }

    @Override public int frameCount() {
        return frames.length;
    }

    @Override public int frameDurationMs(int frameIndex) {
        if (durationsMs == null || durationsMs.length == 0) return 0;
        return durationsMs[Math.floorMod(frameIndex, durationsMs.length)];
    }

    @Override public void drawFrame(Canvas canvas, int frameIndex, Rect bounds) {
        if (frames.length == 0) return;
        Bitmap frame = frames[Math.floorMod(frameIndex, frames.length)];
        float scale = Math.min(bounds.width() / (float) frame.getWidth(),
                bounds.height() / (float) frame.getHeight());
        int width = Math.round(frame.getWidth() * scale);
        int height = Math.round(frame.getHeight() * scale);
        int left = bounds.left + (bounds.width() - width) / 2;
        int top = bounds.top + (bounds.height() - height) / 2;
        canvas.drawBitmap(frame, null, new Rect(left, top, left + width, top + height), BITMAP_PAINT);
    }

    private static byte[] readBytes(DataStore data, String imageFile) {
        InputStream in = data.openImage(imageFile);
        if (in == null) return null;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            return out.toByteArray();
        } catch (IOException e) {
            Log.w(TAG, "could not read " + imageFile, e);
            return null;
        } finally {
            try {
                in.close();
            } catch (IOException ignored) {
                // Nothing useful to do when closing a read-only stream fails.
            }
        }
    }

    /** Turns the gif's flat background into transparency, keeping the line art. */
    static Bitmap keyOutBackground(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int[] pixels = new int[width * height];
        source.getPixels(pixels, 0, width, 0, 0, width, height);

        int backgroundMax = Math.max(GIF_BACKGROUND_RED,
                Math.max(GIF_BACKGROUND_GREEN, GIF_BACKGROUND_BLUE));
        float span = FULL_ALPHA - backgroundMax;

        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int brightest = Math.max((pixel >> 16) & 0xFF,
                    Math.max((pixel >> 8) & 0xFF, pixel & 0xFF));
            float alpha = (brightest - backgroundMax) / span;
            if (alpha <= MIN_VISIBLE_ALPHA) {
                pixels[i] = 0;
            } else {
                int alphaByte = (int) (Math.min(alpha, 1f) * FULL_ALPHA);
                pixels[i] = (alphaByte << 24) | Design.ART_TINT;
            }
        }

        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        result.setPixels(pixels, 0, width, 0, 0, width, height);
        if (result != source) source.recycle();
        return result;
    }

    /**
     * Shrinks by taking the brightest pixel of each block. Smooth downscaling
     * erases one-pixel strokes, which is exactly what this line art is made of.
     */
    static Bitmap scaleForLineArt(Bitmap source, int targetPx) {
        int sourceWidth = source.getWidth();
        if (targetPx <= 0 || targetPx >= sourceWidth) return source;

        int sourceHeight = source.getHeight();
        int[] sourcePixels = new int[sourceWidth * sourceHeight];
        source.getPixels(sourcePixels, 0, sourceWidth, 0, 0, sourceWidth, sourceHeight);

        int[] targetPixels = new int[targetPx * targetPx];
        for (int y = 0; y < targetPx; y++) {
            int fromY = y * sourceHeight / targetPx;
            int toY = Math.max(fromY + 1, (y + 1) * sourceHeight / targetPx);
            for (int x = 0; x < targetPx; x++) {
                int fromX = x * sourceWidth / targetPx;
                int toX = Math.max(fromX + 1, (x + 1) * sourceWidth / targetPx);
                int brightestAlpha = 0;
                for (int sy = fromY; sy < toY; sy++) {
                    int rowStart = sy * sourceWidth;
                    for (int sx = fromX; sx < toX; sx++) {
                        int alpha = sourcePixels[rowStart + sx] >>> 24;
                        if (alpha > brightestAlpha) brightestAlpha = alpha;
                    }
                }
                targetPixels[y * targetPx + x] = (brightestAlpha << 24) | Design.ART_TINT;
            }
        }

        Bitmap scaled = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888);
        scaled.setPixels(targetPixels, 0, targetPx, 0, 0, targetPx, targetPx);
        source.recycle();
        return scaled;
    }
}
