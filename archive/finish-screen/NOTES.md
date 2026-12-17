# Finish screen — removed 2026-12-17

The closing screen shown after the last set: exercises, sets and minutes done.

Archived here: `WorkoutFinishedScreen.java`.

Wired in, and removed from there:

- `MainActivity.openWorkout` — the `if (session.isFinished())` branch used to log the session
  and show this screen. It now clears the saved workout and returns to home instead.

Putting it back: restore the file, and in `MainActivity.openWorkout` replace the
`data.clearSavedWorkout(); showTab(TAB_HOME); return;` lines with the logging call and
`setContent(WorkoutFinishedScreen.create(this, data, this, session))`.
The numbers it showed came from `WorkoutSession.completedEntries()`, `loggedExerciseCount()`,
`loggedSetCount()` and `elapsedMinutes()`, which were removed with it (see
`../progress-numbers/NOTES.md` for the same `DataStore` members).
