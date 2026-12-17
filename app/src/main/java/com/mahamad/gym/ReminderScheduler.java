package com.mahamad.gym;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/**
 * The pre-workout reminder: a real notification on training days, at the hour
 * stored here. Nothing leaves the device, and the toggle in settings turns the
 * alarm on and off rather than only changing a colour.
 */
public final class ReminderScheduler {

    static final String CHANNEL_ID = "workout_reminder";
    private static final CharSequence CHANNEL_NAME = "تذكير التمرين";
    private static final int NOTIFICATION_ID = 1001;
    private static final int REQUEST_CODE = 2001;
    private static final int REMINDER_HOUR = 9;

    private ReminderScheduler() {}

    /** True when the app may post notifications. */
    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true;
        return context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    /** Turns the reminder on (next training day at 09:00) or off. */
    public static void setEnabled(Context context, boolean enabled) {
        if (enabled) {
            scheduleNext(context);
        } else {
            cancel(context);
        }
    }

    /** Schedules the next reminder and makes sure the notification channel exists. */
    public static void scheduleNext(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        createChannel(context);
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextReminderTime(context),
                pendingIntent(context, PendingIntent.FLAG_UPDATE_CURRENT));
    }

    public static void cancel(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        alarms.cancel(pendingIntent(context, PendingIntent.FLAG_NO_CREATE));
    }

    /** When the alarm should fire: the next training day at {@link #REMINDER_HOUR}:00. */
    static long nextReminderTime(Context context) {
        DataStore data = new DataStore(context);
        Calendar now = Calendar.getInstance();
        int todayIndex = ArabicText.todayDayIndex();
        for (int step = 0; step < ArabicText.DAY_CODES.length; step++) {
            int dayIndex = (todayIndex + step) % ArabicText.DAY_CODES.length;
            if (!isTrainingDay(data, dayIndex)) continue;
            Calendar candidate = Calendar.getInstance();
            candidate.add(Calendar.DAY_OF_YEAR, step);
            candidate.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
            candidate.set(Calendar.MINUTE, 0);
            candidate.set(Calendar.SECOND, 0);
            candidate.set(Calendar.MILLISECOND, 0);
            if (candidate.after(now)) return candidate.getTimeInMillis();
        }
        // No training days configured: remind tomorrow at the same hour.
        Calendar fallback = Calendar.getInstance();
        fallback.add(Calendar.DAY_OF_YEAR, 1);
        fallback.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        fallback.set(Calendar.MINUTE, 0);
        fallback.set(Calendar.SECOND, 0);
        fallback.set(Calendar.MILLISECOND, 0);
        return fallback.getTimeInMillis();
    }

    private static boolean isTrainingDay(DataStore data, int dayIndex) {
        String code = ArabicText.DAY_CODES[dayIndex];
        return data.settings().trainingDayCodes.contains(code);
    }

    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager notifications =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notifications == null || notifications.getNotificationChannel(CHANNEL_ID) != null) return;
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(CHANNEL_NAME.toString());
        notifications.createNotificationChannel(channel);
    }

    /** The notification itself, posted by {@link ReminderReceiver}. */
    static void showNotification(Context context) {
        createChannel(context);
        NotificationManager notifications =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notifications == null) return;

        DataStore data = new DataStore(context);
        Models.TrainingDay day = data.todayOrNextDay(ArabicText.todayDayIndex());
        String dayName = day == null ? "" : day.arabicName;
        String text = ArabicText.format(context, R.string.reminder_notification_text, dayName);

        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(context, REQUEST_CODE, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        android.app.Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new android.app.Notification.Builder(context, CHANNEL_ID)
                : new android.app.Notification.Builder(context);
        builder.setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(ArabicText.format(context, R.string.reminder_notification_title))
                .setContentText(text)
                .setContentIntent(contentIntent)
                .setAutoCancel(true);
        notifications.notify(NOTIFICATION_ID, builder.build());
    }

    private static PendingIntent pendingIntent(Context context, int flags) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        int resolvedFlags = flags | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, resolvedFlags);
    }

    /** Reminder hour as text, for the settings row. */
    static String reminderHourLabel() {
        return ArabicText.digits(String.format(java.util.Locale.US, "%02d:00", REMINDER_HOUR));
    }
}
