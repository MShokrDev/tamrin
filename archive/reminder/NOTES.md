# Reminder row — removed 2026-12-17

The toggle that scheduled a notification before a training day.

Archived here: `ReminderScheduler.java` and `ReminderReceiver.java`.

Wired in, and removed from there:

- `SettingsScreen` — `reminderRow` and its toggle.
- `MainActivity.onResume` — `if (data.settings().reminderEnabled) ReminderScheduler.scheduleNext(this)`.
- `MainActivity.onRequestPermissionsResult` — the notification-permission handling, and
  `REQUEST_NOTIFICATIONS`.
- `AndroidManifest.xml` — the `POST_NOTIFICATIONS` permission and the `ReminderReceiver` entry.
- `Models.Settings` — `reminderEnabled`; `DataStore` — the `reminder` key in settings.json.
