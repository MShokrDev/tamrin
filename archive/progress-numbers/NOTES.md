# Progress numbers — removed 2026-12-17

Sessions, exercises, minutes and the best weight per exercise on the progress screen.

`ProgressScreen` is still there with its per-muscle chart, which now has nothing to count.
What was removed, all inside files that are still in use (no file to archive):

- `ProgressScreen` — the `UiKit.Stat[]` card and `addBestWeights(...)`.
- `DataStore` — `sessions`, `loadSessions()`, `logSession(...)`, `totalSessions()`,
  `totalExercisesInHistory()`, `totalMinutesInHistory()`, `sessionsThisMonth()`,
  `exercisesThisMonth()`, `minutesThisMonth()`, `exercisesPerMuscle()`, `bestWeightPerExercise()`,
  `sessions()`, and the `HISTORY_FILE` constant.
- `Models` — `Session` and `SessionEntry`.
- `WorkoutSession` — `completedEntries()`, `recordCurrentExercise()`, `loggedExerciseCount()`,
  `loggedSetCount()`, `elapsedMinutes()`, `buildLog(...)`, `focusOf(...)`, `isLogged()`,
  `markLogged()`.
- `strings.xml` — `progress_sessions`, `progress_exercises`, `progress_minutes`,
  `progress_best_weight`, `progress_no_weights`, `stat_exercises`, `stat_hours`, `stat_minutes`,
  `stat_average_minutes`.

The chart is fed by `exercisesPerMuscle()`. Restoring the numbers means restoring that method
first, then the stat card.
