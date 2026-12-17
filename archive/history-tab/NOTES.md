# History tab — removed 2026-12-17

The tab that listed logged sessions and opened one to see its exercises.

Archived here: `HistoryScreen.java` (the list) and `SessionDialog.java` (the details dialog).

Wired in, and removed from there:

- `MainActivity.TAB_LABELS` — the `nav_history` entry, and `Navigation.TAB_HISTORY`.
- `MainActivity.showTab` — the `case TAB_HISTORY:` branch.
- `MainActivity.showSessionDetails` — the `SessionDialog.show` call, and the method itself in `Navigation`.
- `UiKit.TabIconView` — the `case Navigation.TAB_HISTORY: Icons.clock(...)` line, and `Icons.clock` with it.
- `MainActivity.openWorkout` — the `data.logSession(...)` write, which is why nothing is recorded any more.

Putting it back: restore both files, re-add those five wiring points, and restore the
`DataStore` members listed in `../progress-numbers/NOTES.md` (the log is what the tab reads).
