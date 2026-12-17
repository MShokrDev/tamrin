package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The active exercise: progress through the day, the drawing, the prescription,
 * and what comes next. Finishing the last set of the last exercise ends the
 * workout and clears the saved progress.
 */
public final class WorkoutScreen {

    /** The word plan.json uses for a hold counted in seconds. */
    private static final String SECONDS_WORD = "ثانية";

    private WorkoutScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final WorkoutSession session) {
        final UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.WORKOUT_TOP_PADDING);
        if (session.isEmpty()) {
            screen.body.addView(UiKit.header(activity,
                    ArabicText.format(activity, R.string.library_title),
                    ArabicText.format(activity, R.string.workout_empty_title), ""));
            return screen.root;
        }

        final Models.Exercise exercise = session.chosenExercise();


        screen.body.addView(UiKit.fixedText(activity,
                ArabicText.format(activity, R.string.workout_counter,
                        ArabicText.digits(session.position()), ArabicText.digits(session.size())),
                Dimens.WORKOUT_COUNTER_SIZE, Design.TEXT_MUTED, Design.REGULAR,
                Dimens.WORKOUT_COUNTER_BOX));

        screen.body.addView(titleRow(activity, session.title(), exercise),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.WORKOUT_TITLE_GAP));
        LinearLayout.LayoutParams progressParams = UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.WORKOUT_PROGRESS_HEIGHT),
                Dimens.WORKOUT_PROGRESS_TOP_GAP);
        progressParams.setMarginEnd(Design.dp(activity, Dimens.WORKOUT_PROGRESS_END_INSET));
        screen.body.addView(progressSegments(activity, session), progressParams);

        AnimatedArtView art = UiKit.artTile(activity, data, exercise, Dimens.WORKOUT_ART_SIZE,
                Dimens.WORKOUT_ART_RADIUS, Dimens.WORKOUT_ART_PADDING);
        LinearLayout.LayoutParams artParams = UiKit.layoutParams(
                Design.dp(activity, Dimens.WORKOUT_ART_SIZE), Design.dp(activity, Dimens.WORKOUT_ART_SIZE));
        artParams.topMargin = Design.dp(activity, Dimens.WORKOUT_ART_TOP_GAP);
        artParams.gravity = Gravity.CENTER_HORIZONTAL;

        // The drawing plays once and settles; this corner button plays it again.
        android.widget.FrameLayout artFrame = new android.widget.FrameLayout(activity);
        artFrame.addView(art, new android.widget.FrameLayout.LayoutParams(
                Design.dp(activity, Dimens.WORKOUT_ART_SIZE),
                Design.dp(activity, Dimens.WORKOUT_ART_SIZE)));
        if (art.canPlay()) {
            TextView replay = UiKit.text(activity, "\u21BB", Dimens.PLAN_REPLAY_SIZE_TEXT,
                    Design.TEXT_PRIMARY, Design.BOLD);
            replay.setGravity(Gravity.CENTER);
            replay.setContentDescription(ArabicText.format(activity, R.string.plan_replay));
            replay.setBackground(UiKit.roundedBackground(activity,
                    Dimens.PLAN_REPLAY_SIZE / 2f, Design.SURFACE_CHIP));
            replay.setClickable(true);
            replay.setFocusable(true);
            replay.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    art.restart();
                }
            });
            android.widget.FrameLayout.LayoutParams replayParams = new android.widget.FrameLayout.LayoutParams(
                    Design.dp(activity, Dimens.PLAN_REPLAY_SIZE),
                    Design.dp(activity, Dimens.PLAN_REPLAY_SIZE));
            replayParams.gravity = Gravity.BOTTOM | Gravity.START;
            int inset = Design.dp(activity, Dimens.PLAN_REPLAY_INSET);
            replayParams.setMarginStart(inset);
            replayParams.bottomMargin = inset;
            artFrame.addView(replay, replayParams);
        }
        screen.body.addView(artFrame, artParams);

        TextView name = UiKit.text(activity, ArabicText.withoutAlternativePrefix(exercise.arabicName),
                Dimens.WORKOUT_NAME_SIZE, Design.TEXT_PRIMARY, Design.BOLD);
        name.setGravity(Gravity.CENTER);
        screen.body.addView(name, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.WORKOUT_NAME_BOX),
                Dimens.WORKOUT_NAME_TOP_GAP));

        TextView meta = UiKit.text(activity, metaLine(activity, session), Dimens.WORKOUT_META_SIZE,
                Design.TEXT_MUTED, Design.REGULAR);
        meta.setGravity(Gravity.CENTER);
        screen.body.addView(meta, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.WORKOUT_META_BOX),
                Dimens.WORKOUT_META_TOP_GAP));

        screen.body.addView(statCard(activity, session),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.STAT_CARD_HEIGHT_WORKOUT),
                        Dimens.WORKOUT_STATS_TOP_GAP));

        if (session.hasNext()) {
            screen.body.addView(nextBlock(activity, navigation, session),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.WORKOUT_NEXT_TOP_GAP));
        }
        screen.body.addView(UiKit.space(activity, Dimens.WORKOUT_BOTTOM_SPACE));

        attachFooter(activity, screen, navigation, session);
        return screen.root;
    }

    private static LinearLayout titleRow(Activity activity, String title, Models.Exercise exercise) {
        LinearLayout row = UiKit.horizontalRow(activity);
        TextView titleView = UiKit.text(activity, title, Dimens.WORKOUT_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD);
        TextView muscleView = UiKit.text(activity, exercise.muscleName,
                Dimens.HEADER_LABEL_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        muscleView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        row.addView(titleView, UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(muscleView);
        return row;
    }

    private static LinearLayout progressSegments(Activity activity, WorkoutSession session) {
        LinearLayout progress = UiKit.horizontalRow(activity);
        for (int i = 0; i < session.size(); i++) {
            View segment = new View(activity);
            segment.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_PROGRESS_RADIUS,
                    i < session.reachedSegments() ? Design.TEXT_PRIMARY : Design.SURFACE_CHIP));
            LinearLayout.LayoutParams params = UiKit.layoutParams(0,
                    Design.dp(activity, Dimens.WORKOUT_PROGRESS_HEIGHT), 1f);
            if (i > 0) params.setMarginStart(Design.dp(activity, Dimens.WORKOUT_PROGRESS_GAP));
            progress.addView(segment, params);
        }
        return progress;
    }

    /** "جهاز · صدر · ٤ مجموعات" for the exercise on screen. */
    private static String metaLine(Activity activity, WorkoutSession session) {
        Models.Exercise exercise = session.chosenExercise();
        if (session.targetSets() <= 0) {
            return ArabicText.format(activity, R.string.workout_meta_without_sets,
                    ArabicText.equipment(activity, exercise.equipment), exercise.muscleName);
        }
        return ArabicText.format(activity, R.string.workout_meta,
                ArabicText.equipment(activity, exercise.equipment),
                exercise.muscleName,
                ArabicText.digits(session.targetSets()));
    }

    /** The design's two stats: how many sets of how many, and the reps or hold. */
    private static LinearLayout statCard(final Activity activity, final WorkoutSession session) {
        LinearLayout card = UiKit.horizontalRow(activity);
        card.setBackground(UiKit.roundedBackground(activity, Dimens.STAT_CARD_RADIUS, Design.SURFACE_STAT));
        card.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.STAT_CARD_HEIGHT_WORKOUT)));

        card.addView(statCell(activity, setsValue(activity, session),
                        ArabicText.format(activity, R.string.stat_set)),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(separator(activity), separatorParams(activity));
        boolean timed = isTimed(session.reps());
        card.addView(statCell(activity, repsValue(activity, session, timed),
                        ArabicText.format(activity,
                                timed ? R.string.stat_seconds : R.string.stat_reps)),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    /** "١/٣" while the exercise has a set count, a dash when the data gives none. */
    private static CharSequence setsValue(Activity activity, WorkoutSession session) {
        if (session.targetSets() <= 0) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.digits(session.completedSets()) + "/"
                + ArabicText.digits(session.targetSets());
    }

    /** "١٠-١٢" or "٣٠-٤٠" for a hold, a dash when the data gives no reps. */
    private static CharSequence repsValue(Activity activity, WorkoutSession session, boolean timed) {
        if (session.reps().isEmpty()) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.leftToRight(ArabicText.digits(
                timed ? withoutSecondsWord(session.reps()) : session.reps()));
    }

    /** A hold counted in seconds, such as the plank, is not a rep range. */
    private static boolean isTimed(String reps) {
        return reps != null && reps.contains(SECONDS_WORD);
    }

    /** "30-40 ثانية" -> "30-40", since the cell's label already says seconds. */
    private static String withoutSecondsWord(String reps) {
        return reps == null ? "" : reps.replace(SECONDS_WORD, "").trim();
    }

    /** One of the two step buttons at the bottom of the exercise page. */
    private static TextView stepButton(Activity activity, int labelRes, int background) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.PLANS_ADD_TEXT_SIZE, labelRes == R.string.workout_finish
                        ? Design.TEXT_ON_LIGHT : Design.TEXT_PRIMARY,
                Design.MEDIUM);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_ADD_RADIUS, background));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    private static LinearLayout statCell(Activity activity, CharSequence value, CharSequence label) {
        LinearLayout cell = UiKit.verticalColumn(activity);
        cell.setGravity(Gravity.CENTER);
        TextView valueView = UiKit.text(activity, value, Dimens.STAT_VALUE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD);
        valueView.setGravity(Gravity.CENTER);
        TextView labelView = UiKit.text(activity, label, Dimens.STAT_LABEL_SIZE,
                Design.TEXT_MUTED, Design.REGULAR);
        labelView.setGravity(Gravity.CENTER);
        cell.addView(valueView, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.STAT_VALUE_BOX)));
        cell.addView(labelView, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.STAT_LABEL_BOX),
                Dimens.STAT_VALUE_LABEL_GAP));
        return cell;
    }

    private static View separator(Activity activity) {
        View separator = new View(activity);
        separator.setBackgroundColor(Design.SURFACE_CARD);
        return separator;
    }

    private static LinearLayout.LayoutParams separatorParams(Activity activity) {
        return UiKit.layoutParams(Design.dp(activity, Dimens.DIVIDER_HEIGHT),
                Design.dp(activity, Dimens.STAT_CARD_HEIGHT_WORKOUT
                        * Dimens.STAT_SEPARATOR_HEIGHT_RATIO));
    }

    private static LinearLayout nextBlock(final Activity activity, final Navigation navigation,
                                          final WorkoutSession session) {
        LinearLayout block = UiKit.horizontalRow(activity);
        LinearLayout column = UiKit.verticalColumn(activity);

        column.addView(UiKit.fixedText(activity,
                ArabicText.format(activity, R.string.workout_next),
                Dimens.WORKOUT_NEXT_LABEL_SIZE, Design.TEXT_MUTED, Design.REGULAR,
                Dimens.WORKOUT_NEXT_LABEL_BOX));
        column.addView(UiKit.fixedText(activity,
                ArabicText.withoutAlternativePrefix(session.next().exercise.arabicName),
                Dimens.WORKOUT_NEXT_NAME_SIZE, Design.TEXT_PRIMARY, Design.BOLD,
                Dimens.WORKOUT_NEXT_NAME_BOX),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.WORKOUT_NEXT_NAME_BOX), Dimens.WORKOUT_NEXT_NAME_GAP));

        block.addView(column, UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        block.addView(new UiKit.ChevronView(activity), UiKit.layoutParams(
                Design.dp(activity, Dimens.ROW_CHEVRON_SIZE), Design.dp(activity, Dimens.ROW_CHEVRON_SIZE)));

        block.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                session.skipCurrent();
                navigation.openWorkout(session);
            }
        });
        return block;
    }

    private static void attachFooter(final Activity activity, UiKit.Screen screen,
                                     final Navigation navigation, final WorkoutSession session) {
        TextView finishButton = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.button_finish_set));
        finishButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                session.completeSet();
                navigation.openWorkout(session);
            }
        });
        screen.footer.addView(finishButton);

        // السابق and التالي side by side; the first exercise has no السابق at all,
        // and the last one's التالي becomes إنهاء.
        LinearLayout steps = UiKit.horizontalRow(activity);
        LinearLayout.LayoutParams stepsParams = UiKit.layoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLANS_ADD_HEIGHT));
        stepsParams.topMargin = Design.dp(activity, Dimens.WORKOUT_SKIP_TOP_GAP);
        stepsParams.bottomMargin = Design.dp(activity, Dimens.WORKOUT_SKIP_BOTTOM_GAP);

        if (session.hasPrevious()) {
            TextView previous = stepButton(activity, R.string.workout_previous, Design.SURFACE_CARD);
            previous.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    session.moveToPrevious();
                    navigation.openWorkout(session);
                }
            });
            LinearLayout.LayoutParams previousParams = UiKit.layoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            previousParams.setMarginEnd(Design.dp(activity, Dimens.WORKOUT_STEP_GAP));
            steps.addView(previous, previousParams);
        }

        boolean last = !session.hasNext();
        TextView forward = stepButton(activity, last ? R.string.workout_finish : R.string.workout_next,
                last ? Design.TEXT_PRIMARY : Design.SURFACE_CARD);
        forward.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (session.hasNext()) {
                    session.skipCurrent();
                } else {
                    session.finish();
                }
                navigation.openWorkout(session);
            }
        });
        steps.addView(forward, UiKit.layoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        screen.footer.addView(steps, stepsParams);
    }
}
