package com.mahamad.gym;

import com.tamrin.anim.android.CanvasExerciseFigure;

/**
 * Picks what draws an exercise: the code-drawn stick figure when he chose that
 * and the exercise has one, the gif pack otherwise. Screens only ever see an
 * {@link ExerciseFigure}, so this is the one place that knows both exist.
 */
final class Figures {

    private Figures() {}

    static ExerciseFigure forExercise(DataStore data, Models.Exercise exercise, int sizePx) {
        if (exercise == null) return null;
        if (usesCodeDrawing(data) && CanvasExerciseFigure.supports(exercise.id)) {
            return new CanvasExerciseFigure(exercise.id, TILE_COLOR);
        }
        ExerciseFigure gif = GifExerciseFigure.create(data, exercise.imageFile, sizePx);
        if (gif != null) return gif;
        // No gif for this exercise: the code drawing fills the tile instead of leaving it empty.
        return CanvasExerciseFigure.supports(exercise.id)
                ? new CanvasExerciseFigure(exercise.id, TILE_COLOR)
                : null;
    }

    static boolean usesCodeDrawing(DataStore data) {
        return Models.Settings.FIGURE_CODE.equals(data.settings().figureMode);
    }

    /**
     * The colour a figure sits on, for both kinds. The code drawing erases crossed
     * limbs by painting halos in this colour, so the tile behind it and the halos
     * are the same card colour: the screen keeps its shape when he switches.
     */
    static final int TILE_COLOR = Design.SURFACE_CARD;
}
