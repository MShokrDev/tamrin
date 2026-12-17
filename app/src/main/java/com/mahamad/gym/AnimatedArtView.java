package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * Shows an {@link ExerciseFigure} and steps through its frames while the view is
 * on screen. The animation stops when the view leaves the window, so a
 * scrolled-away row costs nothing.
 */
public final class AnimatedArtView extends ImageView {

    private ExerciseFigure figure;
    private int frameIndex;
    private boolean ticking;

    private final Runnable advance = new Runnable() {
        @Override public void run() {
            if (figure == null || figure.frameCount() < 2) return;
            frameIndex = (frameIndex + 1) % figure.frameCount();
            invalidate();
            schedule();
        }
    };

    public AnimatedArtView(Context context) {
        super(context);
    }

    public AnimatedArtView(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    /** Sets the figure to draw; null clears the view. */
    public void setFigure(ExerciseFigure figure) {
        stop();
        this.figure = figure;
        this.frameIndex = 0;
        invalidate();
        if (figure != null && isAttachedToWindow()) start();
    }

    /** Exposed so a test can step the loop without waiting on real time. */
    void showNextFrame() {
        advance.run();
    }

    /** The figure on screen, so a test can tell the gif from the code drawing. */
    ExerciseFigure figure() {
        return figure;
    }

    int currentFrameIndex() {
        return frameIndex;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        start();
    }

    @Override protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    private void start() {
        if (figure == null || figure.frameCount() < 2) return;
        ticking = true;
        schedule();
    }

    private void stop() {
        ticking = false;
        removeCallbacks(advance);
    }

    private void schedule() {
        if (!ticking) return;
        int delay = figure == null ? 0 : figure.frameDurationMs(frameIndex);
        postDelayed(advance, Math.max(1, delay));
    }

    @Override protected void onDraw(Canvas canvas) {
        if (figure == null) {
            super.onDraw(canvas);
            return;
        }
        Rect bounds = new Rect(getPaddingLeft(), getPaddingTop(),
                getWidth() - getPaddingRight(), getHeight() - getPaddingBottom());
        figure.drawFrame(canvas, frameIndex, bounds);
    }
}
