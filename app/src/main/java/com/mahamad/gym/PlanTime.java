package com.mahamad.gym;

import android.content.Context;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * When a plan is due, and how that moment is written. The plan keeps a plain
 * date and a 24-hour time; everything that turns those into a moment lives here.
 */
public final class PlanTime {

    private static final String ISO_DAY = "yyyy-MM-dd";

    private PlanTime() {}

    /** The moment the plan is due, or null when its date cannot be read. */
    public static Calendar dueAt(Models.Plan plan) {
        Date date = parseDay(plan == null ? null : plan.date);
        if (date == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, plan.hour);
        calendar.set(Calendar.MINUTE, plan.minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }

    /** The moment its reminder is due: the lead time before it. */
    public static Calendar notifyAt(Models.Plan plan) {
        Calendar due = dueAt(plan);
        if (due == null) return null;
        Calendar notify = (Calendar) due.clone();
        notify.add(Calendar.MINUTE, -PlanAlarms.LEAD_MINUTES);
        return notify;
    }

    /** "الخميس ١٧ ديسمبر · ٦:٣٠ م" */
    public static String dueText(Context context, Models.Plan plan) {
        return context.getString(R.string.plan_due, ArabicText.longDate(context, plan.date),
                ArabicText.clock(context, plan.hour, plan.minute));
    }

    /** True while opening the app still counts as arriving at the plan. */
    public static boolean isDueNow(Models.Plan plan, long nowMs) {
        Calendar due = dueAt(plan);
        if (due == null) return false;
        long dueMs = due.getTimeInMillis();
        long windowMs = PlanAlarms.DUE_WINDOW_MINUTES * 60_000L;
        return nowMs >= dueMs - 60_000L && nowMs <= dueMs + windowMs;
    }

    /** True once the plan's own time is behind us. */
    public static boolean hasPassed(Models.Plan plan, long nowMs) {
        Calendar due = dueAt(plan);
        return due != null && nowMs > due.getTimeInMillis();
    }

    /** The reminder for this due time was already shown. */
    public static boolean alreadyNotified(Models.Plan plan) {
        if (plan == null || plan.notifiedAt.isEmpty()) return false;
        Calendar notify = notifyAt(plan);
        return notify != null && plan.notifiedAt.equals(isoOf(notify));
    }

    /** A moment as the stamp plans.json keeps, to the minute. */
    public static String isoOf(Calendar calendar) {
        return new SimpleDateFormat(ISO_DAY + "'T'HH:mm", Locale.US).format(calendar.getTime());
    }

    /** A day as plans.json keeps it. */
    public static String isoDay(int year, int monthZeroBased, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
    }

    private static Date parseDay(String isoDay) {
        if (isoDay == null || isoDay.trim().isEmpty()) return null;
        SimpleDateFormat format = new SimpleDateFormat(ISO_DAY, Locale.US);
        format.setLenient(false);
        try {
            return format.parse(isoDay.trim());
        } catch (ParseException e) {
            return null;
        }
    }
}
