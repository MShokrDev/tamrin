package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * What he sees when he opens the app at a plan's time: بسم الله, his gym's QR
 * code, and the plan's exercises in the order he set, ready to run.
 */
public final class PlanStartScreen {

    private PlanStartScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final Models.Plan plan) {
        final UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLAN_START_TOP_PADDING);

        screen.body.addView(centered(activity, ArabicText.format(activity,
                        R.string.plan_start_bismillah), Dimens.PLAN_BISMILLAH_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));
        if (GymCode.hasPicture(data)) {
            screen.body.addView(GymCode.create(activity, data),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.PLAN_START_GAP));
        }

        screen.body.addView(centered(activity, plan.name, Dimens.PLAN_START_NAME_SIZE,
                        Design.TEXT_PRIMARY, Design.BOLD),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.PLAN_START_GAP));
        screen.body.addView(centered(activity, PlanTime.dueText(activity, plan),
                        Dimens.PLAN_START_COUNT_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.ROW_TITLE_SUBTITLE_GAP));

        screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));
        for (int i = 0; i < plan.exerciseIds.size(); i++) {
            Models.Exercise exercise = data.exerciseById(plan.exerciseIds.get(i));
            if (exercise == null) continue;
            screen.body.addView(UiKit.listRow(activity, data, exercise,
                            ArabicText.digits(i + 1) + ". " + exercise.arabicName,
                            prescription(activity, exercise), UiKit.RowStyle.COMPACT, false));
            screen.body.addView(UiKit.divider(activity));
        }

        TextView start = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.plan_start_go));
        start.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.openWorkout(WorkoutSession.forExercises(
                        exercises(data, plan), plan.name));
            }
        });
        TextView later = UiKit.text(activity, ArabicText.format(activity, R.string.plan_start_later),
                Dimens.PLAN_LATER_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        later.setGravity(Gravity.CENTER);
        later.setClickable(true);
        later.setFocusable(true);
        later.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.dismissPlanStart(plan);
            }
        });
        screen.footer.addView(UiKit.space(activity, Dimens.PLAN_FOOTER_GAP));
        screen.footer.addView(start);
        screen.footer.addView(later, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLAN_SECONDARY_HEIGHT),
                Dimens.ROW_TITLE_SUBTITLE_GAP));
        return screen.root;
    }

    /** The plan's exercises in his order; an id the catalog lost is skipped. */
    static List<Models.Exercise> exercises(DataStore data, Models.Plan plan) {
        List<Models.Exercise> result = new ArrayList<>();
        for (String id : plan.exerciseIds) {
            Models.Exercise exercise = data.exerciseById(id);
            if (exercise != null) result.add(exercise);
        }
        return result;
    }

    private static CharSequence prescription(Activity activity, Models.Exercise exercise) {
        if (exercise.defaultSets <= 0 || exercise.defaultReps.isEmpty()) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.format(activity, R.string.row_sets_reps,
                ArabicText.digits(exercise.defaultSets),
                ArabicText.prescription(exercise.defaultReps));
    }

    private static TextView centered(Activity activity, CharSequence text, float size,
                                     int color, android.graphics.Typeface typeface) {
        TextView view = UiKit.text(activity, text, size, color, typeface);
        view.setGravity(Gravity.CENTER);
        view.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }
}
