package com.mahamad.gym;

/**
 * Every distance and type size in the app, in dp/sp, named after its role.
 * Sizes are measured from the design; nothing here is a raw literal in a screen.
 */
public final class Dimens {

    // Page frame
    public static final int PAGE_PADDING = 24;
    public static final int STATUS_BAR_FALLBACK = 24;

    // Bottom navigation
    public static final int NAV_ITEM_HEIGHT = 77;
    public static final int NAV_DIVIDER_HEIGHT = 1;
    public static final int NAV_ICON_SIZE = 17;
    public static final int NAV_ICON_LABEL_GAP = 5;
    public static final float NAV_LABEL_SIZE = 10f;

    // Screen header
    public static final float HEADER_LABEL_SIZE = 13f;
    public static final float HEADER_TITLE_SIZE = 33f;
    public static final float HEADER_SUBTITLE_SIZE = 14f;
    public static final float HEADER_LABEL_TITLE_GAP = 4f;
    public static final float HEADER_TITLE_SUBTITLE_GAP = 0f;

    // List rows
    public static final int ROW_HEIGHT = 83;
    public static final int ROW_TILE_SIZE = 52;
    public static final float ROW_TILE_RADIUS = 17f;
    public static final int ROW_TILE_PADDING = 3;
    public static final int ROW_TEXT_INSET = 16;
    public static final int ROW_TEXT_TOP_PADDING = 3;
    public static final float ROW_TITLE_SIZE = 17f;
    public static final int ROW_TITLE_BOX = 20;
    public static final float ROW_SUBTITLE_SIZE = 14f;
    public static final int ROW_SUBTITLE_BOX = 16;
    public static final float ROW_TITLE_SUBTITLE_GAP = 2.5f;
    public static final int ROW_CHEVRON_SIZE = 20;
    public static final int ROW_CHEVRON_GAP = 12;
    public static final int DIVIDER_HEIGHT = 1;

    // Library rows are shorter than home rows
    public static final int LIBRARY_ROW_HEIGHT = 69;
    public static final int LIBRARY_TILE_SIZE = 44;
    public static final float LIBRARY_TILE_RADIUS = 14f;
    public static final int RESUME_ROW_HEIGHT = 56;
    public static final float RESUME_ROW_TOP_GAP = 14f;
    public static final float RESUME_ROW_RADIUS = 16f;
    public static final float RESUME_ROW_PADDING = 16f;
    public static final float RESUME_ROW_TEXT_SIZE = 14f;
    /** The search field and its one filter, under the library's header. */
    public static final int LIBRARY_SEARCH_HEIGHT = 48;
    public static final float LIBRARY_SEARCH_RADIUS = 16f;
    public static final float LIBRARY_SEARCH_TEXT_SIZE = 15f;
    public static final float LIBRARY_SEARCH_PADDING = 16f;
    public static final float LIBRARY_SEARCH_TOP_GAP = 14f;
    public static final int LIBRARY_SEARCH_LENS_SIZE = 24;
    public static final float LIBRARY_SEARCH_LENS_GAP = 12f;
    public static final float LIBRARY_SEARCH_LENS_STROKE = 1.8f;
    public static final int LIBRARY_CHIP_HEIGHT = 34;
    public static final float LIBRARY_CHIP_RADIUS = 12f;
    public static final float LIBRARY_CHIP_TEXT_SIZE = 13f;
    public static final float LIBRARY_CHIP_PADDING = 14f;
    public static final float LIBRARY_CHIP_GAP = 8f;
    public static final float LIBRARY_CHIP_TOP_GAP = 10f;
    public static final float LIBRARY_RESULTS_TOP_GAP = 14f;
    public static final float LIBRARY_NOTE_SIZE = 12f;
    public static final int LIBRARY_NOTE_HEIGHT = 20;
    public static final float LIBRARY_NOTE_TOP_GAP = 6f;

    // Primary action button
    public static final int BUTTON_HEIGHT = 58;
    public static final float BUTTON_TEXT_SIZE = 17f;

    // Stat cards
    public static final int STAT_CARD_HEIGHT_WORKOUT = 88;
    public static final float STAT_CARD_RADIUS = 24f;
    public static final float STAT_VALUE_SIZE = 25f;
    public static final int STAT_VALUE_BOX = 24;
    public static final float STAT_LABEL_SIZE = 12f;
    public static final int STAT_LABEL_BOX = 16;
    public static final float STAT_VALUE_LABEL_GAP = 12f;
    public static final float STAT_SEPARATOR_HEIGHT_RATIO = 0.42f;

    // Home

    // Workout
    public static final float WORKOUT_TOP_PADDING = 20.5f;
    public static final float WORKOUT_COUNTER_SIZE = 13f;
    public static final int WORKOUT_COUNTER_BOX = 18;
    public static final float WORKOUT_TITLE_SIZE = 21f;
    public static final float WORKOUT_TITLE_GAP = 4.75f;
    public static final int WORKOUT_PROGRESS_HEIGHT = 4;
    public static final float WORKOUT_PROGRESS_RADIUS = 2f;
    public static final int WORKOUT_PROGRESS_GAP = 8;
    public static final float WORKOUT_PROGRESS_TOP_GAP = 16.75f;
    public static final float WORKOUT_PROGRESS_END_INSET = 21f;
    public static final int WORKOUT_ART_SIZE = 223;
    public static final float WORKOUT_ART_RADIUS = 40f;
    public static final int WORKOUT_ART_PADDING = 3;
    public static final float WORKOUT_ART_TOP_GAP = 32.5f;
    public static final float WORKOUT_NAME_SIZE = 24f;
    public static final int WORKOUT_NAME_BOX = 30;
    public static final float WORKOUT_NAME_TOP_GAP = 32.5f;
    public static final float WORKOUT_META_SIZE = 14f;
    public static final int WORKOUT_META_BOX = 16;
    public static final float WORKOUT_META_TOP_GAP = 8.25f;
    public static final float WORKOUT_ALTERNATIVE_TOP_GAP = 14f;
    public static final float WORKOUT_ALTERNATIVE_RADIUS = 14f;
    public static final int WORKOUT_ALTERNATIVE_HEIGHT = 36;
    public static final float WORKOUT_STATS_TOP_GAP = 28.75f;
    public static final float WORKOUT_NEXT_TOP_GAP = 16f;
    public static final float WORKOUT_NEXT_LABEL_SIZE = 13f;
    public static final int WORKOUT_NEXT_LABEL_BOX = 16;
    public static final float WORKOUT_NEXT_NAME_SIZE = 17f;
    public static final int WORKOUT_NEXT_NAME_BOX = 22;
    public static final float WORKOUT_NEXT_NAME_GAP = 1f;
    public static final float WORKOUT_BOTTOM_SPACE = 24f;
    public static final float WORKOUT_SKIP_SIZE = 13f;
    public static final int WORKOUT_SKIP_BOX = 22;
    /** The drag handle on a plan's exercise row: a full finger's worth of target. */
    public static final int PLAN_DRAG_HANDLE_SIZE = 34;
    /** The grey X on a single exercise page, and the box it sits in. */
    public static final int WORKOUT_CLOSE_SIZE = 14;
    /** The round chip the page's two corner buttons sit in, X and back alike. */
    public static final int WORKOUT_CORNER_CHIP = 40;
    /**
     * The set ring: its size, its stroke and the size of what sits in the middle. Big
     * enough that his finger on it does not cover the count, and the count itself is
     * large enough to read around the finger.
     */
    public static final int WORKOUT_RING_SIZE = 208;
    public static final int WORKOUT_RING_STROKE = 13;
    public static final int WORKOUT_RING_LABEL = 62;
    /** The confetti at the end of a workout: how long, how many pieces, and their sizes. */
    public static final int CELEBRATION_MS = 1400;
    public static final int CELEBRATION_PIECES = 44;
    public static final int CELEBRATION_PIECE_MIN = 5;
    public static final int CELEBRATION_PIECE_SPREAD = 6;
    /** The rep range line and the set count line. */
    public static final int WORKOUT_REPS_SIZE = 15;
    public static final int WORKOUT_REPS_TOP_GAP = 6;
    public static final int WORKOUT_SETS_SIZE = 26;
    public static final int WORKOUT_SETS_BOX = 40;
    public static final int WORKOUT_SETS_TOP_GAP = 14;
    /** The gap between السابق and التالي. */
    public static final int WORKOUT_STEP_GAP = 12;
    public static final float WORKOUT_SKIP_TOP_GAP = 4f;
    public static final float WORKOUT_SKIP_BOTTOM_GAP = 10f;

    // History

    // Exercises library
    public static final float LIBRARY_TOP_PADDING = 33f;
    public static final float LIBRARY_HEADER_LIST_GAP = 18f;

    // Settings
    public static final float SETTINGS_TOP_PADDING = 33f;
    public static final float SETTINGS_HEADER_ROW_GAP = 2f;
    public static final int SETTINGS_ROW_HEIGHT = 65;
    public static final float SETTINGS_LABEL_SIZE = 17f;
    public static final float SETTINGS_VALUE_SIZE = 15f;
    /** The one line under a row's title: smaller than the title, and muted. */
    public static final float SETTINGS_NOTE_SIZE = 12f;
    /** The gap between a row's title and its note, small enough to stay inside the row. */
    public static final float SETTINGS_NOTE_GAP = 2f;
    public static final float SETTINGS_SECTION_SIZE = 13f;
    public static final float SETTINGS_GENERAL_SECTION_TOP = 13f;
    public static final float SETTINGS_GENERAL_SECTION_BOTTOM = 10f;
    /** The air above a section that follows another one, so the groups read as groups. */
    public static final float SETTINGS_SECTION_TOP = 26f;

    // Number input dialog

    // Progress screen

    // Session details dialog
    public static final int DIALOG_WIDTH = 340;
    public static final float DIALOG_BORDER_WIDTH = 1f;
    public static final float DIALOG_RADIUS = 24f;
    public static final int DIALOG_PADDING = 22;
    public static final float DIALOG_TITLE_SIZE = 22f;
    public static final float DIALOG_META_SIZE = 13f;
    public static final float DIALOG_ITEM_SIZE = 15f;
    public static final float DIALOG_ITEM_GAP = 10f;
    public static final int DIALOG_CLOSE_HEIGHT = 48;
    public static final float DIALOG_CLOSE_TOP_GAP = 18f;

    // Plans
    public static final float PLANS_TOP_PADDING = 33f;
    public static final float PLANS_HEADER_ACTION_GAP = 18f;
    /** The add button in the header: small, blue, and out of the list's way. */
    public static final int PLANS_ADD_HEIGHT = 40;
    public static final float PLANS_ADD_RADIUS = 13f;
    public static final float PLANS_ADD_TEXT_SIZE = 14f;
    /** How far the add button's text stops from its ends. */
    public static final float PLANS_ADD_SIDE_PADDING = 20f;
    /** A plan is a card: its corner, its padding, and the gap to the next card. */
    public static final float PLANS_CARD_RADIUS = 24f;
    public static final float PLANS_CARD_PADDING = 14f;
    /** A card is a little taller than its picture strip, so the two meta lines sit well. */
    public static final int PLANS_CARD_MIN_HEIGHT = 88;
    public static final float PLANS_CARD_GAP = 12f;
    /** The plan's exercises, as overlapping tiles at the card's edge. */
    public static final int PLANS_THUMB_SIZE = 46;
    public static final float PLANS_THUMB_RADIUS = 13f;
    public static final float PLANS_THUMB_OVERLAP = 16f;
    public static final int PLANS_THUMB_COUNT = 3;
    /** The one line under a plan's name: count, length and schedule. */
    public static final float PLANS_META_SIZE = 13f;
    /** The gap between a plan's exercises and the line that adds them up. */
    public static final int PLANS_ROW_HEIGHT = 78;
    public static final float PLANS_ROW_TITLE_SIZE = 17f;
    public static final float PLANS_ROW_DUE_SIZE = 13f;
    public static final float PLANS_ROW_STATUS_SIZE = 12f;
    public static final float PLANS_EMPTY_SIZE = 13f;
    public static final float PLANS_EMPTY_TOP_GAP = 26f;
    public static final float PLANS_LIST_TOP_GAP = 18f;
    /**
     * The floating way into a new plan: a rounded square over the list's bottom corner.
     * Its side, its corner, how far it stops from the page's edge and from the bottom
     * bar, the + drawn inside it, and the room the list keeps under its last card so
     * the button covers nothing.
     */
    public static final int PLANS_FAB_SIZE = 56;
    public static final float PLANS_FAB_RADIUS = 18f;
    public static final float PLANS_FAB_MARGIN = 24f;
    public static final float PLANS_FAB_BOTTOM_MARGIN = 24f;
    public static final float PLANS_FAB_CLEARANCE = 96f;
    public static final float PLANS_FAB_GLYPH_ARM = 11f;
    public static final float PLANS_FAB_GLYPH_STROKE = 2.5f;
    public static final float PLANS_FAB_ELEVATION = 8f;

    // Plan editor
    public static final int PLAN_INPUT_HEIGHT = 56;
    public static final float PLAN_INPUT_RADIUS = 16f;
    public static final float PLAN_INPUT_TEXT_SIZE = 17f;
    public static final float PLAN_INPUT_PADDING = 16f;
    public static final float PLAN_ERROR_SIZE = 12f;
    public static final float PLAN_ERROR_TOP_GAP = 8f;
    public static final int PLAN_EXERCISE_ROW_HEIGHT = 60;
    public static final float PLAN_EXERCISE_NAME_SIZE = 15f;
    /** The app's own switch: the track and the knob that slides in it. */
    public static final int TOGGLE_WIDTH = 48;
    public static final int TOGGLE_HEIGHT = 28;
    /** The short message at the bottom of a page. */
    public static final float FLASH_TEXT_SIZE = 14f;
    public static final float FLASH_RADIUS = 14f;
    public static final int FLASH_PADDING = 14;
    public static final int FLASH_BOTTOM_GAP = 96;
    /** The corner radius of every full-width button, whatever its variant. */
    public static final float BUTTON_RADIUS = 16f;
    /** The small icon-only button: one square, one radius, the same wherever it sits. */
    public static final int PLAN_ICON_BUTTON_SIZE = 34;
    public static final float PLAN_ICON_BUTTON_RADIUS = 11f;
    public static final float PLAN_ICON_BUTTON_GLYPH_SIZE = 13f;
    /**
     * The plan page's own top bar: the ✕, the pencil and the red bin over its top
     * corner, and how far the title below them starts.
     */
    public static final float PLAN_BAR_TOP_GAP = 12f;
    public static final float PLAN_BAR_BOTTOM_GAP = 8f;
    public static final float PLAN_BAR_ICON_GAP = 10f;
    public static final float PLAN_BAR_GLYPH_STROKE = 1.8f;
    /**
     * The ✕ is drawn at this share of its square, which is the share the pencil and the
     * bin fill. A cross that spans the whole square reads bigger than a glyph that sits
     * inside one, so it is drawn smaller to weigh the same; the square itself, and so
     * the touch target, does not change.
     */
    public static final float PLAN_BAR_CROSS_SHARE = 0.70f;
    /** How much of its button the bare icon leaves empty: almost none of it. */
    public static final float PLAN_BAR_GLYPH_INSET = 0.1f;
    public static final float PLAN_BAR_TITLE_GAP = 4f;
    /** The exercise's own picture at the head of its row. */
    public static final int PLAN_THUMB_SIZE = 40;
    public static final float PLAN_THUMB_RADIUS = 10f;
    public static final int PLAN_THUMB_INSET = 3;
    /** The gap between a row's parts, so the name keeps the middle of the line. */
    public static final int PLAN_ROW_GAP = 10;
    public static final float PLAN_FOOTER_GAP = 12f;
    public static final int PLAN_SECONDARY_HEIGHT = 46;

    // Plan start
    public static final float PLAN_START_TOP_PADDING = 24f;
    public static final float PLAN_BISMILLAH_SIZE = 38f;
    public static final float PLAN_CODE_RADIUS = 20f;
    public static final float PLAN_CODE_PADDING = 10f;
    public static final float PLAN_QR_TEXT_SIZE = 13f;
    public static final float PLAN_START_NAME_SIZE = 20f;
    public static final float PLAN_START_GAP = 18f;
    public static final float PLAN_START_COUNT_SIZE = 13f;
    public static final float PLAN_LATER_SIZE = 13f;

    // The replay control on the workout drawing
    public static final int PLAN_REPLAY_SIZE = 34;
    public static final float PLAN_REPLAY_SIZE_TEXT = 18f;
    public static final int PLAN_REPLAY_INSET = 10;

    // Plan details
    public static final int PLAN_DELETE_HEIGHT = 52;
    public static final float PLAN_DELETE_RADIUS = 16f;
    public static final float PLAN_DETAILS_GAP = 14f;
    public static final float PLAN_REMINDER_SIZE = 13f;

    // Icons
    public static final float ICON_STROKE = 1.6f;
    public static final float CHEVRON_STROKE = 1.6f;

    private Dimens() {}
}
