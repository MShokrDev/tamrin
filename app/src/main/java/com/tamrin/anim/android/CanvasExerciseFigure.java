package com.tamrin.anim.android;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

import com.mahamad.gym.ExerciseFigure;
import com.tamrin.anim.ExerciseAnimation;
import com.tamrin.anim.ExerciseAnimations;
import com.tamrin.anim.StickFigure;
import com.tamrin.anim.Viewport;

/**
 * The code-drawn figure behind the app's {@code ExerciseFigure}: same shape as the GIF one, so the
 * player does not care which kind it is holding.
 *
 * <p>The app's {@code ExerciseFigure} is imported from {@code com.mahamad.gym}, and the frame
 * duration takes the frame index to match it.
 *
 * <p>Frames are a fixed 25 fps; the count comes from the animation's own cycle, so a slower
 * movement simply has more frames and the app's existing frame timer drives it unchanged.
 */
public final class CanvasExerciseFigure implements ExerciseFigure {

    /** Frame duration handed to the app's player. */
    public static final int FRAME_MS = 40;

    private final ExerciseAnimation animation;
    private final AndroidCanvas2D surface;
    private final Paint paint;
    private final int frameCount;

    /**
     * @param surfaceColor the colour behind the figure; the renderer's halos paint in it, so the
     *                     tile behind the drawing and the halos must be the same colour
     */
    public CanvasExerciseFigure(String exerciseId, int surfaceColor) {
        ExerciseAnimation a = ExerciseAnimations.get(exerciseId);
        if (a == null) throw new IllegalArgumentException("no code animation for " + exerciseId);
        this.animation = a;
        this.paint = new Paint();
        this.surface = new AndroidCanvas2D(paint, surfaceColor);
        int frames = Math.round(a.cycleSeconds * 1000f / FRAME_MS);
        this.frameCount = Math.max(2, frames);
    }

    /** True when this exercise has a code-drawn animation; use it to fall back to the GIF. */
    public static boolean supports(String exerciseId) {
        return ExerciseAnimations.get(exerciseId) != null;
    }

    @Override public int frameCount() {
        return frameCount;
    }

    @Override public int frameDurationMs(int frameIndex) {
        return FRAME_MS;
    }

    @Override public void drawFrame(Canvas canvas, int frame, Rect bounds) {
        int f = ((frame % frameCount) + frameCount) % frameCount;
        float seconds = f * FRAME_MS / 1000f;
        int save = canvas.save();
        canvas.clipRect(bounds);
        float[] box = Viewport.figureBox(animation.id);
        if (box != null) surface.setViewport(box[0], box[1], box[2], box[3]);
        surface.bind(canvas, bounds);
        StickFigure.draw(surface, animation.poseAt(seconds), animation.behind, animation.front);
        canvas.restoreToCount(save);
    }
}
