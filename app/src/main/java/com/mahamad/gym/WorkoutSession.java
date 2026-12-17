package com.mahamad.gym;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The workout in progress: which exercise is on screen, which alternative he
 * chose for it, how many sets are done, the weight he set, and what gets written
 * to the log when the last set of the last exercise is finished. Holds no views.
 */
public final class WorkoutSession {

    private static final long MILLIS_PER_MINUTE = 60_000L;
    private static final String MUSCLE_SEPARATOR = " · ";

    private final List<Models.PlanItem> items;
    private final String title;
    private final Map<String, Integer> savedWeights;
    private final Map<String, Integer> weightsUsed = new HashMap<>();
    private final List<Models.SessionEntry> completedEntries = new ArrayList<>();
    private long startedAtMs;

    private int index;
    private int completedSets;
    private boolean finished;
    private boolean logged;
    private boolean resumed;
    private long finishedAtMs;

    private WorkoutSession(List<Models.PlanItem> items, int startIndex, String title,
                           Map<String, Integer> savedWeights) {
        this.items = new ArrayList<>(items);
        this.title = title;
        this.savedWeights = new HashMap<>(savedWeights);
        this.startedAtMs = System.currentTimeMillis();
        this.index = clamp(startIndex);
    }

    /** A session over a training day's list, starting at {@code startIndex}. */
    public static WorkoutSession of(List<Models.PlanItem> items, int startIndex, String title,
                                    Map<String, Integer> savedWeights) {
        return new WorkoutSession(items, startIndex, title, savedWeights);
    }

    /** A session over one exercise, used when an exercise is opened from the library. */
    public static WorkoutSession single(Models.Exercise exercise, String title,
                                        Map<String, Integer> savedWeights) {
        List<Models.PlanItem> only = new ArrayList<>();
        only.add(itemFor(exercise));
        return new WorkoutSession(only, 0, title, savedWeights);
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

    /** True once this session has been written to history.json. */
    public boolean isLogged() {
        return logged;
    }

    public void markLogged() {
        logged = true;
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

    /** Weight for the exercise on screen: what he set, else what he last used, else the plan. */
    public Integer weightKg() {
        Models.PlanItem item = current();
        if (item == null) return null;
        Integer used = weightsUsed.get(item.exercise.id);
        if (used != null) return used;
        Integer saved = savedWeights.get(item.exercise.id);
        if (saved != null) return saved;
        return item.plannedWeightKg;
    }

    public void setWeight(int weightKg) {
        Models.PlanItem item = current();
        if (item == null) return;
        weightsUsed.put(item.exercise.id, weightKg);
    }

    /**
     * Swaps in a different exercise (or an alternative) for the item on screen.
     * The slot keeps the plan's sets and reps, and the sets already done still
     * count: a substitute does the same job in the same place.
     */
    public void chooseExercise(Models.Exercise exercise) {
        Models.PlanItem item = current();
        if (item == null || exercise == null) return;
        item.exercise = exercise;
        item.plannedWeightKg = null;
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
        recordCurrentExercise();
        if (hasNext()) {
            moveToNext();
        } else {
            finished = true;
            finishedAtMs = System.currentTimeMillis();
        }
    }

    /** Skips the current exercise. Returns false when it was the last one. */
    public boolean skipCurrent() {
        if (finished || isEmpty()) return false;
        if (completedSets > 0) recordCurrentExercise();
        if (!hasNext()) {
            finished = true;
            finishedAtMs = System.currentTimeMillis();
            return false;
        }
        moveToNext();
        return true;
    }

    private void moveToNext() {
        index++;
        completedSets = 0;
    }

    private void recordCurrentExercise() {
        Models.SessionEntry entry = new Models.SessionEntry();
        entry.exerciseId = current().exercise.id;
        entry.sets = completedSets;
        entry.weightKg = weightsUsed.get(entry.exerciseId);
        completedEntries.add(entry);
    }

    // ----------------------------------------------------------- the log

    /** What was actually completed, in the order it was done. */
    public List<Models.SessionEntry> completedEntries() {
        return Collections.unmodifiableList(completedEntries);
    }

    public int loggedExerciseCount() {
        return completedEntries.size();
    }

    public int loggedSetCount() {
        int total = 0;
        for (Models.SessionEntry entry : completedEntries) total += entry.sets;
        return total;
    }

    public int elapsedMinutes() {
        long end = finished ? finishedAtMs : System.currentTimeMillis();
        long minutes = Math.round((end - startedAtMs) / (float) MILLIS_PER_MINUTE);
        return (int) Math.max(minutes, 1);
    }

    /** The session as it will be written to history.json. */
    public Models.Session buildLog(android.content.Context context, DataStore data) {
        Models.Session session = new Models.Session();
        session.isoDate = ArabicText.todayIso();
        session.minutes = elapsedMinutes();
        session.entries.addAll(completedEntries);
        session.focus = focusOf(context, data);
        return session;
    }

    /** The muscle groups actually trained, in the order they were trained. */
    private String focusOf(android.content.Context context, DataStore data) {
        Set<String> muscles = new LinkedHashSet<>();
        for (Models.SessionEntry entry : completedEntries) {
            Models.Exercise exercise = data.exerciseById(entry.exerciseId);
            if (exercise == null) continue;
            String muscle = ArabicText.muscle(context, exercise.muscle);
            if (!muscle.isEmpty()) muscles.add(muscle);
        }
        StringBuilder focus = new StringBuilder();
        for (String muscle : muscles) {
            if (focus.length() > 0) focus.append(MUSCLE_SEPARATOR);
            focus.append(muscle);
        }
        return focus.toString();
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
                if (item.plannedWeightKg != null) entry.put("plannedWeight", item.plannedWeightKg);
                Integer used = item.exercise == null ? null : weightsUsed.get(item.exercise.id);
                if (used != null) entry.put("weight", used);
                itemArray.put(entry);
            }
            json.put("items", itemArray);
            org.json.JSONArray entryArray = new org.json.JSONArray();
            for (Models.SessionEntry entry : completedEntries) {
                org.json.JSONObject object = new org.json.JSONObject();
                object.put("exercise", entry.exerciseId);
                object.put("sets", entry.sets);
                if (entry.weightKg != null) object.put("weight", entry.weightKg);
                entryArray.put(object);
            }
            json.put("entries", entryArray);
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
                if (entry.has("plannedWeight")) item.plannedWeightKg = entry.optInt("plannedWeight");
                restoredItems.add(item);
            }
            WorkoutSession session = new WorkoutSession(restoredItems, object.optInt("index", 0),
                    object.optString("title", ""), data.savedWeights());
            session.startedAtMs = object.optLong("startedAtMs", System.currentTimeMillis());
            session.completedSets = object.optInt("completedSets", 0);
            session.finished = object.optBoolean("finished", false);
            org.json.JSONArray entryArray = object.optJSONArray("entries");
            if (entryArray != null) {
                for (int i = 0; i < entryArray.length(); i++) {
                    org.json.JSONObject entry = entryArray.optJSONObject(i);
                    if (entry == null) continue;
                    Models.SessionEntry saved = new Models.SessionEntry();
                    saved.exerciseId = entry.optString("exercise", "");
                    saved.sets = entry.optInt("sets", 0);
                    if (entry.has("weight")) saved.weightKg = entry.optInt("weight");
                    session.completedEntries.add(saved);
                }
            }
            for (int i = 0; i < itemArray.length(); i++) {
                org.json.JSONObject entry = itemArray.optJSONObject(i);
                if (entry == null || !entry.has("weight")) continue;
                Models.Exercise exercise = session.items.get(i).exercise;
                if (exercise != null) session.weightsUsed.put(exercise.id, entry.optInt("weight"));
            }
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
