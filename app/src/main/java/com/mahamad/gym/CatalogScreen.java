package com.mahamad.gym;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The catalog from exercises.json, muscle by muscle: every muscle, the parts it is
 * made of, and under each part the exercises that train it. It is the home screen.
 *
 * <p>The lists are choices, not a checklist: one exercise per part is what a
 * session uses, which is what the note under the title says.</p>
 */
public final class CatalogScreen {

    private CatalogScreen() {}

    /**
     * @param day the training day whose session the header can start, or null when
     *            the plan has none, in which case the header carries no action
     */
    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final Models.TrainingDay day) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);

        boolean startable = day != null && !day.items.isEmpty();
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.home_label),
                ArabicText.format(activity, R.string.library_title),
                ArabicText.format(activity, R.string.library_subtitle,
                        ArabicText.digits(data.exerciseCount())),
                startable ? ArabicText.format(activity, R.string.button_start_workout) : null,
                startable ? new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.openWorkout(WorkoutSession.of(day.items, 0,
                                ArabicText.format(activity, R.string.workout_title_of_day,
                                        day.arabicName)));
                    }
                } : null));
        screen.body.addView(UiKit.text(activity,
                        ArabicText.format(activity, R.string.library_note),
                        Dimens.LIBRARY_NOTE_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.LIBRARY_NOTE_HEIGHT),
                        Dimens.LIBRARY_NOTE_TOP_GAP));
        if (data.hasSavedWorkout()) {
            screen.body.addView(continueRow(activity, navigation),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            Design.dp(activity, Dimens.RESUME_ROW_HEIGHT),
                            Dimens.RESUME_ROW_TOP_GAP));
        }
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (Models.Muscle muscle : data.muscles()) {
            addMuscle(activity, data, navigation, screen.body, muscle);
        }

        return screen.root;
    }

    /** The way back into a workout the app was closed in the middle of. */
    private static View continueRow(Activity activity, final Navigation navigation) {
        LinearLayout row = UiKit.horizontalRow(activity);
        row.setBackground(UiKit.roundedBackground(activity, Dimens.RESUME_ROW_RADIUS,
                Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.RESUME_ROW_PADDING);
        row.setPadding(padding, 0, padding, 0);
        row.setClickable(true);
        row.setFocusable(true);
        row.addView(UiKit.text(activity, ArabicText.format(activity, R.string.resume_row),
                        Dimens.RESUME_ROW_TEXT_SIZE, Design.TEXT_PRIMARY, Design.MEDIUM),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        row.addView(UiKit.text(activity, ArabicText.format(activity, R.string.resume_row_action),
                Dimens.RESUME_ROW_TEXT_SIZE, Design.TEXT_MUTED, Design.REGULAR));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.openSavedWorkout();
            }
        });
        return row;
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

}
