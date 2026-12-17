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

    private final boolean fromPlan;

    private int index;
    private int completedSets;
    private boolean finished;
    /** The count the ring was showing before the screen was rebuilt, or -1 for none. */
    private int ringFromSets = -1;

    private WorkoutSession(List<Models.PlanItem> items, int startIndex, String title,
                           boolean fromPlan) {
        this.items = new ArrayList<>(items);
        this.title = title;
        this.index = clamp(startIndex);
        this.fromPlan = fromPlan;
    }

    /** True when this workout came from a plan, which is what hides the bottom bar. */
    public boolean fromPlan() {
        return fromPlan;
    }

    /** The count the ring should fill from, or -1 when it should just be drawn. */
    public int ringFromSets() {
        return ringFromSets;
    }

    public void setRingFromSets(int sets) {
        ringFromSets = sets;
    }

    /** A session over a training day's list, starting at {@code startIndex}. */
    public static WorkoutSession of(List<Models.PlanItem> items, int startIndex, String title) {
        return new WorkoutSession(items, startIndex, title, true);
    }

    /** A session over one exercise, used when an exercise is opened from the library. */
    public static WorkoutSession single(Models.Exercise exercise, String title) {
        List<Models.PlanItem> only = new ArrayList<>();
        only.add(itemFor(exercise));
        return new WorkoutSession(only, 0, title, false);
    }

    /** A session over a list of exercises, in the order the list gives them. */
    public static WorkoutSession forExercises(List<Models.Exercise> exercises, String title) {
        List<Models.PlanItem> items = new ArrayList<>();
        for (Models.Exercise exercise : exercises) items.add(itemFor(exercise));
        return new WorkoutSession(items, 0, title, true);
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

    /** Records one set. False when every set of this exercise is already in. */
    public boolean recordSet() {
        if (finished || isEmpty() || completedSets >= targetSets()) return false;
        completedSets++;
        return true;
    }

    /** True when every set of the exercise on screen is recorded. */
    public boolean setsComplete() {
        return !isEmpty() && completedSets >= targetSets();
    }

    /** The step after the sets: the next exercise, or the end of the workout. */
    public void advance() {
        if (finished || isEmpty()) return;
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

    /** True when there is an earlier exercise in this session to step back to. */
    public boolean hasPrevious() {
        return index > 0;
    }

    /**
     * Steps back one exercise. His sets are counted again from zero: he is looking
     * at the exercise again, not undoing what he already did.
     */
    public void moveToPrevious() {
        if (finished || isEmpty() || index == 0) return;
        index--;
        completedSets = 0;
    }

    /** «إنهاء»: the workout is over, whether or not the last set was recorded. */
    public void finish() {
        finished = true;
    }

    private void moveToNext() {
        index++;
        completedSets = 0;
    }

    private int clamp(int value) {
        if (items.isEmpty()) return 0;
        if (value < 0) return 0;
        return Math.min(value, items.size() - 1);
    }
}
