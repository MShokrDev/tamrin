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
    public String date = ArabicText.todayIso();
    /** Evening by default; he sets the real time in the last step. */
    public int hour = 18;
    public int minute = 0;

    public static PlanDraft forNew() {
        return new PlanDraft();
    }

    public static PlanDraft from(Models.Plan plan) {
        PlanDraft draft = new PlanDraft();
        draft.editingId = plan.id;
        draft.name = plan.name;
        draft.exerciseIds.addAll(plan.exerciseIds);
        if (!plan.date.isEmpty()) draft.date = plan.date;
        draft.hour = plan.hour;
        draft.minute = plan.minute;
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
        plan.date = date;
        plan.hour = hour;
        plan.minute = minute;
        plan.exerciseIds.addAll(exerciseIds);
        return plan;
    }
}
