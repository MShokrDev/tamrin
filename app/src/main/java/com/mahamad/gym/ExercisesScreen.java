package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The exercise library from exercises.json, grouped by muscle group. Tapping one
 * starts it, after the chooser when the pack has alternatives for it.
 */
public final class ExercisesScreen {

    /** Order the muscle groups appear in, as the design orders them. */
    private static final String[] MUSCLE_ORDER = {"chest", "back", "shoulders", "arms", "legs", "abs"};

    private ExercisesScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.library_label),
                ArabicText.format(activity, R.string.library_title),
                ArabicText.format(activity, R.string.library_subtitle,
                        ArabicText.digits(data.libraryExercises().size()))));
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (Map.Entry<String, List<Models.Exercise>> group : groupByMuscle(data).entrySet()) {
            addGroup(activity, data, navigation, screen.body, group.getKey(), group.getValue());
        }

        return screen.root;
    }

    /** Exercises grouped by muscle code, groups in the design's order, then any extra. */
    static Map<String, List<Models.Exercise>> groupByMuscle(DataStore data) {
        Map<String, List<Models.Exercise>> groups = new LinkedHashMap<>();
        for (String muscle : MUSCLE_ORDER) {
            groups.put(muscle, new ArrayList<Models.Exercise>());
        }
        for (Models.Exercise exercise : data.libraryExercises()) {
            List<Models.Exercise> group = groups.get(exercise.muscle);
            if (group == null) {
                group = new ArrayList<>();
                groups.put(exercise.muscle, group);
            }
            group.add(exercise);
        }
        return groups;
    }

    private static void addGroup(final Activity activity, final DataStore data,
                                 final Navigation navigation, LinearLayout body,
                                 String muscle, List<Models.Exercise> exercises) {
        if (exercises.isEmpty()) return;

        TextView sectionTitle = UiKit.text(activity, ArabicText.muscle(activity, muscle),
                Dimens.LIBRARY_SECTION_HEADER_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        sectionTitle.setGravity(Gravity.BOTTOM | Gravity.RIGHT);
        body.addView(sectionTitle, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.LIBRARY_SECTION_HEADER_HEIGHT),
                Dimens.LIBRARY_SECTION_HEADER_GAP));

        for (final Models.Exercise exercise : exercises) {
            View row = UiKit.listRow(activity, data, exercise, exercise.arabicName,
                    ArabicText.format(activity, R.string.row_sets_reps,
                            ArabicText.digits(exercise.defaultSets),
                            ArabicText.leftToRight(ArabicText.digits(exercise.defaultReps))),
                    UiKit.RowStyle.COMPACT);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    List<Models.Exercise> options = data.exerciseOptions(exercise);
                    if (options.size() > 1) {
                        ExerciseChooserDialog.show(activity, data,
                                ArabicText.format(activity, R.string.chooser_title), options,
                                exercise.defaultSets, exercise.defaultReps,
                                new ExerciseChooserDialog.Listener() {
                                    @Override public void onExerciseChosen(Models.Exercise chosen) {
                                        navigation.openWorkout(WorkoutSession.single(chosen,
                                                ArabicText.format(activity, R.string.library_title),
                                                data.savedWeights()));
                                    }
                                });
                    } else {
                        navigation.openWorkout(WorkoutSession.single(exercise,
                                ArabicText.format(activity, R.string.library_title),
                                data.savedWeights()));
                    }
                }
            });
            body.addView(row);
            body.addView(UiKit.divider(activity));
        }
    }
}
