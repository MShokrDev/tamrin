package com.mahamad.gym;

/** Where a screen can send the user. Implemented by {@link MainActivity}. */
public interface Navigation {

    int TAB_HOME = 0;
    int TAB_PROGRESS = 1;
    int TAB_HISTORY = 2;
    int TAB_ACCOUNT = 3;

    void openTab(int tab);

    void openWorkout(WorkoutSession session);

    void openLibrary();

    void showSessionDetails(Models.Session session);

    void goHome();
}
