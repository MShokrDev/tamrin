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
 * The active exercise: progress through the day, the drawing, the prescription,
 * the weight he can set, the version of the exercise he chose, and what comes
 * next. Finishing the last set of the last exercise hands over to the finished
 * screen, which is what writes the session to the log.
 */
public final class WorkoutScreen {

    private static final int WEIGHT_STEP_KG = 1;
    private static final int FIRST_WEIGHT_KG = 20;
    private static final int MAX_WEIGHT_KG = 400;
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
        final List<Models.Exercise> options = chooserOptions(data, session);

        if (session.isResumed()) {
            TextView note = UiKit.text(activity,
                    ArabicText.format(activity, R.string.workout_resumed_note),
                    Dimens.DIALOG_META_SIZE, Design.TEXT_PRIMARY, Design.MEDIUM);
            note.setGravity(Gravity.CENTER);
            note.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_ALTERNATIVE_RADIUS,
                    Design.SURFACE_CHIP));
            screen.body.addView(note, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Design.dp(activity, Dimens.WORKOUT_ALTERNATIVE_HEIGHT),
                    Dimens.WORKOUT_ALTERNATIVE_TOP_GAP));
        }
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
        screen.body.addView(art, artParams);

        TextView name = UiKit.text(activity, ArabicText.choiceLabel(exercise.arabicName),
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

        if (options.size() > 1) {
            screen.body.addView(alternativeRow(activity, data, navigation, session, exercise, options),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.WORKOUT_ALTERNATIVE_TOP_GAP));
        }

        screen.body.addView(weightAwareStatCard(activity, data, navigation, session),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.STAT_CARD_HEIGHT_WORKOUT),
                        Dimens.WORKOUT_STATS_TOP_GAP));

        screen.body.addView(nextBlock(activity, navigation, session),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.WORKOUT_NEXT_TOP_GAP));
        screen.body.addView(UiKit.space(activity, Dimens.WORKOUT_BOTTOM_SPACE));

        attachFooter(activity, screen, navigation, session);
        return screen.root;
    }

    /** The plan's exercise for this slot, then every alternative the pack has for it. */
    static List<Models.Exercise> chooserOptions(DataStore data, WorkoutSession session) {
        Models.PlanItem item = session.current();
        if (item == null) return new ArrayList<>();
        Models.Exercise original = item.originalExercise != null ? item.originalExercise : item.exercise;
        return data.exerciseOptions(original);
    }

    private static LinearLayout titleRow(Activity activity, String title, Models.Exercise exercise) {
        LinearLayout row = UiKit.horizontalRow(activity);
        TextView titleView = UiKit.text(activity, title, Dimens.WORKOUT_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD);
        TextView muscleView = UiKit.text(activity, ArabicText.muscle(activity, exercise.muscle),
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

    /** "جهاز · صدر · ٤ مجموعات" for the exercise on screen, substitute included. */
    private static String metaLine(Activity activity, WorkoutSession session) {
        Models.Exercise exercise = session.chosenExercise();
        return ArabicText.format(activity, R.string.workout_meta,
                ArabicText.equipment(activity, exercise.equipment),
                ArabicText.muscle(activity, exercise.muscle),
                ArabicText.digits(session.targetSets()));
    }

    /** Shows which version he is on and reopens the chooser. */
    private static TextView alternativeRow(final Activity activity, final DataStore data,
                                           final Navigation navigation, final WorkoutSession session,
                                           Models.Exercise chosen, final List<Models.Exercise> options) {
        boolean isOriginal = session.current().originalExercise == chosen
                || session.current().originalExercise.id.equals(chosen.id);
        String label = isOriginal
                ? ArabicText.format(activity, R.string.workout_alternative_change)
                : ArabicText.format(activity, R.string.workout_alternative_chosen,
                        ArabicText.choiceLabel(chosen.arabicName));
        TextView row = UiKit.text(activity, label, Dimens.WORKOUT_ALTERNATIVE_SIZE,
                Design.TEXT_PRIMARY, Design.MEDIUM);
        row.setGravity(Gravity.CENTER);
        row.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_ALTERNATIVE_RADIUS,
                Design.SURFACE_CHIP));
        row.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.WORKOUT_ALTERNATIVE_HEIGHT)));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                ExerciseChooserDialog.show(activity, data,
                        ArabicText.format(activity, R.string.chooser_title), options,
                        session.targetSets(), session.reps(),
                        new ExerciseChooserDialog.Listener() {
                            @Override public void onExerciseChosen(Models.Exercise exercise) {
                                session.chooseExercise(exercise);
                                navigation.openWorkout(session);
                            }
                        });
            }
        });
        return row;
    }

    /** The design's three stats, with the weight cell editable in place. */
    private static LinearLayout weightAwareStatCard(final Activity activity, final DataStore data,
                                                    final Navigation navigation,
                                                    final WorkoutSession session) {
        LinearLayout card = UiKit.horizontalRow(activity);
        card.setBackground(UiKit.roundedBackground(activity, Dimens.STAT_CARD_RADIUS, Design.SURFACE_STAT));
        card.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.STAT_CARD_HEIGHT_WORKOUT)));

        card.addView(statCell(activity,
                        ArabicText.digits(session.completedSets()) + "/" + ArabicText.digits(session.targetSets()),
                        ArabicText.format(activity, R.string.stat_set)),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(separator(activity), separatorParams(activity));
        boolean timed = isTimed(session.reps());
        card.addView(statCell(activity,
                        ArabicText.leftToRight(ArabicText.digits(
                                timed ? withoutSecondsWord(session.reps()) : session.reps())),
                        ArabicText.format(activity,
                                timed ? R.string.stat_seconds : R.string.stat_reps)),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(separator(activity), separatorParams(activity));
        card.addView(weightCell(activity, data, navigation, session),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    /** A hold counted in seconds, such as the plank, is not a rep range. */
    private static boolean isTimed(String reps) {
        return reps != null && reps.contains(SECONDS_WORD);
    }

    /** "30-40 ثانية" -> "30-40", since the cell's label already says seconds. */
    private static String withoutSecondsWord(String reps) {
        return reps == null ? "" : reps.replace(SECONDS_WORD, "").trim();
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

    /** − value + , and tapping the value types an exact weight. */
    private static LinearLayout weightCell(final Activity activity, final DataStore data,
                                           final Navigation navigation, final WorkoutSession session) {
        final Models.Exercise exercise = session.chosenExercise();
        LinearLayout cell = UiKit.verticalColumn(activity);
        cell.setGravity(Gravity.CENTER);

        LinearLayout stepper = UiKit.horizontalRow(activity);
        stepper.setGravity(Gravity.CENTER);
        stepper.addView(stepButton(activity, R.string.weight_decrease,
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        changeWeight(activity, data, navigation, session, -WEIGHT_STEP_KG);
                    }
                }));
        stepper.addView(weightValue(activity, data, navigation, session, exercise));
        stepper.addView(stepButton(activity, R.string.weight_increase,
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        changeWeight(activity, data, navigation, session, WEIGHT_STEP_KG);
                    }
                }));
        cell.addView(stepper, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.STAT_VALUE_BOX)));

        TextView label = UiKit.text(activity, ArabicText.format(activity, R.string.stat_kg),
                Dimens.STAT_LABEL_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        label.setGravity(Gravity.CENTER);
        cell.addView(label, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.STAT_LABEL_BOX),
                Dimens.STAT_VALUE_LABEL_GAP));
        return cell;
    }

    private static TextView stepButton(Activity activity, int labelRes, View.OnClickListener listener) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.WEIGHT_STEP_SIZE, Design.TEXT_PRIMARY, Design.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.WEIGHT_STEP_RADIUS,
                Design.SURFACE_CHIP));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        button.setLayoutParams(UiKit.layoutParams(Design.dp(activity, Dimens.WEIGHT_STEP_WIDTH),
                Design.dp(activity, Dimens.STAT_VALUE_BOX)));
        return button;
    }

    private static TextView weightValue(final Activity activity, final DataStore data,
                                        final Navigation navigation, final WorkoutSession session,
                                        Models.Exercise exercise) {
        Integer weight = session.weightKg();
        boolean missing = weight == null;
        String text = missing
                ? ArabicText.format(activity, R.string.value_missing)
                : ArabicText.digits(weight);
        // The dash stands for "no weight yet", so it is drawn small and muted:
        // at the bold value size it reads like another minus beside the stepper.
        TextView value = UiKit.text(activity, text,
                missing ? Dimens.STAT_LABEL_SIZE : Dimens.STAT_VALUE_SIZE,
                missing ? Design.TEXT_MUTED : Design.TEXT_PRIMARY,
                missing ? Design.MEDIUM : Design.BOLD);
        value.setGravity(Gravity.CENTER);
        value.setClickable(true);
        value.setFocusable(true);
        value.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                NumberInputDialog.show(activity,
                        ArabicText.format(activity, R.string.weight_dialog_title),
                        session.weightKg() == null ? FIRST_WEIGHT_KG : session.weightKg(),
                        0, MAX_WEIGHT_KG, new NumberInputDialog.Listener() {
                            @Override public void onValue(int value) {
                                applyWeight(activity, data, navigation, session, value);
                            }
                        });
            }
        });
        return value;
    }

    /**
     * Steps the weight. With no weight set yet the first tap lands on the
     * starting weight rather than 1 kg, so he is not tapping twenty times.
     */
    private static void changeWeight(Activity activity, DataStore data, Navigation navigation,
                                     WorkoutSession session, int delta) {
        Integer current = session.weightKg();
        if (current == null && delta < 0) return;
        int next;
        if (current == null) {
            next = FIRST_WEIGHT_KG;
        } else {
            next = Math.max(0, Math.min(MAX_WEIGHT_KG, current + delta));
        }
        applyWeight(activity, data, navigation, session, next);
    }

    private static void applyWeight(Activity activity, DataStore data, Navigation navigation,
                                    WorkoutSession session, int weightKg) {
        session.setWeight(weightKg);
        data.saveWeight(session.chosenExercise().id, weightKg);
        navigation.openWorkout(session);
    }

    private static LinearLayout nextBlock(final Activity activity, final Navigation navigation,
                                          final WorkoutSession session) {
        LinearLayout block = UiKit.horizontalRow(activity);
        LinearLayout column = UiKit.verticalColumn(activity);

        boolean hasNext = session.hasNext();
        column.addView(UiKit.fixedText(activity,
                ArabicText.format(activity, hasNext ? R.string.workout_next : R.string.workout_last),
                Dimens.WORKOUT_NEXT_LABEL_SIZE, Design.TEXT_MUTED, Design.REGULAR,
                Dimens.WORKOUT_NEXT_LABEL_BOX));
        column.addView(UiKit.fixedText(activity,
                hasNext ? ArabicText.choiceLabel(session.next().exercise.arabicName)
                        : ArabicText.format(activity, R.string.workout_no_next),
                Dimens.WORKOUT_NEXT_NAME_SIZE, Design.TEXT_PRIMARY, Design.BOLD,
                Dimens.WORKOUT_NEXT_NAME_BOX),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.WORKOUT_NEXT_NAME_BOX), Dimens.WORKOUT_NEXT_NAME_GAP));

        block.addView(column, UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        block.addView(new UiKit.ChevronView(activity), UiKit.layoutParams(
                Design.dp(activity, Dimens.ROW_CHEVRON_SIZE), Design.dp(activity, Dimens.ROW_CHEVRON_SIZE)));

        if (hasNext) {
            block.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    session.skipCurrent();
                    navigation.openWorkout(session);
                }
            });
        }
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

        TextView skip = UiKit.text(activity, ArabicText.format(activity, R.string.action_skip_exercise),
                Dimens.WORKOUT_SKIP_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        skip.setGravity(Gravity.CENTER);
        skip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                session.skipCurrent();
                navigation.openWorkout(session);
            }
        });
        LinearLayout.LayoutParams skipParams = UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.WORKOUT_SKIP_BOX));
        skipParams.topMargin = Design.dp(activity, Dimens.WORKOUT_SKIP_TOP_GAP);
        skipParams.bottomMargin = Design.dp(activity, Dimens.WORKOUT_SKIP_BOTTOM_GAP);
        screen.footer.addView(skip, skipParams);
    }
}
