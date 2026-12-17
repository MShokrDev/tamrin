# Weight entry — removed 2026-12-17

The +/− steppers, the typed-number dialog and the per-exercise weight that was remembered.

Archived here: `NumberInputDialog.java` (the typed dialog; the settings weight and height rows
used it too).

Wired in, and removed from there:

- `WorkoutScreen` — `weightCell`, `stepButton`, `weightValue`, `changeWeight`, `applyWeight`,
  and the third cell of the stat card, which is now two cells.
- `WorkoutSession` — `weightKg()`, `setWeight(int)`, the `savedWeights` and `weightsUsed` maps.
- `DataStore` — `savedWeights()`, `savedWeightFor(...)`, `saveWeight(...)`, `loadWeights()`,
  and the seed file `weights.json` (kept in `../unused-data-files/`).
- `Models.PlanItem.plannedWeightKg` — the `kg` key in plan.json is still read as unknown.
