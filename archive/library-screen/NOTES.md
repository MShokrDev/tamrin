# Library screen (removed 17 December 2026)

The screen that listed the catalog on its own, opened from the home header.

What went with it:

- `ExercisesScreen.create(activity, data, navigation)`, the muscle/part list.
- `Navigation.openLibrary()` and `MainActivity.openLibrary()`.
- The "المكتبة" action in the home header, and the `library_label` string.

What came back in its place: `CatalogScreen.create(activity, data, navigation, day)` is the same
list, and it is now the home screen itself. Its header carries one action, "ابدأ تمرين النهارده",
which starts the training day from `plan.json`; when the plan has no day the action is not there.

To put the screen back: copy this file home, add `openLibrary()` to `Navigation`, implement it in
`MainActivity` with `setContent(ExercisesScreen.create(this, data, this))`, and call it from a
header action.
