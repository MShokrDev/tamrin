package com.mahamad.gym;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import java.util.Locale;

/**
 * History: one row per session the app logged, newest first, with the month's
 * totals computed from those same rows. Nothing is shown that he did not do.
 */
public final class HistoryScreen {

    private static final float MINUTES_PER_HOUR = 60f;

    private HistoryScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.HISTORY_TOP_PADDING);

        int sessionCount = data.sessionsThisMonth();
        int exerciseCount = data.exercisesThisMonth();
        int minuteCount = data.minutesThisMonth();
        String hours = String.format(Locale.US, "%.1f", minuteCount / MINUTES_PER_HOUR);
        String total = minuteCount < MINUTES_PER_HOUR
                ? ArabicText.format(activity, R.string.history_total_minutes,
                        ArabicText.digits(minuteCount))
                : ArabicText.format(activity, R.string.history_total_hours, ArabicText.digits(hours));
        String average = sessionCount == 0
                ? ArabicText.digits(0)
                : ArabicText.digits(Math.round(minuteCount / (float) sessionCount));

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.history_label),
                ArabicText.format(activity, R.string.history_title),
                ArabicText.format(activity, R.string.history_subtitle,
                        ArabicText.digits(exerciseCount), total)));
        screen.body.addView(UiKit.space(activity, Dimens.HISTORY_HEADER_STATS_GAP));

        // Under an hour the box shows minutes: "0.0 ساعة" would read as nothing done.
        boolean underAnHour = minuteCount < MINUTES_PER_HOUR;
        UiKit.Stat[] stats = {
                new UiKit.Stat(ArabicText.digits(exerciseCount),
                        ArabicText.format(activity, R.string.stat_exercises)),
                new UiKit.Stat(underAnHour ? ArabicText.digits(minuteCount) : ArabicText.digits(hours),
                        ArabicText.format(activity,
                                underAnHour ? R.string.stat_minutes : R.string.stat_hours)),
                new UiKit.Stat(average,
                        ArabicText.format(activity, R.string.stat_average_minutes))};
        screen.body.addView(UiKit.statCard(activity, stats, Dimens.STAT_CARD_HEIGHT_HOME));
        screen.body.addView(UiKit.space(activity, Dimens.HISTORY_STATS_LIST_GAP));

        if (data.sessions().isEmpty()) {
            screen.body.addView(UiKit.text(activity,
                    ArabicText.format(activity, R.string.history_empty),
                    Dimens.ROW_SUBTITLE_SIZE, Design.TEXT_MUTED, Design.REGULAR));
            return screen.root;
        }

        for (final Models.Session session : data.sessions()) {
            View row = UiKit.listRow(activity, data, firstExercise(data, session),
                    ArabicText.longDate(activity, session.isoDate),
                    sessionSubtitle(activity, session), UiKit.RowStyle.STANDARD);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.showSessionDetails(session);
                }
            });
            screen.body.addView(row);
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    private static Models.Exercise firstExercise(DataStore data, Models.Session session) {
        for (Models.SessionEntry entry : session.entries) {
            Models.Exercise exercise = data.exerciseById(entry.exerciseId);
            if (exercise != null) return exercise;
        }
        return null;
    }

    /** "صدر · ظهر — ٦ تمارين · ٤٠ دقيقة" */
    static String sessionSubtitle(Activity activity, Models.Session session) {
        return ArabicText.format(activity, R.string.history_session_meta, session.focus,
                ArabicText.digits(session.entries.size()),
                ArabicText.digits(session.minutes));
    }
}
