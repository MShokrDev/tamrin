package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * خططي: every plan he made as a card, with the way to add another in the header.
 * A card carries the plan's name, one line about it (how many exercises, how long
 * it takes, when it is due), its first exercises as small pictures at its edge, and
 * anything about its reminder he needs to know.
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
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Design.dp(activity, Dimens.PLANS_ADD_HEIGHT),
                        Dimens.PLANS_HEADER_ACTION_GAP));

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
            screen.body.addView(planCard(activity, data, plan, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.openPlan(plan);
                }
            }), UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.PLANS_CARD_GAP));
        }
        return screen.root;
    }

    /**
     * The way into the three steps of a new plan: one small blue button in the header,
     * so the list underneath is nothing but his plans.
     */
    private static View addPlanControl(final Activity activity, final Navigation navigation) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, R.string.plans_add),
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_PRIMARY, Design.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_ADD_RADIUS,
                Design.ACTION));
        int side = Design.dp(activity, Dimens.PLANS_ADD_SIDE_PADDING);
        button.setPadding(side, 0, side, 0);
        button.setClickable(true);
        Buttons.press(button);
        button.setFocusable(true);
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.editPlan(PlanDraft.forNew());
            }
        });
        return button;
    }

    /** One plan: a card with its name, one line about it, and its first pictures. */
    private static View planCard(Activity activity, DataStore data, Models.Plan plan,
                                 View.OnClickListener listener) {
        LinearLayout card = UiKit.horizontalRow(activity);
        int padding = Design.dp(activity, Dimens.PLANS_CARD_PADDING);
        card.setPadding(padding, padding, padding, padding);
        card.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_CARD_RADIUS,
                Design.SURFACE_CARD));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(listener);

        // The pictures sit at the card's edge, where his eye lands first.
        card.addView(thumbnails(activity, data, plan));

        LinearLayout column = UiKit.verticalColumn(activity);
        column.setGravity(Gravity.CENTER_VERTICAL);
        column.addView(UiKit.text(activity, plan.name, Dimens.PLANS_ROW_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));
        column.addView(UiKit.text(activity, planMeta(activity, data, plan),
                        Dimens.PLANS_META_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.ROW_TITLE_SUBTITLE_GAP));
        CharSequence status = statusLine(activity, plan);
        if (status.length() > 0) {
            column.addView(UiKit.text(activity, status, Dimens.PLANS_ROW_STATUS_SIZE,
                            Design.TEXT_PRIMARY, Design.REGULAR),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.ROW_TITLE_SUBTITLE_GAP));
        }
        LinearLayout.LayoutParams columnParams =
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        columnParams.setMarginStart(Design.dp(activity, Dimens.PLANS_CARD_PADDING));
        card.addView(column, columnParams);
        return card;
    }

    /**
     * The plan's first exercises as small tiles that overlap slightly, so the card says
     * what kind of training it is without a word. A plan with one exercise shows one.
     */
    private static View thumbnails(Activity activity, DataStore data, Models.Plan plan) {
        LinearLayout strip = UiKit.horizontalRow(activity);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        int shown = 0;
        for (String id : plan.exerciseIds) {
            if (shown >= Dimens.PLANS_THUMB_COUNT) break;
            Models.Exercise exercise = data.exerciseById(id);
            if (exercise == null) continue;
            AnimatedArtView tile = UiKit.artTile(activity, data, exercise,
                    Dimens.PLANS_THUMB_SIZE, Dimens.PLANS_THUMB_RADIUS, 2);
            LinearLayout.LayoutParams tileParams = UiKit.layoutParams(
                    Design.dp(activity, Dimens.PLANS_THUMB_SIZE),
                    Design.dp(activity, Dimens.PLANS_THUMB_SIZE));
            if (shown > 0) {
                // Each tile after the first slides under the one before it.
                tileParams.setMarginStart(-Design.dp(activity, Dimens.PLANS_THUMB_OVERLAP));
            }
            strip.addView(tile, tileParams);
            shown++;
        }
        return strip;
    }

    /** How many exercises, how long it takes, and when it is due: one muted line. */
    private static CharSequence planMeta(Activity activity, DataStore data, Models.Plan plan) {
        String exercises = plan.exerciseIds.size() == 1
                ? ArabicText.format(activity, R.string.plans_meta_exercise_one).toString()
                : ArabicText.format(activity, R.string.plans_meta_exercises,
                        ArabicText.digits(plan.exerciseIds.size())).toString();
        String length = ExerciseTime.text(activity, ExerciseTime.planSeconds(data, plan))
                .toString();
        String separator = ArabicText.format(activity, R.string.plans_meta_separator).toString();
        return exercises + separator + length + separator + PlanTime.dueText(activity, plan);
    }

    /** What he needs to know about this plan's reminder, in one line, or nothing. */
    private static CharSequence statusLine(Activity activity, Models.Plan plan) {
        if (!plan.appointment) {
            return ArabicText.format(activity, R.string.plan_row_no_appointment);
        }
        if (!plan.reminder) {
            return ArabicText.format(activity, R.string.plan_reminder_plan_off);
        }
        if (!PlanAlarms.notificationsAllowed(activity)) {
            return ArabicText.format(activity, R.string.plan_notifications_off);
        }
        return "";
    }
}
