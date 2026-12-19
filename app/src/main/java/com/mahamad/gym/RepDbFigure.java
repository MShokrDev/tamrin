package com.mahamad.gym;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * The RepDB flat illustration of an exercise, when the dataset has one that trains
 * the same thing.
 *
 * <p>Only the pictures the app needs are bundled, under {@code assets/repdb}, named
 * by the dataset's own id. The map below is the hand-checked answer to "which
 * dataset exercise is this one": an exercise that is not in it has no equivalent in
 * the dataset and keeps the visual it had. Exercise data by RepDB (repdb.co).</p>
 */
public final class RepDbFigure {

    private static final String FOLDER = "repdb";
    private static final String EXTENSION = ".webp";

    /** Tamrin's exercise id to the dataset's, only where it is the same movement. */
    static final Map<String, String> IDS = new HashMap<>();
    /** Loaded pictures, kept for the life of the app: they are small and read once. */
    private static final Map<String, Bitmap> CACHE = new HashMap<>();

    static {
        IDS.put("incline-machine-press", "incline-bench-press");
        IDS.put("machine-chest-press", "chest-press-machine");
        IDS.put("pec-deck", "pec-deck");
        IDS.put("dumbbell-bench-press-alt-chestpressm", "db-bench-press");
        IDS.put("standing-cable-fly", "cable-fly");
        IDS.put("assisted-chest-dip", "assisted-dips");
        IDS.put("push-up-plus", "push-up");
        IDS.put("lat-pulldown", "lat-pulldown");
        IDS.put("assisted-pull-up", "assisted-pull-ups");
        IDS.put("machine-shrug", "plate-loaded-shrug");
        IDS.put("seated-cable-row", "seated-cable-row");
        IDS.put("one-arm-cable-row", "one-arm-seated-cable-row");
        IDS.put("dumbbell-shrug-alt-machineshrug", "db-shrug");
        IDS.put("chest-supported-machine-row", "chest-supported-machine-row");
        IDS.put("back-extension-machine", "machine-back-extension");
        IDS.put("cable-pull-through", "cable-pull-through");
        IDS.put("machine-shoulder-press", "machine-shoulder-press");
        IDS.put("seated-dumbbell-press-alt-shoulderpressm", "seated-db-press");
        IDS.put("cable-lateral-raise", "cable-lateral-raise");
        IDS.put("lateral-raise-machine-alt-cablelateral", "plate-loaded-lateral-raise");
        IDS.put("upright-row", "upright-row");
        IDS.put("face-pull", "face-pull");
        IDS.put("reverse-pec-deck", "machine-reverse-fly");
        IDS.put("full-can-raise", "lateral-raise");
        IDS.put("cable-external-rotation", "cable-external-rotation");
        IDS.put("cable-curl", "cable-curl");
        IDS.put("machine-preacher-curl-alt-cablecurl", "machine-preacher-curl");
        // The dataset's machine preacher curl is the same bundled picture the cable-curl
        // entry already uses: one asset, two entries, and no exercise left without one.
        IDS.put("machine-preacher-curl", "machine-preacher-curl");
        IDS.put("barbell-curl", "barbell-curl");
        // The dataset files were crossed here: tricep-pushdown draws a single straight
        // bar and v-bar-tricep-pushdown draws the two-handled rope, so each exercise
        // takes the attachment it actually uses.
        IDS.put("rope-pushdown", "v-bar-tricep-pushdown");
        IDS.put("bar-pushdown-alt-ropepushdown", "tricep-pushdown");
        IDS.put("overhead-cable-extension", "cable-overhead-tricep-extension");
        IDS.put("rope-hammer-curl", "cable-hammer-curl");
        IDS.put("dumbbell-hammer-curl-alt-ropehammer", "hammer-curl");
        IDS.put("cable-wrist-curl", "cable-wrist-curl");
        IDS.put("cable-reverse-wrist-curl", "db-reverse-wrist-curl");
        IDS.put("leg-press", "horizontal-leg-press");
        IDS.put("incline-leg-press", "leg-press");
        IDS.put("single-leg-press", "single-leg-press");
        IDS.put("hack-squat-alt-legpress", "hack-squat");
        IDS.put("leg-extension", "leg-extension");
        IDS.put("light-full-range-squat-alt-legextension", "bodyweight-squat");
        IDS.put("seated-leg-curl", "seated-leg-curl");
        IDS.put("lying-leg-curl-alt-seatedlegcurl", "leg-curl");
        IDS.put("stiff-leg-deadlift", "stiff-leg-deadlift");
        IDS.put("hip-thrust-machine", "smith-machine-hip-thrust");
        IDS.put("abductor-machine", "hip-abduction");
        IDS.put("band-lateral-walk-alt-abductor", "banded-lateral-walk");
        IDS.put("sumo-squat-alt-adductor", "db-sumo-squat");
        IDS.put("hanging-leg-raise", "hanging-leg-raise");
        IDS.put("standing-calf-raise", "standing-calf-raise");
        IDS.put("seated-calf-raise", "seated-calf-raise");
        IDS.put("reverse-calf-raise", "kettlebell-tibialis-raise");
        IDS.put("cable-crunch", "cable-crunch");
        IDS.put("machine-crunch-alt-cablecrunch", "machine-seated-crunch");
        IDS.put("plank", "plank");
        IDS.put("dead-bug-alt-plank", "dead-bug");
        IDS.put("side-plank", "side-plank");
        IDS.put("cable-seated-twist", "seated-spinal-twist");
        IDS.put("dumbbell-side-bend", "dumbbell-side-bend");
        // The second pass over the whole dataset. These eight have no exercise with the
        // same name; each is the closest movement the dataset has for the same muscle.
        IDS.put("adductor-machine", "hip-adduction");
        IDS.put("cable-hip-external-rotation", "banded-clamshell");
        // The eight the dataset never had. These are drawn for this app, not dataset
        // art, and each is filed under the exercise's own id.
        IDS.put("prone-y-raise", "prone-y-raise");
        IDS.put("cable-internal-rotation", "cable-internal-rotation");
        IDS.put("dumbbell-pronation", "dumbbell-pronation");
        IDS.put("dumbbell-supination", "dumbbell-supination");
        IDS.put("leg-press-calf-raise-alt-calfraise", "leg-press-calf-raise-alt-calfraise");
        IDS.put("abdominal-vacuum", "abdominal-vacuum");
        IDS.put("machine-neck-flexion", "machine-neck-flexion");
        IDS.put("machine-neck-extension", "machine-neck-extension");
    }

    private RepDbFigure() {}

    /** True when the dataset has a picture for this exercise. */
    public static boolean has(String exerciseId) {
        return IDS.containsKey(exerciseId);
    }

    /** The picture, or null when there is none for this exercise. */
    public static Bitmap picture(Context context, String exerciseId) {
        String datasetId = IDS.get(exerciseId);
        if (datasetId == null) return null;
        synchronized (CACHE) {
            if (CACHE.containsKey(datasetId)) return CACHE.get(datasetId);
        }
        Bitmap bitmap = read(context, datasetId);
        synchronized (CACHE) {
            CACHE.put(datasetId, bitmap);
        }
        return bitmap;
    }

    private static Bitmap read(Context context, String datasetId) {
        InputStream in = null;
        try {
            in = context.getAssets().open(FOLDER + "/" + datasetId + EXTENSION);
            return BitmapFactory.decodeStream(in);
        } catch (IOException e) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // Nothing to do: the picture is already decoded or already missing.
                }
            }
        }
    }

    /** How many exercises the dataset covers, for the report and the tests. */
    static int coveredCount() {
        return IDS.size();
    }
}
