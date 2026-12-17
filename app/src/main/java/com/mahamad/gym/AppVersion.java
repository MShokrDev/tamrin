package com.mahamad.gym;

import android.content.Context;
import android.content.pm.PackageManager;

/**
 * The version the phone actually installed, read from the package itself.
 * Nothing here is stored in the data folder: a version is a fact about the build,
 * so it cannot go stale or be edited by hand.
 */
public final class AppVersion {

    /** The installed versionName, or "" when the package cannot be read. */
    public static String name(Context context) {
        try {
            String name = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).versionName;
            return name == null ? "" : name;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    private AppVersion() {}
}
