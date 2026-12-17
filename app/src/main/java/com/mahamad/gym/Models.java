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
        public String muscle = "";
        public String equipment = "";
        public int defaultSets;
        public String defaultReps = "";

        /** True for the pack's "بديل" entries, which stand in for another exercise. */
        /** Id of the exercise this one substitutes, from the pack's {@code alt_of}; may be empty. */
        public String alternativeOf = "";

        public boolean isAlternative() {
            return id.contains(ALTERNATIVE_MARKER);
        }
    }

    /** Marks the alternative entries in the pack's ids, e.g. "cable-curl-alt-preachercurl". */
    public static final String ALTERNATIVE_MARKER = "-alt-";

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

    /** settings.json. */
    public static final class Settings {

        /** Draw the gif pack. */
        public static final String FIGURE_IMAGES = "images";
        /** Draw the code stick figure where the pack has one. */
        public static final String FIGURE_CODE = "code";

        /** Shown when settings.json is missing a value, so no row is ever blank. */
        public static final String DEFAULT_VERSION = "1.0";

        public String appVersion = DEFAULT_VERSION;
        public String figureMode = FIGURE_IMAGES;
    }

    private Models() {}
}
