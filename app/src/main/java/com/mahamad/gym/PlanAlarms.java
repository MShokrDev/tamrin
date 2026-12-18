package com.mahamad.gym;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;
import java.util.List;

/**
 * The reminder for a plan.
 *
 * <p>One channel, one place that schedules and one that cancels. A plan is
 * reminded by his own lead time (settings.json, {@code lead}, default
 * {@link #DEFAULT_LEAD_MINUTES}). If the app could not
 * remind him in time (it was closed, the phone was off, or it opens inside the
 * plan's window), the reminder is shown as soon as the app runs, so a missed
 * alarm is never silent.</p>
 */
public final class PlanAlarms {

    private static final String TAG = "PlanAlarms";

    /** The lead used until he picks another in الإعدادات. */
    public static final int DEFAULT_LEAD_MINUTES = Models.Settings.DEFAULT_LEAD_MINUTES;
    /** How long after its time opening the app still counts as arriving at the plan. */
    public static final int DUE_WINDOW_MINUTES = 120;

    public static final String CHANNEL_ID = "plan_reminders";
    public static final String ACTION_ALARM = "com.mahamad.gym.PLAN_ALARM";
    public static final String EXTRA_PLAN_ID = "planId";

    private static final int NOTIFICATION_ID_BASE = 4100;

    private PlanAlarms() {}

    // ------------------------------------------------------------- permission

    /** True when Android will let the app post notifications at all. */
    public static boolean notificationsAllowed(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NotificationManagerCompatShim.areEnabled(context);
        }
        return context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // ------------------------------------------------------------ scheduling

    /**
     * Brings the alarms in line with the plans: everything is cancelled and set
     * again, and any reminder whose moment already passed is shown now.
     */
    public static void syncAll(Context context, List<Models.Plan> plans) {
        int lead = leadMinutes(context);
        long now = System.currentTimeMillis();
        for (Models.Plan plan : plans) {
            cancel(context, plan.id);
            if (!PlanTime.hasReminder(plan)) continue;
            if (PlanTime.dismissedToday(plan, now)) continue;
            Calendar notifyAt = PlanTime.notifyAt(plan, now, lead);
            if (notifyAt == null) continue;
            if (notifyAt.getTimeInMillis() > now) {
                set(context, plan, notifyAt.getTimeInMillis());
            } else if (!PlanTime.alreadyNotified(plan, now)) {
                notifyNow(context, plan);
            }
        }
    }

    public static void schedule(Context context, Models.Plan plan) {
        cancel(context, plan.id);
        if (!PlanTime.hasReminder(plan)) return;
        int lead = leadMinutes(context);
        long now = System.currentTimeMillis();
        Calendar notifyAt = PlanTime.notifyAt(plan, now, lead);
        if (notifyAt == null) return;
        if (notifyAt.getTimeInMillis() > now) {
            set(context, plan, notifyAt.getTimeInMillis());
        }
    }

    /** His chosen lead, from the same settings file everything else reads. */
    public static int leadMinutes(Context context) {
        return new DataStore(context).settings().leadMinutes;
    }

    public static void cancel(Context context, String planId) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        manager.cancel(alarmIntent(context, planId));
    }

    private static void set(Context context, Models.Plan plan, long atMs) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        PendingIntent intent = alarmIntent(context, plan.id);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (manager.canScheduleExactAlarms()) {
                    manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, intent);
                } else {
                    manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, intent);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, intent);
            } else {
                manager.setExact(AlarmManager.RTC_WAKEUP, atMs, intent);
            }
        } catch (SecurityException e) {
            // Android refused the exact alarm: keep the reminder, a little later.
            Log.w(TAG, "exact alarm refused, falling back", e);
            manager.set(AlarmManager.RTC_WAKEUP, atMs, intent);
        }
    }

    private static PendingIntent alarmIntent(Context context, String planId) {
        Intent intent = new Intent(context, PlanAlarmReceiver.class);
        intent.setAction(ACTION_ALARM);
        intent.putExtra(EXTRA_PLAN_ID, planId);
        return PendingIntent.getBroadcast(context, planId.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    // --------------------------------------------------------- notification

    /** Shows the plan's reminder now and remembers that this due time was told. */
    public static void notifyNow(Context context, Models.Plan plan) {
        if (!PlanTime.hasReminder(plan)) return;
        long now = System.currentTimeMillis();
        Calendar due = PlanTime.currentOrNextDue(plan, now, leadMinutes(context));
        if (due == null) return;

        boolean late = now >= due.getTimeInMillis();
        long minutesLeft = Math.max(0, (due.getTimeInMillis() - now) / 60_000L);

        CharSequence text = late
                ? context.getString(R.string.plan_notify_late_text, plan.name)
                : context.getString(R.string.plan_notify_text,
                        ArabicText.minutesPhrase(context, (int) minutesLeft, false), plan.name);

        ensureChannel(context);
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        open.putExtra(EXTRA_PLAN_ID, plan.id);
        PendingIntent tap = PendingIntent.getActivity(context, plan.id.hashCode(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(plan.name)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(tap)
                .setAutoCancel(true)
                .build();
        manager.notify(NOTIFICATION_ID_BASE + plan.id.hashCode(), notification);

        plan.notifiedOn = PlanTime.isoDay(due);
        DataStore data = new DataStore(context);
        data.updatePlan(plan);
        // A plan repeats: the week after this one gets its own alarm now.
        schedule(context, plan);
    }

    public static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) return;
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.plan_channel_name), NotificationManager.IMPORTANCE_HIGH);
        manager.createNotificationChannel(channel);
    }

    /** Whether Android has notifications switched on for the app, on old versions too. */
    private static final class NotificationManagerCompatShim {
        static boolean areEnabled(Context context) {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            return manager == null || manager.areNotificationsEnabled();
        }
    }
}
