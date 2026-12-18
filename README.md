# تمرين — Tamrin

A small, offline Android app for the gym: an exercise library by muscle, the plans he writes
himself, and a workout he can start any time, in Arabic, with every exercise figure drawn in code
or shown from a GIF.

- No account, no analytics. The app is one activity and plain Java. The one thing that touches
  the network is the update check: a single HTTPS GET to this repo's public releases, no token, no
  cookies, and nothing sent about him.
- Every exercise drawing is either a GIF from the bundled pack or a stick figure drawn on a
  `Canvas`; the account screen switches between the two and remembers the choice.
- All content is data, not code: `app/src/main/assets/data/` holds `exercises.json`,
  `plan.json`, `settings.json`, and `plans.json` for the plans he makes in the app (a plan with
  `"appointment": false` has no day or time, and `"reminder": false` keeps its time but never
  notifies). `exercises.json` is organised by muscle: every muscle, its parts,
  and under each part the exercises that train it, each one pointing at the source its list came
  from ([SOURCES.md](SOURCES.md) lists those sources with their links). On first launch those files are copied into the app's own
  folder on the phone, `Android/data/com.mahamad.gym/files/data/`, and that copy is what the app
  reads: edit it there with a file manager and the app picks the changes up on the next launch.
  A workout in progress is saved to `workout.json` in the same folder so a closed app does not
  lose the sets already done.
- The bottom bar has two tabs: the day's workout and the account screen with the drawing switch.

What changed and when is written down in [CHANGELOG.md](CHANGELOG.md), in Arabic, one dated
section per change.

## Build

Two routes, both produce an installable APK. You need JDK 17 and an Android SDK with
build-tools 34.0.0 and platform 34 (`ANDROID_HOME` pointing at it).

Gradle (also what Android Studio uses):

```
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

No Gradle, just the SDK tools:

```
ANDROID_HOME=~/android-sdk ./build.sh
# build/tamrin.apk
```

## Signing

The debug builds above need no keystore: Gradle uses its own debug key, and `build.sh`
generates a throwaway key in your home folder on first run. Nothing secret is stored in this
repository.

To build a release APK with your own key, keep the keystore outside the repository and pass it
in the environment:

```
TAMRIN_KEYSTORE=/path/to/release.jks \
TAMRIN_KEY_ALIAS=release \
TAMRIN_STORE_PASSWORD=... \
TAMRIN_KEY_PASSWORD=... \
ANDROID_HOME=~/android-sdk ./build.sh
```

With Gradle, add a `signingConfigs` block in `app/build.gradle` reading the same values from
`keystore.properties` (already in `.gitignore`).

## Removed things

Nothing is deleted. When a screen, a control or a feature is removed, its source is moved into
`archive/` and gets one line in `archive/MANIFEST.md` saying what it was, when it went and the
one place it was wired in; where a removal also touched files that stayed, a `NOTES.md` next to
it names exactly what came out. That folder is never compiled, and putting something back is
moving the files home and re-adding the wiring. The git history covers everything else.

## Layout

```
app/src/main/java/com/mahamad/gym/   screens, dialogs, data loading, session logic
app/src/main/java/com/tamrin/anim/   the code-drawn figure renderer (plain Java, no Android)
app/src/main/res/                    strings (Arabic), styles, launcher icon
app/src/main/assets/data/            the editable content: exercises, plan, settings, log
archive/                             source of anything removed, with a manifest line each
```

## Credits

Exercise data by RepDB (repdb.co): [https://repdb.co](https://repdb.co). The third visual in
«رسم الحركة» draws the RepDB flat illustration for the exercises the dataset covers; only those
pictures are bundled, in `app/src/main/assets/repdb/`. `tools/repdb-map.py` holds the mapping and
fetches exactly those files. Used under the RepDB free-tier licence (in-app use, attribution).

The exercise pictures in the «الصور» type come from the workout-guide library by Bryl Lim,
whose pose artwork derives from Everkinetic, and are used under CC BY-SA 4.0. The app names
the author, the derivation and the licence in «عن التطبيق». No URL is written here because
none was taken from the pack itself; the pack's own attribution file is the place to copy
the exact links from, and that file is not in this repository.
