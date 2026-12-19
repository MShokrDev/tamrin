package com.mahamad.gym;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The data layer.
 *
 * <p>The bundled assets are seeded once into the app's data folder so the files
 * can be edited by hand. Reads always come from that folder. Three things are
 * written back by the app itself, and each write only touches its own keys so a
 * hand edit survives: the settings he changed (settings.json) and a workout he
 * has not finished yet (workout.json).</p>
 */
public final class DataStore {

    private static final String TAG = "GymData";
    private static final String ASSET_ROOT = "data";
    private static final String IMAGE_FOLDER = "images";
    private static final String EXERCISES_FILE = "exercises.json";
    /** The flat list the first version wrote; kept as a copy when the muscle tree replaces it. */
    private static final String OLD_EXERCISES_FILE = "exercises-old.json";
    private static final String PLAN_FILE = "plan.json";
    private static final String SETTINGS_FILE = "settings.json";
    /** The plans he made in the app, one entry each. */
    private static final String PLANS_FILE = "plans.json";
    private static final String PLANS_KEY = "plans";
    /**
     * Bumped whenever the bundled catalogue changes. A device whose data folder holds
     * an older catalogue takes the new one on the next start, keeping its old file as
     * a copy, so a shipped exercise actually reaches the phone.
     */
    /** Bumped when the catalogue gains a field, so a phone on the old one re-reads it. */
    private static final int CATALOG_VERSION = 8;
    private static final Charset UTF_8 = Charset.forName("UTF-8");
    private static final int JSON_INDENT = 2;

    private final Context context;
    private final File dataFolder;
    private final Map<String, Models.Exercise> exerciseById = new HashMap<>();

    private List<Models.Exercise> exercises = new ArrayList<>();
    private List<Models.Muscle> muscles = new ArrayList<>();
    private List<Models.TrainingDay> trainingDays = new ArrayList<>();
    private Models.Settings settings = new Models.Settings();
    private List<Models.Plan> plans = new ArrayList<>();

    public DataStore(Context context) {
        this.context = context.getApplicationContext();
        this.dataFolder = resolveDataFolder();
        seedDataFolder();
        reload();
    }

    /**
     * The data folder lives in the app's external files directory so the files
     * can be opened and edited with a file manager, and falls back to internal
     * storage when no external directory is mounted.
     */
    private File resolveDataFolder() {
        File external = context.getExternalFilesDir(null);
        File base = external != null ? external : context.getFilesDir();
        return new File(base, ASSET_ROOT);
    }

    // ------------------------------------------------------------- accessors

    public List<Models.Exercise> exercises() {
        return Collections.unmodifiableList(exercises);
    }

    public Models.Settings settings() {
        return settings;
    }

    /** The app context, for the bundled pictures the figures are drawn from. */
    public Context context() {
        return context;
    }

    public Models.Exercise exerciseById(String id) {
        return exerciseById.get(id);
    }

    /** Alternatives that stand in for {@code exerciseId}, in pack order. */
    /** The plan's exercise first, then every alternative the pack offers for it. */
    /** Every exercise the library lists, one row each. */
    public int exerciseCount() {
        return exercises.size();
    }

    /** The muscle tree, in file order: each muscle, its parts, and what trains each part. */
    public List<Models.Muscle> muscles() {
        return Collections.unmodifiableList(muscles);
    }

    /** His plans, in the order they were added. */
    public List<Models.Plan> plans() {
        return Collections.unmodifiableList(plans);
    }

    public Models.Plan planById(String id) {
        for (Models.Plan plan : plans) if (plan.id.equals(id)) return plan;
        return null;
    }

    /** The weight he last used for this exercise, or null when he never set one. */
    public File dataFolder() {
        return dataFolder;
    }

    /** Stream for an exercise image, from the editable folder first. */
    public InputStream openImage(String fileName) {
        if (fileName == null || fileName.isEmpty()) return null;
        File editable = new File(new File(dataFolder, IMAGE_FOLDER), fileName);
        if (editable.isFile()) {
            try {
                return new FileInputStream(editable);
            } catch (IOException ignored) {
                // Fall through to the bundled copy.
            }
        }
        try {
            return context.getAssets().open(ASSET_ROOT + "/" + IMAGE_FOLDER + "/" + fileName);
        } catch (IOException e) {
            Log.w(TAG, "missing image " + fileName, e);
            return null;
        }
    }

    /** The training day for {@code todayIndex}, or the next one when today is a rest day. */
    public Models.TrainingDay todayOrNextDay(int todayIndex) {
        for (Models.TrainingDay day : trainingDays) {
            if (ArabicText.indexOfDay(day.dayCode) == todayIndex) return day;
        }
        for (int step = 1; step <= ArabicText.DAY_CODES.length; step++) {
            int probe = (todayIndex + step) % ArabicText.DAY_CODES.length;
            for (Models.TrainingDay day : trainingDays) {
                if (ArabicText.indexOfDay(day.dayCode) == probe) return day;
            }
        }
        return trainingDays.isEmpty() ? null : trainingDays.get(0);
    }

    // ---------------------------------------------------------- progress maths

    public int trainingDaysCount() {
        return trainingDays.size();
    }

    /** Sessions logged in the current month, which is what the history header claims. */
    /** "2026-12-17" is in this month when its year and month match today's. */
    private static boolean isThisMonth(String isoDate) {
        String today = ArabicText.todayIso();
        return isoDate != null && isoDate.length() >= 7 && today.length() >= 7
                && isoDate.substring(0, 7).equals(today.substring(0, 7));
    }

    /** Exercises logged per muscle code, in the design's muscle order. */
    /** Heaviest weight recorded per exercise id, most recent value winning ties. */
    // ------------------------------------------------- workout in progress

    // ----------------------------------------------------------------- load

    /** Re-reads every file, so hand edits show up when the app comes back. */
    public void reload() {
        JSONObject root = readJsonObject(EXERCISES_FILE);
        exercises = readExercises(root);
        exerciseById.clear();
        for (Models.Exercise exercise : exercises) {
            exerciseById.put(exercise.id, exercise);
            for (String otherId : exercise.alsoIds) exerciseById.put(otherId, exercise);
        }
        muscles = readMuscles(root);
        trainingDays = loadTrainingDays();
        settings = loadSettings();
        plans = loadPlans();
    }

    /**
     * The catalog, one entry per exercise. An entry may carry the other ids the
     * pack gives the same exercise in {@code also_ids}, so a plan written against
     * any of them still finds it.
     */
    private List<Models.Exercise> readExercises(JSONObject root) {
        List<Models.Exercise> result = new ArrayList<>();
        JSONArray array = root == null ? null : root.optJSONArray("exercises");
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.Exercise exercise = new Models.Exercise();
            exercise.id = json.optString("id", "");
            if (exercise.id.isEmpty()) continue;
            exercise.name = json.optString("name", "");
            exercise.arabicName = json.optString("ar", exercise.name);
            exercise.imageFile = json.optString("img", "");
            exercise.equipment = json.optString("equip", "");
            exercise.defaultSets = json.optInt("sets", 0);
            exercise.defaultReps = json.optString("reps", "");
            exercise.arabicDescription = json.optString("desc_ar", "");
            exercise.englishDescription = json.optString("desc_en", "");
            exercise.setSeconds = json.optInt("set_seconds", 0);
            JSONArray also = json.optJSONArray("also_ids");
            if (also != null) {
                for (int other = 0; other < also.length(); other++) {
                    String otherId = also.optString(other, "");
                    if (!otherId.isEmpty()) exercise.alsoIds.add(otherId);
                }
            }
            result.add(exercise);
        }
        return result;
    }

    /**
     * The muscle tree: each muscle, its parts, and the exercises of each part by
     * id.
     */
    private List<Models.Muscle> readMuscles(JSONObject root) {
        List<Models.Muscle> result = new ArrayList<>();
        JSONArray array = root == null ? null : root.optJSONArray("muscles");
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.Muscle muscle = new Models.Muscle();
            muscle.id = json.optString("id", "");
            muscle.arabicName = json.optString("ar", muscle.id);
            readParts(json.optJSONArray("parts"), muscle);
            if (!muscle.parts.isEmpty()) result.add(muscle);
        }
        return result;
    }

    private void readParts(JSONArray array, Models.Muscle muscle) {
        if (array == null) return;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.MusclePart part = new Models.MusclePart();
            part.id = json.optString("id", "");
            part.arabicName = json.optString("ar", part.id);
            for (Models.Exercise exercise : exercisesIn(json.optJSONArray("exercises"))) {
                part.exercises.add(exercise);
                nameMuscle(exercise, muscle.arabicName, part.arabicName);
            }
            if (!part.exercises.isEmpty()) muscle.parts.add(part);
        }
    }

    /** The exercises behind a list of ids; an id the catalog does not have is skipped. */
    private List<Models.Exercise> exercisesIn(JSONArray ids) {
        List<Models.Exercise> result = new ArrayList<>();
        if (ids == null) return result;
        for (int i = 0; i < ids.length(); i++) {
            Models.Exercise exercise = exerciseById.get(ids.optString(i, ""));
            if (exercise != null && !result.contains(exercise)) result.add(exercise);
        }
        return result;
    }

    /**
     * The muscle and the part a row shows under the exercise's name; the first part the
     * exercise is filed in wins, so an exercise listed twice reads the same every time.
     */
    private static void nameMuscle(Models.Exercise exercise, String muscleName, String partName) {
        if (exercise.muscleName.isEmpty()) exercise.muscleName = muscleName;
        if (exercise.partName.isEmpty()) exercise.partName = partName;
    }

    private List<Models.TrainingDay> loadTrainingDays() {
        List<Models.TrainingDay> result = new ArrayList<>();
        JSONArray array = readArray(PLAN_FILE, "days");
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.TrainingDay day = new Models.TrainingDay();
            day.dayCode = ArabicText.normaliseDayCode(json.optString("day", ""));
            day.arabicName = json.optString("ar", json.optString("label", day.dayCode));
            day.minutes = json.optInt("minutes", 0);
            readPlanItems(json.optJSONArray("exercises"), day);
            if (!day.items.isEmpty()) result.add(day);
        }
        return result;
    }

    private void readPlanItems(JSONArray array, Models.TrainingDay day) {
        if (array == null) return;
        for (int i = 0; i < array.length(); i++) {
            Models.PlanItem item = new Models.PlanItem();
            Object raw = array.opt(i);
            if (raw instanceof String) {
                item.exercise = exerciseById.get((String) raw);
            } else if (raw instanceof JSONObject) {
                JSONObject json = (JSONObject) raw;
                item.exercise = exerciseById.get(json.optString("id", ""));
                item.sets = json.optInt("sets", 0);
                item.reps = json.optString("reps", "");
            }
            if (item.exercise == null) continue; // unknown id: keep the rest of the day
            item.originalExercise = item.exercise;
            if (item.sets <= 0) item.sets = item.exercise.defaultSets;
            if (item.reps.isEmpty()) item.reps = item.exercise.defaultReps;
            day.items.add(item);
        }
    }

    private List<Models.Plan> loadPlans() {
        List<Models.Plan> result = new ArrayList<>();
        JSONArray array = readArray(PLANS_FILE, PLANS_KEY);
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.Plan plan = new Models.Plan();
            plan.id = json.optString("id", "");
            plan.name = json.optString("name", "");
            plan.weekday = planWeekday(json);
            plan.hour = json.optInt("hour", 0);
            plan.minute = json.optInt("minute", 0);
            plan.notifiedOn = json.optString("notifiedOn", "");
            plan.dismissedOn = json.optString("dismissedOn", "");
            plan.appointment = json.optBoolean("appointment", true);
            plan.reminder = json.optBoolean("reminder", true);
            JSONArray ids = json.optJSONArray("exercises");
            if (ids != null) {
                for (int j = 0; j < ids.length(); j++) {
                    String id = ids.optString(j, "");
                    if (!id.isEmpty()) plan.exerciseIds.add(id);
                }
            }
            if (!plan.id.isEmpty()) result.add(plan);
        }
        return result;
    }

    /**
     * Writes every plan back to plans.json. The file is his to read and edit, so it
     * is written whole, the same shape it is read in.
     */
    public void savePlans() {
        try {
            JSONObject root = readJsonObjectOrEmpty(PLANS_FILE, PLANS_KEY);
            root.put(PLANS_KEY, plansArray());
            writeText(PLANS_FILE, root.toString(JSON_INDENT));
        } catch (JSONException e) {
            Log.w(TAG, "could not save the plans", e);
        }
    }

    /** Adds a plan that has no id yet, and gives it one. */
    public void addPlan(Models.Plan plan) {
        if (plan.id.isEmpty()) plan.id = nextPlanId();
        plans.add(plan);
        savePlans();
    }

    /** Replaces the stored plan with the same id, keeping the list's order. */
    public void updatePlan(Models.Plan plan) {
        for (int i = 0; i < plans.size(); i++) {
            if (plans.get(i).id.equals(plan.id)) {
                plans.set(i, plan);
                savePlans();
                return;
            }
        }
        addPlan(plan);
    }

    public void deletePlan(String id) {
        for (int i = 0; i < plans.size(); i++) {
            if (plans.get(i).id.equals(id)) {
                plans.remove(i);
                savePlans();
                return;
            }
        }
    }

    /**
     * Writes every plan as the same JSON the app reads, so the file can come back
     * in unchanged. Returns false when the stream could not be written.
     */
    public boolean exportPlans(OutputStream out) {
        try {
            JSONObject root = new JSONObject();
            root.put(PLANS_KEY, plansArray());
            out.write(root.toString(JSON_INDENT).getBytes(UTF_8));
            out.flush();
            return true;
        } catch (JSONException e) {
            Log.w(TAG, "could not build the plans file", e);
            return false;
        } catch (IOException e) {
            Log.w(TAG, "could not write the plans file", e);
            return false;
        }
    }

    /**
     * Reads plans from a file and keeps them: a plan whose id is already here is
     * updated, the rest are added. Returns {added, already there} or null when the
     * file cannot be read as plans at all, in which case nothing changes.
     */
    public int[] importPlans(InputStream in) {
        List<Models.Plan> incoming;
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            copyStream(in, buffer);
            incoming = readPlansFrom(buffer.toString(UTF_8.name()));
        } catch (IOException e) {
            Log.w(TAG, "could not read the plans file", e);
            return null;
        }
        if (incoming == null) return null;
        int added = 0;
        int updated = 0;
        for (Models.Plan plan : incoming) {
            Models.Plan existing = planById(plan.id);
            if (existing == null) {
                plans.add(plan);
                added++;
            } else {
                existing.name = plan.name;
                existing.weekday = plan.weekday;
                existing.hour = plan.hour;
                existing.minute = plan.minute;
                existing.exerciseIds.clear();
                existing.exerciseIds.addAll(plan.exerciseIds);
                existing.notifiedOn = "";
                existing.dismissedOn = "";
                updated++;
            }
        }
        savePlans();
        return new int[]{added, updated};
    }

    private JSONArray plansArray() throws JSONException {
        JSONArray array = new JSONArray();
        for (Models.Plan plan : plans) {
            JSONObject json = new JSONObject();
            json.put("id", plan.id);
            json.put("name", plan.name);
            json.put("weekday", plan.weekday);
            json.put("hour", plan.hour);
            json.put("minute", plan.minute);
            json.put("appointment", plan.appointment);
            json.put("reminder", plan.reminder);
            if (!plan.notifiedOn.isEmpty()) json.put("notifiedOn", plan.notifiedOn);
            if (!plan.dismissedOn.isEmpty()) json.put("dismissedOn", plan.dismissedOn);
            JSONArray ids = new JSONArray();
            for (String id : plan.exerciseIds) ids.put(id);
            json.put("exercises", ids);
            array.put(json);
        }
        return array;
    }

    /** The plans in a JSON file, or null when the text is not plans at all. */
    private List<Models.Plan> readPlansFrom(String json) {
        if (json == null) return null;
        try {
            String trimmed = json.trim();
            JSONArray array;
            if (trimmed.startsWith("[")) {
                array = new JSONArray(trimmed);
            } else {
                JSONObject root = new JSONObject(trimmed);
                array = root.optJSONArray(PLANS_KEY);
                if (array == null) array = root.optJSONArray("data");
            }
            if (array == null) return null;
            List<Models.Plan> result = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                Models.Plan plan = readPlan(array.optJSONObject(i));
                if (plan != null) result.add(plan);
            }
            return result;
        } catch (JSONException e) {
            Log.w(TAG, "not a plans file", e);
            return null;
        }
    }

    /**
     * A plan's weekday. Plans saved before the appointment became weekly carried a
     * date instead; that date's weekday is what they meant, so they keep their day
     * and their time and start repeating from then on.
     */
    private static String planWeekday(JSONObject json) {
        String weekday = json.optString("weekday", "");
        if (!weekday.isEmpty()) return ArabicText.normaliseDayCode(weekday);
        String date = json.optString("date", "");
        if (date.isEmpty()) return "";
        try {
            String[] fields = date.split("-");
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.set(Integer.parseInt(fields[0]), Integer.parseInt(fields[1]) - 1,
                    Integer.parseInt(fields[2]));
            return ArabicText.DAY_CODES[ArabicText.dayIndexForCalendar(
                    calendar.get(java.util.Calendar.DAY_OF_WEEK))];
        } catch (RuntimeException e) {
            return "";
        }
    }

    private Models.Plan readPlan(JSONObject json) {
        if (json == null) return null;
        Models.Plan plan = new Models.Plan();
        plan.id = json.optString("id", "");
        plan.name = json.optString("name", "");
        plan.weekday = planWeekday(json);
        plan.hour = json.optInt("hour", 0);
        plan.minute = json.optInt("minute", 0);
        plan.appointment = json.optBoolean("appointment", true);
        plan.reminder = json.optBoolean("reminder", true);
        JSONArray ids = json.optJSONArray("exercises");
        if (ids != null) {
            for (int j = 0; j < ids.length(); j++) {
                String id = ids.optString(j, "");
                if (!id.isEmpty()) plan.exerciseIds.add(id);
            }
        }
        if (plan.id.isEmpty()) plan.id = nextPlanId();
        return plan;
    }

    /** "plan-1", "plan-2", ... one past the highest number in the file. */
    private String nextPlanId() {
        int highest = 0;
        for (Models.Plan plan : plans) {
            String tail = plan.id.startsWith("plan-") ? plan.id.substring(5) : "";
            try {
                highest = Math.max(highest, Integer.parseInt(tail));
            } catch (NumberFormatException ignored) {
                // A hand-written id that is not a number does not set the counter.
            }
        }
        return "plan-" + (highest + 1);
    }

    private Models.Settings loadSettings() {
        Models.Settings result = new Models.Settings();
        String json = readText(SETTINGS_FILE);
        if (json == null) return result;
        try {
            JSONObject object = new JSONObject(json);
            result.figureMode = object.optString("figure", Models.Settings.FIGURE_IMAGES);
            // A lead saved before the sheet was cut to three still has to remind him, so
            // it is read as the nearest of the three the sheet now offers.
            result.leadMinutes = Models.Settings.nearestLead(
                    object.optInt("lead", Models.Settings.DEFAULT_LEAD_MINUTES));
            result.sound = object.optBoolean("sound", true);
            result.dataVersion = object.optInt("dataVersion", 0);
            result.updateMode = object.optString("updateMode", Models.Settings.UPDATE_AUTO);
            result.lastCheckMs = object.optLong("lastCheck", 0);
            result.skippedVersion = object.optString("skippedVersion", "");
        } catch (JSONException e) {
            Log.w(TAG, "bad " + SETTINGS_FILE, e);
        }
        return result;
    }

    // ----------------------------------------------------------------- write

    /** Saves the settings he changed, leaving every other key in the file alone. */
    public void saveSettings() {
        try {
            JSONObject root = readJsonObjectOrEmpty(SETTINGS_FILE, null);
            root.put("figure", settings.figureMode);
            root.put("lead", settings.leadMinutes);
            root.put("sound", settings.sound);
            root.put("dataVersion", Math.max(settings.dataVersion, CATALOG_VERSION));
            root.put("updateMode", settings.updateMode);
            root.put("lastCheck", settings.lastCheckMs);
            root.put("skippedVersion", settings.skippedVersion);
            writeText(SETTINGS_FILE, root.toString(JSON_INDENT));
        } catch (JSONException e) {
            Log.w(TAG, "could not save the settings", e);
        }
    }

    /** The file's JSON object, or a fresh one when the file is missing or broken. */
    private JSONObject readJsonObjectOrEmpty(String fileName, String arrayKey) {
        String json = readText(fileName);
        if (json != null) {
            try {
                return new JSONObject(json);
            } catch (JSONException e) {
                Log.w(TAG, "replacing unreadable " + fileName, e);
            }
        }
        JSONObject root = new JSONObject();
        if (arrayKey != null) {
            try {
                root.put(arrayKey, new JSONArray());
            } catch (JSONException ignored) {
                // A JSONObject always accepts a JSONArray under a string key.
            }
        }
        return root;
    }

    private void writeText(String fileName, String content) {
        File target = new File(dataFolder, fileName);
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.isDirectory()) parent.mkdirs();
            OutputStream out = new FileOutputStream(target);
            try {
                out.write(content.getBytes(UTF_8));
            } finally {
                out.close();
            }
        } catch (IOException e) {
            Log.w(TAG, "could not write " + fileName, e);
        }
    }

    // ------------------------------------------------------------- read files

    /** The file as a JSON object, or null when it is missing, unreadable or not an object. */
    private JSONObject readJsonObject(String fileName) {
        String json = readText(fileName);
        if (json == null) return null;
        try {
            return new JSONObject(json.trim());
        } catch (JSONException e) {
            Log.w(TAG, "bad " + fileName, e);
            return null;
        }
    }

    /** Reads a JSON array that may be the file root or live under one key. */
    private JSONArray readArray(String fileName, String key) {
        String json = readText(fileName);
        if (json == null) return null;
        try {
            String trimmed = json.trim();
            if (trimmed.startsWith("[")) return new JSONArray(trimmed);
            JSONObject object = new JSONObject(trimmed);
            JSONArray nested = object.optJSONArray(key);
            return nested != null ? nested : object.optJSONArray("data");
        } catch (JSONException e) {
            Log.w(TAG, "bad " + fileName, e);
            return null;
        }
    }

    private String readText(String fileName) {
        File editable = new File(dataFolder, fileName);
        if (editable.isFile()) {
            try {
                return new String(readAll(new FileInputStream(editable)), UTF_8);
            } catch (IOException e) {
                Log.w(TAG, "unreadable " + fileName + ", using bundled copy", e);
            }
        }
        try {
            return new String(readAll(context.getAssets().open(ASSET_ROOT + "/" + fileName)), UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "missing " + fileName, e);
            return null;
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            copyStream(in, out);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    // ---------------------------------------------------------------- seed

    /** Copies any bundled data file that is not on disk yet. Never overwrites edits. */
    private void seedDataFolder() {
        try {
            copyAssetTree(ASSET_ROOT, dataFolder);
        } catch (IOException e) {
            Log.w(TAG, "could not seed the data folder", e);
        }
        migrateFlatExercisesFile();
        refreshCatalogIfNeeded();
    }

    /**
     * Takes the bundled catalogue when this device is still on an older one, so a new
     * exercise is not invisible just because the folder already had a file. His copy
     * is kept next to it as exercises-old.json, the same way the flat list was kept.
     */
    private void refreshCatalogIfNeeded() {
        File file = new File(dataFolder, EXERCISES_FILE);
        if (!file.isFile()) return;
        // Every picture the phone's own catalogue names is checked against the files, not
        // counted: a catalogue can name seventy pictures and still be served a folder full
        // of empty files, and a count would call that healthy.
        dropBrokenPictures(file);
        fillMissingPictures(file);
        pruneUnreferencedPictures(file);
        boolean behind = storedDataVersion() < CATALOG_VERSION;
        boolean fewer = namesFewerPictures(file);
        boolean unavailable = namesUnavailablePictures(file);
        // The version number alone is not enough: a phone can record the current version
        // and still hold a catalogue written before an exercise had a picture, which is
        // exactly what happened to the twenty-seven that were added later.
        if (!behind && !fewer && !unavailable) return;
        File copy = new File(dataFolder, OLD_EXERCISES_FILE);
        if (!copyFile(file, copy)) Log.w(TAG, "could not keep a copy of the old catalogue");
        if (copyAsset(ASSET_ROOT + "/" + EXERCISES_FILE, file, true)) {
            writeDataVersion(CATALOG_VERSION);
        }
    }

    /**
     * Deletes picture files in the phone's copy that are empty or are not a gif at all.
     * A broken file in the copy shadows the good one in the APK — {@link #openImage}
     * prefers the copy — so dropping it is what lets the bundled picture show again.
     */
    private void dropBrokenPictures(File catalogue) {
        File folder = new File(dataFolder, IMAGE_FOLDER);
        for (String name : picturesNamedIn(catalogue)) {
            File picture = new File(folder, name);
            if (!picture.isFile()) continue;
            if (!looksLikeGif(picture)) {
                if (!picture.delete()) Log.w(TAG, "could not drop the broken picture " + name);
            }
        }
    }

    /**
     * Copies every picture the catalogue names into the phone's copy when it is not
     * there, or is there but empty. This is the state a phone gets when its folder was
     * seeded by an older build and the pictures added since never arrived: the name is
     * in the catalogue, the file is simply absent. Nothing he edited is touched — a
     * picture that is already there with content is left exactly as it is.
     */
    private void fillMissingPictures(File catalogue) {
        File folder = new File(dataFolder, IMAGE_FOLDER);
        if (!folder.isDirectory() && !folder.mkdirs()) {
            Log.w(TAG, "could not make the images folder");
            return;
        }
        for (String name : picturesNamedIn(catalogue)) {
            File copy = new File(folder, name);
            if (copy.isFile() && copy.length() > 0) continue;
            copyAsset(ASSET_ROOT + "/" + IMAGE_FOLDER + "/" + name, copy, true);
        }
    }

    /**
     * Deletes pictures in the phone's copy that nothing names any more — neither the
     * bundled catalogue nor his own. This is how a phone that still holds a picture the
     * app has stopped using gets back in step. It is deliberately narrow: a file his own
     * catalogue names is never touched, so a picture he added and pointed at survives,
     * and no data file of his is read or written here.
     */
    private void pruneUnreferencedPictures(File catalogue) {
        File folder = new File(dataFolder, IMAGE_FOLDER);
        String[] files = folder.list();
        if (files == null || files.length == 0) return;
        java.util.Set<String> named = new java.util.HashSet<>(picturesNamedIn(catalogue));
        java.util.Set<String> bundled = new java.util.HashSet<>(picturesNamedInAssetCatalogue());
        for (String file : files) {
            if (named.contains(file) || bundled.contains(file)) continue;
            // His gym code is a picture the app itself put here, and no catalogue ever
            // names it. Pruning it would delete something he chose and cannot get back.
            if (GymCode.FILE_NAME.equals(file)) continue;
            File stale = new File(folder, file);
            if (stale.isFile() && !stale.delete()) {
                Log.w(TAG, "could not prune the unused picture " + file);
            }
        }
    }

    /** The pictures the bundled catalogue names. */
    private java.util.List<String> picturesNamedInAssetCatalogue() {
        try {
            String json = new String(readAll(context.getAssets()
                    .open(ASSET_ROOT + "/" + EXERCISES_FILE)), UTF_8);
            return picturesNamedInText(json);
        } catch (IOException e) {
            return new java.util.ArrayList<>();
        }
    }

    /** True when the file starts like a gif; empty and truncated files do not. */
    private static boolean looksLikeGif(File file) {
        byte[] header = new byte[6];
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            int read = 0;
            while (read < header.length) {
                int step = in.read(header, read, header.length - read);
                if (step <= 0) break;
                read += step;
            }
            if (read < header.length) return false;
            return header[0] == 'G' && header[1] == 'I' && header[2] == 'F';
        } catch (IOException e) {
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // A read-only check has nothing to undo.
                }
            }
        }
    }

    /**
     * True when the catalogue names a picture that neither the phone's copy nor the APK
     * can supply. That is the case a count cannot see: seventy names, one of them dead.
     */
    private boolean namesUnavailablePictures(File catalogue) {
        for (String name : picturesNamedIn(catalogue)) {
            if (!pictureAvailable(name)) return true;
        }
        return false;
    }

    /** True when this picture can be opened from the copy or, failing that, the APK. */
    private boolean pictureAvailable(String name) {
        File copy = new File(new File(dataFolder, IMAGE_FOLDER), name);
        if (copy.isFile() && copy.length() > 0) return true;
        InputStream in = null;
        try {
            in = context.getAssets().open(ASSET_ROOT + "/" + IMAGE_FOLDER + "/" + name);
            return in.read() >= 0;
        } catch (IOException e) {
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // Nothing to undo on a read-only check.
                }
            }
        }
    }

    /** Every picture file a catalogue names, in file order. */
    private static java.util.List<String> picturesNamedIn(File file) {
        return picturesNamedInText(readTextOf(file));
    }

    /** Every picture file a catalogue's text names, in file order. */
    private static java.util.List<String> picturesNamedInText(String json) {
        java.util.List<String> names = new java.util.ArrayList<>();
        if (json == null) return names;
        try {
            JSONArray array = new JSONObject(json.trim()).optJSONArray("exercises");
            if (array == null) return names;
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.optJSONObject(i);
                if (entry == null) continue;
                String name = entry.optString("img", "");
                if (!name.isEmpty()) names.add(name);
            }
        } catch (JSONException e) {
            Log.w(TAG, "bad catalogue while checking its pictures", e);
        }
        return names;
    }

    /** True when the catalogue on the phone names fewer pictures than the bundled one. */
    private boolean namesFewerPictures(File file) {
        int stored = picturesIn(readTextOf(file));
        int bundled;
        try {
            bundled = picturesIn(new String(readAll(context.getAssets()
                    .open(ASSET_ROOT + "/" + EXERCISES_FILE)), UTF_8));
        } catch (IOException e) {
            return false;
        }
        return stored < bundled;
    }

    /** How many exercises in a catalogue name a picture. */
    private static int picturesIn(String json) {
        if (json == null) return 0;
        try {
            JSONArray array = new JSONObject(json.trim()).optJSONArray("exercises");
            if (array == null) return 0;
            int named = 0;
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.optJSONObject(i);
                if (entry != null && !entry.optString("img", "").isEmpty()) named++;
            }
            return named;
        } catch (JSONException e) {
            return 0;
        }
    }

    /** The text of a file in the data folder, or null when it cannot be read. */
    private static String readTextOf(File file) {
        try {
            return new String(readAll(new FileInputStream(file)), UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    private int storedDataVersion() {
        String json = readText(SETTINGS_FILE);
        if (json == null) return 0;
        try {
            return new JSONObject(json).optInt("dataVersion", 0);
        } catch (JSONException e) {
            return 0;
        }
    }

    private void writeDataVersion(int version) {
        try {
            JSONObject root = readJsonObjectOrEmpty(SETTINGS_FILE, null);
            root.put("dataVersion", version);
            writeText(SETTINGS_FILE, root.toString(JSON_INDENT));
        } catch (JSONException e) {
            Log.w(TAG, "could not record the catalogue version", e);
        }
    }

    /**
     * The first version of the app wrote exercises.json as one flat list. When that
     * list is still on the device it is copied to exercises-old.json, edits and all,
     * and the bundled muscle tree takes its place, because the tree is a different
     * shape rather than an edit of the list.
     */
    private void migrateFlatExercisesFile() {
        File file = new File(dataFolder, EXERCISES_FILE);
        String text = readFileText(file);
        if (text == null || !text.trim().startsWith("[")) return;
        File copy = new File(dataFolder, OLD_EXERCISES_FILE);
        if (!copy.isFile() && !copyFile(file, copy)) {
            Log.w(TAG, "could not keep a copy of the old " + EXERCISES_FILE);
        }
        copyAsset(ASSET_ROOT + "/" + EXERCISES_FILE, file, true);
    }

    private String readFileText(File file) {
        if (!file.isFile()) return null;
        try {
            return new String(readAll(new FileInputStream(file)), UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "could not read " + file.getName(), e);
            return null;
        }
    }

    private static boolean copyFile(File from, File to) {
        try {
            InputStream in = new FileInputStream(from);
            OutputStream out = new FileOutputStream(to);
            try {
                copyStream(in, out);
            } finally {
                in.close();
                out.close();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8 * 1024];
        int read;
        while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
    }

    private void copyAssetTree(String assetPath, File destination) throws IOException {
        String[] children = context.getAssets().list(assetPath);
        if (children == null || children.length == 0) return;
        if (!destination.isDirectory() && !destination.mkdirs() && !destination.isDirectory()) {
            Log.w(TAG, "could not create " + destination);
            return;
        }
        for (String child : children) {
            copyAssetEntry(assetPath + "/" + child, new File(destination, child));
        }
    }

    private void copyAssetEntry(String assetPath, File destination) {
        copyAsset(assetPath, destination, false);
    }

    /**
     * Copies one bundled asset over {@code destination}, keeping it when it exists
     * unless told to. Returns true only when the copy actually happened, so a caller
     * that records a version records it for work that was done.
     */
    private boolean copyAsset(String assetPath, File destination, boolean overwrite) {
        if (destination.exists() && !overwrite) return true;
        String[] children = null;
        try {
            children = context.getAssets().list(assetPath);
        } catch (IOException ignored) {
            // Treat an unlistable entry as a file.
        }
        if (children != null && children.length > 0) {
            try {
                copyAssetTree(assetPath, destination);
                return true;
            } catch (IOException e) {
                Log.w(TAG, "could not copy folder " + assetPath, e);
                return false;
            }
        }
        try {
            File parent = destination.getParentFile();
            if (parent != null && !parent.isDirectory()) parent.mkdirs();
            InputStream in = context.getAssets().open(assetPath);
            OutputStream out = new FileOutputStream(destination);
            try {
                copyStream(in, out);
            } finally {
                in.close();
                out.close();
            }
            return true;
        } catch (IOException e) {
            Log.w(TAG, "could not copy " + assetPath, e);
            return false;
        }
    }
}
