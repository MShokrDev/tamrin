package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * One plan on its own: what it is called, when it is due, whether it will remind
 * him, and the exercises in the order he set. Its top bar carries the three things
 * he can do to it — close it, edit it, or delete it in red — and the bottom keeps
 * the one button that starts it.
 */
public final class PlanDetailsScreen {

    private PlanDetailsScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final Models.Plan plan) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLAN_BAR_TITLE_GAP);
        screen.root.addView(topBar(activity, data, navigation, plan), 0,
                UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.plan_details_label),
                plan.name,
                PlanTime.dueText(activity, plan)));
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));

        screen.body.addView(reminderRow(activity, data, plan));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));

        for (int i = 0; i < plan.exerciseIds.size(); i++) {
            Models.Exercise exercise = data.exerciseById(plan.exerciseIds.get(i));
            if (exercise == null) continue;
            screen.body.addView(UiKit.listRow(activity, data, exercise,
                            ArabicText.digits(i + 1) + ". " + exercise.arabicName,
                            prescription(activity, exercise), UiKit.RowStyle.COMPACT, false));
            screen.body.addView(UiKit.divider(activity));
        }
        TextView total = UiKit.text(activity, ArabicText.format(activity,
                        R.string.plan_total_time,
                        ExerciseTime.text(activity, ExerciseTime.planSeconds(data, plan))),
                Dimens.PLANS_META_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        screen.body.addView(total, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.PLAN_TOTAL_TOP_GAP));

        TextView start = UiKit.text(activity, ArabicText.format(activity, R.string.plan_start_now),
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_PRIMARY, Design.BOLD);
        start.setGravity(Gravity.CENTER);
        start.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_ADD_RADIUS,
                Design.ACTION));
        start.setClickable(true);
        start.setFocusable(true);
        start.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.openPlanStart(plan);
            }
        });

        screen.footer.addView(UiKit.space(activity, Dimens.PLAN_DETAILS_GAP));
        screen.footer.addView(start, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PLAN_DELETE_HEIGHT)));
        return screen.root;
    }

    /**
     * The page's own top bar, shaped the way the calendar's event page is: the ✕ alone
     * in the corner, and edit and delete together at the other end, where that page
     * keeps its three dots. The icons have no boxes behind them — each one is drawn at
     * the size of the square that used to hold it, and the square is only the touch
     * target now — and the bin is drawn in the app's own red. In this app's
     * right-to-left layout the row starts at the right, so the ✕ is the first thing in
     * it and the bin is the last.
     */
    private static View topBar(final Activity activity, final DataStore data,
                               final Navigation navigation, final Models.Plan plan) {
        LinearLayout bar = UiKit.horizontalRow(activity);
        bar.setPadding(Design.dp(activity, Dimens.PAGE_PADDING),
                Design.dp(activity, Dimens.PLAN_BAR_TOP_GAP),
                Design.dp(activity, Dimens.PAGE_PADDING),
                Design.dp(activity, Dimens.PLAN_BAR_BOTTOM_GAP));

        bar.addView(Buttons.drawnIcon(activity, Buttons.ICON_CLOSE,
                android.graphics.Color.TRANSPARENT, Design.TEXT_PRIMARY,
                ArabicText.format(activity, R.string.plan_close),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.openPlans();
                    }
                }));

        // The gap between the ✕ and the pair on the other end.
        bar.addView(UiKit.space(activity, 0), UiKit.layoutParams(0, 1, 1f));

        View edit = Buttons.drawnIcon(activity, Buttons.ICON_EDIT,
                android.graphics.Color.TRANSPARENT, Design.TEXT_PRIMARY,
                ArabicText.format(activity, R.string.plan_edit),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.editPlan(PlanDraft.from(plan));
                    }
                });
        bar.addView(edit, UiKit.layoutParams(Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE),
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE)));

        View bin = Buttons.drawnIcon(activity, Buttons.ICON_DELETE,
                android.graphics.Color.TRANSPARENT, Design.DANGER,
                ArabicText.format(activity, R.string.plan_delete),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        confirmDelete(activity, data, navigation, plan);
                    }
                });
        LinearLayout.LayoutParams binParams = UiKit.layoutParams(
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE),
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE));
        binParams.setMarginStart(Design.dp(activity, Dimens.PLAN_BAR_ICON_GAP));
        bar.addView(bin, binParams);
        return bar;
    }

    /**
     * When the reminder comes, or why it will not. A plan without an appointment
     * has none, and a plan whose reminder he switched off says so even though the
     * phone would allow one: his choice per plan wins over الإعدادات.
     */
    private static View reminderRow(Activity activity, DataStore data, Models.Plan plan) {
        return UiKit.valueRow(activity,
                ArabicText.format(activity, R.string.plan_reminder_row),
                reminderText(activity, data, plan), false);
    }

    private static CharSequence reminderText(Activity activity, DataStore data, Models.Plan plan) {
        if (!plan.appointment) return ArabicText.format(activity, R.string.plan_reminder_none);
        if (!plan.reminder) return ArabicText.format(activity, R.string.plan_reminder_plan_off);
        if (!Notifications.allowed(activity)) return ArabicText.format(activity, R.string.plan_reminder_off);
        return ArabicText.lead(activity, data.settings().leadMinutes);
    }

    /** حذف / إلغاء: either one closes the question, and only حذف removes the plan. */
    private static void confirmDelete(final Activity activity, final DataStore data,
                                      final Navigation navigation, final Models.Plan plan) {
        ChoiceDialog.show(activity,
                ArabicText.format(activity, R.string.plan_delete_title),
                new String[]{ArabicText.format(activity, R.string.plan_delete_yes),
                        ArabicText.format(activity, R.string.plan_cancel)},
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        if (index != 0) return;
                        data.deletePlan(plan.id);
                        PlanAlarms.cancel(activity, plan.id);
                        PlanAlarms.syncAll(activity, data.plans());
                        navigation.openPlans();
                    }
                }, 0);
    }

    /** «٤ مجموعات × ١٠-١٢ · حوالي ٦ دقايق»: what he does, and how long it takes. */
    private static CharSequence prescription(Activity activity, Models.Exercise exercise) {
        if (exercise.defaultSets <= 0) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.setsLine(activity, exercise.defaultSets, exercise.defaultReps)
                + ArabicText.format(activity, R.string.plans_meta_separator).toString()
                + ExerciseTime.text(activity, ExerciseTime.seconds(exercise));
    }
}
