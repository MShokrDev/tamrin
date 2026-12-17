package com.mahamad.gym;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The active exercise: progress through the day, the drawing, the prescription,
 * and what comes next. Finishing the last set of the last exercise ends the
 * workout and clears the saved progress.
 */
public final class WorkoutScreen {

    /** How much of the chip the back chevron fills, and how far it sits inside it. */
    private static final float BACK_ARROW_SIZE_RATIO = 0.5f;
    private static final float BACK_ARROW_INSET_RATIO = 0.22f;

    /** The word plan.json uses for a hold counted in seconds. */
    private static final String SECONDS_WORD = "ثانية";

    private WorkoutScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final WorkoutSession session) {
        return create(activity, data, navigation, session, false);
    }

    /**
     * @param closeToLibrary true for one exercise opened on its own from the library:
     *                       it has no previous or next, so it has no إنهاء either, and
     *                       the X at the top closes it back to the muscle's list.
     */
    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final WorkoutSession session,
                              final boolean closeToLibrary) {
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

        screen.body.addView(titleRow(activity, session, exercise, closeToLibrary,
                        navigation),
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

        screen.body.addView(repsLine(activity, session),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.WORKOUT_REPS_TOP_GAP));

        // The set counter is the ring: a segment per set, filled as he records them.
        LinearLayout ringRow = UiKit.horizontalRow(activity);
        ringRow.setGravity(Gravity.CENTER);
        ringRow.addView(setRing(activity, navigation, session));
        screen.body.addView(ringRow, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.WORKOUT_SETS_TOP_GAP));

        screen.body.addView(UiKit.space(activity, Dimens.WORKOUT_BOTTOM_SPACE));

        return screen.root;
    }

    /**
     * The page's top line: the way back on one side, the title, and on the other side
     * either the muscle it belongs to or, for a single exercise, the X that closes it.
     * The two ways out sit opposite each other, and the first exercise has no back at
     * all, the same as before. The muscle is still named in the meta line under the
     * drawing, so nothing is lost with the X in its place.
     */
    private static LinearLayout titleRow(Activity activity, final WorkoutSession session,
                                         Models.Exercise exercise,
                                         boolean closeToLibrary, final Navigation navigation) {
        LinearLayout row = UiKit.horizontalRow(activity);
        if (session.hasPrevious()) {
            row.addView(backButton(activity, session, navigation));
        }
        TextView titleView = UiKit.text(activity, session.title(), Dimens.WORKOUT_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD);
        row.addView(titleView, UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (closeToLibrary) {
            row.addView(closeButton(activity, navigation));
            return row;
        }
        TextView muscleView = UiKit.text(activity, exercise.muscleName,
                Dimens.HEADER_LABEL_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        muscleView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        row.addView(muscleView);
        return row;
    }

    /**
     * The way back: a chevron in the same round chip as the X, so the page has one
     * quiet exit on each side and the ring stays the only big thing on it.
     */
    private static View backButton(Activity activity, final WorkoutSession session,
                                   final Navigation navigation) {
        int chip = Design.dp(activity, Dimens.WORKOUT_CORNER_CHIP);
        FrameLayout button = new FrameLayout(activity);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_CORNER_CHIP / 2,
                Design.SURFACE_CHIP));
        button.setClickable(true);
        button.setFocusable(true);
        button.setContentDescription(ArabicText.format(activity, R.string.workout_previous));
        BackArrowView arrow = new BackArrowView(activity);
        int inset = Math.round(chip * BACK_ARROW_INSET_RATIO);
        button.addView(arrow, UiKit.layoutParams(chip - inset * 2, chip - inset * 2));
        ((FrameLayout.LayoutParams) arrow.getLayoutParams()).gravity = Gravity.CENTER;
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                session.moveToPrevious();
                navigation.openWorkout(session);
            }
        });
        LinearLayout.LayoutParams params = UiKit.layoutParams(chip, chip);
        params.setMarginEnd(Design.dp(activity, Dimens.WORKOUT_STEP_GAP));
        button.setLayoutParams(params);
        return button;
    }

    /** The back chevron, drawn rather than shipped as an asset. */
    private static final class BackArrowView extends View {
        BackArrowView(Context context) {
            super(context);
        }

        @Override protected void onDraw(Canvas canvas) {
            Icons.chevronRight(canvas, getWidth() / 2f, getHeight() / 2f,
                    getHeight() * BACK_ARROW_SIZE_RATIO, Dimens.CHEVRON_STROKE,
                    Design.TEXT_PRIMARY, getContext());
        }
    }

    /** The grey X: closes a single exercise and lands back on its muscle's list. */
    private static TextView closeButton(final Activity activity, final Navigation navigation) {
        TextView close = UiKit.text(activity, "\u2715", Dimens.WORKOUT_CLOSE_SIZE,
                Design.TEXT_MUTED, Design.REGULAR);
        close.setContentDescription(ArabicText.format(activity, R.string.workout_close));
        close.setGravity(Gravity.CENTER);
        close.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_CORNER_CHIP / 2,
                Design.SURFACE_CHIP));
        close.setClickable(true);
        close.setFocusable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.closeWorkout();
            }
        });
        close.setLayoutParams(UiKit.layoutParams(Design.dp(activity, Dimens.WORKOUT_CORNER_CHIP),
                Design.dp(activity, Dimens.WORKOUT_CORNER_CHIP)));
        return close;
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

    /** "جهاز · صدر" for the exercise on screen: the counts have their own lines now. */
    private static String metaLine(Activity activity, WorkoutSession session) {
        Models.Exercise exercise = session.chosenExercise();
        return ArabicText.format(activity, R.string.workout_meta_without_sets,
                ArabicText.equipment(activity, exercise.equipment), exercise.muscleName);
    }

    /** The rep range or hold under the description line: «١٠-١٢ تكرار» or «٣٠-٤٠ ثانية». */
    private static TextView repsLine(Activity activity, WorkoutSession session) {
        TextView view = UiKit.text(activity, ArabicText.format(activity, R.string.workout_reps_line,
                        ArabicText.leftToRight(session.reps())),
                Dimens.WORKOUT_REPS_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    /**
     * The ring counts sets. Tapping it records one; once they are all in, the middle
     * becomes the next step — the next exercise, or إنهاء on the last — and the next
     * tap takes it. One control, so a mis-tap is undone with «السابق», which starts the
     * exercise's sets again.
     */
    private static SetRingView setRing(final Activity activity, final Navigation navigation,
                                       final WorkoutSession session) {
        int size = Design.dp(activity, Dimens.WORKOUT_RING_SIZE);
        final SetRingView ring = new SetRingView(activity, size,
                Design.dp(activity, Dimens.WORKOUT_RING_STROKE),
                Design.dp(activity, Dimens.WORKOUT_RING_LABEL));
        showRing(activity, ring, session);
        ring.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (ring.isAtAStep()) {
                    session.advance();
                } else {
                    session.recordSet();
                }
                navigation.openWorkout(session);
            }
        });
        return ring;
    }

    /** What the ring says now: the count, or the step it is offering. */
    private static void showRing(Activity activity, SetRingView ring, WorkoutSession session) {
        if (!session.setsComplete()) {
            ring.showCount(session.completedSets(), session.targetSets());
            return;
        }
        ring.showStep(session.completedSets(), session.targetSets(),
                ArabicText.format(activity, session.hasNext()
                        ? R.string.workout_next : R.string.workout_finish));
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
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_ON_LIGHT, Design.BOLD);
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

}
