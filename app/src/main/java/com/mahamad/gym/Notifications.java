package com.mahamad.gym;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

/**
 * The one place that asks Android for the notification permission and says what
 * state it is in. Nothing else decides whether the app may remind him.
 */
public final class Notifications {

    /** Where the account screen asks from. */
    private static final int REQUEST_NOTIFICATIONS = 7002;

    private Notifications() {}

    /** True when a reminder would actually reach him. */
    public static boolean allowed(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return PlanAlarms.notificationsAllowed(context);
    }

    /** "شغالة", "مقفولة — دوس تشغّلها", or the blocked line when only the phone can fix it. */
    public static String stateLabel(Activity activity) {
        if (allowed(activity)) {
            return ArabicText.format(activity, R.string.notifications_on);
        }
        if (canAsk(activity)) {
            return ArabicText.format(activity, R.string.notifications_off);
        }
        return ArabicText.format(activity, R.string.notifications_blocked);
    }

    /**
     * Asks for the permission when Android still lets the app ask, and opens the
     * phone's own notification page when it does not. Either way the state on the
     * account screen is the truth afterwards.
     */
    public static void request(Activity activity) {
        if (allowed(activity)) {
            openSettings(activity);
            return;
        }
        if (canAsk(activity)) {
            activity.requestPermissions(
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATIONS);
            return;
        }
        openSettings(activity);
    }

    /** True when the platform dialog can still be shown. */
    public static boolean canAsk(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false;
        if (activity.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return activity.shouldShowRequestPermissionRationale(
                android.Manifest.permission.POST_NOTIFICATIONS) || !askedBefore(activity);
    }

    /** Android remembers a refusal; the app keeps its own note of having asked once. */
    private static boolean askedBefore(Activity activity) {
        return activity.getPreferences(Context.MODE_PRIVATE).getBoolean(KEY_ASKED, false);
    }

    /** Called after the dialog closes, so the next refusal goes to the phone's settings. */
    public static void rememberAsked(Activity activity) {
        activity.getPreferences(Context.MODE_PRIVATE).edit().putBoolean(KEY_ASKED, true).apply();
    }

    private static final String KEY_ASKED = "notification_permission_asked";

    /** The app's own notification page in the phone's settings. */
    public static void openSettings(Activity activity) {
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName());
        try {
            activity.startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null));
            activity.startActivity(fallback);
        }
    }

    /** True when the notification channel itself is switched off in the phone's settings. */
    public static boolean channelBlocked(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false;
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return false;
        android.app.NotificationChannel channel = manager.getNotificationChannel(PlanAlarms.CHANNEL_ID);
        return channel != null
                && channel.getImportance() == NotificationManager.IMPORTANCE_NONE;
    }
}
