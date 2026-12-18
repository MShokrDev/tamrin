package com.mahamad.gym;

import android.app.Activity;
import android.view.View;

/**
 * Settings: the one choice he can make in the app, which drawing an exercise uses,
 * and the facts that are only facts (version, and where his data lives).
 */
public final class SettingsScreen {

    private SettingsScreen() {}

    /** What the row under «تحديث التطبيق» says: the version, or what the last check found. */
    private static CharSequence updateSummary(Activity activity) {
        switch (UpdateState.status()) {
            case UpdateState.CHECKING:
                return ArabicText.format(activity, R.string.update_checking);
            case UpdateState.AVAILABLE:
                return ArabicText.format(activity, R.string.update_available,
                        ArabicText.digits(UpdateState.version()));
            case UpdateState.UP_TO_DATE:
                return ArabicText.format(activity, R.string.update_current);
            case UpdateState.FAILED:
                return UpdateText.failure(activity);
            default:
                return ArabicText.format(activity, R.string.update_never);
        }
    }

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation) {
        final UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.SETTINGS_TOP_PADDING);
        final Models.Settings settings = data.settings();

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.settings_label),
                ArabicText.format(activity, R.string.settings_title),
                ArabicText.format(activity, R.string.settings_subtitle)));
        screen.body.addView(UiKit.space(activity, Dimens.SETTINGS_HEADER_ROW_GAP));

        // الجيم: the two things that change what the app draws and what it shows him.
        addSectionLabel(activity, screen.body, R.string.settings_group_gym,
                Dimens.SETTINGS_GENERAL_SECTION_TOP, Dimens.SETTINGS_GENERAL_SECTION_BOTTOM);
        screen.body.addView(noteRow(activity,
                R.string.settings_figure_mode, R.string.settings_note_figure,
                figureModeLabel(activity, settings.figureMode),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        ChoiceDialog.show(activity,
                                ArabicText.format(activity, R.string.settings_figure_dialog),
                                figureModeOptions(activity), new ChoiceDialog.Listener() {
                                    @Override public void onChoice(int index) {
                                        settings.figureMode = MODES[index];
                                        data.saveSettings();
                                        navigation.openTab(Navigation.TAB_ACCOUNT);
                                    }
                                });
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(noteRow(activity,
                R.string.settings_gym_code, R.string.settings_note_gym_code, "",
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        pickGymCode(activity, data);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        // التنبيهات: the switch first, because it is the one he flips. While they are
        // working there is nothing to say, so the row only shows when they are not: it
        // is the way to turn them on, never a badge that says everything is fine. The
        // sound and the lead time stay where they are either way, because they are his
        // to set and they are the only place he can change them.
        addSectionLabel(activity, screen.body, R.string.settings_group_alerts,
                Dimens.SETTINGS_SECTION_TOP, Dimens.SETTINGS_GENERAL_SECTION_BOTTOM);
        if (!Notifications.allowed(activity)) {
            screen.body.addView(noteRow(activity,
                    R.string.settings_notifications, R.string.settings_note_notifications,
                    Notifications.stateLabel(activity),
                    new View.OnClickListener() {
                        @Override public void onClick(View view) {
                            Notifications.request(activity);
                        }
                    }));
            screen.body.addView(UiKit.divider(activity));
        }
        screen.body.addView(soundRow(activity, data, navigation));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(noteRow(activity,
                R.string.settings_lead, R.string.settings_note_lead,
                leadLabel(activity, data.settings().leadMinutes),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        ChoiceDialog.show(activity,
                                ArabicText.format(activity, R.string.settings_lead),
                                leadOptions(activity), new ChoiceDialog.Listener() {
                                    @Override public void onChoice(int index) {
                                        data.settings().leadMinutes = LEAD_CHOICES[index];
                                        data.saveSettings();
                                        PlanAlarms.syncAll(activity, data.plans());
                                        navigation.openTab(Navigation.TAB_ACCOUNT);
                                    }
                                });
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        // الخطط: taking them out of the phone and putting them back.
        addSectionLabel(activity, screen.body, R.string.settings_group_plans,
                Dimens.SETTINGS_SECTION_TOP, Dimens.SETTINGS_GENERAL_SECTION_BOTTOM);
        screen.body.addView(noteRow(activity,
                R.string.plan_export, R.string.settings_note_export,
                ArabicText.format(activity, R.string.plan_file_value),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        if (data.plans().isEmpty()) {
                            tell(activity, ArabicText.format(activity,
                                    R.string.plan_export_empty));
                            return;
                        }
                        PlanTransfer.start(activity,
                                PlanTransfer.exportIntent(PlanTransfer.DEFAULT_FILE_NAME),
                                PlanTransfer.REQUEST_EXPORT);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(noteRow(activity,
                R.string.plan_import, R.string.settings_note_import,
                ArabicText.format(activity, R.string.plan_file_value),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        PlanTransfer.start(activity, PlanTransfer.importIntent(),
                                PlanTransfer.REQUEST_IMPORT);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        // التطبيق: the update and the box that says what this build is. The update row
        // says nothing beside it: no version, no date, no "you are on ...".
        addSectionLabel(activity, screen.body, R.string.settings_group_app,
                Dimens.SETTINGS_SECTION_TOP, Dimens.SETTINGS_GENERAL_SECTION_BOTTOM);
        screen.body.addView(noteRow(activity,
                R.string.settings_update, R.string.settings_note_update, "",
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        UpdateDialog.show(activity, data);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(noteRow(activity,
                R.string.settings_about, R.string.settings_note_about,
                ArabicText.digits(AppVersion.name(activity)),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        AboutDialog.show(activity, data);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        return screen.root;
    }

    /**
     * «الصوت»: the switch that lets the ring make its tone. The row keeps the shape of
     * every other row — title, one muted line under it — and the switch sits where the
     * value sits on the rows that show one.
     */
    private static View soundRow(Activity activity, final DataStore data,
                                 final Navigation navigation) {
        android.widget.LinearLayout row = UiKit.valueRow(activity,
                ArabicText.format(activity, R.string.settings_sound),
                ArabicText.format(activity, R.string.settings_note_sound), "", false);
        final ToggleView toggle = new ToggleView(activity, data.settings().sound);
        toggle.setContentDescription(ArabicText.format(activity, R.string.settings_sound));
        android.widget.LinearLayout.LayoutParams params = UiKit.layoutParams(
                Design.dp(activity, Dimens.TOGGLE_WIDTH), Design.dp(activity, Dimens.TOGGLE_HEIGHT));
        params.setMarginStart(Design.dp(activity, Dimens.ROW_CHEVRON_GAP));
        row.addView(toggle, params);
        // Both the row and the switch itself flip it: a finger that lands on the switch
        // must not be the one place on the page that does nothing.
        View.OnClickListener flip = new View.OnClickListener() {
            @Override public void onClick(View view) {
                toggle.flip();
                data.settings().sound = toggle.isOn();
                data.saveSettings();
            }
        };
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(flip);
        toggle.setClickable(true);
        toggle.setFocusable(true);
        toggle.setOnClickListener(flip);
        return row;
    }

    /** The leads he can choose, in minutes; 0 is "at its time". */
    private static final int[] LEAD_CHOICES = {0, 5, 10, 15, 30, 60};

    private static String[] leadOptions(Activity activity) {
        String[] labels = new String[LEAD_CHOICES.length];
        for (int i = 0; i < LEAD_CHOICES.length; i++) labels[i] = leadLabel(activity, LEAD_CHOICES[i]);
        return labels;
    }

    private static String leadLabel(Activity activity, int minutes) {
        return minutes <= 0
                ? ArabicText.format(activity, R.string.lead_exact).toString()
                : ArabicText.lead(activity, minutes);
    }

    /** With a picture already set he can change it or take it away. */
    private static void pickGymCode(final Activity activity, final DataStore data) {
        if (!GymCode.hasPicture(data)) {
            PlanTransfer.startGymCodePicker(activity);
            return;
        }
        ChoiceDialog.show(activity, ArabicText.format(activity, R.string.settings_gym_code),
                // Two answers only: change the picture, or take it away. The dialog
                // closes on a tap outside, so no third way out is needed.
                new String[]{ArabicText.format(activity, R.string.gym_code_change),
                        ArabicText.format(activity, R.string.gym_code_remove)},
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        if (index == 0) {
                            PlanTransfer.startGymCodePicker(activity);
                        } else if (index == 1) {
                            GymCode.clear(data);
                            ((Navigation) activity).openTab(Navigation.TAB_ACCOUNT);
                        }
                    }
                }, 1);
    }

    /** The two drawings, in the order the chooser lists them. */
    /** The three visuals, in the order the dialog lists them. */
    private static final String[] MODES = {
            Models.Settings.FIGURE_IMAGES,
            Models.Settings.FIGURE_CODE,
            Models.Settings.FIGURE_REPDB};

    private static String[] figureModeOptions(Activity activity) {
        return new String[]{
                ArabicText.format(activity, R.string.figure_images),
                ArabicText.format(activity, R.string.figure_code),
                ArabicText.format(activity, R.string.figure_repdb)};
    }

    private static String figureModeLabel(Activity activity, String mode) {
        int label = R.string.figure_images;
        if (Models.Settings.FIGURE_CODE.equals(mode)) label = R.string.figure_code;
        if (Models.Settings.FIGURE_REPDB.equals(mode)) label = R.string.figure_repdb;
        return ArabicText.format(activity, label);
    }

    /** One line he can dismiss, for the things that need no decision. */
    private static void tell(final Activity activity, CharSequence message) {
        ChoiceDialog.show(activity, message,
                new String[]{ArabicText.format(activity, R.string.dialog_ok)},
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        // Nothing to do: the line was the whole answer.
                    }
                });
    }

    /**
     * A row that says what it does: the title, one muted line under it, and whatever it
     * shows on the left. The note is his own wording, kept short enough for one line.
     */
    private static View noteRow(Activity activity, int labelRes, int noteRes, CharSequence value,
                                View.OnClickListener listener) {
        android.widget.LinearLayout row = UiKit.valueRow(activity,
                ArabicText.format(activity, labelRes), ArabicText.format(activity, noteRes),
                value, true);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);
        return row;
    }

    private static View editableRow(Activity activity, CharSequence label, CharSequence value,
                                    View.OnClickListener listener) {
        android.widget.LinearLayout row = UiKit.valueRow(activity, label, value);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);
        return row;
    }

    private static void addSectionLabel(Activity activity, android.widget.LinearLayout body,
                                        int textRes, float topGapDp, float bottomGapDp) {
        android.widget.TextView label = UiKit.text(activity, ArabicText.format(activity, textRes),
                Dimens.SETTINGS_SECTION_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        android.widget.LinearLayout.LayoutParams params = UiKit.layoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = Design.dp(activity, topGapDp);
        params.bottomMargin = Design.dp(activity, bottomGapDp);
        body.addView(label, params);
    }
}
