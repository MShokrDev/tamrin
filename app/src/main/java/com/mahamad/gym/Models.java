package com.mahamad.gym;

import java.util.ArrayList;
import java.util.List;

/**
 * Plain data holders that mirror the JSON files in the data folder. They carry
 * no behaviour: parsing and saving live in {@link DataStore}, decisions live in
 * the screens and in {@link WorkoutSession}.
 */
public final class Models {

    /** One entry of exercises.json. */
    public static final class Exercise {
        public String id = "";
        public String name = "";
        public String arabicName = "";
        public String imageFile = "";
        /** The muscle group this exercise is filed under, in Arabic, from exercises.json. */
        public String muscleName = "";
        /** The part of that muscle this exercise is filed under, in Arabic. */
        public String partName = "";
        /** One line on how the movement is done, from the catalogue: Arabic, then English. */
        public String arabicDescription = "";
        public String englishDescription = "";
        public String equipment = "";
        public int defaultSets;
        public String defaultReps = "";
        /**
         * Seconds one set of this exercise takes, from the catalogue's own
         * {@code set_seconds}: a rep at three seconds, or a hold at its own seconds.
         * Zero when the catalogue on the phone is older than the field.
         */
        public int setSeconds;
        /** Other ids the pack gives the same exercise; each one resolves to this entry. */
        public final List<String> alsoIds = new ArrayList<>();
    }

    /** One part of a muscle, e.g. the upper chest, and what trains it. */
    public static final class MusclePart {
        public String id = "";
        public String arabicName = "";
        /** The exercises whose row is under this part. */
        public final List<Exercise> exercises = new ArrayList<>();
        /** How many exercises this part names. */
        public int exerciseCount() {
            return exercises.size();
        }
    }

    /** One muscle of exercises.json: its name and its parts, in file order. */
    public static final class Muscle {
        public String id = "";
        public String arabicName = "";
        public final List<MusclePart> parts = new ArrayList<>();

        /** How many exercises train this muscle, each one once. */
        public int exerciseCount() {
            List<String> seen = new ArrayList<>();
            for (MusclePart part : parts) {
                for (Exercise exercise : part.exercises) if (!seen.contains(exercise.id)) seen.add(exercise.id);
            }
            return seen.size();
        }
    }

    /** One exercise inside a training day, with that day's prescription. */
    public static final class PlanItem {
        /** What plan.json asked for; kept so the chooser can offer it again. */
        public Exercise originalExercise;
        /** What will actually be performed: the plan's exercise or a chosen alternative. */
        public Exercise exercise;
        public int sets;
        public String reps = "";

    }

    /** One entry of plan.json. */
    public static final class TrainingDay {
        public String dayCode = "";
        public String arabicName = "";
        /** Planned duration in minutes, 0 when plan.json does not set one. */
        public int minutes;
        public final List<PlanItem> items = new ArrayList<>();
    }

    /** One of his plans in plans.json: a name, exercises in his order, and a time. */
    public static final class Plan {
        public String id = "";
        public String name = "";
        /** The weekday it repeats on: "sat" ... "fri", the codes the app already uses. */
        public String weekday = "";
        /** The hour and minute it is due, 24-hour local time. */
        public int hour;
        public int minute;
        /** The exercises he picked, by id, in the order he set. */
        public final List<String> exerciseIds = new ArrayList<>();
        /** The day whose reminder was already shown, so the same week is never told twice. */
        public String notifiedOn = "";
        /** The day he answered «بعدين» to, so that occurrence never asks again. */
        public String dismissedOn = "";
        /**
         * False for a plan with no day and no time: it never prompts and never
         * reminds, and only «ابدأ» on its page starts it.
         */
        public boolean appointment = true;
        /** False when this plan never sends a notification, though it keeps its time. */
        public boolean reminder = true;
    }

    /** settings.json. */
    public static final class Settings {

        /** Draw the gif pack. */
        public static final String FIGURE_IMAGES = "images";
        /** Draw the code stick figure where the pack has one. */
        public static final String FIGURE_CODE = "code";
        /** Draw the RepDB flat illustration where the dataset has one. */
        public static final String FIGURE_REPDB = "repdb";

        /** Whether the set ring makes its tone. On unless he turns it off. */
        public boolean sound = true;

        /** How long before a plan the reminder comes, in minutes. */
        public static final int DEFAULT_LEAD_MINUTES = 15;

        /** The leads he can pick, in minutes before the plan: the only three offered. */
        public static final int[] LEAD_CHOICES = {15, 30, 60};

        /**
         * The allowed lead nearest to a stored one. A plan saved when «في الموعد» or ten
         * minutes was still offered keeps a reminder instead of losing one: anything
         * below the shortest allowed lead becomes that lead, and a value between two
         * allowed ones takes the nearer, the longer one on a tie.
         */
        public static int nearestLead(int minutes) {
            int best = LEAD_CHOICES[0];
            int bestDistance = Math.abs(minutes - best);
            for (int choice : LEAD_CHOICES) {
                int distance = Math.abs(minutes - choice);
                if (distance < bestDistance) {
                    best = choice;
                    bestDistance = distance;
                }
            }
            return best;
        }

        /** Check for a new build by itself, every few hours. */
        public static final String UPDATE_AUTO = "auto";
        /** Only check when he asks. */
        public static final String UPDATE_MANUAL = "manual";

        /** The version of the bundled catalogue this device has taken. */
        public int dataVersion;

        public String updateMode = UPDATE_AUTO;
        /** When the last check finished, in millis; 0 when it never ran. */
        public long lastCheckMs;
        /** A version he answered «بعدين» to, so it is not offered again on its own. */
        public String skippedVersion = "";

        public String figureMode = FIGURE_IMAGES;
        public int leadMinutes = DEFAULT_LEAD_MINUTES;
    }

    private Models() {}
}
