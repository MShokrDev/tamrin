package com.mahamad.gym;

import android.content.Context;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * When a plan comes round.
 *
 * <p>A plan repeats every week on one weekday at one time. Everything that turns
 * that into a moment lives here: the next time it is due, when its reminder is
 * due, and how both are written.</p>
 */
public final class PlanTime {

    private static final String ISO_DAY = "yyyy-MM-dd";

    private PlanTime() {}

    /**
     * The next moment the plan is due, counting from {@code nowMs}: today when its
     * weekday and time are still ahead, otherwise the same weekday next week.
     */
    public static Calendar nextDue(Models.Plan plan, long nowMs) {
        if (plan == null || !plan.appointment) return null;
        int weekday = ArabicText.indexOfDay(plan.weekday);
        if (weekday < 0) return null;
        Calendar candidate = Calendar.getInstance();
        candidate.setTimeInMillis(nowMs);
        candidate.set(Calendar.HOUR_OF_DAY, plan.hour);
        candidate.set(Calendar.MINUTE, plan.minute);
        candidate.set(Calendar.SECOND, 0);
        candidate.set(Calendar.MILLISECOND, 0);
        for (int step = 0; step < 8; step++) {
            if (ArabicText.dayIndexForCalendar(candidate.get(Calendar.DAY_OF_WEEK)) == weekday
                    && candidate.getTimeInMillis() >= nowMs) {
                return candidate;
            }
            candidate.add(Calendar.DAY_OF_MONTH, 1);
            candidate.set(Calendar.HOUR_OF_DAY, plan.hour);
            candidate.set(Calendar.MINUTE, plan.minute);
        }
        return null;
    }

    /** The next moment it is due, from now. */
    public static Calendar dueAt(Models.Plan plan) {
        return nextDue(plan, System.currentTimeMillis());
    }

    /** When its reminder is due: his chosen lead before the next time it is due. */
    public static Calendar notifyAt(Models.Plan plan, long nowMs, int leadMinutes) {
        Calendar due = nextDue(plan, nowMs);
        if (due == null) return null;
        Calendar notify = (Calendar) due.clone();
        notify.add(Calendar.MINUTE, -leadMinutes);
        return notify;
    }

    /** True when this plan can ever remind him: it has a time and its reminder is on. */
    public static boolean hasReminder(Models.Plan plan) {
        return plan != null && plan.appointment && plan.reminder;
    }

    /** "كل يوم الأحد · ٧:٣٠ م", or «بدون موعد» for a plan he opens whenever he likes. */
    public static String dueText(Context context, Models.Plan plan) {
        if (plan == null || !plan.appointment) {
            return ArabicText.format(context, R.string.plan_no_appointment);
        }
        return context.getString(R.string.plan_due,
                context.getString(R.string.plan_every_day,
                        ArabicText.weekdayName(context, plan.weekday)),
                ArabicText.clock(context, plan.hour, plan.minute));
    }

    /** "الجاي: الأحد ٢٠ ديسمبر", or a dash when the weekday makes no sense. */
    public static String nextText(Context context, Models.Plan plan, long nowMs) {
        Calendar next = nextDue(plan, nowMs);
        if (next == null) return ArabicText.format(context, R.string.value_unknown);
        return context.getString(R.string.plan_next,
                ArabicText.longDate(context, isoDay(next)));
    }

    /**
     * Today's moment for this plan, whether or not it has already passed. Null when
     * today is not its weekday.
     */
    public static Calendar todayOccurrence(Models.Plan plan, long nowMs) {
        if (plan == null || !plan.appointment) return null;
        int weekday = ArabicText.indexOfDay(plan.weekday);
        if (weekday < 0) return null;
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(nowMs);
        if (ArabicText.dayIndexForCalendar(today.get(Calendar.DAY_OF_WEEK)) != weekday) return null;
        today.set(Calendar.HOUR_OF_DAY, plan.hour);
        today.set(Calendar.MINUTE, plan.minute);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return today;
    }

    /** The moment the app is dealing with now: this week's while it is on, else the next. */
    public static Calendar currentOrNextDue(Models.Plan plan, long nowMs, int leadMinutes) {
        Calendar today = todayOccurrence(plan, nowMs);
        if (today != null) {
            long dueMs = today.getTimeInMillis();
            if (nowMs >= dueMs - leadMinutes * 60_000L
                    && nowMs <= dueMs + PlanAlarms.DUE_WINDOW_MINUTES * 60_000L) {
                return today;
            }
        }
        return nextDue(plan, nowMs);
    }

    /** True when he answered «بعدين» to this week's plan, so it must not ask again. */
    public static boolean dismissedToday(Models.Plan plan, long nowMs) {
        if (plan == null || plan.dismissedOn.isEmpty()) return false;
        Calendar today = todayOccurrence(plan, nowMs);
        return today != null && plan.dismissedOn.equals(isoDay(today));
    }

    /** True while opening the app still counts as arriving at this week's plan. */
    public static boolean isDueNow(Models.Plan plan, long nowMs) {
        Calendar due = todayOccurrence(plan, nowMs);
        if (due == null) return false;
        long dueMs = due.getTimeInMillis();
        long windowMs = PlanAlarms.DUE_WINDOW_MINUTES * 60_000L;
        return nowMs >= dueMs - 60_000L && nowMs <= dueMs + windowMs;
    }

    /** The reminder for this week was already shown. */
    public static boolean alreadyNotified(Models.Plan plan, long nowMs) {
        if (plan == null || plan.notifiedOn.isEmpty()) return false;
        Calendar due = currentOrNextDue(plan, nowMs, 0);
        return due != null && plan.notifiedOn.equals(isoDay(due));
    }

    /** A day as plans.json keeps it. */
    public static String isoDay(Calendar calendar) {
        return new SimpleDateFormat(ISO_DAY, Locale.US).format(calendar.getTime());
    }

    /** A day as plans.json keeps it. */
    public static String isoDay(int year, int monthZeroBased, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
    }

    /** Kept for the plan file's older shape; not used for anything new. */
    static Date parseDay(String isoDay) {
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
