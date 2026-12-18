package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * خططي: every plan he made as a card, with the way to add another floating over the
 * list in the bottom corner. A card carries the plan's name, one line about it (how
 * many exercises, how long it takes, when it is due), its first exercises as small
 * pictures at its edge, and anything about its reminder he needs to know.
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

        if (data.plans().isEmpty()) {
            TextView empty = UiKit.text(activity, ArabicText.format(activity, R.string.plans_empty),
                    Dimens.PLANS_EMPTY_SIZE, Design.TEXT_MUTED, Design.REGULAR);
            empty.setSingleLine(false);
            screen.body.addView(empty, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Dimens.PLANS_EMPTY_TOP_GAP));
        } else {
            screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));
            for (final Models.Plan plan : data.plans()) {
                screen.body.addView(planCard(activity, data, plan, new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.openPlan(plan);
                    }
                }), UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.PLANS_CARD_GAP));
            }
        }

        // Room under the last card, and under the sentence when there are no plans yet,
        // so the button that floats there covers nothing it did not come to offer.
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_FAB_CLEARANCE));

        return floatingAdd(activity, screen.root, navigation);
    }

    /**
     * The way into a new plan: a rounded square with a + in it, pinned to the bottom
     * corner of the page and floating over the list instead of scrolling with it. It
     * is the app's own action blue, its own corner radius and its own press, so it
     * reads as part of this app rather than as a control borrowed from another one.
     * In this app's right-to-left layout that corner is the bottom left.
     */
    private static View floatingAdd(final Activity activity, final View list,
                                    final Navigation navigation) {
        FrameLayout page = new FrameLayout(activity);
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        page.setBackgroundColor(Design.BACKGROUND);
        page.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                Design.dp(activity, Dimens.PLANS_FAB_SIZE),
                Design.dp(activity, Dimens.PLANS_FAB_SIZE),
                Gravity.BOTTOM | Gravity.END);
        params.setMarginEnd(Design.dp(activity, Dimens.PLANS_FAB_MARGIN));
        params.bottomMargin = Design.dp(activity, Dimens.PLANS_FAB_BOTTOM_MARGIN);
        page.addView(Buttons.floatingPlus(activity,
                ArabicText.format(activity, R.string.plans_add),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.editPlan(PlanDraft.forNew());
                    }
                }), params);
        return page;
    }

    /** One plan: a card with its name, one line about it, and its first pictures. */
    private static View planCard(Activity activity, DataStore data, Models.Plan plan,
                                 View.OnClickListener listener) {
        LinearLayout card = UiKit.horizontalRow(activity);
        int padding = Design.dp(activity, Dimens.PLANS_CARD_PADDING);
        card.setPadding(padding, padding, padding, padding);
        card.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_CARD_RADIUS,
                Design.SURFACE_CARD));
        card.setMinimumHeight(Design.dp(activity, Dimens.PLANS_CARD_MIN_HEIGHT));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(listener);

        // The pictures sit at the card's edge, where his eye lands first.
        card.addView(thumbnails(activity, data, plan));

        LinearLayout column = UiKit.verticalColumn(activity);
        column.setGravity(Gravity.CENTER_VERTICAL);
        column.addView(UiKit.text(activity, plan.name, Dimens.PLANS_ROW_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));
        // Two lines: what the plan is, then when it comes round. They sit tight under
        // the name, and the break is the one the plan's own words already make.
        TextView meta = UiKit.text(activity, planMeta(activity, data, plan),
                Dimens.PLANS_META_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        meta.setSingleLine(false);
        meta.setMaxLines(2);
        column.addView(meta,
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
        // Count and length on one line, the schedule on the next: the two halves of what
        // a card says, rather than a break in the middle of one of them.
        return exercises + separator + length + "\n" + PlanTime.dueText(activity, plan);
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
