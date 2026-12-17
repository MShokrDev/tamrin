package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The end of a workout: what was done, written to history.json the first time
 * this screen is shown for a session.
 */
public final class WorkoutFinishedScreen {

    private WorkoutFinishedScreen() {}

    public static View create(final Activity activity, DataStore data, final Navigation navigation,
                              WorkoutSession session) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.WORKOUT_TOP_PADDING);

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.finished_label),
                ArabicText.format(activity, R.string.finished_title),
                ArabicText.format(activity, R.string.finished_subtitle,
                        ArabicText.dayMonth(activity, ArabicText.todayIso()),
                        ArabicText.format(activity, R.string.finished_logged))));
        screen.body.addView(UiKit.space(activity, Dimens.HISTORY_HEADER_STATS_GAP));

        UiKit.Stat[] stats = {
                new UiKit.Stat(ArabicText.digits(session.loggedExerciseCount()),
                        ArabicText.format(activity, R.string.finished_exercises)),
                new UiKit.Stat(ArabicText.digits(session.loggedSetCount()),
                        ArabicText.format(activity, R.string.finished_sets)),
                new UiKit.Stat(ArabicText.digits(session.elapsedMinutes()),
                        ArabicText.format(activity, R.string.finished_minutes))};
        screen.body.addView(UiKit.statCard(activity, stats, Dimens.STAT_CARD_HEIGHT_HOME));
        screen.body.addView(UiKit.space(activity, Dimens.HISTORY_STATS_LIST_GAP));

        for (Models.SessionEntry entry : session.completedEntries()) {
            Models.Exercise exercise = data.exerciseById(entry.exerciseId);
            if (exercise == null) continue;
            String subtitle = ArabicText.format(activity, R.string.session_sets_value,
                    ArabicText.digits(entry.sets));
            if (entry.weightKg != null) {
                subtitle = subtitle + " · " + ArabicText.format(activity,
                        R.string.session_weight_value, ArabicText.digits(entry.weightKg));
            }
            screen.body.addView(UiKit.listRow(activity, data, exercise,
                    ArabicText.choiceLabel(exercise.arabicName), subtitle,
                    UiKit.RowStyle.STANDARD, false));
            screen.body.addView(UiKit.divider(activity));
        }

        TextView done = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.finished_done));
        done.setGravity(Gravity.CENTER);
        done.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.goHome();
            }
        });
        screen.footer.addView(done, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.BUTTON_HEIGHT)));
        return screen.root;
    }
}
