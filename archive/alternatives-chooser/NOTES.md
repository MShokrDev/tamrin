# Alternatives chooser — removed 2026-12-17

The dialog that let an exercise be swapped for one of its alternatives before starting.

Archived here: `ExerciseChooserDialog.java`.

Wired in, and removed from there:

- `HomeScreen.startExercise` — built the options with `data.exerciseOptions(...)` and showed the
  dialog; it now opens the workout directly.
- `ExercisesScreen` row click — same, for an exercise opened from the library.
- `WorkoutScreen` — the "غيّر التمرين" / "البديل: …" chip (`alternativeRow`) and the
  `chooserOptions(...)` helper, plus `WorkoutSession.chooseExercise(...)`.
- `DataStore` — `alternativesFor`, `exerciseOptions`, `buildAlternatives` and `ownerIdOf`.

The data was not touched: `exercises.json` still carries `alt_of` on every alternative, so
restoring the dialog needs no data work.
