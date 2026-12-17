package com.mahamad.gym;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Finds out whether a newer build exists, from the public releases of the repo.
 *
 * <p>No account, no token, no secret: one HTTPS GET to GitHub's public API, read
 * and thrown away. The comparison is strict: a release only counts when its tag
 * parses and is newer in both the version name and the version code, so an older,
 * equal or unreadable tag never offers an update.</p>
 */
public final class UpdateChecker {

    private static final String TAG = "UpdateChecker";
    private static final String LATEST_URL =
            "https://api.github.com/repos/MShokrDev/tamrin/releases/latest";
    private static final int TIMEOUT_MS = 8000;
    private static final int BUFFER = 8192;

    /** How often the automatic check may run. */
    public static final long AUTO_INTERVAL_MS = 6 * 60 * 60 * 1000L;

    /** Where the release JSON comes from. The app uses the network; tests replace it. */
    public interface Releases {
        String latestJson() throws IOException;
    }

    /** A release we can read, already compared against this build. */
    public static final class Release {
        public String version = "";
        public String notes = "";
        public String apkUrl = "";
    }

    /** The tag did not say a version we can compare, so we cannot judge the release. */
    public static final class UnreadableRelease extends IOException {
        UnreadableRelease(String message) {
            super(message);
        }
    }

    static Releases releases = new HttpReleases();

    private UpdateChecker() {}

    /**
     * Checks once, now, on this thread, and records the result in {@link UpdateState}.
     * Returns the state it ended in. Never throws: a failure is a state, not a crash.
     */
    public static int checkNow(Context context, DataStore data) {
        UpdateState.set(UpdateState.CHECKING, "", "", "");
        String installed = AppVersion.name(context);
        int installedCode = versionCode(context);
        try {
            Release release = readLatest(releases.latestJson());
            if (!isNewer(release.version, installed, installedCode)) {
                UpdateState.set(UpdateState.UP_TO_DATE, "", "", "");
            } else if (release.version.equals(data.settings().skippedVersion)) {
                // He said «بعدين» to this one: it stays available, but it does not ask.
                UpdateState.set(UpdateState.AVAILABLE, release.version, release.notes,
                        release.apkUrl);
            } else {
                UpdateState.set(UpdateState.AVAILABLE, release.version, release.notes,
                        release.apkUrl);
            }
        } catch (IOException e) {
            Log.w(TAG, "the update check did not work", e);
            UpdateState.set(UpdateState.FAILED, "", "", "");
        } catch (JSONException e) {
            Log.w(TAG, "the release reply was not what we expected", e);
            UpdateState.set(UpdateState.FAILED, "", "", "");
        }
        data.settings().lastCheckMs = System.currentTimeMillis();
        data.saveSettings();
        return UpdateState.status();
    }

    /** Runs {@link #checkNow} off the main thread, then calls {@code then} on it. */
    public static void checkInBackground(final Context context, final DataStore data,
                                         final Runnable then) {
        UpdateState.set(UpdateState.CHECKING, "", "", "");
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override public void run() {
                checkNow(context, data);
                if (then != null) main.post(then);
            }
        }, "update-check").start();
    }

    /** True when the automatic check is due: automatic mode, and a few hours since the last one. */
    public static boolean autoCheckDue(Models.Settings settings, long nowMs) {
        if (!Models.Settings.UPDATE_AUTO.equals(settings.updateMode)) return false;
        return nowMs - settings.lastCheckMs >= AUTO_INTERVAL_MS;
    }

    /** The release the reply describes, with its tag turned into a version. */
    static Release readLatest(String json) throws IOException, JSONException {
        JSONObject root = new JSONObject(json == null ? "" : json);
        Release release = new Release();
        String tag = root.optString("tag_name", "");
        if (parseVersion(tag) == null) {
            throw new UnreadableRelease("tag: " + tag);
        }
        release.version = displayVersion(tag);
        release.notes = root.optString("body", "").trim();
        JSONArray assets = root.optJSONArray("assets");
        for (int i = 0; assets != null && i < assets.length(); i++) {
            JSONObject asset = assets.optJSONObject(i);
            if (asset == null) continue;
            String name = asset.optString("name", "");
            String url = asset.optString("browser_download_url", "");
            if (name.endsWith(".apk") && !url.isEmpty()) {
                release.apkUrl = url;
                break;
            }
        }
        return release;
    }

    /** "v1.9.4" written as "1.9.4": the tag's letter is not part of the version. */
    static String displayVersion(String tag) {
        String text = tag == null ? "" : tag.trim();
        if (text.startsWith("v") || text.startsWith("V")) text = text.substring(1);
        return text;
    }

    /** "v1.9.4" or "1.9.4" as {1, 9, 4}; null when the tag is not a version at all. */
    public static int[] parseVersion(String tag) {
        if (tag == null) return null;
        String text = tag.trim();
        if (text.startsWith("v") || text.startsWith("V")) text = text.substring(1);
        String[] parts = text.split("\\.");
        if (parts.length < 2 || parts.length > 3) return null;
        int[] version = new int[3];
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty() || parts[i].length() > 4) return null;
            for (int c = 0; c < parts[i].length(); c++) {
                if (!Character.isDigit(parts[i].charAt(c))) return null;
            }
            version[i] = Integer.parseInt(parts[i]);
        }
        return version;
    }

    /**
     * Strictly newer than this build, by version name and by version code. An
     * unreadable release version is never newer, and neither is an equal one.
     */
    public static boolean isNewer(String releaseVersion, String installedVersion, int installedCode) {
        int[] release = parseVersion(releaseVersion);
        if (release == null) return false;
        int[] installed = parseVersion(installedVersion);
        if (installed == null) return false;
        return compare(release, installed) > 0 && code(release) > installedCode;
    }

    /** The version code a version name implies: 1.9.4 is 10904. */
    static int code(int[] version) {
        return version[0] * 10000 + version[1] * 100 + version[2];
    }

    private static int compare(int[] left, int[] right) {
        for (int i = 0; i < 3; i++) {
            if (left[i] != right[i]) return left[i] < right[i] ? -1 : 1;
        }
        return 0;
    }

    /** This build's version code, as the manifest declares it. */
    public static int versionCode(Context context) {
        try {
            return context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    /** The real thing: one HTTPS GET, no credentials, no cookies. */
    static final class HttpReleases implements Releases {
        @Override public String latestJson() throws IOException {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(LATEST_URL).openConnection();
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setRequestProperty("Accept", "application/vnd.github+json");
                connection.setUseCaches(false);
                int code = connection.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP " + code);
                }
                InputStream in = connection.getInputStream();
                try {
                    return readAll(in);
                } finally {
                    in.close();
                }
            } finally {
                if (connection != null) connection.disconnect();
            }
        }

        private static String readAll(InputStream in) throws IOException {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[BUFFER];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return out.toString("UTF-8");
        }
    }

    // ------------------------------------------------------------- download

    /** Progress of a download, as a percentage from 0 to 100. */
    public interface Progress {
        void onProgress(int percent);
    }

    /** Downloads the release APK into the app's own cache, so the installer can read it. */
    public static File download(String url, File target, Progress progress) throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
            long total = connection.getContentLength();
            File folder = target.getParentFile();
            if (folder != null && !folder.exists() && !folder.mkdirs()) {
                throw new IOException("no folder for the download");
            }
            InputStream in = connection.getInputStream();
            OutputStream out = new FileOutputStream(target);
            try {
                byte[] buffer = new byte[BUFFER];
                long done = 0;
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                    done += read;
                    if (progress != null && total > 0) {
                        progress.onProgress((int) Math.min(100, done * 100 / total));
                    }
                }
                out.flush();
            } finally {
                out.close();
                in.close();
            }
            if (progress != null) progress.onProgress(100);
            return target;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
