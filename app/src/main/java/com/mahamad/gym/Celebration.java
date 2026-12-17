package com.mahamad.gym;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.Random;

/**
 * The confetti that plays when a workout is finished: pieces falling over the page in
 * the app's own colours, so it reads as part of the app rather than a sticker on top of
 * it. Nothing else in the app celebrates, and with animations off it is skipped.
 */
public final class Celebration {

    /**
     * The confetti colours, all of them the app's: the one blue it acts with, the light
     * text colour, and the greys its surfaces are built from. There is no gold in the
     * palette, so none is invented here.
     */
    private static final int[] PALETTE = {
            Design.ACTION, Design.TEXT_PRIMARY, Design.TEXT_MUTED, Design.SURFACE_CHIP,
    };

    /** Fixed, so the same workout finishes the same way twice. */
    private static final long SEED = 20261218L;

    /** How many times the confetti has been asked for, for the tests to read. */
    static int playsForTest;

    /**
     * Plays the confetti over {@code activity}, then runs {@code afterwards} — the step
     * that leaves the finished workout. With animations off it runs at once.
     */
    public static void play(final Activity activity, final Runnable afterwards) {
        final ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null || Motion.off(activity)) {
            afterwards.run();
            return;
        }
        final ConfettiView confetti = new ConfettiView(activity);
        root.addView(confetti, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        playsForTest++;
        android.animation.ValueAnimator animator =
                android.animation.ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(Dimens.CELEBRATION_MS);
        animator.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(android.animation.ValueAnimator running) {
                confetti.setProgress((Float) running.getAnimatedValue());
            }
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                root.removeView(confetti);
                afterwards.run();
            }
        });
        animator.start();
    }

    /**
     * Puts the confetti on the page and holds it at {@code progress} without animating,
     * so a test can photograph a frame. Nothing in the app calls this.
     */
    static void showFrameForTest(Activity activity, float progress) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;
        ConfettiView confetti = new ConfettiView(activity);
        root.addView(confetti, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        confetti.setProgress(progress);
    }

    /** One piece of confetti: where it started, how fast it falls and how it spins. */
    private static final class Piece {
        final float startX;
        final float delay;
        final float drift;
        final float spin;
        final float sizePx;
        final int color;

        Piece(float startX, float delay, float drift, float spin, float sizePx, int color) {
            this.startX = startX;
            this.delay = delay;
            this.drift = drift;
            this.spin = spin;
            this.sizePx = sizePx;
            this.color = color;
        }
    }

    /** Draws the pieces for the progress the animator reports. */
    private static final class ConfettiView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Piece[] pieces;
        private float progress;

        ConfettiView(Activity activity) {
            super(activity);
            paint.setStyle(Paint.Style.FILL);
            Random random = new Random(SEED);
            pieces = new Piece[Dimens.CELEBRATION_PIECES];
            float density = activity.getResources().getDisplayMetrics().density;
            for (int i = 0; i < pieces.length; i++) {
                pieces[i] = new Piece(
                        random.nextFloat(),
                        random.nextFloat() * 0.45f,
                        (random.nextFloat() - 0.5f) * 0.35f,
                        random.nextFloat() * 720f - 360f,
                        (Dimens.CELEBRATION_PIECE_MIN + random.nextFloat()
                                * Dimens.CELEBRATION_PIECE_SPREAD) * density,
                        PALETTE[random.nextInt(PALETTE.length)]);
            }
        }

        void setProgress(float value) {
            progress = value;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            float travel = height * 1.2f;
            for (Piece piece : pieces) {
                float life = progress - piece.delay;
                if (life <= 0f) continue;
                float t = Math.min(1f, life / (1f - piece.delay));
                float x = piece.startX * width + piece.drift * width * t;
                float y = -piece.sizePx + travel * t;
                float half = piece.sizePx / 2f;
                paint.setColor(piece.color);
                paint.setAlpha(Math.round(255 * (1f - t * t)));
                canvas.save();
                canvas.rotate(piece.spin * t, x, y);
                canvas.drawRect(x - half, y - half, x + half, y + half, paint);
                canvas.restore();
            }
            paint.setAlpha(255);
        }
    }
}
