package com.mahamad.gym;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The catalog from exercises.json, in three steps: the muscle groups, then the
 * parts of the group he picked, then the exercises of that part. Tapping an
 * exercise opens it.
 *
 * <p>The lists are choices, not a checklist: one exercise per part is what a
 * session uses, which is what the note under the title says.</p>
 */
public final class CatalogScreen {

    private CatalogScreen() {}

    /** The equipment the one filter offers, in the order he trains them. */
    private static final String[] EQUIPMENT = {
            "machine", "cable", "dumbbell", "barbell", "bodyweight"};

    /**
     * Home: the muscle groups, with a search under the header that narrows the whole
     * catalogue as he types, and one filter beside it. Empty search and «كل» leave the
     * plain grouped list exactly as it was.
     */
    public static View home(final Activity activity, final DataStore data,
                            final Navigation navigation) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);

        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.home_label),
                ArabicText.format(activity, R.string.library_title),
                ArabicText.format(activity, R.string.library_subtitle,
                        ArabicText.digits(data.exerciseCount()))));
        screen.body.addView(UiKit.text(activity,
                        ArabicText.format(activity, R.string.library_note),
                        Dimens.LIBRARY_NOTE_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.LIBRARY_NOTE_HEIGHT),
                        Dimens.LIBRARY_NOTE_TOP_GAP));

        final EditText field = searchField(activity);
        final String[] equipment = {""};
        final LinearLayout results = UiKit.verticalColumn(activity);
        final Runnable refresh = new Runnable() {
            @Override public void run() {
                fill(activity, data, navigation, results, field.getText().toString(),
                        equipment[0]);
            }
        };

        // The field has no surface of its own, the way a search field reads on a dark
        // page: the hairline under it says where it is, and the magnifier at its far
        // end says what it is for. The magnifier is a button, not a decoration.
        final LinearLayout searchRow = UiKit.horizontalRow(activity);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.addView(field, UiKit.layoutParams(0,
                Design.dp(activity, Dimens.LIBRARY_SEARCH_HEIGHT), 1f));
        View lens = Buttons.drawnIcon(activity, Buttons.ICON_SEARCH, Design.BACKGROUND,
                Design.TEXT_MUTED, ArabicText.format(activity, R.string.library_search_action),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        refresh.run();
                    }
                });
        LinearLayout.LayoutParams lensParams = UiKit.layoutParams(
                Design.dp(activity, Dimens.LIBRARY_SEARCH_LENS_SIZE),
                Design.dp(activity, Dimens.LIBRARY_SEARCH_LENS_SIZE));
        lensParams.setMarginStart(Design.dp(activity, Dimens.LIBRARY_SEARCH_LENS_GAP));
        searchRow.addView(lens, lensParams);
        screen.body.addView(searchRow, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.LIBRARY_SEARCH_TOP_GAP));
        screen.body.addView(UiKit.divider(activity),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.DIVIDER_HEIGHT), 0f));

        // The one filter: the equipment he trains on, since the list is already by muscle.
        final String[] codes = new String[EQUIPMENT.length + 1];
        codes[0] = "";
        System.arraycopy(EQUIPMENT, 0, codes, 1, EQUIPMENT.length);
        final LinearLayout chips = UiKit.horizontalRow(activity);
        final TextView[] chipViews = new TextView[codes.length];
        for (int i = 0; i < codes.length; i++) {
            final String code = codes[i];
            TextView chip = chip(activity, code.isEmpty()
                    ? ArabicText.format(activity, R.string.library_search_all).toString()
                    : ArabicText.equipment(activity, code));
            chipViews[i] = chip;
            LinearLayout.LayoutParams params = UiKit.layoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Design.dp(activity, Dimens.LIBRARY_CHIP_HEIGHT));
            if (i > 0) params.setMarginStart(Design.dp(activity, Dimens.LIBRARY_CHIP_GAP));
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    equipment[0] = code;
                    for (int j = 0; j < chipViews.length; j++) {
                        paintChip(chipViews[j], codes[j].equals(equipment[0]));
                    }
                    refresh.run();
                }
            });
            chips.addView(chip, params);
        }
        paintChip(chipViews[0], true);
        android.widget.HorizontalScrollView strip =
                new android.widget.HorizontalScrollView(activity);
        strip.setHorizontalScrollBarEnabled(false);
        strip.addView(chips, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        screen.body.addView(strip, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.LIBRARY_CHIP_TOP_GAP));

        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                refresh.run();
            }
        });

        screen.body.addView(results, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.LIBRARY_RESULTS_TOP_GAP));
        refresh.run();
        return screen.root;
    }

    /** What the list shows for this search and this filter. */
    private static void fill(Activity activity, DataStore data, final Navigation navigation,
                             LinearLayout results, String query, String equipment) {
        results.removeAllViews();
        if (query.trim().isEmpty() && equipment.isEmpty()) {
            for (final Models.Muscle muscle : data.muscles()) {
                results.addView(linkRow(activity, data, muscle.parts.get(0).exercises.get(0),
                        muscle.arabicName, muscle.exerciseCount(),
                        new View.OnClickListener() {
                            @Override public void onClick(View view) {
                                navigation.openGroup(muscle);
                            }
                        }));
                results.addView(UiKit.divider(activity));
            }
            return;
        }

        java.util.List<Models.Exercise> matches = matching(data, query, equipment);
        if (matches.isEmpty()) {
            results.addView(UiKit.text(activity,
                            ArabicText.format(activity, R.string.library_search_none),
                            Dimens.LIBRARY_NOTE_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                    UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            Design.dp(activity, Dimens.LIBRARY_NOTE_HEIGHT)));
            return;
        }
        for (final Models.Exercise exercise : matches) {
            View row = UiKit.listRow(activity, data, exercise, exercise.arabicName,
                    prescription(activity, exercise), UiKit.RowStyle.COMPACT);
            clickEverywhere(row, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.openWorkout(WorkoutSession.single(exercise,
                            ArabicText.format(activity, R.string.library_title)));
                }
            });
            results.addView(row);
            results.addView(UiKit.divider(activity));
        }
    }

    /**
     * The exercises whose name matches what he typed and whose equipment matches the
     * filter. Both names answer, so «بنش» and «press» find the same rows; a leading «ال»
     * is ignored, so «الصدر» and «صدر» are the same search, and a bare letter is just a
     * search for that letter rather than an error.
     */
    static java.util.List<Models.Exercise> matching(DataStore data, String query,
                                                    String equipment) {
        String needle = normalise(query);
        java.util.List<Models.Exercise> found = new java.util.ArrayList<>();
        for (Models.Exercise exercise : data.exercises()) {
            if (!equipment.isEmpty() && !equipment.equals(exercise.equipment)) continue;
            if (needle.isEmpty() || matchesName(exercise, needle)) found.add(exercise);
        }
        return found;
    }

    /** Folds case and drops a leading «ال», so the article he types changes nothing. */
    static String normalise(String text) {
        if (text == null) return "";
        String trimmed = text.trim().toLowerCase(java.util.Locale.ROOT);
        while (trimmed.startsWith("ال") && trimmed.length() > 2) {
            trimmed = trimmed.substring(2);
        }
        return trimmed;
    }

    private static boolean matchesName(Models.Exercise exercise, String needle) {
        return normalise(exercise.arabicName).contains(needle)
                || normalise(exercise.name).contains(needle);
    }

    /** The search field: transparent, the app's own type, right to left. */
    private static EditText searchField(Activity activity) {
        EditText field = new EditText(activity);
        field.setHint(ArabicText.format(activity, R.string.library_search_hint));
        field.setHintTextColor(Design.TEXT_MUTED);
        field.setTextColor(Design.TEXT_PRIMARY);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, Dimens.LIBRARY_SEARCH_TEXT_SIZE);
        field.setTypeface(Design.REGULAR);
        field.setSingleLine(true);
        field.setIncludeFontPadding(false);
        field.setTextDirection(View.TEXT_DIRECTION_RTL);
        field.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        // No block behind it: on this background the hairline under the field is what
        // marks it, and the text and the placeholder do the rest.
        field.setBackground(null);
        int padding = Design.dp(activity, Dimens.LIBRARY_SEARCH_PADDING);
        field.setPadding(0, 0, padding, 0);
        return field;
    }

    /** One chip of the filter: the app's action colour when it is the one chosen. */
    private static TextView chip(Activity activity, String label) {
        TextView chip = UiKit.text(activity, label, Dimens.LIBRARY_CHIP_TEXT_SIZE,
                Design.TEXT_MUTED, Design.MEDIUM);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        int side = Design.dp(activity, Dimens.LIBRARY_CHIP_PADDING);
        chip.setPadding(side, 0, side, 0);
        chip.setClickable(true);
        chip.setFocusable(true);
        return chip;
    }

    private static void paintChip(TextView chip, boolean chosen) {
        chip.setTextColor(chosen ? Design.TEXT_PRIMARY : Design.TEXT_MUTED);
        chip.setBackground(UiKit.roundedBackground(chip.getContext(),
                Dimens.LIBRARY_CHIP_RADIUS, chosen ? Design.ACTION : Design.SURFACE_CARD));
    }

    /** The parts of one group. */
    public static View parts(final Activity activity, final DataStore data,
                             final Navigation navigation, final Models.Muscle muscle) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);
        screen.body.addView(UiKit.header(activity,
                ArabicText.format(activity, R.string.library_title),
                muscle.arabicName,
                ArabicText.format(activity, R.string.library_part_count,
                        ArabicText.exerciseCount(activity, muscle.exerciseCount())),
                ArabicText.format(activity, R.string.action_back),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.goHome();
                    }
                }));
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (final Models.MusclePart part : muscle.parts) {
            screen.body.addView(linkRow(activity, data, part.exercises.get(0), part.arabicName,
                            part.exerciseCount(),
                            new View.OnClickListener() {
                                @Override public void onClick(View view) {
                                    navigation.openPart(muscle, part);
                                }
                            }));
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    /** The exercises of one part; tapping one opens it. */
    public static View exercises(final Activity activity, final DataStore data,
                                 final Navigation navigation, final Models.Muscle muscle,
                                 final Models.MusclePart part) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.LIBRARY_TOP_PADDING);
        screen.body.addView(UiKit.header(activity,
                muscle.arabicName,
                part.arabicName,
                ArabicText.format(activity, R.string.library_part_count,
                        ArabicText.exerciseCount(activity, part.exerciseCount())),
                ArabicText.format(activity, R.string.action_back),
                new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        navigation.openGroup(muscle);
                    }
                }));
        screen.body.addView(UiKit.space(activity, Dimens.LIBRARY_HEADER_LIST_GAP));

        for (final Models.Exercise exercise : part.exercises) {
            View row = UiKit.listRow(activity, data, exercise, exercise.arabicName,
                    prescription(activity, exercise), UiKit.RowStyle.COMPACT);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    navigation.openWorkout(WorkoutSession.single(exercise,
                            ArabicText.format(activity, R.string.library_title)));
                }
            });
            screen.body.addView(row);
            screen.body.addView(UiKit.divider(activity));
        }
        return screen.root;
    }

    /** A row that opens another list: a drawing from the list it opens, a name, a count. */
    private static View linkRow(Activity activity, DataStore data, Models.Exercise drawing,
                                String name, int count, View.OnClickListener listener) {
        View row = UiKit.listRow(activity, data, drawing, name,
                ArabicText.exerciseCount(activity, count), UiKit.RowStyle.COMPACT);
        clickEverywhere(row, listener);
        return row;
    }

    /** The whole row answers a tap, wherever inside it the finger lands. */
    private static void clickEverywhere(View view, View.OnClickListener listener) {
        view.setOnClickListener(listener);
        view.setClickable(true);
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                clickEverywhere(group.getChildAt(i), listener);
            }
        }
    }

    /** "٤ مجموعات × ١٠-١٢", or a dash when the data gives no numbers for the exercise. */
    private static CharSequence prescription(Activity activity, Models.Exercise exercise) {
        if (exercise.defaultSets <= 0) {
            return ArabicText.format(activity, R.string.value_unknown);
        }
        return ArabicText.setsLine(activity, exercise.defaultSets, exercise.defaultReps);
    }
}
