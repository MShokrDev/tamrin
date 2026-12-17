package com.mahamad.gym;

import android.graphics.Canvas;
import android.graphics.Rect;

/**
 * Draws an exercise figure, one frame at a time.
 *
 * <p>The screens only know this interface, so the drawing can come from the
 * gif pack today and from a code-drawn figure tomorrow without touching them.
 * Implementations are created per exercise and per pixel size.</p>
 */
public interface ExerciseFigure {

    /** Number of frames in the animation, at least one when the figure loaded. */
    int frameCount();

    /** How long frame {@code frameIndex} is shown, in milliseconds. */
    int frameDurationMs(int frameIndex);

    /** Draws one frame inside {@code bounds}, keeping its aspect ratio. */
    void drawFrame(Canvas canvas, int frameIndex, Rect bounds);
}
