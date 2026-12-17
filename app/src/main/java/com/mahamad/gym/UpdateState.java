package com.mahamad.gym;

/**
 * What the last update check found. One app, one screen, so it lives here rather
 * than in the data folder: it is a fact about the network at a moment, not
 * something he edits. {@link UpdateChecker} writes it, الإعدادات reads it.
 */
public final class UpdateState {

    /** No check has run since the app started. */
    public static final int UNKNOWN = 0;
    /** A check is running right now. */
    public static final int CHECKING = 1;
    /** The check worked and this build is the newest. */
    public static final int UP_TO_DATE = 2;
    /** The check worked and there is a newer build. */
    public static final int AVAILABLE = 3;
    /** The check did not work; {@link #reason()} says why. */
    public static final int FAILED = 4;

    /** The server answered, but not with a release: the status code is the detail. */
    public static final int REASON_HTTP = 2;
    /** The server did not answer in time. */
    public static final int REASON_TIMEOUT = 3;
    /** The reply was not something we could read as a release. */
    public static final int REASON_PARSE = 4;
    /** Anything else, such as a connection dropped mid-answer. */
    public static final int REASON_UNKNOWN = 5;
    /** The request failed and the phone itself has no usable network. */
    public static final int REASON_OFFLINE = 6;
    /**
     * The request failed at the network, while the phone reports a working network:
     * this app is not allowed to use it. Some phones carry a per-app switch for that,
     * and only the phone can grant it, so the row offers the screen.
     */
    public static final int REASON_BLOCKED = 7;

    private static volatile int status = UNKNOWN;
    private static volatile int reason = 0;
    private static volatile String detail = "";
    private static volatile String version = "";
    private static volatile String notes = "";
    private static volatile String apkUrl = "";
    private static volatile String pageUrl = "";

    public static int status() {
        return status;
    }

    /** Why the last check failed, one of the REASON_ constants; 0 when it did not. */
    public static int reason() {
        return reason;
    }

    /** The status code of a failed reply, when there was one. */
    public static String detail() {
        return detail;
    }

    /** The version on offer, or "" when there is none. */
    public static String version() {
        return version;
    }

    /** The release notes, as the release wrote them. */
    public static String notes() {
        return notes;
    }

    /** The APK asset, when the release named one; empty on the atom fallback. */
    public static String apkUrl() {
        return apkUrl;
    }

    /** The release's page, which is the way in when there is no asset to fetch. */
    public static String pageUrl() {
        return pageUrl;
    }

    static void set(int newStatus, String newVersion, String newNotes, String newApkUrl,
                    String newPageUrl) {
        status = newStatus;
        reason = 0;
        detail = "";
        version = newVersion == null ? "" : newVersion;
        notes = newNotes == null ? "" : newNotes;
        apkUrl = newApkUrl == null ? "" : newApkUrl;
        pageUrl = newPageUrl == null ? "" : newPageUrl;
    }

    static void setFailed(int newReason, String newDetail) {
        status = FAILED;
        reason = newReason;
        detail = newDetail == null ? "" : newDetail;
        version = "";
        notes = "";
        apkUrl = "";
        pageUrl = "";
    }

    /** Back to the start: used when a check begins, and by the tests. */
    public static void reset() {
        set(UNKNOWN, "", "", "", "");
    }

    private UpdateState() {}
}
