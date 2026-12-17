package com.mahamad.gym;

/** Where a screen can send the user. Implemented by {@link MainActivity}. */
public interface Navigation {

    int TAB_PLANS = 0;
    int TAB_HOME = 1;
    int TAB_ACCOUNT = 2;

    void openTab(int tab);

    /** خططي, the first tab. */
    void openPlans();

    /** One step of a plan being written or edited; the draft carries what is typed so far. */
    void editPlan(PlanDraft draft, int step);

    /** One plan's own page: its exercises, its reminder and its delete button. */
    void openPlan(Models.Plan plan);

    /** بسم الله and the gym code, then the plan's exercises, when its time comes. */
    void openPlanStart(Models.Plan plan);

    void openWorkout(WorkoutSession session);

    /** Opens the workout the app was closed in the middle of, if there is one. */
    void openSavedWorkout();

    /** Opens one muscle group: its parts. */
    void openGroup(Models.Muscle muscle);

    /** Opens one part of a group: its exercises. */
    void openPart(Models.Muscle muscle, Models.MusclePart part);

    void goHome();
}
