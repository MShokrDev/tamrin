package com.mahamad.gym;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * The exercise library from exercises.json, muscle by muscle: every muscle, the
 * parts it is made of, and under each part the exercises that train it.
 *
 * <p>The lists are choices, not a checklist: one exercise per part is what a
 * session uses, which is what the note under the title says.</p>
 */
public final class ExercisesScreen {

    private ExercisesScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.library_label),
                ArabicText.format(activity, R.string.library_title),
                ArabicText.format(activity, R.string.library_subtitle,
                        ArabicText.digits(data.exerciseCount()))));
        screen.body.addView(UiKit.text(activity,
                        ArabicText.format(activity, R.string.library_note),
                        Dimens.LIBRARY_NOTE_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.LIBRARY_NOTE_HEIGHT),
                        Dimens.LIBRARY_NOTE_TOP_GAP));
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (Models.Muscle muscle : data.muscles()) {
            addMuscle(activity, data, navigation, screen.body, muscle);
        }

        return screen.root;
    }

    private static void addMuscle(final Activity activity, final DataStore data,
                                  final Navigation navigation, LinearLayout body,
                                  Models.Muscle muscle) {
        body.addView(headingRow(activity, muscle.arabicName, muscle.exerciseCount(),
                        Dimens.LIBRARY_MUSCLE_SIZE, Design.TEXT_PRIMARY, Design.BOLD,
                        Dimens.LIBRARY_MUSCLE_SIZE - 3f),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.LIBRARY_MUSCLE_HEIGHT),
                        Dimens.LIBRARY_MUSCLE_TOP_GAP));

        for (Models.MusclePart part : muscle.parts) {
            addPart(activity, data, navigation, body, part);
        }
    }

    private static void addPart(final Activity activity, final DataStore data,
                                final Navigation navigation, LinearLayout body,
                                Models.MusclePart part) {
        body.addView(headingRow(activity, part.arabicName, part.exerciseCount(),
                        Dimens.LIBRARY_PART_SIZE, Design.TEXT_MUTED, Design.MEDIUM,
                        Dimens.LIBRARY_PART_SIZE - 1f),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.LIBRARY_PART_HEIGHT),
                        Dimens.LIBRARY_PART_TOP_GAP));

        for (final Models.Exercise exercise : part.exercises) {
            View row = UiKit.listRow(activity, data, exercise, exercise.arabicName,
                    prescription(activity, exercise), UiKit.RowStyle.COMPACT);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.openWorkout(WorkoutSession.single(exercise,
                            ArabicText.format(activity, R.string.library_title)));
                }
            });
            body.addView(row);
            body.addView(UiKit.divider(activity));
        }

        if (!part.alsoTrains.isEmpty()) {
            body.addView(UiKit.text(activity,
                            ArabicText.format(activity, R.string.library_also,
                                    ArabicText.join(activity, names(part.alsoTrains))),
                            Dimens.LIBRARY_ALSO_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            Design.dp(activity, Dimens.LIBRARY_ALSO_HEIGHT),
                            Dimens.LIBRARY_ALSO_TOP_GAP));
        }
    }

    /** "٤ مجموعات × ١٠-١٢", or a dash when the data gives no numbers for the exercise. */
    private static CharSequence prescription(Activity activity, Models.Exercise exercise) {
        if (exercise.defaultSets <= 0 || exercise.defaultReps.isEmpty()) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.format(activity, R.string.row_sets_reps,
                ArabicText.digits(exercise.defaultSets),
                ArabicText.leftToRight(ArabicText.digits(exercise.defaultReps)));
    }

    /**
     * A heading line: the name at the right, and at the far end how many exercises
     * train it, written as "٦ تمارين" so it can never be read as a bigger number.
     */
    private static LinearLayout headingRow(Activity activity, String name, int count,
                                           float nameSize, int nameColor,
                                           android.graphics.Typeface nameType, float countSize) {
        LinearLayout row = UiKit.horizontalRow(activity);
        row.addView(UiKit.text(activity, name, nameSize, nameColor, nameType),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(UiKit.text(activity, ArabicText.exerciseCount(activity, count),
                countSize, Design.TEXT_MUTED, Design.REGULAR));
        return row;
    }

    private static String[] names(List<Models.Exercise> exercises) {
        String[] result = new String[exercises.size()];
        for (int i = 0; i < exercises.size(); i++) {
            result[i] = exercises.get(i).arabicName;
        }
        return result;
    }
}
