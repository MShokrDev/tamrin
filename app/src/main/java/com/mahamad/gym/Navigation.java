package com.mahamad.gym;

/** Where a screen can send the user. Implemented by {@link MainActivity}. */
public interface Navigation {

    int TAB_HOME = 0;
    int TAB_ACCOUNT = 1;

    void openTab(int tab);

    void openWorkout(WorkoutSession session);

    void openLibrary();

    void goHome();
}
