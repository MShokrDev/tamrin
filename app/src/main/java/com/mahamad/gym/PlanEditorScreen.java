package com.mahamad.gym;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;

import java.util.List;

/**
 * A plan on one page: its name, the exercises in his order, and the weekday and
 * time it repeats on. Nothing here moves him to another step.
 */
public final class PlanEditorScreen {

    /** How solid the row looks while he is dragging it. */
    private static final float DIM_WHILE_DRAGGING = 0.6f;

    private PlanEditorScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final PlanDraft draft) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLANS_TOP_PADDING);
        screen.body.addView(UiKit.header(activity, label(activity, draft),
                ArabicText.format(activity, R.string.plan_name_title), ""));

        final EditText input = nameInput(activity, draft);
        screen.body.addView(input, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLAN_INPUT_HEIGHT),
                Dimens.PLANS_HEADER_ACTION_GAP));

        final TextView error = errorLine(activity);
        screen.body.addView(error);

        addSection(activity, screen.body, R.string.plan_step_exercises);
        for (int i = 0; i < draft.exerciseIds.size(); i++) {
            screen.body.addView(exerciseRow(activity, data, navigation, draft, i));
            screen.body.addView(UiKit.divider(activity));
        }
        TextView add = secondaryButton(activity, R.string.plan_add_exercise);
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                navigation.pickExercises(new ExercisePicker.Listener() {
                    @Override public void onPicked(Models.Exercise exercise) {
                        draft.exerciseIds.add(exercise.id);
                        navigation.editPlan(draft);
                    }
                });
            }
        });
        screen.body.addView(add, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLAN_SECONDARY_HEIGHT),
                Dimens.PLANS_LIST_TOP_GAP));

        screen.body.addView(UiKit.space(activity, Dimens.PLANS_LIST_TOP_GAP));
        screen.body.addView(stepRow(activity, R.string.plan_appointment_row,
                appointmentText(activity, draft), new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        pickAppointment(activity, navigation, draft);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        if (draft.appointment) {
            screen.body.addView(stepRow(activity, R.string.plan_day_row,
                    ArabicText.weekdayName(activity, draft.weekday), new View.OnClickListener() {
                        @Override public void onClick(View view) {
                            pickWeekday(activity, navigation, draft);
                        }
                    }));
            screen.body.addView(UiKit.divider(activity));
            screen.body.addView(stepRow(activity, R.string.plan_time_row,
                    ArabicText.clock(activity, draft.hour, draft.minute),
                    new View.OnClickListener() {
                        @Override public void onClick(View view) {
                            pickTime(activity, navigation, draft);
                        }
                    }));
            screen.body.addView(UiKit.divider(activity));
            screen.body.addView(reminderSwitch(activity, draft));
            screen.body.addView(UiKit.divider(activity));
        }

        TextView save = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.plan_save));
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                draft.name = input.getText().toString().trim();
                if (draft.name.isEmpty()) {
                    error.setText(ArabicText.format(activity, R.string.plan_name_empty));
                    return;
                }
                if (draft.exerciseIds.isEmpty()) {
                    error.setText(ArabicText.format(activity, R.string.plan_no_exercises));
                    return;
                }
                savePlan(activity, data, navigation, draft);
            }
        });
        screen.footer.addView(UiKit.space(activity, Dimens.PLAN_FOOTER_GAP));
        screen.footer.addView(save);
        keepScrollPosition(activity, screen, draft);
        return screen.root;
    }

    /**
     * The form is rebuilt whenever a sub-screen changes something, so its scroll
     * position is kept in the draft and put back once the page has laid out. Opening
     * or closing the keyboard does not move it: the position is only read back from
     * the page itself, never recomputed.
     */
    private static void keepScrollPosition(Activity activity, UiKit.Screen screen,
                                           final PlanDraft draft) {
        final android.widget.ScrollView scroller = scrollViewIn(screen.root);
        if (scroller == null) return;
        scroller.post(new Runnable() {
            @Override public void run() {
                scroller.scrollTo(0, draft.scrollY);
            }
        });
        scroller.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override public void onScrollChange(View view, int x, int y, int oldX, int oldY) {
                draft.scrollY = y;
            }
        });
    }

    private static android.widget.ScrollView scrollViewIn(View root) {
        if (root instanceof android.widget.ScrollView) return (android.widget.ScrollView) root;
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) root;
        for (int i = 0; i < group.getChildCount(); i++) {
            android.widget.ScrollView found = scrollViewIn(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    // -------------------------------------------------------------- the page

    private static EditText nameInput(Activity activity, final PlanDraft draft) {
        EditText input = new EditText(activity);
        input.setText(draft.name);
        input.setHint(ArabicText.format(activity, R.string.plan_name_hint));
        input.setHintTextColor(Design.TEXT_MUTED);
        input.setTextColor(Design.TEXT_PRIMARY);
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, Dimens.PLAN_INPUT_TEXT_SIZE);
        input.setTypeface(Design.REGULAR);
        input.setSingleLine(true);
        input.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        input.setTextDirection(View.TEXT_DIRECTION_RTL);
        int padding = Design.dp(activity, Dimens.PLAN_INPUT_PADDING);
        input.setPadding(padding, 0, padding, 0);
        input.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_INPUT_RADIUS,
                Design.SURFACE_CARD));
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                draft.name = s.toString().trim();
            }
        });
        return input;
    }

    private static void addSection(Activity activity, LinearLayout body, int labelRes) {
        TextView label = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.SETTINGS_SECTION_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        LinearLayout.LayoutParams params = UiKit.layoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = Design.dp(activity, Dimens.PLANS_LIST_TOP_GAP);
        params.bottomMargin = Design.dp(activity, Dimens.PLAN_ERROR_TOP_GAP);
        body.addView(label, params);
    }

    /**
     * One exercise of the plan, read right to left as one calm line: its own picture,
     * its name, the small red button that takes it out, and the handle that moves it.
     * The name gets the middle and the most room; the two controls are the same small
     * square, so neither of them shouts.
     */
    private static View exerciseRow(final Activity activity, DataStore data,
                                    final Navigation navigation, final PlanDraft draft,
                                    final int index) {
        final LinearLayout row = UiKit.horizontalRow(activity);
        row.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PLAN_EXERCISE_ROW_HEIGHT)));

        Models.Exercise exercise = data.exerciseById(draft.exerciseIds.get(index));
        String name = exercise == null ? draft.exerciseIds.get(index) : exercise.arabicName;

        LinearLayout.LayoutParams thumbParams = UiKit.layoutParams(
                Design.dp(activity, Dimens.PLAN_THUMB_SIZE),
                Design.dp(activity, Dimens.PLAN_THUMB_SIZE));
        thumbParams.setMarginEnd(Design.dp(activity, Dimens.PLAN_ROW_GAP));
        row.addView(thumbnail(activity, exercise), thumbParams);

        row.addView(UiKit.text(activity, name, Dimens.PLAN_EXERCISE_NAME_SIZE,
                        Design.TEXT_PRIMARY, Design.REGULAR),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(iconButton(activity, "\u2715", R.string.plan_remove, Design.DANGER,
                Design.TEXT_PRIMARY, new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        draft.exerciseIds.remove(index);
                        navigation.editPlan(draft);
                    }
                }));
        row.addView(dragHandle(activity, navigation, draft, row, index));
        return row;
    }

    /**
     * The exercise's own picture, from the dataset that covers every exercise, so the
     * row always has one. When there is no picture the tile stays empty rather than
     * borrowing another exercise's.
     */
    private static View thumbnail(Activity activity, Models.Exercise exercise) {
        FrameLayout tile = new FrameLayout(activity);
        tile.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_THUMB_RADIUS,
                Design.SURFACE_CARD));
        android.graphics.Bitmap picture = exercise == null
                ? null : RepDbFigure.picture(activity, exercise.id);
        if (picture != null) {
            ImageView image = new ImageView(activity);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(picture);
            int inset = Design.dp(activity, Dimens.PLAN_THUMB_INSET);
            FrameLayout.LayoutParams imageParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            imageParams.setMargins(inset, inset, inset, inset);
            tile.addView(image, imageParams);
        }
        return tile;
    }

    /**
     * The handle: drag the row up or down and it moves as far as he takes it, once, on
     * release. The handle takes the gesture itself, so the page does not scroll under
     * his finger while he is moving a row.
     */
    private static View dragHandle(final Activity activity, final Navigation navigation,
                                   final PlanDraft draft, final LinearLayout row, final int index) {
        final TextView handle = UiKit.text(activity, "\u2261",
                Dimens.PLAN_ICON_BUTTON_GLYPH_SIZE, Design.TEXT_MUTED, Design.BOLD);
        handle.setContentDescription(ArabicText.format(activity, R.string.plan_drag_handle));
        handle.setGravity(Gravity.CENTER);
        handle.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_ICON_BUTTON_RADIUS,
                Design.SURFACE_CARD));
        final int rowHeight = Design.dp(activity, Dimens.PLAN_EXERCISE_ROW_HEIGHT);
        handle.setOnTouchListener(new View.OnTouchListener() {
            private float startY;
            private int from;
            private int target;
            private boolean dragging;

            @Override public boolean onTouch(View view, android.view.MotionEvent event) {
                switch (event.getActionMasked()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        startY = event.getRawY();
                        from = index;
                        target = index;
                        dragging = true;
                        // Without this the page's ScrollView takes the gesture away as soon
                        // as the finger moves, which is why the row never moved on a phone.
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                        return true;
                    case android.view.MotionEvent.ACTION_MOVE:
                        if (!dragging) return true;
                        float moved = event.getRawY() - startY;
                        row.setTranslationY(moved);
                        row.setAlpha(DIM_WHILE_DRAGGING);
                        int rows = Math.round(moved / rowHeight);
                        int wanted = from + rows;
                        target = Math.max(0, Math.min(draft.exerciseIds.size() - 1, wanted));
                        return true;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        if (!dragging) return false;
                        dragging = false;
                        view.getParent().requestDisallowInterceptTouchEvent(false);
                        row.setTranslationY(0);
                        row.setAlpha(1f);
                        if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP
                                && target != from) {
                            draft.exerciseIds.add(target, draft.exerciseIds.remove(from));
                            navigation.editPlan(draft);
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
        LinearLayout.LayoutParams params = UiKit.layoutParams(
                Design.dp(activity, Dimens.PLAN_DRAG_HANDLE_SIZE),
                Design.dp(activity, Dimens.PLAN_DRAG_HANDLE_SIZE));
        params.setMarginStart(Design.dp(activity, Dimens.PLAN_ROW_GAP));
        handle.setLayoutParams(params);
        return handle;
    }

    /** Swaps two entries; a move off either end of the list does nothing. */
    private static void swap(List<String> ids, int from, int to) {
        if (from < 0 || to < 0 || from >= ids.size() || to >= ids.size()) return;
        String moved = ids.get(from);
        ids.set(from, ids.get(to));
        ids.set(to, moved);
    }

    /** «يوم وساعة» or «بدون موعد», as the appointment row writes it. */
    private static CharSequence appointmentText(Activity activity, PlanDraft draft) {
        return ArabicText.format(activity, draft.appointment
                ? R.string.plan_appointment_timed
                : R.string.plan_no_appointment);
    }

    /**
     * The reminder as a switch: the state is visible at a glance instead of being a
     * word he has to tap through. The value underneath is the same plan field.
     */
    private static View reminderSwitch(final Activity activity, final PlanDraft draft) {
        LinearLayout row = UiKit.horizontalRow(activity);
        row.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.SETTINGS_ROW_HEIGHT)));
        row.addView(UiKit.text(activity, ArabicText.format(activity, R.string.plan_reminder_row),
                        Dimens.SETTINGS_LABEL_SIZE, Design.TEXT_PRIMARY, Design.BOLD),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final android.widget.Switch toggle = new android.widget.Switch(activity);
        toggle.setChecked(draft.reminder);
        toggle.setText("");
        toggle.setContentDescription(ArabicText.format(activity, R.string.plan_reminder_row));
        toggle.setPadding(0, 0, Design.dp(activity, Dimens.PAGE_PADDING), 0);
        styleSwitch(activity, toggle);
        toggle.setClickable(true);
        toggle.setFocusable(true);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                // The switch has already flipped itself by the time this runs, so its
                // own state is the new value.
                draft.reminder = toggle.isChecked();
            }
        });
        row.addView(toggle);
        // The whole row is the target: tapping the word flips the same switch.
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                toggle.setChecked(!toggle.isChecked());
                draft.reminder = toggle.isChecked();
            }
        });
        return row;
    }

    /** The switch wears the app's colours and reads right-to-left like the page. */
    private static void styleSwitch(Activity activity,
                                    android.widget.Switch toggle) {
        int[][] states = {{android.R.attr.state_checked}, {}};
        int[] trackColours = {Design.ACTION, Design.SURFACE_CHIP};
        int[] thumbColours = {Design.TEXT_ON_LIGHT, Design.TEXT_MUTED};
        android.content.res.ColorStateList track =
                new android.content.res.ColorStateList(states, trackColours);
        android.content.res.ColorStateList thumb =
                new android.content.res.ColorStateList(states, thumbColours);
        toggle.setTrackTintList(track);
        toggle.setThumbTintList(thumb);
        toggle.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    }

    /** Timed or not: the choice covers the day and the time together. */
    private static void pickAppointment(final Activity activity, final Navigation navigation,
                                        final PlanDraft draft) {
        ChoiceDialog.show(activity, ArabicText.format(activity, R.string.plan_pick_appointment),
                new String[]{
                        ArabicText.format(activity, R.string.plan_appointment_timed),
                        ArabicText.format(activity, R.string.plan_no_appointment)},
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        draft.appointment = index == 0;
                        navigation.editPlan(draft);
                    }
                });
    }

    /** The seven weekdays, by the names the app already uses. */
    private static void pickWeekday(final Activity activity, final Navigation navigation,
                                    final PlanDraft draft) {
        String[] names = new String[ArabicText.DAY_CODES.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = ArabicText.weekdayName(activity, ArabicText.DAY_CODES[i]);
        }
        ChoiceDialog.show(activity, ArabicText.format(activity, R.string.plan_pick_day), names,
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        draft.weekday = ArabicText.DAY_CODES[index];
                        navigation.editPlan(draft);
                    }
                });
    }

    private static void pickTime(Activity activity, final Navigation navigation,
                                 final PlanDraft draft) {
        new TimePickerDialog(activity, new TimePickerDialog.OnTimeSetListener() {
            @Override public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                draft.hour = hourOfDay;
                draft.minute = minute;
                navigation.editPlan(draft);
            }
        }, draft.hour, draft.minute, false).show();
    }

    /** Stores the plan, sets its weekly reminder, and asks for the permission it needs. */
    private static void savePlan(Activity activity, DataStore data, Navigation navigation,
                                 PlanDraft draft) {
        Models.Plan plan = draft.toPlan();
        if (draft.isNew()) {
            data.addPlan(plan);
        } else {
            plan.notifiedOn = "";
            data.updatePlan(plan);
        }
        PlanAlarms.ensureChannel(activity);
        PlanAlarms.syncAll(activity, data.plans());
        if (!Notifications.allowed(activity)) Notifications.request(activity);
        navigation.openPlans();
    }

    // -------------------------------------------------------------- pieces

    private static String label(Activity activity, PlanDraft draft) {
        return ArabicText.format(activity, draft.isNew()
                ? R.string.plan_new_label
                : R.string.plan_edit_label);
    }

    private static TextView errorLine(Activity activity) {
        TextView error = UiKit.text(activity, "", Dimens.PLAN_ERROR_SIZE, Design.TEXT_MUTED,
                Design.REGULAR);
        error.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.PLAN_ERROR_TOP_GAP));
        return error;
    }

    private static View stepRow(Activity activity, int labelRes, CharSequence value,
                                View.OnClickListener listener) {
        LinearLayout row = UiKit.valueRow(activity,
                ArabicText.format(activity, labelRes), value);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);
        return row;
    }

    private static TextView secondaryButton(Activity activity, int labelRes) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.PLANS_ADD_TEXT_SIZE, Design.TEXT_PRIMARY, Design.MEDIUM);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLANS_ADD_RADIUS,
                Design.SURFACE_CARD));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    /** The small icon-only button: one square, one radius, wherever it appears. */
    private static View iconButton(Activity activity, String glyph, int descriptionRes,
                                   int background, int textColor,
                                   View.OnClickListener listener) {
        TextView button = UiKit.text(activity, glyph,
                Dimens.PLAN_ICON_BUTTON_GLYPH_SIZE, textColor, Design.BOLD);
        button.setContentDescription(ArabicText.format(activity, descriptionRes));
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_ICON_BUTTON_RADIUS,
                background));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = UiKit.layoutParams(
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE),
                Design.dp(activity, Dimens.PLAN_ICON_BUTTON_SIZE));
        params.setMarginStart(Design.dp(activity, Dimens.PLAN_ROW_GAP));
        button.setLayoutParams(params);
        return button;
    }
}
