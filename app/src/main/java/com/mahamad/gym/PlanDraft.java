package com.mahamad.gym;

import java.util.ArrayList;
import java.util.List;

/** A plan being written or edited, before it is saved. Plain state, no views. */
public final class PlanDraft {

    /** The plan being edited, or null when this is a new one. */
    public String editingId;
    public String name = "";
    /** Exercise ids, in the order he put them. */
    public final List<String> exerciseIds = new ArrayList<>();
    /** The weekday it repeats on, today's until he picks another. */
    public String weekday = ArabicText.DAY_CODES[ArabicText.todayDayIndex()];
    /** Evening by default; he sets the real time in the last step. */
    public int hour = 18;
    public int minute = 0;
    /** False for a plan he opens whenever he likes: no day, no time, no reminder. */
    public boolean appointment = true;
    /** False when this plan keeps its time but never sends a notification. */
    public boolean reminder = true;
    /** Where the form was scrolled to, so a sub-screen can come back to the same place. */
    public int scrollY;

    public static PlanDraft forNew() {
        return new PlanDraft();
    }

    public static PlanDraft from(Models.Plan plan) {
        PlanDraft draft = new PlanDraft();
        draft.editingId = plan.id;
        draft.name = plan.name;
        draft.exerciseIds.addAll(plan.exerciseIds);
        if (!plan.weekday.isEmpty()) draft.weekday = plan.weekday;
        draft.hour = plan.hour;
        draft.minute = plan.minute;
        draft.appointment = plan.appointment;
        draft.reminder = plan.reminder;
        return draft;
    }

    public boolean isNew() {
        return editingId == null || editingId.isEmpty();
    }

    /** The plan as it will be stored, with the draft's id when it is an edit. */
    public Models.Plan toPlan() {
        Models.Plan plan = new Models.Plan();
        plan.id = editingId == null ? "" : editingId;
        plan.name = name.trim();
        plan.weekday = weekday;
        plan.hour = hour;
        plan.minute = minute;
        plan.appointment = appointment;
        plan.reminder = reminder;
        plan.exerciseIds.addAll(exerciseIds);
        return plan;
    }
}
