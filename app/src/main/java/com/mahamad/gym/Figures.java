package com.mahamad.gym;

import com.tamrin.anim.android.CanvasExerciseFigure;

/**
 * Picks what draws an exercise: exactly the visual type he chose.
 *
 * <p>There is no falling back to another type. If the chosen type has no asset for
 * this exercise, the answer is null and the tile says so quietly; showing him a
 * different kind of picture would be a substitute he did not ask for.</p>
 */
final class Figures {

    private Figures() {}

    static ExerciseFigure forExercise(DataStore data, Models.Exercise exercise, int sizePx) {
        if (exercise == null) return null;
        if (usesRepDb(data)) {
            android.graphics.Bitmap picture = RepDbFigure.picture(data.context(), exercise.id);
            return picture == null
                    ? null
                    : new BitmapFigure(picture, Design.dp(data.context(), REPDB_INSET_DP));
        }
        if (usesCodeDrawing(data)) {
            return CanvasExerciseFigure.supports(exercise.id)
                    ? new CanvasExerciseFigure(exercise.id, TILE_COLOR)
                    : null;
        }
        return GifExerciseFigure.create(data, exercise.imageFile, sizePx);
    }

    /** How far a RepDB picture stops short of its tile's edge: three pixels, no more. */
        /**
     * The picture sits at the tile's own padding and nowhere else: the tile decides how
     * far a picture stops short of its edge, so a picture is never inset twice.
     */
    private static final int REPDB_INSET_DP = 0;

    /** Whether the type he chose has an asset for this exercise. */
    static boolean hasAsset(DataStore data, Models.Exercise exercise) {
        return forExercise(data, exercise, 0) != null;
    }

    static boolean usesCodeDrawing(DataStore data) {
        return Models.Settings.FIGURE_CODE.equals(data.settings().figureMode);
    }

    static boolean usesRepDb(DataStore data) {
        return Models.Settings.FIGURE_REPDB.equals(data.settings().figureMode);
    }

    /**
     * The colour a figure sits on, for both kinds. The code drawing erases crossed
     * limbs by painting halos in this colour, so the tile behind it and the halos
     * are the same card colour: the screen keeps its shape when he switches.
     */
    static final int TILE_COLOR = Design.SURFACE_CARD;
}
