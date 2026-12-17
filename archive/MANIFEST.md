# Archive — things removed from the app

Nothing in this folder is compiled. It exists so that a feature, screen or control that gets
removed can be put back later instead of being rebuilt from memory.

## When something is removed

1. Move its source out of `app/src/` into `archive/<name>/`, keeping the file names.
2. Add one line to the table below: what it was, the date it went, and the one place it was
   wired in.
3. Write a `NOTES.md` next to the files when the removal also touched files that stayed: the
   names of what came out and the lines that called it.
4. Delete nothing else.

## The table

| What it was | Removed | Where it was wired in | Files |
| --- | --- | --- | --- |
| History tab: the session list and the session detail dialog | 2026-12-17 | `MainActivity.showTab` / `Navigation.TAB_HISTORY`, and the `logSession` call in `openWorkout` | `history-tab/` |
| Finish screen shown after the last set | 2026-12-17 | `MainActivity.openWorkout`, the `session.isFinished()` branch | `finish-screen/` |
| Alternatives chooser | 2026-12-17 | `HomeScreen.startExercise`, `ExercisesScreen` row click | `alternatives-chooser/` |
| Weight entry: +/−, typed dialog, per-exercise memory | 2026-12-17 | `WorkoutScreen` stat card and `DataStore.saveWeight` | `weight-entry/` |
| Reminder row and its alarm | 2026-12-17 | `SettingsScreen.reminderRow`, `MainActivity.onResume` | `reminder/` |
| Progress numbers: sessions, exercises, minutes, best weight | 2026-12-17 | `ProgressScreen.create` stat card and best-weight list | `progress-numbers/` (notes only) |
| Settings rows: weight, height, goal, day chips, language, units | 2026-12-17 | `SettingsScreen.create` | `settings-rows/` (notes only) |
| Progress screen: the per-muscle chart and its tab | 2026-12-17 | `MainActivity.showTab` / `Navigation.TAB_PROGRESS` | `progress-screen/` |
| Library screen: the catalog on its own, opened from the home header | 2026-12-17 | `Navigation.openLibrary`, `MainActivity.openLibrary`, the "المكتبة" action in the home header | `library-screen/` |
| Seed files for the session log and the remembered weights | 2026-12-17 | `DataStore` seed and load | `unused-data-files/` |

## Putting one back

1. Move the files from `archive/<name>/` back to their original paths, which the line in the
   table records.
2. Re-add the wiring named in the table and in that folder's `NOTES.md`.
3. Build. Nothing else has to change.
| The settings switch (`UiKit.ToggleView`) that was drawn but never shown or wired | 2026-12-17 | nothing: it had no caller, and `SettingsScreen` uses the drawing chooser instead | `toggle-switch/` |
