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
    public static final int ROW_TILE_PADDING = 4;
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
    public static final int LIBRARY_SECTION_HEADER_HEIGHT = 38;
    public static final float LIBRARY_SECTION_HEADER_GAP = 10f;
    public static final int LIBRARY_SECTION_HEADER_SIZE = 13;

    // Primary action button
    public static final int BUTTON_HEIGHT = 58;
    public static final float BUTTON_TEXT_SIZE = 17f;

    // Stat cards
    public static final int STAT_CARD_HEIGHT_HOME = 84;
    public static final int STAT_CARD_HEIGHT_WORKOUT = 88;
    public static final float STAT_CARD_RADIUS = 24f;
    public static final float STAT_VALUE_SIZE = 25f;
    public static final int STAT_VALUE_BOX = 24;
    public static final float STAT_LABEL_SIZE = 12f;
    public static final int STAT_LABEL_BOX = 16;
    public static final float STAT_VALUE_LABEL_GAP = 12f;
    public static final float STAT_SEPARATOR_HEIGHT_RATIO = 0.42f;

    // Home
    public static final float HOME_TOP_PADDING = 33f;
    public static final float HOME_HEADER_LIST_GAP = 22.5f;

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
    public static final int WORKOUT_ART_PADDING = 50;
    public static final float WORKOUT_ART_TOP_GAP = 32.5f;
    public static final float WORKOUT_NAME_SIZE = 24f;
    public static final int WORKOUT_NAME_BOX = 30;
    public static final float WORKOUT_NAME_TOP_GAP = 32.5f;
    public static final float WORKOUT_META_SIZE = 14f;
    public static final int WORKOUT_META_BOX = 16;
    public static final float WORKOUT_META_TOP_GAP = 8.25f;
    public static final float WORKOUT_ALTERNATIVE_TOP_GAP = 14f;
    public static final float WORKOUT_ALTERNATIVE_SIZE = 13f;
    public static final float WORKOUT_ALTERNATIVE_RADIUS = 14f;
    public static final int WORKOUT_ALTERNATIVE_HEIGHT = 36;
    public static final float WEIGHT_STEP_SIZE = 20f;
    public static final float WEIGHT_STEP_RADIUS = 10f;
    public static final int WEIGHT_STEP_WIDTH = 30;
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
    public static final float WORKOUT_SKIP_TOP_GAP = 4f;
    public static final float WORKOUT_SKIP_BOTTOM_GAP = 10f;

    // History
    public static final float HISTORY_TOP_PADDING = 33f;
    public static final float HISTORY_HEADER_STATS_GAP = 25f;
    public static final float HISTORY_STATS_LIST_GAP = 21f;

    // Exercises library
    public static final float LIBRARY_TOP_PADDING = 33f;
    public static final float LIBRARY_HEADER_LIST_GAP = 18f;

    // Settings
    public static final float SETTINGS_TOP_PADDING = 33f;
    public static final float SETTINGS_HEADER_ROW_GAP = 2f;
    public static final int SETTINGS_ROW_HEIGHT = 65;
    public static final float SETTINGS_LABEL_SIZE = 17f;
    public static final float SETTINGS_VALUE_SIZE = 15f;
    public static final float SETTINGS_SECTION_SIZE = 13f;
    public static final float SETTINGS_DAYS_SECTION_TOP = 14f;
    public static final float SETTINGS_DAYS_SECTION_BOTTOM = 16f;
    public static final float SETTINGS_REMINDER_SECTION_TOP = 17f;
    public static final float SETTINGS_GENERAL_SECTION_TOP = 13f;
    public static final float SETTINGS_GENERAL_SECTION_BOTTOM = 10f;
    public static final int DAY_CHIP_HEIGHT = 43;
    public static final float DAY_CHIP_RADIUS = 14f;
    public static final int DAY_CHIP_GAP = 9;
    public static final float DAY_CHIP_TEXT_SIZE = 17f;
    public static final int REMINDER_ROW_HEIGHT = 71;
    public static final float REMINDER_ROW_TOP_GAP = 4f;
    public static final int TOGGLE_WIDTH = 45;
    public static final int TOGGLE_HEIGHT = 28;
    public static final float TOGGLE_KNOB_INSET = 2.5f;

    // Number input dialog
    public static final int INPUT_DIALOG_WIDTH = 300;
    public static final int INPUT_FIELD_HEIGHT = 52;

    // Progress screen
    public static final float PROGRESS_TOP_PADDING = 33f;
    public static final int PROGRESS_CHART_HEIGHT = 140;
    public static final float PROGRESS_CHART_BAR_GAP = 10f;
    public static final float PROGRESS_CHART_LABEL_SIZE = 11f;
    public static final float PROGRESS_CHART_VALUE_SIZE = 12f;
    public static final float PROGRESS_SECTION_GAP = 22f;

    // Session details dialog
    public static final int DIALOG_WIDTH = 340;
    public static final float DIALOG_RADIUS = 24f;
    public static final int DIALOG_PADDING = 22;
    public static final float DIALOG_TITLE_SIZE = 22f;
    public static final float DIALOG_META_SIZE = 13f;
    public static final float DIALOG_ITEM_SIZE = 15f;
    public static final float DIALOG_ITEM_GAP = 10f;
    public static final int DIALOG_CLOSE_HEIGHT = 48;
    public static final float DIALOG_CLOSE_TOP_GAP = 18f;

    // Icons
    public static final float ICON_STROKE = 1.6f;
    public static final float CHEVRON_STROKE = 1.6f;

    private Dimens() {}
}
