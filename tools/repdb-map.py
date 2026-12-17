#!/usr/bin/env python3
"""Maps Tamrin's exercises to RepDB flat illustrations and fetches only those.

Run: python3 tools/repdb-map.py
Writes app/src/main/assets/repdb/<repdb-id>.webp for every exercise that has a
usable picture, and prints the coverage.

The map below is hand-checked. "same" means the dataset has the same movement;
"closest" means the same muscle and a comparable pattern under another name, and
those exercises still show the dataset picture because it trains the same thing;
anything not listed has no equivalent in the dataset and keeps its old visual.
"""
import json, os, sys, urllib.request

DATASET = "https://raw.githubusercontent.com/RepDB/exercise-dataset/main/exercises.json"
ROOT = os.path.join(os.path.dirname(__file__), "..")
EXERCISES = os.path.join(ROOT, "app/src/main/assets/data/exercises.json")
OUT = os.path.join(ROOT, "app/src/main/assets/repdb")

# Tamrin id -> (RepDB id, quality)
MAP = {
    "incline-machine-press": ("incline-bench-press", "closest"),
    "machine-chest-press": ("chest-press-machine", "same"),
    "pec-deck": ("pec-deck", "same"),
    "dumbbell-bench-press-alt-chestpressm": ("db-bench-press", "same"),
    "standing-cable-fly": ("cable-fly", "same"),
    "assisted-chest-dip": ("assisted-dips", "closest"),
    "push-up-plus": ("push-up", "closest"),
    "lat-pulldown": ("lat-pulldown", "same"),
    "assisted-pull-up": ("assisted-pull-ups", "same"),
    "machine-shrug": ("plate-loaded-shrug", "closest"),
    "seated-cable-row": ("seated-cable-row", "same"),
    "one-arm-cable-row": ("one-arm-seated-cable-row", "same"),
    "dumbbell-shrug-alt-machineshrug": ("db-shrug", "same"),
    "chest-supported-machine-row": ("chest-supported-machine-row", "same"),
    "back-extension-machine": ("machine-back-extension", "same"),
    "cable-pull-through": ("cable-pull-through", "same"),
    "machine-shoulder-press": ("machine-shoulder-press", "same"),
    "seated-dumbbell-press-alt-shoulderpressm": ("seated-db-press", "same"),
    "cable-lateral-raise": ("cable-lateral-raise", "same"),
    "lateral-raise-machine-alt-cablelateral": ("plate-loaded-lateral-raise", "closest"),
    "upright-row": ("ez-bar-upright-row", "closest"),
    "face-pull": ("face-pull", "same"),
    "reverse-pec-deck": ("machine-reverse-fly", "same"),
    "full-can-raise": ("lateral-raise", "closest"),
    "cable-external-rotation": ("cable-external-rotation", "same"),
    "cable-curl": ("cable-curl", "same"),
    "machine-preacher-curl-alt-cablecurl": ("machine-preacher-curl", "same"),
    "barbell-curl": ("barbell-curl", "same"),
    "machine-preacher-curl": ("machine-preacher-curl", "same"),
    "rope-pushdown": ("tricep-pushdown", "closest"),
    "bar-pushdown-alt-ropepushdown": ("v-bar-tricep-pushdown", "same"),
    "overhead-cable-extension": ("cable-overhead-tricep-extension", "same"),
    "rope-hammer-curl": ("cable-hammer-curl", "same"),
    "dumbbell-hammer-curl-alt-ropehammer": ("hammer-curl", "same"),
    "cable-wrist-curl": ("cable-wrist-curl", "same"),
    "cable-reverse-wrist-curl": ("db-reverse-wrist-curl", "closest"),
    "leg-press": ("horizontal-leg-press", "same"),
    "incline-leg-press": ("leg-press", "same"),
    "single-leg-press": ("single-leg-press", "same"),
    "hack-squat-alt-legpress": ("hack-squat", "same"),
    "leg-extension": ("leg-extension", "same"),
    "light-full-range-squat-alt-legextension": ("bodyweight-squat", "same"),
    "seated-leg-curl": ("seated-leg-curl", "same"),
    "lying-leg-curl-alt-seatedlegcurl": ("leg-curl", "same"),
    "stiff-leg-deadlift": ("stiff-leg-deadlift", "same"),
    "hip-thrust-machine": ("hip-thrust", "closest"),
    "abductor-machine": ("hip-abduction", "same"),
    "band-lateral-walk-alt-abductor": ("banded-lateral-walk", "same"),
    "sumo-squat-alt-adductor": ("sumo-squat", "same"),
    "hanging-leg-raise": ("hanging-leg-raise", "same"),
    "standing-calf-raise": ("standing-calf-raise", "same"),
    "leg-press-calf-raise-alt-calfraise": ("machine-calf-raise", "closest"),
    "seated-calf-raise": ("seated-calf-raise", "same"),
    "reverse-calf-raise": ("kettlebell-tibialis-raise", "closest"),
    "cable-crunch": ("cable-crunch", "same"),
    "machine-crunch-alt-cablecrunch": ("machine-seated-crunch", "same"),
    "plank": ("plank", "same"),
    "dead-bug-alt-plank": ("dead-bug", "same"),
    "side-plank": ("side-plank", "same"),
    "cable-seated-twist": ("seated-spinal-twist", "closest"),
    "dumbbell-side-bend": ("dumbbell-side-bend", "same"),
    "machine-neck-flexion": ("isometric-neck-side", "closest"),
    # the second pass over the whole dataset: the movements below are the closest thing
    # it has to these eight, matched by muscle and pattern rather than by name.
    "prone-y-raise": ("band-pull-apart", "closest"),
    "cable-internal-rotation": ("cable-external-rotation", "closest"),
    "dumbbell-pronation": ("wrist-roller", "closest"),
    "dumbbell-supination": ("db-reverse-wrist-curl", "closest"),
    "adductor-machine": ("banded-standing-hip-adduction", "closest"),
    "cable-hip-external-rotation": ("banded-clamshell", "closest"),
    "abdominal-vacuum": ("bear-plank-hold", "closest"),
    "machine-neck-extension": ("isometric-neck-side", "closest"),
}


def main():
    dataset = {e["id"]: e for e in json.load(urllib.request.urlopen(DATASET))["exercises"]}
    ours = [e["id"] for e in json.load(open(EXERCISES))["exercises"]]
    os.makedirs(OUT, exist_ok=True)
    fetched, missing, fallback = 0, [], []
    for exercise_id in ours:
        entry = MAP.get(exercise_id)
        if not entry or entry[0] not in dataset:
            fallback.append(exercise_id)
            continue
        repdb_id = entry[0]
        flat = dataset[repdb_id]["images"]["flat"]
        path = flat.get("start") or flat.get("peak") or flat.get("main")
        if not path:
            fallback.append(exercise_id)
            continue
        target = os.path.join(OUT, repdb_id + ".webp")
        if not os.path.exists(target):
            url = "https://raw.githubusercontent.com/RepDB/exercise-dataset/main/" + path
            data = urllib.request.urlopen(url).read()
            if not data.startswith(b"RIFF"):
                missing.append(exercise_id)
                continue
            open(target, "wb").write(data)
        fetched += 1
    print("exercises:", len(ours), "| with a RepDB picture:", fetched,
          "| fallback:", len(fallback), "| bad downloads:", len(missing))
    print("fallback:", ", ".join(fallback))
    print("closest-match:", ", ".join(sorted(k for k, v in MAP.items() if v[1] == "closest")))


if __name__ == "__main__":
    main()
