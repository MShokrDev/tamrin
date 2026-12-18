package com.mahamad.gym;

import android.app.Activity;

/**
 * How long an exercise takes, and how long a plan of them takes. Worked out in one
 * place so the exercise page, the plan's page and the plan's card on خططي can never
 * disagree about the same exercise.
 *
 * <p>Reps cost {@link #SECONDS_PER_REP} seconds each and a hold costs its own seconds.
 * Rest is {@link #REST_SECONDS} after every set but the last, because the last set is
 * the end of the exercise.</p>
 *
 * <p>The estimate is not printed anywhere in the app for now: the screens show the sets
 * and nothing about time. The arithmetic stays because it is what the catalogue's own
 * {@code set_seconds} means, and it is checked by the tests against that data.</p>
 */
final class ExerciseTime {

    /** One repetition, at the pace the estimate assumes. */
    static final int SECONDS_PER_REP = 3;
    /** The rest between two sets, counted once between every pair. */
    static final int REST_SECONDS = 60;

    private ExerciseTime() {}

    /** Seconds the exercise takes: its sets, its work per set, and the rests between them. */
    static int seconds(Models.Exercise exercise) {
        if (exercise == null) return 0;
        int sets = Math.max(1, exercise.defaultSets);
        return sets * workSeconds(exercise) + (sets - 1) * REST_SECONDS;
    }

    /** Seconds the whole plan takes: every exercise in it, added up. */
    static int planSeconds(DataStore data, Models.Plan plan) {
        int total = 0;
        for (String id : plan.exerciseIds) total += seconds(data.exerciseById(id));
        return total;
    }

    /**
     * Seconds of work in one set, read from the catalogue's {@code set_seconds}: that
     * field is the one place a set's length is decided. A catalogue older than the field
     * has none, so its prescription is worked out instead, the same way the field was.
     */
    static int workSeconds(Models.Exercise exercise) {
        if (exercise.setSeconds > 0) return exercise.setSeconds;
        return workSecondsFromPrescription(exercise.defaultReps);
    }

    /**
     * Seconds of work in one set, worked out from the prescription. A range counts as its
     * midpoint, so «١٠-١٢» is eleven reps; a prescription in seconds, like the plank's
     * «٣٠-٤٠ ثانية», is already work.
     */
    static int workSecondsFromPrescription(String reps) {
        if (reps == null || reps.trim().isEmpty()) return 0;
        boolean timed = reps.contains(SECONDS_WORD);
        int low = -1;
        int high = -1;
        java.util.regex.Matcher matcher = NUMBER.matcher(reps);
        while (matcher.find()) {
            int value = Integer.parseInt(matcher.group());
            if (low < 0) low = value;
            else if (high < 0) high = value;
        }
        if (low < 0) return 0;
        int middle = high < 0 ? low : Math.round((low + high) / 2f);
        return timed ? middle : middle * SECONDS_PER_REP;
    }

    /** Whole minutes, never less than one: an estimate that says zero is not an estimate. */
    static int minutes(int seconds) {
        return Math.max(1, Math.round(seconds / 60f));
    }

    /**
     * «حوالي ٦ دقايق»: the one wording every screen uses. Arabic counts its minutes
     * differently at one, two, a few and many, so the words change and the number does
     * not.
     */
    static CharSequence text(Activity activity, int seconds) {
        int minutes = minutes(seconds);
        if (minutes == 1) return ArabicText.format(activity, R.string.exercise_time_one);
        if (minutes == 2) return ArabicText.format(activity, R.string.exercise_time_two);
        if (minutes <= 10) {
            return ArabicText.format(activity, R.string.exercise_time_few,
                    ArabicText.digits(minutes));
        }
        return ArabicText.format(activity, R.string.exercise_time_many,
                ArabicText.digits(minutes));
    }

    /** The word a prescription uses for a hold: «٣٠-٤٠ ثانية». */
    private static final String SECONDS_WORD = "ثانية";
    private static final java.util.regex.Pattern NUMBER =
            java.util.regex.Pattern.compile("\\d+");
}
