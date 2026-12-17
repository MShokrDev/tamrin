package com.mahamad.gym;

import java.util.ArrayList;
import java.util.List;

/**
 * The workout in progress: which exercise is on screen, which alternative he
 * chose for it, how many sets are done, the weight he set, and what gets written
 * to the log when the last set of the last exercise is finished. Holds no views.
 */
public final class WorkoutSession {

    private final List<Models.PlanItem> items;
    private final String title;
    private long startedAtMs;

    private int index;
    private int completedSets;
    private boolean finished;
    private boolean resumed;

    private WorkoutSession(List<Models.PlanItem> items, int startIndex, String title) {
        this.items = new ArrayList<>(items);
        this.title = title;
        this.startedAtMs = System.currentTimeMillis();
        this.index = clamp(startIndex);
    }

    /** A session over a training day's list, starting at {@code startIndex}. */
    public static WorkoutSession of(List<Models.PlanItem> items, int startIndex, String title) {
        return new WorkoutSession(items, startIndex, title);
    }

    /** A session over one exercise, used when an exercise is opened from the library. */
    public static WorkoutSession single(Models.Exercise exercise, String title) {
        List<Models.PlanItem> only = new ArrayList<>();
        only.add(itemFor(exercise));
        return new WorkoutSession(only, 0, title);
    }

    /** A session over a list of exercises, in the order the list gives them. */
    public static WorkoutSession forExercises(List<Models.Exercise> exercises, String title) {
        List<Models.PlanItem> items = new ArrayList<>();
        for (Models.Exercise exercise : exercises) items.add(itemFor(exercise));
        return new WorkoutSession(items, 0, title);
    }

    private static Models.PlanItem itemFor(Models.Exercise exercise) {
        Models.PlanItem item = new Models.PlanItem();
        item.exercise = exercise;
        item.sets = exercise.defaultSets;
        item.reps = exercise.defaultReps;
        return item;
    }

    // ---------------------------------------------------------------- state

    public String title() {
        return title;
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean isFinished() {
        return finished;
    }

    /** True when this session came back from disk after the app was closed mid-workout. */
    public boolean isResumed() {
        return resumed;
    }

    public void markResumed() {
        resumed = true;
    }

    /** One-based position of the exercise on screen. */
    public int position() {
        return index + 1;
    }

    public Models.PlanItem current() {
        return items.isEmpty() ? null : items.get(index);
    }

    public Models.Exercise chosenExercise() {
        Models.PlanItem item = current();
        return item == null ? null : item.exercise;
    }

    public int completedSets() {
        return completedSets;
    }

    public int targetSets() {
        Models.PlanItem item = current();
        return item == null ? 0 : item.sets;
    }

    public String reps() {
        Models.PlanItem item = current();
        return item == null ? "" : item.reps;
    }

    public boolean hasNext() {
        return index + 1 < items.size();
    }

    public Models.PlanItem next() {
        return hasNext() ? items.get(index + 1) : null;
    }

    /** How many progress segments are lit: the current one counts as reached. */
    public int reachedSegments() {
        return Math.min(index + 1, items.size());
    }

    // --------------------------------------------------------------- actions

    /** Records one finished set, moving on when the target is met. */
    public void completeSet() {
        if (finished || isEmpty()) return;
        completedSets++;
        if (completedSets < targetSets()) return;
        if (hasNext()) {
            moveToNext();
        } else {
            finished = true;
        }
    }

    /** Skips the current exercise. Returns false when it was the last one. */
    public boolean skipCurrent() {
        if (finished || isEmpty()) return false;
        if (!hasNext()) {
            finished = true;
            return false;
        }
        moveToNext();
        return true;
    }

    private void moveToNext() {
        index++;
        completedSets = 0;
    }

    // ------------------------------------------------------- saving progress

    /**
     * The session as it stands, so it can be picked up after the app is closed. Every
     * action re-renders through the activity, which is where this gets written.
     */
    public org.json.JSONObject toJson() {
        try {
            org.json.JSONObject json = new org.json.JSONObject();
            json.put("title", title);
            json.put("index", index);
            json.put("completedSets", completedSets);
            json.put("startedAtMs", startedAtMs);
            json.put("finished", finished);
            org.json.JSONArray itemArray = new org.json.JSONArray();
            for (Models.PlanItem item : items) {
                org.json.JSONObject entry = new org.json.JSONObject();
                entry.put("exercise", item.exercise == null ? "" : item.exercise.id);
                entry.put("original", item.originalExercise == null ? "" : item.originalExercise.id);
                entry.put("sets", item.sets);
                entry.put("reps", item.reps);
                itemArray.put(entry);
            }
            json.put("items", itemArray);
            return json;
        } catch (org.json.JSONException e) {
            throw new IllegalStateException("could not write the session", e);
        }
    }

    /** Rebuilds a saved session, or null when the pack no longer has its exercises. */
    public static WorkoutSession restore(String json, DataStore data) {
        if (json == null || json.isEmpty()) return null;
        try {
            org.json.JSONObject object = new org.json.JSONObject(json);
            org.json.JSONArray itemArray = object.optJSONArray("items");
            if (itemArray == null || itemArray.length() == 0) return null;
            List<Models.PlanItem> restoredItems = new ArrayList<>();
            for (int i = 0; i < itemArray.length(); i++) {
                org.json.JSONObject entry = itemArray.optJSONObject(i);
                if (entry == null) return null;
                Models.Exercise exercise = data.exerciseById(entry.optString("exercise", ""));
                if (exercise == null) return null;
                Models.PlanItem item = new Models.PlanItem();
                item.exercise = exercise;
                item.originalExercise = data.exerciseById(entry.optString("original", ""));
                if (item.originalExercise == null) item.originalExercise = exercise;
                item.sets = entry.optInt("sets", 0);
                item.reps = entry.optString("reps", "");
                restoredItems.add(item);
            }
            WorkoutSession session = new WorkoutSession(restoredItems, object.optInt("index", 0),
                    object.optString("title", ""));
            session.startedAtMs = object.optLong("startedAtMs", System.currentTimeMillis());
            session.completedSets = object.optInt("completedSets", 0);
            session.finished = object.optBoolean("finished", false);
            session.resumed = true;
            return session;
        } catch (org.json.JSONException e) {
            return null;
        }
    }

    private int clamp(int value) {
        if (items.isEmpty()) return 0;
        if (value < 0) return 0;
        return Math.min(value, items.size() - 1);
    }
}
