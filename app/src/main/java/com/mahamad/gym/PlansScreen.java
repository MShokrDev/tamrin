package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * خططي: every plan he made, one row each, with the way to add another. A row
 * carries the plan's name, when it is due, and anything about its reminder he
 * needs to know.
 */
public final class PlansScreen {

    private PlansScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLANS_TOP_PADDING);
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.plans_label),
                ArabicText.format(activity, R.string.plans_title),
                data.plans().isEmpty() ? "" : ArabicText.plansCount(activity, data.plans().size())));

        screen.body.addView(addPlanControl(activity, navigation),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.PLANS_ADD_HEIGHT), Dimens.PLANS_HEADER_ACTION_GAP));

        if (data.plans().isEmpty()) {
            TextView empty = UiKit.text(activity, ArabicText.format(activity, R.string.plans_empty),
                    Dimens.PLANS_EMPTY_SIZE, Design.TEXT_MUTED, Design.REGULAR);
            empty.setSingleLine(false);
            screen.body.addView(empty, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Dimens.PLANS_EMPTY_TOP_GAP));
            return screen.root;
        }

        screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));
        for (final Models.Plan plan : data.plans()) {
            screen.body.addView(planRow(activity, data, plan, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.editPlan(PlanDraft.from(plan), 0);
                }
            }));
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    /** The way into the three steps of a new plan. */
    private static View addPlanControl(final Activity activity, final Navigation navigation) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, R.string.plans_add),
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_PRIMARY, Design.MEDIUM);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_ADD_RADIUS,
                Design.SURFACE_CARD));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.editPlan(PlanDraft.forNew(), 0);
            }
        });
        return button;
    }

    /** Name, when it is due, and the state of its reminder. */
    private static View planRow(Activity activity, DataStore data, Models.Plan plan,
                                View.OnClickListener listener) {
        LinearLayout row = UiKit.horizontalRow(activity);
        row.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PLANS_ROW_HEIGHT)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);

        LinearLayout column = UiKit.verticalColumn(activity);
        column.setGravity(Gravity.CENTER_VERTICAL);
        column.addView(UiKit.text(activity, plan.name, Dimens.PLANS_ROW_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));
        column.addView(UiKit.text(activity, PlanTime.dueText(activity, plan),
                        Dimens.PLANS_ROW_DUE_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.ROW_TITLE_SUBTITLE_GAP));
        CharSequence status = statusLine(activity, plan);
        if (status.length() > 0) {
            column.addView(UiKit.text(activity, status, Dimens.PLANS_ROW_STATUS_SIZE,
                            Design.TEXT_PRIMARY, Design.REGULAR),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.ROW_TITLE_SUBTITLE_GAP));
        }
        row.addView(column, UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(new UiKit.ChevronView(activity),
                UiKit.layoutParams(Design.dp(activity, Dimens.ROW_CHEVRON_SIZE),
                        Design.dp(activity, Dimens.ROW_CHEVRON_SIZE)));
        return row;
    }

    /** What he needs to know about this plan's reminder, in one line, or nothing. */
    private static CharSequence statusLine(Activity activity, Models.Plan plan) {
        long now = System.currentTimeMillis();
        if (!PlanAlarms.notificationsAllowed(activity)) {
            return ArabicText.format(activity, R.string.plan_notifications_off);
        }
        if (PlanTime.hasPassed(plan, now)) {
            return ArabicText.format(activity, R.string.plan_passed);
        }
        if (!PlanAlarms.exactAllowed(activity)) {
            return ArabicText.format(activity, R.string.plan_notify_late);
        }
        return "";
    }
}
