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
    /** The check did not work: offline, rate limited, or a reply we could not read. */
    public static final int FAILED = 4;

    private static volatile int status = UNKNOWN;
    private static volatile String version = "";
    private static volatile String notes = "";
    private static volatile String apkUrl = "";

    public static int status() {
        return status;
    }

    /** The version on offer, or "" when there is none. */
    public static String version() {
        return version;
    }

    /** The release notes, as the release wrote them. */
    public static String notes() {
        return notes;
    }

    public static String apkUrl() {
        return apkUrl;
    }

    static void set(int newStatus, String newVersion, String newNotes, String newApkUrl) {
        status = newStatus;
        version = newVersion == null ? "" : newVersion;
        notes = newNotes == null ? "" : newNotes;
        apkUrl = newApkUrl == null ? "" : newApkUrl;
    }

    /** Back to the start: used when a check begins, and by the tests. */
    public static void reset() {
        set(UNKNOWN, "", "", "");
    }

    private UpdateState() {}
}
