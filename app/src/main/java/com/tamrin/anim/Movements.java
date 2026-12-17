package com.tamrin.anim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Which movement each exercise entry shows.
 *
 * <p>{@code exercises.json} has 60 entries but only 40 distinct movements: several entries
 * are alternatives that share a drawing. Each drawing is authored once, keyed by a
 * movement name, and every entry id is mapped onto it here. If the app renames an entry,
 * only the id in this table changes; no drawing code is touched.
 *
 * <p>The grouping comes from the reference GIFs: entries whose GIFs are the same picture are
 * the same movement. Three groups whose GIFs are near-identical (a cable or rope variant of
 * the same pull) are folded into one drawing; each fold is a single line below if it ever
 * needs to be split back out.
 */
public final class Movements {

    /** Movement name -> the exercise ids that show it, in {@code exercises.json} order. */
    private static final Map<String, String[]> BY_MOVEMENT = new LinkedHashMap<>();
    private static final Map<String, String> MOVEMENT_OF = new LinkedHashMap<>();

    static {
        add("abductor-machine", "abductor-machine");
        add("adductor-machine", "adductor-machine");
        add("assisted-pull-up", "assisted-pull-up", "assisted-pull-up-alt-latpulldown");
        add("back-extension-alt-pullthrough", "back-extension-alt-pullthrough");
        add("band-lateral-walk-alt-abductor", "band-lateral-walk-alt-abductor");
        add("cable-crunch", "cable-crunch");
        add("cable-curl", "cable-curl", "rope-hammer-curl", "rope-hammer-curl-day-2");
        add("cable-lateral-raise", "cable-lateral-raise");
        add("cable-pull-through", "cable-pull-through");
        add("chest-supported-machine-row", "chest-supported-machine-row", "one-arm-dumbbell-row-alt-chestsupportedrow");
        add("dead-bug-alt-plank", "dead-bug-alt-plank");
        add("dumbbell-bench-press-alt-chestpressm", "dumbbell-bench-press-alt-chestpressm");
        add("dumbbell-hammer-curl-alt-ropehammer", "dumbbell-hammer-curl-alt-ropehammer", "dumbbell-hammer-curl-alt-ropehammercurl");
        add("face-pull", "face-pull", "face-pull-alt-reversefly");
        add("hack-squat-alt-legpress", "hack-squat-alt-legpress");
        add("hip-thrust-machine", "hip-thrust-machine", "barbell-hip-thrust-alt-hipthrustm");
        add("incline-machine-press", "incline-machine-press", "incline-dumbbell-press-alt-inclinepressm");
        add("lat-pulldown", "lat-pulldown", "lat-pulldown-alt-asst");
        add("lateral-raise-machine-alt-cablelateral", "lateral-raise-machine-alt-cablelateral");
        add("leg-extension", "leg-extension");
        add("leg-press", "leg-press", "incline-leg-press");
        add("single-leg-press", "single-leg-press");
        add("leg-press-calf-raise-alt-calfraise", "leg-press-calf-raise-alt-calfraise");
        add("light-full-range-squat-alt-legextension", "light-full-range-squat-alt-legextension");
        add("lying-leg-curl-alt-seatedlegcurl", "lying-leg-curl-alt-seatedlegcurl");
        add("machine-chest-press", "machine-chest-press", "machine-chest-press-alt-pecdeck");
        add("machine-crunch-alt-cablecrunch", "machine-crunch-alt-cablecrunch");
        add("machine-preacher-curl", "machine-preacher-curl", "cable-curl-alt-preachercurl", "machine-preacher-curl-alt-cablecurl");
        add("machine-shoulder-press", "machine-shoulder-press");
        add("machine-shrug", "machine-shrug", "dumbbell-shrug-alt-machineshrug");
        add("one-arm-cable-row", "one-arm-cable-row", "seated-cable-row-alt-onearmrow");
        add("overhead-cable-extension", "overhead-cable-extension", "dumbbell-overhead-extension-alt-overheadtri");
        add("pec-deck", "pec-deck");
        add("plank", "plank");
        add("reverse-pec-deck", "reverse-pec-deck", "reverse-pec-deck-alt-facepull");
        add("rope-pushdown", "rope-pushdown", "rope-pushdown-day-4", "bar-pushdown-alt-ropepushdown", "bar-pushdown-alt-ropepushdownd4");
        add("seated-cable-row", "seated-cable-row", "chest-supported-row-alt-cablerow");
        add("seated-dumbbell-press-alt-shoulderpressm", "seated-dumbbell-press-alt-shoulderpressm");
        add("seated-leg-curl", "seated-leg-curl");
        add("standing-calf-raise", "standing-calf-raise");
        add("sumo-squat-alt-adductor", "sumo-squat-alt-adductor");
        add("standing-cable-fly", "standing-cable-fly");
        add("push-up-plus", "push-up-plus");
        add("back-extension-machine", "back-extension-machine");
        add("cable-external-rotation", "cable-external-rotation");
        add("cable-wrist-curl", "cable-wrist-curl");
        add("cable-reverse-wrist-curl", "cable-reverse-wrist-curl");
        add("dumbbell-pronation", "dumbbell-pronation");
        add("dumbbell-supination", "dumbbell-supination");
        add("hanging-leg-raise", "hanging-leg-raise");
        add("seated-calf-raise", "seated-calf-raise");
        add("reverse-calf-raise", "reverse-calf-raise");
        add("cable-hip-external-rotation", "cable-hip-external-rotation");
        add("side-plank", "side-plank");
        add("abdominal-vacuum", "abdominal-vacuum");
        add("machine-neck-flexion", "machine-neck-flexion");
        add("machine-neck-extension", "machine-neck-extension");
        add("prone-y-raise", "prone-y-raise");
        add("full-can-raise", "full-can-raise");
        add("cable-internal-rotation", "cable-internal-rotation");
        add("assisted-chest-dip", "assisted-chest-dip");
        add("stiff-leg-deadlift", "stiff-leg-deadlift");
        add("cable-seated-twist", "cable-seated-twist");
        add("dumbbell-side-bend", "dumbbell-side-bend");
        add("barbell-curl", "barbell-curl");
        add("upright-row", "upright-row");
    }

    private Movements() {}

    private static void add(String movement, String... entryIds) {
        BY_MOVEMENT.put(movement, entryIds);
        for (String id : entryIds) MOVEMENT_OF.put(id, movement);
    }

    /** The movement an exercise id shows, or null when the id is unknown. */
    public static String of(String entryId) {
        return entryId == null ? null : MOVEMENT_OF.get(entryId);
    }

    /** Every entry id, in catalog order. */
    public static List<String> entryIds() {
        return Collections.unmodifiableList(new ArrayList<>(MOVEMENT_OF.keySet()));
    }

    /** Every movement name, in catalog order. */
    public static List<String> names() {
        return Collections.unmodifiableList(new ArrayList<>(BY_MOVEMENT.keySet()));
    }

    /** The entry ids that share one movement. */
    public static String[] entriesOf(String movement) {
        String[] ids = BY_MOVEMENT.get(movement);
        return ids == null ? new String[0] : ids.clone();
    }
}
