package com.mahamad.gym;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * Shows an {@link ExerciseFigure} and steps through its frames while the view is
 * on screen. The drawing plays once and stops on its last frame, at half the
 * figure's own speed: a loop that never ends pulls the eye, and he asked for it
 * to settle. {@link #restart()} plays it again. The animation stops when the view
 * leaves the window, so a scrolled-away row costs nothing.
 */
public final class AnimatedArtView extends ImageView {

    /** How much slower than the figure's own timing this view plays. */
    private static final int SPEED_DIVISOR = 2;

    /** How big the quiet word in an empty tile is. */
    private static final float MISSING_MARKER_SIZE_SP = 12f;

    private ExerciseFigure figure;
    private CharSequence markerText;
    private int frameIndex;
    private boolean ticking;
    private boolean finished;

    private final Runnable advance = new Runnable() {
        @Override public void run() {
            if (figure == null || figure.frameCount() < 2) return;
            if (frameIndex + 1 >= figure.frameCount()) {
                frameIndex = figure.frameCount() - 1;
                finished = true;
                ticking = false;
                invalidate();
                return;
            }
            frameIndex++;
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
        this.finished = false;
        invalidate();
        if (figure != null && isAttachedToWindow()) start();
    }

    /** Plays the drawing again from its first frame. */
    public void restart() {
        if (figure == null || figure.frameCount() < 2) return;
        stop();
        frameIndex = 0;
        finished = false;
        invalidate();
        if (isAttachedToWindow()) start();
    }

    /** True when the drawing has reached its last frame and stopped. */
    public boolean isFinished() {
        return finished;
    }

    /** True when there is more than one frame to play, so a replay control makes sense. */
    /** True when this tile has a picture to draw, for the tests to read. */
    boolean hasFigure() {
        return figure != null;
    }

    /** True when the tile is showing the quiet "nothing in this type" marker. */
    boolean hasMarker() {
        return markerText != null && markerText.length() > 0;
    }

    public boolean canPlay() {
        return figure != null && figure.frameCount() > 1;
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
        int delay = figure == null ? 0 : figure.frameDurationMs(frameIndex) * SPEED_DIVISOR;
        postDelayed(advance, Math.max(1, delay));
    }

    /** The quiet word in an empty tile: this exercise has no picture in this style. */
    private void drawMissingMarker(Canvas canvas) {
        CharSequence marker = markerText;
        if (marker == null || marker.length() == 0) return;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Design.TEXT_MUTED);
        paint.setTextSize(Design.dp(getContext(), MISSING_MARKER_SIZE_SP));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Design.REGULAR);
        float centreY = getHeight() / 2f - (paint.descent() + paint.ascent()) / 2f;
        canvas.drawText(marker.toString(), getWidth() / 2f, centreY, paint);
    }

    /** What an empty tile says, or null for nothing. */
    void setMarker(CharSequence text) {
        markerText = text;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (figure == null) {
            super.onDraw(canvas);
            drawMissingMarker(canvas);
            return;
        }
        Rect bounds = new Rect(getPaddingLeft(), getPaddingTop(),
                getWidth() - getPaddingRight(), getHeight() - getPaddingBottom());
        figure.drawFrame(canvas, frameIndex, bounds);
    }
}
