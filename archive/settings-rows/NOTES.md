# Settings rows — removed 2026-12-17

Weight, height and goal; the seven training-day chips; the language and units rows.

No whole file to archive: every one of them lived in files that are still in use.

- `SettingsScreen` — the three `editableRow` calls for weight, height and goal, `dayChips(...)`,
  `toggleTrainingDay(...)`, the two `valueRow` calls for language and units, and the helpers
  `goalOptions(...)`.
- `Models.Settings` — `weightKg`, `heightCm`, `goal`, `trainingDayCodes`, `language`, `units`,
  and the `DEFAULT_GOAL`, `DEFAULT_LANGUAGE`, `DEFAULT_UNITS` constants.
- `DataStore` — the `weight_kg`, `height_cm`, `goal`, `language`, `units` and `workout_days` keys,
  `onlyChosenDays(...)` and its call in `reload()`.
- `strings.xml` — `settings_weight*`, `settings_height*`, `settings_goal*`, `settings_days`,
  `settings_language`, `settings_units`, `goal_cut`, `goal_bulk`, `goal_maintain`,
  `settings_save`, `settings_cancel`, `settings_saved`.
- `settings.json` — now holds only `figure` and `version`.

The day chips also decided which plan days home offered; that filter is what `onlyChosenDays`
did, so restoring the chips means restoring it too.
