package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Collections;

/**
 * Progress: the per-muscle chart. The counts, the minutes and the best weights
 * came from logged sessions, which the app no longer records, so the chart is
 * drawn from an empty set and shows no bars.
 */
public final class ProgressScreen {

    private static final String[] MUSCLE_ORDER = {"chest", "back", "shoulders", "arms", "legs", "abs"};

    private ProgressScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PROGRESS_TOP_PADDING);

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.progress_label),
                ArabicText.format(activity, R.string.progress_title),
                ArabicText.format(activity, R.string.progress_label)));
        screen.body.addView(UiKit.space(activity, Dimens.HISTORY_HEADER_STATS_GAP));

        screen.body.addView(sectionLabel(activity, R.string.progress_by_muscle));
        MuscleChartView chart = new MuscleChartView(activity, MUSCLE_ORDER,
                Collections.<String, Integer>emptyMap());
        screen.body.addView(chart, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PROGRESS_CHART_HEIGHT)));
        return screen.root;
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
