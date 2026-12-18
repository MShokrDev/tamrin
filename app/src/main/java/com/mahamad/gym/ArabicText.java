package com.mahamad.gym;

import android.content.Context;

import java.util.Calendar;
import java.util.Locale;

/**
 * Arabic text helpers: string lookup with Arabic-Indic digits, data-code to
 * label mapping, and dates written the way the design writes them.
 */
public final class ArabicText {

    private static final char[] ARABIC_DIGITS = {
            '\u0660', '\u0661', '\u0662', '\u0663', '\u0664',
            '\u0665', '\u0666', '\u0667', '\u0668', '\u0669'};

    /** Weekday codes in the order the training week is written, Saturday first. */
    public static final String[] DAY_CODES = {"sat", "sun", "mon", "tue", "wed", "thu", "fri"};

    private static final String[] FULL_DAY_NAMES = {
            "saturday", "sunday", "monday", "tuesday", "wednesday", "thursday", "friday"};

    private static final int[] DAY_NAME_RES = {
            R.string.day_sat, R.string.day_sun, R.string.day_mon, R.string.day_tue,
            R.string.day_wed, R.string.day_thu, R.string.day_fri};

    private static final int[] MONTH_RES = {
            R.string.month_1, R.string.month_2, R.string.month_3, R.string.month_4,
            R.string.month_5, R.string.month_6, R.string.month_7, R.string.month_8,
            R.string.month_9, R.string.month_10, R.string.month_11, R.string.month_12};

    private ArabicText() {}

    /** Looks a string up and converts every Western digit in it to Arabic-Indic. */
    public static String format(Context context, int stringRes, Object... args) {
        String text = args.length == 0
                ? context.getString(stringRes)
                : context.getString(stringRes, args);
        return digits(text);
    }

    public static String digits(String value) {
        if (value == null) return "";
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch >= '0' && ch <= '9') {
                out.append(ARABIC_DIGITS[ch - '0']);
            } else {
                out.append(ch);
            }
        }
        return rangeOrder(out.toString());
    }

    /**
     * A range must read small to large: «١٠-١٢», never «١٢-١٠». The hyphen is neutral,
     * so on a right-to-left page it takes the direction of the line and splits the two
     * numbers around it. One left-to-right mark on each side of the hyphen is what holds
     * the two halves in the order they were written; stronger overrides do not.
     */
    private static String rangeOrder(String value) {
        StringBuilder out = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            boolean before = i > 0 && value.charAt(i - 1) == LEFT_TO_RIGHT_MARK.charAt(0);
            boolean after = i + 1 < value.length()
                    && value.charAt(i + 1) == LEFT_TO_RIGHT_MARK.charAt(0);
            if (ch == '-' && !before && !after) {
                out.append(LEFT_TO_RIGHT_MARK).append(ch).append(LEFT_TO_RIGHT_MARK);
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    private static final String LEFT_TO_RIGHT_MARK = "\u200E";
    /** Embedding: everything between these two marks is laid out left to right. */
    private static final String EMBED_LEFT_TO_RIGHT = "\u202A";
    private static final String POP_DIRECTIONAL = "\u202C";

    /**
     * A prescription as the page should show it: «١٠-١٢» for reps, «٣٠-٤٠ ثانية» for a
     * hold. The range is digit-swapped and held in order on its own, and its unit is put
     * after it with a space, so the Arabic word cannot drag the two numbers round with
     * it the way it did when the whole line sat inside one left-to-right wrapper.
     */
    /**
     * «قبل الموعد بـ ربع ساعة» for the three long leads, and the minutes for the short
     * ones. One place words it, so the row, the dialog and the plan page cannot differ.
     */
    public static String lead(android.app.Activity activity, int minutes) {
        // Every offset says its minutes; «قبل الموعد بـ» takes the dual in the genitive,
        // so two reads «بدقيقتين» rather than «بدقيقتان».
        return format(activity, R.string.lead_minutes,
                minutesPhrase(activity, minutes, true)).toString();
    }

    /**
     * A count of minutes with its noun: «دقيقة» at one, «دقيقتان» at two, «١٠ دقائق» at
     * three to ten, and «دقيقة» again from eleven up. {@code afterPreposition} gives the
     * dual its genitive form, which is what a phrase opening with «بـ» needs.
     */
    public static String minutesPhrase(Context context, int minutes, boolean afterPreposition) {
        if (minutes == 1) return context.getString(R.string.minute_one);
        if (minutes == 2) {
            return context.getString(afterPreposition
                    ? R.string.minute_two_after : R.string.minute_two);
        }
        if (minutes >= 3 && minutes <= 10) {
            return format(context, R.string.minute_few, digits(minutes)).toString();
        }
        return format(context, R.string.minute_many, digits(minutes)).toString();
    }

    /** True when a prescription is a hold in seconds rather than reps, like «٣٠-٤٠ ثانية». */
    public static boolean isHold(String prescription) {
        return prescription != null && prescription.contains("ثانية");
    }

    /**
     * «٤ مجموعات», and for a hold «٢ مجموعات × ٣٠-٤٠ ثانية». The app counts sets: a rep
     * range is no longer asked for, so it is never written next to them.
     */
    public static String setsLine(android.app.Activity activity, int sets, String prescription) {
        String setsText = format(activity, R.string.row_sets, digits(sets)).toString();
        if (!isHold(prescription)) return setsText;
        return format(activity, R.string.row_sets_reps, digits(sets),
                prescription(prescription)).toString();
    }

    public static String prescription(String reps) {
        if (reps == null) return "";
        String trimmed = reps.trim();
        int space = trimmed.indexOf(' ');
        if (space < 0) return digits(trimmed);
        String range = digits(trimmed.substring(0, space));
        // The range is embedded in a left-to-right run of its own: without that, the
        // Arabic word after it pulls the two numbers round and «٣٠-٤٠» reads «٤٠-٣٠».
        return EMBED_LEFT_TO_RIGHT + range + POP_DIRECTIONAL
                + " " + trimmed.substring(space + 1);
    }

    public static String digits(int value) {
        return digits(String.valueOf(value));
    }

    /** Wraps a value in left-to-right marks so ranges such as 10-12 keep their order. */
    /**
     * A run that reads left to right inside the right-to-left page. The override marks
     * are what keep a range like 10-12 from being mirrored into 12-10: the weak marks
     * around it are not enough once the numbers are Arabic-Indic digits.
     */
    public static String leftToRight(String value) {
        return LEFT_TO_RIGHT_MARK + rangeOrder(value) + LEFT_TO_RIGHT_MARK;
    }

    private static final String ALTERNATIVE_PREFIX = "بديل:";

    /** Drops the pack's "بديل:" prefix so a choice reads as a plain exercise name. */
    public static String withoutAlternativePrefix(String arabicName) {
        if (arabicName == null) return "";
        String trimmed = arabicName.trim();
        if (!trimmed.startsWith(ALTERNATIVE_PREFIX)) return trimmed;
        return trimmed.substring(ALTERNATIVE_PREFIX.length()).trim();
    }

    /**
     * How many exercises: a word next to the number, never a bare digit, so a
     * heading cannot be read as ten times the count.
     */
    public static String exerciseCount(Context context, int count) {
        if (count == 1) return context.getString(R.string.library_count_one);
        if (count == 2) return context.getString(R.string.library_count_two);
        int res = count >= 3 && count <= 10 ? R.string.library_count_few : R.string.library_count_many;
        return context.getString(res, digits(count));
    }

    /** How many plans: a word next to the number, the same way exercises are counted. */
    public static String plansCount(Context context, int count) {
        if (count == 1) return context.getString(R.string.plans_count_one);
        if (count == 2) return context.getString(R.string.plans_count_two);
        int res = count >= 3 && count <= 10 ? R.string.plans_count_few : R.string.plans_count_many;
        return context.getString(res, digits(count));
    }

    public static String equipment(Context context, String code) {
        int res = equipmentRes(code);
        return res == 0 ? safe(code) : context.getString(res);
    }

    private static int equipmentRes(String code) {
        if (code == null) return 0;
        switch (code) {
            case "machine": return R.string.equipment_machine;
            case "cable": return R.string.equipment_cable;
            case "dumbbell": return R.string.equipment_dumbbell;
            case "barbell": return R.string.equipment_barbell;
            case "bodyweight": return R.string.equipment_bodyweight;
            default: return 0;
        }
    }

    /**
     * Accepts either the short code ("mon") or the full English day name
     * ("monday"), because the plan file may use either.
     */
    public static String normaliseDayCode(String rawCode) {
        if (rawCode == null) return "";
        String code = rawCode.trim().toLowerCase(Locale.US);
        int index = indexOfDay(code);
        if (index >= 0) return DAY_CODES[index];
        for (int i = 0; i < FULL_DAY_NAMES.length; i++) {
            if (FULL_DAY_NAMES[i].equals(code)) return DAY_CODES[i];
        }
        return code;
    }

    /** "الأحد" for the weekday code "sun"; the code itself when it means nothing. */
    public static String weekdayName(Context context, String code) {
        int index = indexOfDay(code);
        return index < 0 ? safe(code) : context.getString(DAY_NAME_RES[index]);
    }

    public static int indexOfDay(String code) {
        if (code == null) return -1;
        for (int i = 0; i < DAY_CODES.length; i++) {
            if (DAY_CODES[i].equals(code)) return i;
        }
        return -1;
    }

    /** Index into {@link #DAY_CODES} for a {@link Calendar#DAY_OF_WEEK} value. */
    public static int dayIndexForCalendar(int calendarDayOfWeek) {
        switch (calendarDayOfWeek) {
            case Calendar.SATURDAY: return 0;
            case Calendar.SUNDAY: return 1;
            case Calendar.MONDAY: return 2;
            case Calendar.TUESDAY: return 3;
            case Calendar.WEDNESDAY: return 4;
            case Calendar.THURSDAY: return 5;
            default: return 6;
        }
    }

    public static int todayDayIndex() {
        return dayIndexForCalendar(Calendar.getInstance().get(Calendar.DAY_OF_WEEK));
    }

    /** Today as yyyy-MM-dd, the format history.json uses. */
    public static String todayIso() {
        Calendar now = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d",
                now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH));
    }

    /** "الخميس ١٧ ديسمبر" */
    public static String longDate(Context context, String isoDate) {
        DateParts parts = DateParts.parse(isoDate);
        if (parts == null) return safe(isoDate);
        String weekday = context.getString(DAY_NAME_RES[parts.weekdayIndex]);
        return weekday + " " + digits(parts.day) + " " + context.getString(MONTH_RES[parts.month - 1]);
    }

    /** "٦:٣٠ م": the hour and minute as he would say them. */
    public static String clock(Context context, int hour, int minute) {
        int shownHour = hour % 12;
        if (shownHour == 0) shownHour = 12;
        String suffix = context.getString(hour < 12 ? R.string.time_am : R.string.time_pm);
        return digits(shownHour) + ":" + digits(String.format(Locale.US, "%02d", minute))
                + " " + suffix;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    /** Year, month, day and weekday of an ISO date. */
    private static final class DateParts {
        final int year;
        final int month;
        final int day;
        final int weekdayIndex;

        private DateParts(int year, int month, int day, int weekdayIndex) {
            this.year = year;
            this.month = month;
            this.day = day;
            this.weekdayIndex = weekdayIndex;
        }

        static DateParts parse(String isoDate) {
            if (isoDate == null) return null;
            String[] fields = isoDate.trim().split("-");
            if (fields.length != 3) return null;
            try {
                int year = Integer.parseInt(fields[0]);
                int month = Integer.parseInt(fields[1]);
                int day = Integer.parseInt(fields[2]);
                if (month < 1 || month > 12 || day < 1 || day > 31) return null;
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month - 1, day);
                return new DateParts(year, month, day,
                        dayIndexForCalendar(calendar.get(Calendar.DAY_OF_WEEK)));
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }
}
