package com.mahamad.gym;

import android.app.Activity;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * The التمارين page itself, opened as a panel over the plan form: the same muscle
 * rows with their drawings, then the parts, then the exercises. Picking one
 * closes the panel and puts it in the plan.
 */
public final class ExercisePicker {

    public interface Listener {
        void onPicked(Models.Exercise exercise);
    }

    /** How much of the screen the panel covers: three quarters, an eighth clear above and below. */
    private static final float HEIGHT_RATIO = 0.75f;
    /** The form underneath shows through the scrim, but cannot be tapped. */
    private static final int SCRIM = 0xCC000000;

    private ExercisePicker() {}

    /**
     * One open panel. It owns which level of the catalog is showing, so the corner
     * link and the system back gesture both ask it the same question.
     */
    public static final class Panel {
        private final FrameLayout page;
        private final Activity activity;
        private final DataStore data;
        /** 0 the muscle rows, 1 a group's parts, 2 a part's exercises. */
        private int level;
        private Models.Muscle group;
        private Runnable onClose;
        private Listener listener;

        Panel(Activity activity, DataStore data, FrameLayout page) {
            this.activity = activity;
            this.data = data;
            this.page = page;
        }

        /** One level up, or closes the panel when it is already at the muscle rows. */
        public void back() {
            if (level == 2) {
                showParts(group);
            } else if (level == 1) {
                showGroups();
            } else {
                close();
            }
        }

        public void close() {
            if (onClose != null) onClose.run();
        }

        void showGroups() {
            level = 0;
            group = null;
            fill(page, CatalogScreen.home(activity, data, navigation));
        }

        void showParts(Models.Muscle muscle) {
            level = 1;
            group = muscle;
            fill(page, CatalogScreen.parts(activity, data, navigation, muscle));
        }

        void showExercises(Models.Muscle muscle, Models.MusclePart part) {
            level = 2;
            group = muscle;
            fill(page, CatalogScreen.exercises(activity, data, navigation, muscle, part));
        }

        private final Navigation navigation = new Navigation() {
            @Override public void openTab(int tab) { showGroups(); }
            @Override public void openPlans() { showGroups(); }
            @Override public void editPlan(PlanDraft draft) { showGroups(); }
            @Override public void pickExercises(Listener ignored) { showGroups(); }
            @Override public void openPlan(Models.Plan plan) { showGroups(); }
            @Override public void openPlanStart(Models.Plan plan) { showGroups(); }
            @Override public void goHome() { back(); }
            @Override public void openGroup(Models.Muscle muscle) { showParts(muscle); }
            @Override public void openPart(Models.Muscle muscle, Models.MusclePart part) {
                showExercises(muscle, part);
            }
            @Override public void openWorkout(WorkoutSession session) {
                Models.Exercise exercise = session.current() == null
                        ? null : session.current().exercise;
                close();
                if (exercise != null) listener.onPicked(exercise);
            }
        };
    }

    /**
     * The overlay: a scrim over the whole screen with the catalog panel centred in
     * it. It is a view of the activity's own window, so it lays out exactly as the
     * screen does.
     */
    public static View overlay(final Activity activity, final DataStore data,
                               final Listener listener, final Runnable onDismiss) {
        FrameLayout overlay = new FrameLayout(activity);
        overlay.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        overlay.setBackgroundColor(SCRIM);
        overlay.setClickable(true);
        overlay.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                onDismiss.run();
            }
        });

        FrameLayout panel = new FrameLayout(activity);
        panel.setId(R.id.exercise_panel);
        panel.setBackgroundColor(Design.BACKGROUND);
        panel.setClickable(true);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final FrameLayout page = new FrameLayout(activity);
        panel.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        final Panel open = new Panel(activity, data, page);
        open.onClose = onDismiss;
        open.listener = listener;
        open.showGroups();

        android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int panelHeight = Math.round(metrics.heightPixels * HEIGHT_RATIO);
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, panelHeight);
        panelParams.gravity = Gravity.CENTER_VERTICAL;
        panel.setLayoutParams(panelParams);
        overlay.setTag(open);
        return overlay;
    }

    private static void fill(FrameLayout page, View screen) {
        page.removeAllViews();
        page.addView(screen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }
}
