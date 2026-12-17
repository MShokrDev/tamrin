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

    /** How much of the screen the panel covers. */
    private static final float HEIGHT_RATIO = 0.75f;
    /** The form underneath shows through the scrim, but cannot be tapped. */
    private static final int SCRIM = 0xCC000000;

    private ExercisePicker() {}

    /**
     * The overlay: a scrim over the whole screen with the catalog panel at the
     * bottom. It is a view of the activity's own window, so it lays out exactly as
     * the screen does.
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

        final Navigation inside = new Navigation() {
            @Override public void openTab(int tab) { groups(); }
            @Override public void openPlans() { groups(); }
            @Override public void editPlan(PlanDraft draft) { groups(); }
            @Override public void openPlan(Models.Plan plan) { groups(); }
            @Override public void openPlanStart(Models.Plan plan) { groups(); }
            @Override public void goHome() { groups(); }
            @Override public void pickExercises(Listener ignored) { groups(); }
            @Override public void openGroup(Models.Muscle muscle) {
                fill(page, CatalogScreen.parts(activity, data, this, muscle));
            }
            @Override public void openPart(Models.Muscle muscle, Models.MusclePart part) {
                fill(page, CatalogScreen.exercises(activity, data, this, muscle, part));
            }
            @Override public void openWorkout(WorkoutSession session) {
                Models.Exercise exercise = session.current() == null
                        ? null : session.current().exercise;
                onDismiss.run();
                if (exercise != null) listener.onPicked(exercise);
            }
            private void groups() {
                fill(page, CatalogScreen.home(activity, data, this));
            }
        };
        fill(page, CatalogScreen.home(activity, data, inside));

        android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int panelHeight = Math.round(metrics.heightPixels * HEIGHT_RATIO);
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, panelHeight);
        panelParams.gravity = Gravity.BOTTOM;
        panel.setLayoutParams(panelParams);
        return overlay;
    }

    private static void fill(FrameLayout page, View screen) {
        page.removeAllViews();
        page.addView(screen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }
}
