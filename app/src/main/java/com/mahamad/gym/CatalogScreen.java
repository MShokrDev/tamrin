package com.mahamad.gym;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

/**
 * The catalog from exercises.json, in three steps: the muscle groups, then the
 * parts of the group he picked, then the exercises of that part. Tapping an
 * exercise opens it.
 *
 * <p>The lists are choices, not a checklist: one exercise per part is what a
 * session uses, which is what the note under the title says.</p>
 */
public final class CatalogScreen {

    private CatalogScreen() {}

    /**
     * Home: the groups only, with the way back into an unfinished workout.
     *
     * @param day the training day whose session the header can start, or null when
     *            the plan has none, in which case the header carries no action
     */
    public static View home(final Activity activity, final DataStore data,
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

        for (final Models.Muscle muscle : data.muscles()) {
            screen.body.addView(linkRow(activity, data, muscle.parts.get(0).exercises.get(0),
                            muscle.arabicName, muscle.exerciseCount(),
                            new View.OnClickListener() {
                                @Override public void onClick(View view) {
                                    navigation.openGroup(muscle);
                                }
                            }));
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    /** The parts of one group. */
    public static View parts(final Activity activity, final DataStore data,
                             final Navigation navigation, final Models.Muscle muscle) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.library_title),
                muscle.arabicName,
                ArabicText.format(activity, R.string.library_part_count,
                        ArabicText.exerciseCount(activity, muscle.exerciseCount())),
                ArabicText.format(activity, R.string.action_back),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.goHome();
                    }
                }));
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (final Models.MusclePart part : muscle.parts) {
            screen.body.addView(linkRow(activity, data, part.exercises.get(0), part.arabicName,
                            part.exerciseCount(),
                            new View.OnClickListener() {
                                @Override public void onClick(View view) {
                                    navigation.openPart(muscle, part);
                                }
                            }));
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    /** The exercises of one part; tapping one opens it. */
    public static View exercises(final Activity activity, final DataStore data,
                                 final Navigation navigation, final Models.Muscle muscle,
                                 final Models.MusclePart part) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);
        screen.body.addView(UiKit.header(activity,
                muscle.arabicName,
                part.arabicName,
                ArabicText.format(activity, R.string.library_part_count,
                        ArabicText.exerciseCount(activity, part.exerciseCount())),
                ArabicText.format(activity, R.string.action_back),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.openGroup(muscle);
                    }
                }));
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (final Models.Exercise exercise : part.exercises) {
            View row = UiKit.listRow(activity, data, exercise, exercise.arabicName,
                    prescription(activity, exercise), UiKit.RowStyle.COMPACT);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.openWorkout(WorkoutSession.single(exercise,
                            ArabicText.format(activity, R.string.library_title)));
                }
            });
            screen.body.addView(row);
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    /** A row that opens another list: a drawing from the list it opens, a name, a count. */
    private static View linkRow(Activity activity, DataStore data, Models.Exercise drawing,
                                String name, int count, View.OnClickListener listener) {
        View row = UiKit.listRow(activity, data, drawing, name,
                ArabicText.exerciseCount(activity, count), UiKit.RowStyle.COMPACT);
        clickEverywhere(row, listener);
        return row;
    }

    /** The whole row answers a tap, wherever inside it the finger lands. */
    private static void clickEverywhere(View view, View.OnClickListener listener) {
        view.setOnClickListener(listener);
        view.setClickable(true);
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                clickEverywhere(group.getChildAt(i), listener);
            }
        }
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

    /** "٤ مجموعات × ١٠-١٢", or a dash when the data gives no numbers for the exercise. */
    private static CharSequence prescription(Activity activity, Models.Exercise exercise) {
        if (exercise.defaultSets <= 0 || exercise.defaultReps.isEmpty()) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.format(activity, R.string.row_sets_reps,
                ArabicText.digits(exercise.defaultSets),
                ArabicText.leftToRight(ArabicText.digits(exercise.defaultReps)));
    }
}
