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

    /** بسم الله, his gym code if he set one, then the plan's exercises, ready to run. */
    void openPlanStart(Models.Plan plan);

    /** «بعدين»: this occurrence is done with, and must not ask again. */
    void dismissPlanStart(Models.Plan plan);

    void openWorkout(WorkoutSession session);

    /** Opens one muscle group: its parts. */
    void openGroup(Models.Muscle muscle);

    /** Opens one part of a group: its exercises. */
    void openPart(Models.Muscle muscle, Models.MusclePart part);

    void goHome();

    /** Back inside a workout: the exercise before this one, and nothing on the first. */
    void backFromWorkout();

    /** Out of a workout: the X on a single exercise, and إنهاء at the end of a sequence. */
    void closeWorkout();
}
