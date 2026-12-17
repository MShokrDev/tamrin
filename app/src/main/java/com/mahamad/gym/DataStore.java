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
 * hand edit survives: the session log (history.json), the weights he picked
 * (weights.json) and the settings he changed (settings.json).</p>
 */
public final class DataStore {

    private static final String TAG = "GymData";
    private static final String ASSET_ROOT = "data";
    private static final String IMAGE_FOLDER = "images";
    private static final String EXERCISES_FILE = "exercises.json";
    private static final String PLAN_FILE = "plan.json";
    private static final String SETTINGS_FILE = "settings.json";
    private static final String HISTORY_FILE = "history.json";
    private static final String WEIGHTS_FILE = "weights.json";
    /** The workout in progress, so a killed app does not lose the sets already done. */
    private static final String WORKOUT_FILE = "workout.json";
    private static final Charset UTF_8 = Charset.forName("UTF-8");
    private static final int JSON_INDENT = 2;

    private final Context context;
    private final File dataFolder;
    private final Map<String, Models.Exercise> exerciseById = new HashMap<>();
    private final Map<String, List<Models.Exercise>> alternativesByExerciseId = new HashMap<>();
    private final Map<String, Integer> savedWeights = new HashMap<>();

    private List<Models.Exercise> exercises = new ArrayList<>();
    private List<Models.TrainingDay> trainingDays = new ArrayList<>();
    private List<Models.Session> sessions = new ArrayList<>();
    private Models.Settings settings = new Models.Settings();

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

    public List<Models.Session> sessions() {
        return Collections.unmodifiableList(sessions);
    }

    public Models.Settings settings() {
        return settings;
    }

    public Models.Exercise exerciseById(String id) {
        return exerciseById.get(id);
    }

    /** Alternatives that stand in for {@code exerciseId}, in pack order. */
    public List<Models.Exercise> alternativesFor(String exerciseId) {
        List<Models.Exercise> found = alternativesByExerciseId.get(exerciseId);
        return found == null ? Collections.<Models.Exercise>emptyList() : found;
    }

    /** The plan's exercise first, then every alternative the pack offers for it. */
    public List<Models.Exercise> exerciseOptions(Models.Exercise original) {
        List<Models.Exercise> options = new ArrayList<>();
        if (original == null) return options;
        options.add(original);
        for (Models.Exercise alternative : alternativesFor(original.id)) {
            if (!alternative.id.equals(original.id)) options.add(alternative);
        }
        return options;
    }

    /**
     * What the library lists: the pack's own exercises. The alternates are not
     * separate entries there, because they are reached by choosing an exercise
     * that has them.
     */
    public List<Models.Exercise> libraryExercises() {
        List<Models.Exercise> result = new ArrayList<>();
        for (Models.Exercise exercise : exercises) {
            if (!exercise.isAlternative()) result.add(exercise);
        }
        return result;
    }

    public Map<String, Integer> savedWeights() {
        return Collections.unmodifiableMap(savedWeights);
    }

    public android.content.Context context() {
        return context;
    }

    /** The weight he last used for this exercise, or null when he never set one. */
    public Integer savedWeightFor(String exerciseId) {
        return savedWeights.get(exerciseId);
    }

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

    public boolean isToday(Models.TrainingDay day, int todayIndex) {
        return day != null && ArabicText.indexOfDay(day.dayCode) == todayIndex;
    }

    // ---------------------------------------------------------- progress maths

    public int trainingDaysCount() {
        return trainingDays.size();
    }

    public int totalSessions() {
        return sessions.size();
    }

    public int totalExercisesInHistory() {
        int total = 0;
        for (Models.Session session : sessions) total += session.entries.size();
        return total;
    }

    /** Sessions logged in the current month, which is what the history header claims. */
    public int sessionsThisMonth() {
        int total = 0;
        for (Models.Session session : sessions) {
            if (isThisMonth(session.isoDate)) total++;
        }
        return total;
    }

    public int exercisesThisMonth() {
        int total = 0;
        for (Models.Session session : sessions) {
            if (isThisMonth(session.isoDate)) total += session.entries.size();
        }
        return total;
    }

    public int minutesThisMonth() {
        int total = 0;
        for (Models.Session session : sessions) {
            if (isThisMonth(session.isoDate)) total += session.minutes;
        }
        return total;
    }

    /** "2026-12-17" is in this month when its year and month match today's. */
    private static boolean isThisMonth(String isoDate) {
        String today = ArabicText.todayIso();
        return isoDate != null && isoDate.length() >= 7 && today.length() >= 7
                && isoDate.substring(0, 7).equals(today.substring(0, 7));
    }

    public int totalMinutesInHistory() {
        int total = 0;
        for (Models.Session session : sessions) total += session.minutes;
        return total;
    }

    /** Exercises logged per muscle code, in the design's muscle order. */
    public Map<String, Integer> exercisesPerMuscle() {
        Map<String, Integer> counts = new HashMap<>();
        for (Models.Session session : sessions) {
            for (Models.SessionEntry entry : session.entries) {
                Models.Exercise exercise = exerciseById.get(entry.exerciseId);
                String muscle = exercise == null ? "" : exercise.muscle;
                if (muscle.isEmpty()) continue;
                Integer current = counts.get(muscle);
                counts.put(muscle, current == null ? 1 : current + 1);
            }
        }
        return counts;
    }

    /** Heaviest weight recorded per exercise id, most recent value winning ties. */
    public Map<String, Integer> bestWeightPerExercise() {
        Map<String, Integer> best = new HashMap<>();
        for (Models.Session session : sessions) {
            for (Models.SessionEntry entry : session.entries) {
                if (entry.weightKg == null) continue;
                Integer current = best.get(entry.exerciseId);
                if (current == null || entry.weightKg > current) {
                    best.put(entry.exerciseId, entry.weightKg);
                }
            }
        }
        return best;
    }

    // ------------------------------------------------- workout in progress

    /** The saved workout, or null when there is none. */
    public String savedWorkout() {
        return readText(WORKOUT_FILE);
    }

    public void saveWorkout(String json) {
        writeText(WORKOUT_FILE, json);
    }

    public void clearSavedWorkout() {
        File file = new File(dataFolder, WORKOUT_FILE);
        if (file.isFile() && !file.delete()) Log.w(TAG, "could not clear " + WORKOUT_FILE);
    }

    // ----------------------------------------------------------------- load

    /** Re-reads every file, so hand edits show up when the app comes back. */
    public void reload() {
        exercises = loadExercises();
        exerciseById.clear();
        for (Models.Exercise exercise : exercises) {
            exerciseById.put(exercise.id, exercise);
        }
        buildAlternatives();
        trainingDays = loadTrainingDays();
        settings = loadSettings();
        trainingDays = onlyChosenDays(trainingDays, settings);
        savedWeights.clear();
        savedWeights.putAll(loadWeights());
        sessions = loadSessions();
    }

    private List<Models.Exercise> loadExercises() {
        List<Models.Exercise> result = new ArrayList<>();
        JSONArray array = readArray(EXERCISES_FILE, "exercises");
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.Exercise exercise = new Models.Exercise();
            exercise.id = json.optString("id", "");
            if (exercise.id.isEmpty()) continue;
            exercise.name = json.optString("name", "");
            exercise.arabicName = json.optString("ar", exercise.name);
            exercise.imageFile = json.optString("img", exercise.id + ".gif");
            exercise.muscle = json.optString("muscle", "");
            exercise.equipment = json.optString("equip", "");
            exercise.defaultSets = json.optInt("sets", 0);
            exercise.defaultReps = json.optString("reps", "");
            exercise.alternativeOf = json.optString("alt_of", "");
            result.add(exercise);
        }
        return result;
    }

    /**
     * Pairs the pack's "بديل" entries with the exercise they stand in for, using the
     * {@code alt_of} field the pack states. An entry with no {@code alt_of} is not
     * offered anywhere: the pack carries copies of exercises that are already in the
     * list, and showing one of those as an alternative to itself would be a fake row.
     */
    private void buildAlternatives() {
        alternativesByExerciseId.clear();
        for (Models.Exercise candidate : exercises) {
            if (!candidate.isAlternative()) continue;
            String ownerId = ownerIdOf(candidate);
            if (ownerId == null) continue;
            List<Models.Exercise> list = alternativesByExerciseId.get(ownerId);
            if (list == null) {
                list = new ArrayList<>();
                alternativesByExerciseId.put(ownerId, list);
            }
            list.add(candidate);
        }
    }

    private String ownerIdOf(Models.Exercise alternative) {
        String stated = alternative.alternativeOf;
        if (stated != null && !stated.isEmpty()) {
            return exerciseById.containsKey(stated) ? stated : null;
        }
        return null;
    }

    /**
     * Keeps the plan days he has switched on in settings. The chips are the plan: a day he
     * turned off is not offered on home, and its exercises stay untouched in plan.json.
     */
    private List<Models.TrainingDay> onlyChosenDays(List<Models.TrainingDay> days,
                                                    Models.Settings settings) {
        if (settings.trainingDayCodes.isEmpty()) return days;
        List<Models.TrainingDay> kept = new ArrayList<>();
        for (Models.TrainingDay day : days) {
            if (settings.trainingDayCodes.contains(day.dayCode)) kept.add(day);
        }
        return kept;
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
                if (json.has("kg") && !json.isNull("kg")) {
                    item.plannedWeightKg = json.optInt("kg", 0);
                }
            }
            if (item.exercise == null) continue; // unknown id: keep the rest of the day
            item.originalExercise = item.exercise;
            if (item.sets <= 0) item.sets = item.exercise.defaultSets;
            if (item.reps.isEmpty()) item.reps = item.exercise.defaultReps;
            day.items.add(item);
        }
    }

    private Models.Settings loadSettings() {
        Models.Settings result = new Models.Settings();
        String json = readText(SETTINGS_FILE);
        if (json == null) return result;
        try {
            JSONObject object = new JSONObject(json);
            result.weightKg = object.optDouble("weight_kg", 0);
            result.heightCm = object.optInt("height_cm", 0);
            result.goal = object.optString("goal", Models.Settings.DEFAULT_GOAL);
            result.reminderEnabled = object.optBoolean("reminder", false);
            result.language = object.optString("language", Models.Settings.DEFAULT_LANGUAGE);
            result.units = object.optString("units", Models.Settings.DEFAULT_UNITS);
            result.appVersion = object.optString("version", Models.Settings.DEFAULT_VERSION);
            result.figureMode = object.optString("figure", Models.Settings.FIGURE_IMAGES);
            JSONArray days = object.optJSONArray("workout_days");
            if (days != null) {
                for (int i = 0; i < days.length(); i++) {
                    result.trainingDayCodes.add(days.optString(i, ""));
                }
            }
        } catch (JSONException e) {
            Log.w(TAG, "bad " + SETTINGS_FILE, e);
        }
        return result;
    }

    private Map<String, Integer> loadWeights() {
        Map<String, Integer> result = new HashMap<>();
        String json = readText(WEIGHTS_FILE);
        if (json == null) return result;
        try {
            JSONObject weights = new JSONObject(json).optJSONObject("weights");
            if (weights == null) return result;
            java.util.Iterator<String> keys = weights.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                result.put(key, weights.optInt(key, 0));
            }
        } catch (JSONException e) {
            Log.w(TAG, "bad " + WEIGHTS_FILE, e);
        }
        return result;
    }

    private List<Models.Session> loadSessions() {
        List<Models.Session> result = new ArrayList<>();
        JSONArray array = readArray(HISTORY_FILE, "sessions");
        if (array == null) return result;
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json == null) continue;
            Models.Session session = new Models.Session();
            session.isoDate = json.optString("date", "");
            session.focus = json.optString("focus", "");
            session.minutes = json.optInt("minutes", 0);
            JSONArray entries = json.optJSONArray("exercises");
            if (entries != null) {
                for (int j = 0; j < entries.length(); j++) {
                    Object raw = entries.opt(j);
                    Models.SessionEntry entry = new Models.SessionEntry();
                    if (raw instanceof String) {
                        entry.exerciseId = (String) raw;
                    } else if (raw instanceof JSONObject) {
                        JSONObject entryJson = (JSONObject) raw;
                        entry.exerciseId = entryJson.optString("id", "");
                        entry.sets = entryJson.optInt("sets", 0);
                        if (entryJson.has("kg") && !entryJson.isNull("kg")) {
                            entry.weightKg = entryJson.optInt("kg", 0);
                        }
                    }
                    if (!entry.exerciseId.isEmpty()) session.entries.add(entry);
                }
            }
            result.add(session);
        }
        return result;
    }

    // ----------------------------------------------------------------- write

    /** Appends a finished session to history.json and re-reads it. */
    public void logSession(Models.Session session) {
        try {
            JSONObject root = readJsonObjectOrEmpty(HISTORY_FILE, "sessions");
            JSONArray array = root.optJSONArray("sessions");
            if (array == null) {
                array = new JSONArray();
                root.put("sessions", array);
            }
            array.put(toJson(session));
            writeText(HISTORY_FILE, root.toString(JSON_INDENT));
            sessions = loadSessions();
        } catch (JSONException e) {
            Log.w(TAG, "could not log the session", e);
        }
    }

    /** Remembers the weight he picked for an exercise. */
    public void saveWeight(String exerciseId, int weightKg) {
        savedWeights.put(exerciseId, weightKg);
        try {
            JSONObject root = readJsonObjectOrEmpty(WEIGHTS_FILE, "weights");
            JSONObject weights = root.optJSONObject("weights");
            if (weights == null) {
                weights = new JSONObject();
                root.put("weights", weights);
            }
            weights.put(exerciseId, weightKg);
            writeText(WEIGHTS_FILE, root.toString(JSON_INDENT));
        } catch (JSONException e) {
            Log.w(TAG, "could not save the weight", e);
        }
    }

    /** Saves the settings he changed, leaving every other key in the file alone. */
    public void saveSettings() {
        try {
            JSONObject root = readJsonObjectOrEmpty(SETTINGS_FILE, null);
            root.put("weight_kg", settings.weightKg);
            root.put("height_cm", settings.heightCm);
            root.put("goal", settings.goal);
            root.put("reminder", settings.reminderEnabled);
            root.put("figure", settings.figureMode);
            JSONArray days = new JSONArray();
            for (String code : settings.trainingDayCodes) days.put(code);
            root.put("workout_days", days);
            writeText(SETTINGS_FILE, root.toString(JSON_INDENT));
        } catch (JSONException e) {
            Log.w(TAG, "could not save the settings", e);
        }
    }

    private JSONObject toJson(Models.Session session) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("date", session.isoDate);
        json.put("focus", session.focus);
        json.put("minutes", session.minutes);
        JSONArray entries = new JSONArray();
        for (Models.SessionEntry entry : session.entries) {
            JSONObject entryJson = new JSONObject();
            entryJson.put("id", entry.exerciseId);
            entryJson.put("sets", entry.sets);
            if (entry.weightKg != null) entryJson.put("kg", entry.weightKg);
            entries.put(entryJson);
        }
        json.put("exercises", entries);
        return json;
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
            byte[] buffer = new byte[8 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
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
        if (destination.exists()) return;
        String[] children = null;
        try {
            children = context.getAssets().list(assetPath);
        } catch (IOException ignored) {
            // Treat an unlistable entry as a file.
        }
        if (children != null && children.length > 0) {
            try {
                copyAssetTree(assetPath, destination);
            } catch (IOException e) {
                Log.w(TAG, "could not copy folder " + assetPath, e);
            }
            return;
        }
        try {
            File parent = destination.getParentFile();
            if (parent != null && !parent.isDirectory()) parent.mkdirs();
            InputStream in = context.getAssets().open(assetPath);
            OutputStream out = new FileOutputStream(destination);
            byte[] buffer = new byte[8 * 1024];
            int read;
            try {
                while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            } finally {
                in.close();
                out.close();
            }
        } catch (IOException e) {
            Log.w(TAG, "could not copy " + assetPath, e);
        }
    }
}
