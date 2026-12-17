package com.mahamad.gym;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Settings: the numbers he can change, the days the reminder covers, the
 * reminder itself, and the facts that are only facts (language, units, version).
 * Every row that looks like a control is one; the read-only rows carry no
 * chevron so they do not pretend.
 */
public final class SettingsScreen {

    private static final int MIN_WEIGHT_KG = 20;
    private static final int MAX_WEIGHT_KG = 250;
    /** Where the picker starts when nothing is saved yet; not shown as his value. */
    private static final double STARTING_WEIGHT_KG = 70;
    private static final int STARTING_HEIGHT_CM = 170;
    private static final int MIN_HEIGHT_CM = 100;
    private static final int MAX_HEIGHT_CM = 250;

    private SettingsScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        final UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.SETTINGS_TOP_PADDING);
        final Models.Settings settings = data.settings();

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.settings_label),
                ArabicText.format(activity, R.string.settings_title),
                ArabicText.format(activity, R.string.settings_subtitle)));
        screen.body.addView(UiKit.space(activity, Dimens.SETTINGS_HEADER_ROW_GAP));

        screen.body.addView(editableRow(activity,
                ArabicText.format(activity, R.string.settings_weight),
                weightValue(activity, settings.weightKg),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        NumberInputDialog.showDecimal(activity,
                                ArabicText.format(activity, R.string.settings_weight_dialog),
                                settings.weightKg > 0 ? settings.weightKg : STARTING_WEIGHT_KG,
                                MIN_WEIGHT_KG, MAX_WEIGHT_KG,
                                new NumberInputDialog.DecimalListener() {
                                    @Override public void onValue(double value) {
                                        settings.weightKg = value;
                                        data.saveSettings();
                                        navigation.openTab(Navigation.TAB_ACCOUNT);
                                    }
                                });
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        screen.body.addView(editableRow(activity,
                ArabicText.format(activity, R.string.settings_height),
                bodyValue(activity, settings.heightCm, R.string.settings_height_value),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        NumberInputDialog.show(activity,
                                ArabicText.format(activity, R.string.settings_height_dialog),
                                settings.heightCm > 0 ? settings.heightCm : STARTING_HEIGHT_CM,
                                MIN_HEIGHT_CM, MAX_HEIGHT_CM,
                                new NumberInputDialog.Listener() {
                                    @Override public void onValue(int value) {
                                        settings.heightCm = value;
                                        data.saveSettings();
                                        navigation.openTab(Navigation.TAB_ACCOUNT);
                                    }
                                });
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        screen.body.addView(editableRow(activity,
                ArabicText.format(activity, R.string.settings_goal), settings.goal,
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        ChoiceDialog.show(activity,
                                ArabicText.format(activity, R.string.settings_goal_dialog),
                                goalOptions(activity), new ChoiceDialog.Listener() {
                                    @Override public void onChoice(int index) {
                                        settings.goal = goalOptions(activity)[index];
                                        data.saveSettings();
                                        navigation.openTab(Navigation.TAB_ACCOUNT);
                                    }
                                });
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        addSectionLabel(activity, screen.body, R.string.settings_days,
                Dimens.SETTINGS_DAYS_SECTION_TOP, Dimens.SETTINGS_DAYS_SECTION_BOTTOM);
        screen.body.addView(dayChips(activity, data, navigation, settings));

        addSectionLabel(activity, screen.body, R.string.settings_reminder_section,
                Dimens.SETTINGS_REMINDER_SECTION_TOP, 0f);
        screen.body.addView(reminderRow(activity, data, navigation, settings));
        screen.body.addView(UiKit.divider(activity));

        addSectionLabel(activity, screen.body, R.string.settings_general,
                Dimens.SETTINGS_GENERAL_SECTION_TOP, Dimens.SETTINGS_GENERAL_SECTION_BOTTOM);
        screen.body.addView(editableRow(activity,
                ArabicText.format(activity, R.string.settings_figure_mode),
                figureModeLabel(activity, settings.figureMode),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        ChoiceDialog.show(activity,
                                ArabicText.format(activity, R.string.settings_figure_dialog),
                                figureModeOptions(activity), new ChoiceDialog.Listener() {
                                    @Override public void onChoice(int index) {
                                        settings.figureMode = index == 0
                                                ? Models.Settings.FIGURE_IMAGES
                                                : Models.Settings.FIGURE_CODE;
                                        data.saveSettings();
                                        navigation.openTab(Navigation.TAB_ACCOUNT);
                                    }
                                });
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(UiKit.valueRow(activity,
                ArabicText.format(activity, R.string.settings_language), settings.language, false));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(UiKit.valueRow(activity,
                ArabicText.format(activity, R.string.settings_units), settings.units, false));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(editableRow(activity,
                ArabicText.format(activity, R.string.settings_about),
                ArabicText.digits(settings.appVersion),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        AboutDialog.show(activity, data);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        return screen.root;
    }

    /** "٦٧.٥ كجم", or the dash when nothing is saved yet, so the row never claims a number. */
    private static String weightValue(Activity activity, double weightKg) {
        if (weightKg <= 0) return ArabicText.format(activity, R.string.value_missing);
        return ArabicText.format(activity, R.string.settings_weight_value,
                ArabicText.decimal(weightKg));
    }

    /** "١٧٨ سم", or the dash when nothing is saved yet, so the row never claims a number. */
    private static String bodyValue(Activity activity, int value, int formatRes) {
        if (value <= 0) return ArabicText.format(activity, R.string.value_missing);
        return ArabicText.format(activity, formatRes, ArabicText.digits(value));
    }

    /** The two drawings, in the order the chooser lists them. */
    private static String[] figureModeOptions(Activity activity) {
        return new String[]{
                ArabicText.format(activity, R.string.figure_images),
                ArabicText.format(activity, R.string.figure_code)};
    }

    private static String figureModeLabel(Activity activity, String mode) {
        return ArabicText.format(activity, Models.Settings.FIGURE_CODE.equals(mode)
                ? R.string.figure_code
                : R.string.figure_images);
    }

    private static String[] goalOptions(Activity activity) {
        return new String[]{
                ArabicText.format(activity, R.string.goal_cut),
                ArabicText.format(activity, R.string.goal_bulk),
                ArabicText.format(activity, R.string.goal_maintain)};
    }

    private static View editableRow(Activity activity, CharSequence label, CharSequence value,
                                    View.OnClickListener listener) {
        LinearLayout row = UiKit.valueRow(activity, label, value);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);
        return row;
    }

    private static void addSectionLabel(Activity activity, LinearLayout body, int textRes,
                                        float topGapDp, float bottomGapDp) {
        TextView label = UiKit.text(activity, ArabicText.format(activity, textRes),
                Dimens.SETTINGS_SECTION_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        LinearLayout.LayoutParams params = UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = Design.dp(activity, topGapDp);
        params.bottomMargin = Design.dp(activity, bottomGapDp);
        body.addView(label, params);
    }

    /** One chip per weekday; tapping one includes or excludes it from the reminder. */
    private static LinearLayout dayChips(final Activity activity, final DataStore data,
                                         final Navigation navigation,
                                         final Models.Settings settings) {
        LinearLayout chips = UiKit.horizontalRow(activity);
        String[] codes = ArabicText.DAY_CODES;
        for (int i = 0; i < codes.length; i++) {
            final String code = codes[i];
            boolean selected = settings.trainingDayCodes.contains(code);
            TextView chip = UiKit.text(activity, ArabicText.dayLetter(activity, code),
                    Dimens.DAY_CHIP_TEXT_SIZE,
                    selected ? Design.TEXT_ON_LIGHT : Design.TEXT_MUTED, Design.BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setBackground(UiKit.roundedBackground(activity, Dimens.DAY_CHIP_RADIUS,
                    selected ? Design.TEXT_PRIMARY : Design.SURFACE_CHIP));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    toggleTrainingDay(data, settings, code);
                    navigation.openTab(Navigation.TAB_ACCOUNT);
                }
            });
            LinearLayout.LayoutParams params = UiKit.layoutParams(0,
                    Design.dp(activity, Dimens.DAY_CHIP_HEIGHT), 1f);
            if (i > 0) params.setMarginStart(Design.dp(activity, Dimens.DAY_CHIP_GAP));
            chips.addView(chip, params);
        }
        return chips;
    }

    private static void toggleTrainingDay(DataStore data, Models.Settings settings, String code) {
        if (settings.trainingDayCodes.contains(code)) {
            settings.trainingDayCodes.remove(code);
        } else {
            settings.trainingDayCodes.add(code);
        }
        data.saveSettings();
        if (settings.reminderEnabled) {
            ReminderScheduler.scheduleNext(data.context());
        }
    }

    private static LinearLayout reminderRow(final Activity activity, final DataStore data,
                                            final Navigation navigation,
                                            final Models.Settings settings) {
        LinearLayout row = UiKit.horizontalRow(activity);
        TextView label = UiKit.text(activity, ArabicText.format(activity, R.string.settings_reminder_row),
                Dimens.SETTINGS_LABEL_SIZE, Design.TEXT_PRIMARY, Design.BOLD);

        final UiKit.ToggleView toggle = new UiKit.ToggleView(activity, settings.reminderEnabled);
        toggle.setClickable(true);
        toggle.setFocusable(true);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                boolean enable = !toggle.isChecked();
                if (enable && !ReminderScheduler.canNotify(activity)) {
                    activity.requestPermissions(
                            new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                            MainActivity.REQUEST_NOTIFICATIONS);
                    return;
                }
                settings.reminderEnabled = enable;
                data.saveSettings();
                ReminderScheduler.setEnabled(activity, enable);
                navigation.openTab(Navigation.TAB_ACCOUNT);
            }
        });
        row.addView(label, UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(toggle);
        row.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.REMINDER_ROW_HEIGHT),
                Dimens.REMINDER_ROW_TOP_GAP));
        return row;
    }
}
