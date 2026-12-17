package com.mahamad.gym;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * Home: the training day for today (or the next one when today is a rest day)
 * with every exercise of that day, and one button to start.
 */
public final class HomeScreen {

    private HomeScreen() {}

    /**
     * @param todayIndex index into {@link ArabicText#DAY_CODES} for today, so the
     *                   screen does not have to read the clock itself
     */
    public static View create(Activity activity, DataStore data, final Navigation navigation,
                              int todayIndex) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.HOME_TOP_PADDING);
        final Models.TrainingDay day = data.todayOrNextDay(todayIndex);

        if (day == null || day.items.isEmpty()) {
            screen.body.addView(UiKit.header(activity,
                    ArabicText.format(activity, R.string.home_label_today),
                    ArabicText.format(activity, R.string.home_title_empty),
                    ArabicText.format(activity, R.string.home_subtitle_empty)));
            return screen.root;
        }

        String subtitle = subtitleFor(activity, day);
        int labelRes = data.isToday(day, todayIndex) ? R.string.home_label_today : R.string.home_label_next;
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, labelRes), day.arabicName, subtitle,
                ArabicText.format(activity, R.string.library_label),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.openLibrary();
                    }
                }));
        screen.body.addView(UiKit.space(activity, Dimens.HOME_HEADER_LIST_GAP));
        addExerciseRows(activity, data, navigation, day, screen.body);

        TextView startButton = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.button_start_workout));
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (!day.items.isEmpty()) {
                    startExercise(activity, data, navigation, day, 0);
                }
            }
        });
        screen.footer.addView(startButton);
        return screen.root;
    }

    /** Date and exercise count, plus the planned duration when plan.json sets one. */
    private static String subtitleFor(Activity activity, Models.TrainingDay day) {
        String date = ArabicText.dayMonth(activity, ArabicText.todayIso());
        String count = ArabicText.digits(day.items.size());
        if (day.minutes <= 0) {
            return ArabicText.format(activity, R.string.home_subtitle_without_duration, date, count);
        }
        return ArabicText.format(activity, R.string.home_subtitle, date, count,
                ArabicText.digits(day.minutes));
    }

    private static void addExerciseRows(Activity activity, DataStore data,
                                        final Navigation navigation, final Models.TrainingDay day,
                                        LinearLayout body) {
        for (int position = 0; position < day.items.size(); position++) {
            final Models.PlanItem item = day.items.get(position);
            View row = UiKit.listRow(activity, data, item.exercise, item.exercise.arabicName,
                    exerciseSubtitle(activity, item), UiKit.RowStyle.STANDARD);
            final int startIndex = position;
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    startExercise(activity, data, navigation, day, startIndex);
                }
            });
            body.addView(row);
            body.addView(UiKit.divider(activity));
        }
    }

    /**
     * Opens the exercise he tapped. When the pack has alternatives for it, he
     * picks one first and the workout opens on what he picked.
     */
    private static void startExercise(final Activity activity, final DataStore data,
                                      final Navigation navigation, final Models.TrainingDay day,
                                      final int position) {
        Models.PlanItem item = day.items.get(position);
        Models.Exercise original = item.originalExercise != null ? item.originalExercise : item.exercise;
        final List<Models.Exercise> options = data.exerciseOptions(original);
        if (options.size() <= 1) {
            navigation.openWorkout(WorkoutSession.of(day.items, position, dayTitle(activity, day),
                    data.savedWeights()));
            return;
        }
        ExerciseChooserDialog.show(activity, data,
                ArabicText.format(activity, R.string.chooser_title), options,
                item.sets, item.reps,
                new ExerciseChooserDialog.Listener() {
                    @Override public void onExerciseChosen(Models.Exercise exercise) {
                        WorkoutSession session = WorkoutSession.of(day.items, position,
                                dayTitle(activity, day), data.savedWeights());
                        session.chooseExercise(exercise);
                        navigation.openWorkout(session);
                    }
                });
    }

    private static String dayTitle(Activity activity, Models.TrainingDay day) {
        return ArabicText.format(activity, R.string.workout_title_of_day, day.arabicName);
    }

    /** "٤ مجموعات × ١٠" for one planned exercise. */
    static String exerciseSubtitle(Activity activity, Models.PlanItem item) {
        return ArabicText.format(activity, R.string.row_sets_reps,
                ArabicText.digits(item.sets),
                ArabicText.leftToRight(ArabicText.digits(item.reps)));
    }
}
