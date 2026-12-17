package com.mahamad.gym;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;

/**
 * Finds out whether a newer build exists, from the public releases of the repo.
 *
 * <p>No account, no token, no secret. It asks GitHub's API first; when that fails
 * it tries again once after a short pause, and then falls back to the public atom
 * feed of the releases, which has no API quota. Every failure keeps its reason,
 * so the row can say what actually happened instead of a shrug.</p>
 */
public final class UpdateChecker {

    private static final String TAG = "UpdateChecker";
    static final String API_URL = "https://api.github.com/repos/MShokrDev/tamrin/releases/latest";
    static final String ATOM_URL = "https://github.com/MShokrDev/tamrin/releases.atom";
    /** GitHub wants a client it can name; an anonymous default agent gets throttled. */
    static final String USER_AGENT = "Tamrin-Android/" + "1";
    static final int TIMEOUT_MS = 10000;
    private static final int BUFFER = 8192;

    /** How often the automatic check may run. */
    public static final long AUTO_INTERVAL_MS = 6 * 60 * 60 * 1000L;

    /** Where a reply comes from. The app uses the network; the tests put their own here. */
    public interface Releases {
        String fetch() throws IOException;
    }

    /** A release we can read, already compared against this build. */
    public static final class Release {
        public String version = "";
        public String notes = "";
        /** The APK asset, when the API named one. Empty on the atom fallback. */
        public String apkUrl = "";
        /** The release's page, which is always worth opening when there is no asset. */
        public String pageUrl = "";
    }

    /** A failed check that knows why it failed. */
    static final class CheckFailed extends IOException {
        final int reason;
        final String detail;

        CheckFailed(int reason, String detail) {
            super(reason + " " + detail);
            this.reason = reason;
            this.detail = detail == null ? "" : detail;
        }
    }

    static Releases api = new HttpReleases(API_URL);
    static Releases atom = new HttpReleases(ATOM_URL);
    /** The pause before the one retry; the tests set it to nothing. */
    static long retryDelayMs = 500;

    private UpdateChecker() {}

    /**
     * Checks once, now, on this thread, and records the result in {@link UpdateState}.
     * Returns the state it ended in. Never throws: a failure is a state, not a crash.
     */
    public static int checkNow(Context context, DataStore data) {
        UpdateState.set(UpdateState.CHECKING, "", "", "", "");
        CheckFailed last = askApi(context);
        if (last == null) return UpdateState.status();
        CheckFailed fromAtom = askAtom(context);
        if (fromAtom == null) return UpdateState.status();
        return failed(last.reason, last.detail);
    }

    /** The API, twice: a single retry after a pause, then the last failure is returned. */
    private static CheckFailed askApi(Context context) {
        CheckFailed last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                applyRelease(context, readLatest(api.fetch()));
                return null;
            } catch (CheckFailed e) {
                last = e;
            } catch (IOException e) {
                last = new CheckFailed(reasonFor(e, context), e.getClass().getSimpleName());
            } catch (JSONException e) {
                last = new CheckFailed(UpdateState.REASON_PARSE, e.getMessage());
            }
            if (attempt == 0 && retryDelayMs > 0) {
                try {
                    Thread.sleep(retryDelayMs);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return last;
    }

    /** The atom feed: no API quota, so it still answers when the API is throttled. */
    private static CheckFailed askAtom(Context context) {
        try {
            applyRelease(context, readAtom(atom.fetch()));
            return null;
        } catch (CheckFailed e) {
            return e;
        } catch (IOException e) {
            return new CheckFailed(reasonFor(e, context), e.getClass().getSimpleName());
        } catch (XmlPullParserException e) {
            return new CheckFailed(UpdateState.REASON_PARSE, e.getMessage());
        }
    }

    /** The state a release puts us in: on offer when strictly newer, otherwise current. */
    private static void applyRelease(Context context, Release release) {
        if (isNewer(release.version, AppVersion.name(context), versionCode(context))) {
            UpdateState.set(UpdateState.AVAILABLE, release.version, release.notes, release.apkUrl,
                    release.pageUrl);
        } else {
            UpdateState.set(UpdateState.UP_TO_DATE, "", "", "", "");
        }
    }

    private static int failed(int reason, String detail) {
        Log.w(TAG, "the update check did not work: " + reason + " " + detail);
        UpdateState.setFailed(reason, detail);
        return UpdateState.status();
    }

    /** Runs {@link #checkNow} off the main thread, then calls {@code then} on it. */
    public static void checkInBackground(final Context context, final DataStore data,
                                         final Runnable then) {
        UpdateState.set(UpdateState.CHECKING, "", "", "", "");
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

    /**
     * Why a request failed.
     *
     * <p>The system's network state is never a gate: the request is always made. It
     * is only used afterwards, to tell two failures apart that look the same from
     * inside the request. A name that will not resolve or a refused connection on a
     * phone whose network is up means this app is blocked from the network by the
     * phone's own per-app switch; the same failure with no network up is the phone
     * being offline.</p>
     */
    static int reasonFor(IOException e, Context context) {
        if (e instanceof SocketTimeoutException) return UpdateState.REASON_TIMEOUT;
        if (e instanceof UnknownHostException || e instanceof ConnectException) {
            return networkAvailable(context) ? UpdateState.REASON_BLOCKED : UpdateState.REASON_OFFLINE;
        }
        return UpdateState.REASON_UNKNOWN;
    }

    /** Whether the phone reports a usable network right now. Never used to skip a request. */
    static boolean networkAvailable(Context context) {
        ConnectivityManager manager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) return false;
        NetworkInfo info = manager.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    /** The release the API reply describes, with its tag turned into a version. */
    static Release readLatest(String json) throws IOException, JSONException {
        JSONObject root = new JSONObject(json == null ? "" : json);
        Release release = new Release();
        String tag = root.optString("tag_name", "");
        if (parseVersion(tag) == null) throw new CheckFailed(UpdateState.REASON_PARSE, tag);
        release.version = displayVersion(tag);
        release.notes = root.optString("body", "").trim();
        release.pageUrl = root.optString("html_url", "");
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

    /** The newest entry of the releases atom feed. It carries no asset, only the page. */
    static Release readAtom(String xml) throws IOException, XmlPullParserException {
        XmlPullParser parser = android.util.Xml.newPullParser();
        parser.setInput(new java.io.StringReader(xml == null ? "" : xml));
        Release release = new Release();
        boolean inEntry = false;
        StringBuilder notes = new StringBuilder();
        boolean inContent = false;
        for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT;
             event = parser.next()) {
            String name = parser.getName();
            if (event == XmlPullParser.START_TAG && "entry".equals(name)) {
                inEntry = true;
            } else if (event == XmlPullParser.END_TAG && "entry".equals(name)) {
                break;
            } else if (!inEntry) {
                continue;
            } else if (event == XmlPullParser.START_TAG && "title".equals(name)) {
                release.version = versionFromTitle(parser.nextText());
            } else if (event == XmlPullParser.START_TAG && "link".equals(name)) {
                String rel = parser.getAttributeValue(null, "rel");
                String href = parser.getAttributeValue(null, "href");
                if (href != null && (rel == null || "alternate".equals(rel))) {
                    release.pageUrl = href;
                }
            } else if (event == XmlPullParser.START_TAG && "content".equals(name)) {
                inContent = true;
            } else if (event == XmlPullParser.END_TAG && "content".equals(name)) {
                inContent = false;
            } else if (inContent && event == XmlPullParser.TEXT) {
                notes.append(parser.getText());
            }
        }
        if (parseVersion(release.version) == null) {
            throw new CheckFailed(UpdateState.REASON_PARSE, "atom: " + release.version);
        }
        release.notes = htmlToText(notes.toString()).trim();
        return release;
    }

    /** The atom content is HTML; he reads it as text. */
    static String htmlToText(String html) {
        String text = html.replaceAll("(?s)<[^>]*>", " ");
        text = text.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ");
        return text.replaceAll("[ \\t]+", " ").replaceAll("\\n\\s*\\n+", "\n");
    }

    /**
     * The version inside a feed title. GitHub writes the release's own title there,
     * such as "تمرينتى 1.9.5", not the bare tag, so the number is what we take.
     */
    static String versionFromTitle(String title) {
        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("(\\d+(?:\\.\\d+){1,2})").matcher(title == null ? "" : title);
        String found = "";
        while (matcher.find()) found = matcher.group(1);
        return found;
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
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }

    /** The real thing: one HTTPS GET, named client, explicit timeouts, no credentials. */
    static final class HttpReleases implements Releases {
        private final String url;

        HttpReleases(String url) {
            this.url = url;
        }

        @Override public String fetch() throws IOException {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                connection.setRequestProperty("User-Agent", USER_AGENT);
                connection.setRequestProperty("Accept", "application/vnd.github+json, application/atom+xml");
                connection.setUseCaches(false);
                int code = connection.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    throw new CheckFailed(UpdateState.REASON_HTTP, String.valueOf(code));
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
            connection.setRequestProperty("User-Agent", USER_AGENT);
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
