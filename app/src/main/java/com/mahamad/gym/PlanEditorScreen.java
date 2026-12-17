package com.mahamad.gym;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;

import java.util.Calendar;
import java.util.List;

/**
 * Making a plan, in three steps: its name, the exercises and their order, then
 * the day and the time. The same screen edits a plan that already exists, and
 * deletes it from the last step.
 */
public final class PlanEditorScreen {

    /** Where the notification permission is asked for, the moment a plan needs one. */
    private static final int REQUEST_NOTIFICATIONS = 7001;

    private static final int STEP_NAME = 0;
    private static final int STEP_EXERCISES = 1;
    private static final int STEP_WHEN = 2;

    private PlanEditorScreen() {}

    public static View create(final Activity activity, final DataStore data,
                              final Navigation navigation, final PlanDraft draft, int step) {
        switch (step) {
            case STEP_EXERCISES: return exercisesStep(activity, data, navigation, draft);
            case STEP_WHEN: return whenStep(activity, data, navigation, draft);
            default: return nameStep(activity, navigation, draft);
        }
    }

    // ------------------------------------------------------------------ step 1

    private static View nameStep(final Activity activity, final Navigation navigation,
                                 final PlanDraft draft) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLANS_TOP_PADDING);
        screen.body.addView(UiKit.header(activity, label(activity, draft),
                ArabicText.format(activity, R.string.plan_step_name), ""));
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_HEADER_ACTION_GAP));

        final EditText input = nameInput(activity, draft);
        screen.body.addView(input, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PLAN_INPUT_HEIGHT)));

        final TextView error = errorLine(activity);
        screen.body.addView(error);

        TextView next = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.plan_continue));
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                draft.name = input.getText().toString().trim();
                if (draft.name.isEmpty()) {
                    error.setText(ArabicText.format(activity, R.string.plan_name_empty));
                    return;
                }
                navigation.editPlan(draft, STEP_EXERCISES);
            }
        });
        screen.footer.addView(UiKit.space(activity, Dimens.PLAN_FOOTER_GAP));
        screen.footer.addView(next);
        return screen.root;
    }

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

    // ------------------------------------------------------------------ step 2

    private static View exercisesStep(final Activity activity, final DataStore data,
                                      final Navigation navigation, final PlanDraft draft) {
        UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLANS_TOP_PADDING);
        screen.body.addView(UiKit.header(activity, label(activity, draft),
                ArabicText.format(activity, R.string.plan_step_exercises),
                ArabicText.exerciseCount(activity, draft.exerciseIds.size())));
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_HEADER_ACTION_GAP));

        for (int i = 0; i < draft.exerciseIds.size(); i++) {
            screen.body.addView(exerciseRow(activity, data, navigation, draft, i));
            screen.body.addView(UiKit.divider(activity));
        }

        TextView add = secondaryButton(activity, R.string.plan_add_exercise);
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                pickGroup(activity, data, navigation, draft);
            }
        });
        screen.body.addView(add, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.PLAN_SECONDARY_HEIGHT),
                Dimens.PLANS_LIST_TOP_GAP));

        final TextView error = errorLine(activity);
        screen.body.addView(error);

        TextView next = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.plan_continue));
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (draft.exerciseIds.isEmpty()) {
                    error.setText(ArabicText.format(activity, R.string.plan_no_exercises));
                    return;
                }
                navigation.editPlan(draft, STEP_WHEN);
            }
        });
        screen.footer.addView(UiKit.space(activity, Dimens.PLAN_FOOTER_GAP));
        screen.footer.addView(next);
        return screen.root;
    }

    /** One exercise of the plan, with the controls that move it or take it out. */
    private static View exerciseRow(final Activity activity, DataStore data,
                                    final Navigation navigation, final PlanDraft draft,
                                    final int index) {
        LinearLayout row = UiKit.horizontalRow(activity);
        row.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(activity, Dimens.PLAN_EXERCISE_ROW_HEIGHT)));

        Models.Exercise exercise = data.exerciseById(draft.exerciseIds.get(index));
        String name = exercise == null ? draft.exerciseIds.get(index) : exercise.arabicName;
        row.addView(UiKit.text(activity, ArabicText.digits(index + 1) + ". " + name,
                        Dimens.PLAN_EXERCISE_NAME_SIZE, Design.TEXT_PRIMARY, Design.REGULAR),
                UiKit.layoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(smallButton(activity, R.string.plan_remove, new View.OnClickListener() {
            @Override public void onClick(View view) {
                draft.exerciseIds.remove(index);
                navigation.editPlan(draft, STEP_EXERCISES);
            }
        }));
        row.addView(smallButton(activity, R.string.plan_move_up, new View.OnClickListener() {
            @Override public void onClick(View view) {
                swap(draft.exerciseIds, index, index - 1);
                navigation.editPlan(draft, STEP_EXERCISES);
            }
        }));
        row.addView(smallButton(activity, R.string.plan_move_down, new View.OnClickListener() {
            @Override public void onClick(View view) {
                swap(draft.exerciseIds, index, index + 1);
                navigation.editPlan(draft, STEP_EXERCISES);
            }
        }));
        return row;
    }

    /** Swaps two entries; a move off either end of the list does nothing. */
    private static void swap(List<String> ids, int from, int to) {
        if (from < 0 || to < 0 || from >= ids.size() || to >= ids.size()) return;
        String moved = ids.get(from);
        ids.set(from, ids.get(to));
        ids.set(to, moved);
    }

    /** Muscle, then part, then exercise: the catalog walked the way the catalog does. */
    private static void pickGroup(final Activity activity, final DataStore data,
                                  final Navigation navigation, final PlanDraft draft) {
        final List<Models.Muscle> muscles = data.muscles();
        String[] names = new String[muscles.size()];
        for (int i = 0; i < muscles.size(); i++) names[i] = muscles.get(i).arabicName;
        ChoiceDialog.show(activity, ArabicText.format(activity, R.string.plan_pick_group), names,
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        pickPart(activity, data, navigation, draft, muscles.get(index));
                    }
                });
    }

    private static void pickPart(final Activity activity, final DataStore data,
                                 final Navigation navigation, final PlanDraft draft,
                                 final Models.Muscle muscle) {
        String[] names = new String[muscle.parts.size()];
        for (int i = 0; i < muscle.parts.size(); i++) names[i] = muscle.parts.get(i).arabicName;
        ChoiceDialog.show(activity, ArabicText.format(activity, R.string.plan_pick_part), names,
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        pickExercise(activity, data, navigation, draft, muscle.parts.get(index));
                    }
                });
    }

    private static void pickExercise(final Activity activity, final DataStore data,
                                     final Navigation navigation, final PlanDraft draft,
                                     final Models.MusclePart part) {
        String[] names = new String[part.exercises.size()];
        for (int i = 0; i < part.exercises.size(); i++) {
            names[i] = part.exercises.get(i).arabicName;
        }
        ChoiceDialog.show(activity, ArabicText.format(activity, R.string.plan_pick_exercise), names,
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        draft.exerciseIds.add(part.exercises.get(index).id);
                        navigation.editPlan(draft, STEP_EXERCISES);
                    }
                });
    }

    // ------------------------------------------------------------------ step 3

    private static View whenStep(final Activity activity, final DataStore data,
                                 final Navigation navigation, final PlanDraft draft) {
        final UiKit.Screen screen = UiKit.scrollingScreen(activity, Dimens.PLANS_TOP_PADDING);
        screen.body.addView(UiKit.header(activity, label(activity, draft),
                ArabicText.format(activity, R.string.plan_step_when), ""));
        screen.body.addView(UiKit.space(activity, Dimens.PLANS_HEADER_ACTION_GAP));

        screen.body.addView(stepRow(activity, R.string.plan_date_row,
                ArabicText.longDate(activity, draft.date), new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        pickDate(activity, navigation, draft);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));
        screen.body.addView(stepRow(activity, R.string.plan_time_row,
                ArabicText.clock(activity, draft.hour, draft.minute), new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        pickTime(activity, navigation, draft);
                    }
                }));
        screen.body.addView(UiKit.divider(activity));

        if (!draft.isNew()) {
            TextView delete = secondaryButton(activity, R.string.plan_delete);
            delete.setTextColor(Design.TEXT_MUTED);
            delete.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    confirmDelete(activity, data, navigation, draft);
                }
            });
            screen.body.addView(delete, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Design.dp(activity, Dimens.PLAN_SECONDARY_HEIGHT), Dimens.PLANS_LIST_TOP_GAP));
        }

        TextView save = UiKit.primaryButton(activity,
                ArabicText.format(activity, R.string.plan_save));
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                savePlan(activity, data, navigation, draft);
            }
        });
        screen.footer.addView(UiKit.space(activity, Dimens.PLAN_FOOTER_GAP));
        screen.footer.addView(save);
        return screen.root;
    }

    private static void pickDate(Activity activity, final Navigation navigation,
                                 final PlanDraft draft) {
        Calendar day = Calendar.getInstance();
        String[] parts = draft.date.split("-");
        if (parts.length == 3) {
            try {
                day.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                        Integer.parseInt(parts[2]));
            } catch (NumberFormatException ignored) {
                // An unreadable date starts the picker on today.
            }
        }
        new DatePickerDialog(activity, new DatePickerDialog.OnDateSetListener() {
            @Override public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                draft.date = PlanTime.isoDay(year, month, dayOfMonth);
                navigation.editPlan(draft, STEP_WHEN);
            }
        }, day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH)).show();
    }

    private static void pickTime(Activity activity, final Navigation navigation,
                                 final PlanDraft draft) {
        new TimePickerDialog(activity, new TimePickerDialog.OnTimeSetListener() {
            @Override public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                draft.hour = hourOfDay;
                draft.minute = minute;
                navigation.editPlan(draft, STEP_WHEN);
            }
        }, draft.hour, draft.minute, false).show();
    }

    private static void confirmDelete(final Activity activity, final DataStore data,
                                      final Navigation navigation, final PlanDraft draft) {
        ChoiceDialog.show(activity,
                ArabicText.format(activity, R.string.plan_delete_confirm, draft.name),
                new String[]{ArabicText.format(activity, R.string.plan_delete_yes),
                        ArabicText.format(activity, R.string.plan_cancel)},
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        if (index != 0) return;
                        data.deletePlan(draft.editingId);
                        PlanAlarms.cancel(activity, draft.editingId);
                        PlanAlarms.syncAll(activity, data.plans());
                        navigation.openPlans();
                    }
                });
    }

    /** Stores the plan, sets its reminder, and asks for the permission it needs. */
    private static void savePlan(Activity activity, DataStore data, Navigation navigation,
                                 PlanDraft draft) {
        Models.Plan plan = draft.toPlan();
        if (draft.isNew()) {
            data.addPlan(plan);
        } else {
            plan.notifiedAt = "";
            data.updatePlan(plan);
        }
        PlanAlarms.ensureChannel(activity);
        PlanAlarms.syncAll(activity, data.plans());
        askForNotifications(activity);
        navigation.openPlans();
    }

    /** Android 13 and later will not post anything until he says yes. */
    private static void askForNotifications(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (activity.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        activity.requestPermissions(
                new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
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

    private static View smallButton(Activity activity, int labelRes, View.OnClickListener listener) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.PLAN_SMALL_BUTTON_TEXT_SIZE, Design.TEXT_PRIMARY, Design.REGULAR);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_SMALL_BUTTON_RADIUS,
                Design.SURFACE_CHIP));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = UiKit.layoutParams(
                Design.dp(activity, Dimens.PLAN_SMALL_BUTTON_WIDTH),
                Design.dp(activity, Dimens.PLAN_SMALL_BUTTON_HEIGHT));
        params.setMarginStart(Design.dp(activity, Dimens.ROW_CHEVRON_GAP / 2f));
        button.setLayoutParams(params);
        return button;
    }
}
