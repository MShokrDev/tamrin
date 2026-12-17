package com.mahamad.gym;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.io.File;

/**
 * The last step of an update: hand the APK to the phone's installer.
 *
 * <p>Android always asks him to confirm the install himself; this app only opens
 * the installer. On Android 8 and newer the app also needs his permission to
 * install apps at all, and when it does not have it this sends him to the one
 * screen that grants it instead of failing quietly.</p>
 */
public final class UpdateInstaller {

    private UpdateInstaller() {}

    /** True when the phone will let this app pass an APK to its installer. */
    public static boolean allowed(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                || context.getPackageManager().canRequestPackageInstalls();
    }

    /** Opens the phone's screen that allows installing apps from this app. */
    public static void askForPermission(Activity activity) {
        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + activity.getPackageName()));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }

    /** Opens the installer on the downloaded file. It still asks him to confirm. */
    public static void install(Activity activity, File apk) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(ApkProvider.uriFor(apk), ApkProvider.MIME);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }
}
