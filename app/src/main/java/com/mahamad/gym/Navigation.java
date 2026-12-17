package com.mahamad.gym;

/** Where a screen can send the user. Implemented by {@link MainActivity}. */
public interface Navigation {

    int TAB_HOME = 0;
    int TAB_ACCOUNT = 1;

    void openTab(int tab);

    void openWorkout(WorkoutSession session);

    /** Opens the workout the app was closed in the middle of, if there is one. */
    void openSavedWorkout();

    /** Opens one muscle group: its parts. */
    void openGroup(Models.Muscle muscle);

    /** Opens one part of a group: its exercises. */
    void openPart(Models.Muscle muscle, Models.MusclePart part);

    void goHome();
}
