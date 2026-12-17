# Progress screen — removed 2026-12-17

The whole tab: its per-muscle chart and, before that, the session and weight numbers.

Archived here: `ProgressScreen.java` and `MuscleChartView.java` (the chart it drew).

Wired in, and removed from there:

- `MainActivity.TAB_LABELS` — the `nav_progress` entry, and `Navigation.TAB_PROGRESS`.
- `MainActivity.showTab` — the `case TAB_PROGRESS:` branch.
- `UiKit.TabIconView` — the `case Navigation.TAB_PROGRESS: Icons.bars(...)` line, and `Icons.bars`.
- `strings.xml` — `nav_progress`, `progress_label`, `progress_title`, `progress_by_muscle`.
- `Dimens.java` — the `PROGRESS_*` constants.

Putting it back: restore both files, re-add those wiring points, and restore the numbers it read
from — see `../progress-numbers/NOTES.md` for the `DataStore` and `WorkoutSession` members.
