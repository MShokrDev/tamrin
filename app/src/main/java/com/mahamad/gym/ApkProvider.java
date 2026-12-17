package com.mahamad.gym;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Hands the downloaded APK to the system installer.
 *
 * <p>Android will not open a plain file path for another app any more, so the file
 * is served as a content URI from this app's own cache. Nothing else is exposed:
 * the provider is not exported and only answers for the files in its own folder.</p>
 */
public final class ApkProvider extends ContentProvider {

    public static final String AUTHORITY = "com.mahamad.gym.apks";
    public static final String MIME = "application/vnd.android.package-archive";
    private static final String PREFIX = "tamrin-";
    private static final String APK_EXTENSION = ".apk";

    /** Where downloads are kept: the app's cache, which Android may clear. */
    public static File updatesDir(Context context) {
        return new File(context.getCacheDir(), "updates");
    }

    /** What a downloaded update is called: tamrin-<version>.apk. */
    public static String fileNameFor(String version) {
        return PREFIX + version + APK_EXTENSION;
    }

    /**
     * Deletes every downloaded APK except the one for {@code keepVersion}, which is the
     * build now running and may still be needed. Other files are left alone, a missing
     * folder is not an error, and a file that will not delete is simply skipped.
     *
     * <p>Call this off the main thread.</p>
     */
    public static void prune(Context context, String keepVersion) {
        String keep = fileNameFor(keepVersion);
        for (File file : apkFiles(context)) {
            if (file.getName().equalsIgnoreCase(keep)) continue;
            deleteQuietly(file);
        }
    }

    /** Deletes every downloaded APK, so a new download starts from an empty folder. */
    public static void clear(Context context) {
        for (File file : apkFiles(context)) {
            deleteQuietly(file);
        }
    }

    /** The APKs in the download folder, or none when there is no folder yet. */
    private static File[] apkFiles(Context context) {
        File[] files = updatesDir(context).listFiles();
        if (files == null) return new File[0];
        java.util.List<File> apks = new java.util.ArrayList<File>();
        for (File file : files) {
            if (!file.isFile()) continue;
            if (!file.getName().toLowerCase(java.util.Locale.US).endsWith(APK_EXTENSION)) continue;
            apks.add(file);
        }
        return apks.toArray(new File[0]);
    }

    private static void deleteQuietly(File file) {
        try {
            file.delete();
        } catch (RuntimeException ignored) {
            // A file the system holds open is not worth failing a start over.
        }
    }

    /** The URI the installer opens for this file. */
    public static Uri uriFor(File file) {
        return new Uri.Builder().scheme("content").authority(AUTHORITY)
                .appendPath(file.getName()).build();
    }

    @Override public boolean onCreate() {
        return true;
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        Context context = getContext();
        if (context == null) throw new FileNotFoundException("no context");
        String name = uri.getLastPathSegment();
        File file = new File(updatesDir(context), name == null ? "" : name);
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public String getType(Uri uri) {
        return MIME;
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection,
                                  String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override public int update(Uri uri, ContentValues values, String selection,
                                String[] selectionArgs) {
        return 0;
    }
}
