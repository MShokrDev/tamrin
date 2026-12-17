package com.mahamad.gym;

/** Where a screen can send the user. Implemented by {@link MainActivity}. */
public interface Navigation {

    int TAB_PLANS = 0;
    int TAB_HOME = 1;
    int TAB_ACCOUNT = 2;

    void openTab(int tab);

    /** خططي, the first tab. */
    void openPlans();

    /** The plan form, with the draft carrying what is typed and picked so far. */
    void editPlan(PlanDraft draft);

    /** Opens التمارين as a panel over the form, and hands back the exercise he taps. */
    void pickExercises(ExercisePicker.Listener listener);

    /** One plan's own page: its exercises, its reminder and its delete button. */
    void openPlan(Models.Plan plan);

    /** بسم الله and the gym code, then the plan's exercises, when its time comes. */
    void openPlanStart(Models.Plan plan);

    void openWorkout(WorkoutSession session);

    /** Opens one muscle group: its parts. */
    void openGroup(Models.Muscle muscle);

    /** Opens one part of a group: its exercises. */
    void openPart(Models.Muscle muscle, Models.MusclePart part);

    void goHome();
}
