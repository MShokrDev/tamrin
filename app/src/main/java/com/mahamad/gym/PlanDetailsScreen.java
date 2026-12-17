package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * One plan on its own: what it is called, when it is due, whether it will remind
 * him, and the exercises in the order he set. The red button at the bottom
 * deletes it after one question.
 */
public final class PlanDetailsScreen {

    private PlanDetailsScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final Models.Plan plan) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLANS_TOP_PADDING);
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.plan_details_label),
                plan.name,
                PlanTime.dueText(activity, plan)));
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));

        screen.body.addView(reminderRow(activity, data, plan));
        screen.body.addView(UiKit.divider(activity));
        if (plan.appointment) {
            screen.body.addView(UiKit.valueRow(activity,
                    ArabicText.format(activity, R.string.plan_next_row),
                    PlanTime.nextText(activity, plan, System.currentTimeMillis()), false));
            screen.body.addView(UiKit.divider(activity));
        }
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

        TextView edit = UiKit.text(activity, ArabicText.format(activity, R.string.plan_edit),
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_PRIMARY, Design.MEDIUM);
        edit.setGravity(Gravity.CENTER);
        edit.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_ADD_RADIUS,
                Design.SURFACE_CARD));
        edit.setClickable(true);
        edit.setFocusable(true);
        edit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.editPlan(PlanDraft.from(plan));
            }
        });

        TextView delete = UiKit.text(activity, ArabicText.format(activity, R.string.plan_delete),
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_PRIMARY, Design.BOLD);
        delete.setGravity(Gravity.CENTER);
        delete.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_DELETE_RADIUS,
                Design.DANGER));
        delete.setClickable(true);
        delete.setFocusable(true);
        delete.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                confirmDelete(activity, data, navigation, plan);
            }
        });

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
        screen.footer.addView(edit, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLANS_ADD_HEIGHT),
                Dimens.PLAN_DETAILS_GAP));
        screen.footer.addView(delete, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLAN_DELETE_HEIGHT),
                Dimens.PLAN_DETAILS_GAP));
        return screen.root;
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
        return ArabicText.format(activity, R.string.plan_reminder_lead,
                ArabicText.digits(data.settings().leadMinutes));
    }

    /** حذف / إلغاء: either one closes the question, and only حذف removes the plan. */
    private static void confirmDelete(final Activity activity, final DataStore data,
                                      final Navigation navigation, final Models.Plan plan) {
        ChoiceDialog.show(activity,
                ArabicText.format(activity, R.string.plan_delete_confirm, plan.name),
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
        if (exercise.defaultSets <= 0 || exercise.defaultReps.isEmpty()) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.format(activity, R.string.row_sets_reps,
                ArabicText.digits(exercise.defaultSets),
                ArabicText.prescription(exercise.defaultReps))
                + ArabicText.format(activity, R.string.plans_meta_separator).toString()
                + ExerciseTime.text(activity, ExerciseTime.seconds(exercise));
    }
}
