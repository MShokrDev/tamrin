package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Progress built from the sessions he actually finished: how many, how long,
 * which muscles got the work, and the heaviest weight recorded per exercise.
 * With nothing logged yet it says so instead of showing empty figures.
 */
public final class ProgressScreen {

    private static final String[] MUSCLE_ORDER = {"chest", "back", "shoulders", "arms", "legs", "abs"};
    private static final int MAX_WEIGHT_ROWS = 8;
    private static final float MINUTES_PER_HOUR = 60f;

    private ProgressScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PROGRESS_TOP_PADDING);
        int sessionCount = data.totalSessions();
        int exerciseCount = data.totalExercisesInHistory();

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.progress_label),
                ArabicText.format(activity, R.string.progress_title),
                ArabicText.format(activity, R.string.progress_subtitle,
                        ArabicText.digits(sessionCount), ArabicText.digits(exerciseCount))));
        screen.body.addView(UiKit.space(activity, Dimens.HISTORY_HEADER_STATS_GAP));

        if (sessionCount == 0) {
            screen.body.addView(UiKit.text(activity,
                    ArabicText.format(activity, R.string.progress_empty),
                    Dimens.ROW_SUBTITLE_SIZE, Design.TEXT_MUTED, Design.REGULAR));
            return screen.root;
        }

        UiKit.Stat[] stats = {
                new UiKit.Stat(ArabicText.digits(sessionCount),
                        ArabicText.format(activity, R.string.progress_sessions)),
                new UiKit.Stat(ArabicText.digits(exerciseCount),
                        ArabicText.format(activity, R.string.progress_exercises)),
                new UiKit.Stat(ArabicText.digits(data.totalMinutesInHistory()),
                        ArabicText.format(activity, R.string.progress_minutes))};
        screen.body.addView(UiKit.statCard(activity, stats, Dimens.STAT_CARD_HEIGHT_HOME));

        screen.body.addView(sectionLabel(activity, R.string.progress_by_muscle));
        MuscleChartView chart = new MuscleChartView(activity, MUSCLE_ORDER, data.exercisesPerMuscle());
        screen.body.addView(chart, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PROGRESS_CHART_HEIGHT)));

        addBestWeights(activity, data, screen.body);
        return screen.root;
    }

    private static void addBestWeights(Activity activity, DataStore data, LinearLayout body) {
        body.addView(sectionLabel(activity, R.string.progress_best_weight));
        Map<String, Integer> best = data.bestWeightPerExercise();
        if (best.isEmpty()) {
            body.addView(UiKit.text(activity,
                    ArabicText.format(activity, R.string.progress_no_weights),
                    Dimens.ROW_SUBTITLE_SIZE, Design.TEXT_MUTED, Design.REGULAR));
            return;
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(best.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<String, Integer>>() {
            @Override public int compare(Map.Entry<String, Integer> first,
                                         Map.Entry<String, Integer> second) {
                return second.getValue().compareTo(first.getValue());
            }
        });

        int shown = 0;
        for (Map.Entry<String, Integer> entry : entries) {
            if (shown++ >= MAX_WEIGHT_ROWS) break;
            Models.Exercise exercise = data.exerciseById(entry.getKey());
            if (exercise == null) continue;
            body.addView(UiKit.listRow(activity, data, exercise,
                    ArabicText.choiceLabel(exercise.arabicName),
                    ArabicText.format(activity, R.string.session_weight_value,
                            ArabicText.digits(entry.getValue())),
                    UiKit.RowStyle.STANDARD, false));
            body.addView(UiKit.divider(activity));
        }
    }

    private static TextView sectionLabel(Activity activity, int textRes) {
        TextView label = UiKit.text(activity, ArabicText.format(activity, textRes),
                Dimens.SETTINGS_SECTION_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        label.setGravity(Gravity.BOTTOM | Gravity.RIGHT);
        label.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.PROGRESS_SECTION_GAP));
        return label;
    }
}
