package com.mahamad.gym;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TimePicker;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.junit.Before;
import static org.junit.Assert.assertNotEquals;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlarmManager;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowNotificationManager;

import com.tamrin.anim.android.CanvasExerciseFigure;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.util.Calendar;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Runs the real activity on the JVM: every screen, and every control that is
 * supposed to do something, checked for doing it. Each test starts from the
 * bundled data files, so nothing one test logged can hide in the next.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w412dp-h892dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AppTest {

    private static final File SHOTS = new File("/downloads/shots");
    private static final Charset UTF_8 = Charset.forName("UTF-8");
    private static final String DATA_FOLDER = "data";

    private ActivityController<MainActivity> controller;
    private MainActivity activity;
    private int width;
    private int height;

    @Before public void resetDataFiles() {
        File external = RuntimeEnvironment.getApplication().getExternalFilesDir(null);
        File base = external != null ? external : RuntimeEnvironment.getApplication().getFilesDir();
        deleteTree(new File(base, DATA_FOLDER));
        // No test may reach the network: the checker starts out offline, and the
        // tests that need a reply put their own in place.
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new IOException("offline");
            }
        };
        UpdateChecker.atom = UpdateChecker.api;
        UpdateChecker.retryDelayMs = 0;
        UpdateState.reset();
    }

    private static void deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        file.delete();
    }

    // ------------------------------------------------------------- harness

    private MainActivity launch() {
        controller = Robolectric.buildActivity(MainActivity.class).setup();
        activity = controller.get();
        android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        width = metrics.widthPixels;
        height = metrics.heightPixels;
        ShadowLooper.idleMainLooper();
        applyInsets();
        ShadowLooper.idleMainLooper();
        layout();
        return activity;
    }

    /** Launches, then opens the exercises tab, which is where most of these tests work. */
    private void launchCatalog() {
        launch();
        clickNav("التمارين");
    }

    private void applyInsets() {
        View decor = activity.getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = new WindowInsets.Builder()
                    .setInsets(WindowInsets.Type.systemBars(), Insets.of(0, 48, 0, 0))
                    .build();
            decor.dispatchApplyWindowInsets(insets);
        }
    }

    private void layout() {
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, width, height);
        ShadowLooper.idleMainLooper();
    }

    private View screen() {
        return activity.getWindow().getDecorView();
    }

    /** Scrolls the screen's scroll view so {@code target} sits {@code topDp} below its top. */
    private void scrollTo(View target, int topDp) {
        ScrollView scroller = null;
        for (View view : all(screen())) {
            if (view instanceof ScrollView) {
                scroller = (ScrollView) view;
                break;
            }
        }
        assertNotNull("no scroll view on this screen", scroller);
        int top = 0;
        View walk = target;
        while (walk != null && walk != scroller) {
            top += walk.getTop();
            walk = (View) walk.getParent();
        }
        scroller.scrollTo(0, Math.max(0, top - dp(topDp)));
        ShadowLooper.idleMainLooper();
        layout();
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private void shot(String name) throws Exception {
        layout();
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        screen().draw(new Canvas(bitmap));
        SHOTS.mkdirs();
        FileOutputStream out = new FileOutputStream(new File(SHOTS, name + ".png"));
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
    }

    static void collect(View view, List<View> out) {
        out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), out);
        }
    }

    static List<View> all(View root) {
        List<View> views = new ArrayList<>();
        collect(root, views);
        return views;
    }

    static TextView textView(View root, String text) {
        for (View view : all(root)) {
            if (view instanceof TextView) {
                CharSequence content = ((TextView) view).getText();
                if (content != null && content.toString().equals(text)) return (TextView) view;
            }
        }
        return null;
    }

    static TextView textContains(View root, String part) {
        for (View view : all(root)) {
            if (view instanceof TextView) {
                CharSequence content = ((TextView) view).getText();
                if (content != null && content.toString().contains(part)) return (TextView) view;
            }
        }
        return null;
    }

    static <T extends View> T viewOfType(View root, Class<T> type) {
        for (View view : all(root)) {
            if (type.isInstance(view)) return type.cast(view);
        }
        return null;
    }

    static List<View> viewsOfType(View root, Class<? extends View> type) {
        List<View> found = new ArrayList<>();
        for (View view : all(root)) {
            if (type.isInstance(view)) found.add(view);
        }
        return found;
    }

    static View clickable(View view) {
        View current = view;
        while (current != null) {
            if (current.isClickable()) return current;
            current = current.getParent() instanceof View ? (View) current.getParent() : null;
        }
        return null;
    }

    private void clickIn(View root, String label) {
        TextView target = textView(root, label);
        assertNotNull("no view with text: " + label, target);
        View clickable = clickable(target);
        assertNotNull("nothing clickable for: " + label, clickable);
        clickable.performClick();
        ShadowLooper.idleMainLooper();
        layout();
    }

    private void click(String label) {
        clickIn(screen(), label);
    }

    /** The back chevron at the top of the exercise page, found by what it announces. */
    private View backArrow() {
        String label = "السابق";
        for (View view : all(screen())) {
            if (label.contentEquals(String.valueOf(view.getContentDescription()))) return view;
        }
        return null;
    }

    private void clickBack() {
        View back = backArrow();
        assertNotNull("the exercise page has no way back", back);
        back.performClick();
        ShadowLooper.idleMainLooper();
        layout();
    }

    /**
     * The floating way into a new plan on خططي, found by what it announces: it carries no
     * label of its own, only a +, so its description is the name a reader would hear.
     */
    private View floatingAdd() {
        return viewDescribed(ArabicText.format(activity, R.string.plans_add).toString());
    }

    /** Any control that carries no label of its own, found by what it announces. */
    private View viewDescribed(String label) {
        for (View view : all(screen())) {
            if (label.contentEquals(String.valueOf(view.getContentDescription()))) return view;
        }
        return null;
    }

    private void clickDescribed(String label) {
        View target = viewDescribed(label);
        assertNotNull("no control announcing: " + label, target);
        target.performClick();
        ShadowLooper.idleMainLooper();
        layout();
    }

    private void clickFloatingAdd() {
        View button = floatingAdd();
        assertNotNull("خططي has no floating way to add a plan", button);
        button.performClick();
        ShadowLooper.idleMainLooper();
        layout();
    }

    /** True when the two views share any part of the window. */
    private boolean overlaps(View first, View second) {
        if (first == null || second == null) return false;
        int[] firstAt = new int[2];
        int[] secondAt = new int[2];
        first.getLocationInWindow(firstAt);
        second.getLocationInWindow(secondAt);
        android.graphics.Rect one = new android.graphics.Rect(firstAt[0], firstAt[1],
                firstAt[0] + first.getWidth(), firstAt[1] + first.getHeight());
        android.graphics.Rect other = new android.graphics.Rect(secondAt[0], secondAt[1],
                secondAt[0] + second.getWidth(), secondAt[1] + second.getHeight());
        return android.graphics.Rect.intersects(one, other);
    }

    /** The whole card a piece of text sits in, up to the list it belongs to. */
    private View cardAround(View inner) {
        View walk = inner;
        while (walk.getParent() instanceof View) {
            View parent = (View) walk.getParent();
            if (parent.getParent() instanceof ScrollView) return walk;
            walk = parent;
        }
        return inner;
    }

    /** Clicks whatever row holds this text, when the text itself is not the label. */
    private void clickOn(View target) {
        assertNotNull("nothing to click", target);
        View clickable = clickable(target);
        assertNotNull("nothing clickable around the target", clickable);
        clickable.performClick();
        ShadowLooper.idleMainLooper();
        layout();
    }

    private Dialog latestDialog() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("no dialog opened", dialog);
        return dialog;
    }

    private View dialogRoot(Dialog dialog) {
        View decor = dialog.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.AT_MOST));
        decor.layout(0, 0, Math.min(decor.getMeasuredWidth(), width),
                Math.min(decor.getMeasuredHeight(), height));
        return decor;
    }

    /** The tappable choices in a dialog, in the order they are shown. */
    private java.util.List<String> dialogOptions(Dialog dialog) {
        java.util.List<String> options = new java.util.ArrayList<>();
        for (View view : all(dialogRoot(dialog))) {
            if (view instanceof TextView && view.isClickable()) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && text.length() > 0) options.add(text.toString());
            }
        }
        return options;
    }

    private void clickInDialog(Dialog dialog, String label) {
        clickIn(dialogRoot(dialog), label);
    }

    /** The data folder, before or after the activity exists. */
    /** The catalogue version the app recorded in its own settings file. */
    private int storedDataVersion() throws Exception {
        String json = readDataFile("settings.json");
        return new org.json.JSONObject(json).optInt("dataVersion", 0);
    }

    private File dataFolder() {
        Context context = activity != null ? activity : RuntimeEnvironment.getApplication();
        File external = context.getExternalFilesDir(null);
        File base = external != null ? external : context.getFilesDir();
        return new File(base, DATA_FOLDER);
    }

    private String readDataFile(String name) throws Exception {
        File file = new File(dataFolder(), name);
        assertTrue("missing " + name, file.isFile());
        FileInputStream in = new FileInputStream(file);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
        in.close();
        return new String(out.toByteArray(), UTF_8);
    }

    private void writeDataFile(String name, String content) throws Exception {
        File folder = dataFolder();
        if (!folder.isDirectory() && !folder.mkdirs()) fail("could not make " + folder);
        FileOutputStream out = new FileOutputStream(new File(folder, name));
        out.write(content.getBytes(UTF_8));
        out.close();
    }

    private void assertNoTextOverflow(String screenName) {
        for (View view : all(screen())) {
            if (!(view instanceof TextView) || view.getVisibility() != View.VISIBLE) continue;
            TextView text = (TextView) view;
            CharSequence content = text.getText();
            if (content == null || content.length() == 0 || text.getWidth() <= 0) continue;
            if (text.getLayout() == null) {
                fail(screenName + ": no layout for text '" + content + "'");
            }
            for (int line = 0; line < text.getLayout().getLineCount(); line++) {
                if (text.getLayout().getEllipsisCount(line) > 0) {
                    fail(screenName + ": text ellipsized: '" + content + "'");
                }
            }
        }
    }

    private void assertNoHorizontalOverflow(String screenName) {
        for (View view : all(screen())) {
            if (!(view.getParent() instanceof ViewGroup) || view.getVisibility() != View.VISIBLE) continue;
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent.getWidth() <= 0) continue;
            int left = parent.getScrollX() + view.getLeft();
            int right = parent.getScrollX() + view.getRight();
            if (left < -1 || right > parent.getWidth() + 1) {
                fail(screenName + ": " + view.getClass().getSimpleName() + " overflows parent ["
                        + left + "," + right + "] of " + parent.getWidth());
            }
        }
    }

    // ---------------------------------------------------------------- tests

    /** Walks the app the way he would and prints what every screen actually shows. */

    @Test public void theCatalogIsTheSecondTabAndListsTheGroups() throws Exception {
        launchCatalog();
        assertNotNull("home title", textView(screen(), "التمارين"));
        assertNotNull("the catalog count", textContains(screen(), "٧٠ تمرين"));
        assertNotNull("the first group", textView(screen(), "الصدر"));
        assertEquals("home shows the seven groups, not the exercises", 7,
                viewsOfType(screen(), AnimatedArtView.class).size());
        assertNull("home must not list exercises", textView(screen(), "بلانك"));
        assertNull("the corner start link must be gone", textView(screen(), "ابدأ تمرين النهارده"));
        assertNoTextOverflow("home");
        assertNoHorizontalOverflow("home");
        shot("1-home");
    }

    @Test public void theMondaySessionHasAllTenExercises() throws Exception {
        launchCatalog();
        int monday = 2;
        DataStore data = new DataStore(activity);
        Models.TrainingDay day = data.todayOrNextDay(monday);
        assertEquals("mon", day.dayCode);
        assertEquals("monday plan length", 10, day.items.size());
        openSession(monday);
        assertNotNull("the monday session did not open", textContains(screen(), "التمرين ١ من ١٠"));
        assertNotNull("first monday exercise missing", textView(screen(), "دفع الأرجل (ليج برس)"));
        assertNoTextOverflow("monday-workout");
        assertNoHorizontalOverflow("monday-workout");
        shot("13-home-monday");
    }

    @Test public void aGroupOpensItsPartsAndAPartOpensItsExercises() throws Exception {
        launchCatalog();
        assertNotNull("library title", textView(screen(), "التمارين"));
        click("الصدر");
        assertNotNull("the group did not open", textView(screen(), "الصدر العلوي"));
        assertNull("the group screen must not list exercises", textView(screen(), "دفع مائل على الجهاز"));
        shot("2a-group-parts");
        click("الصدر الأوسط والسفلي");
        assertNotNull("the part did not open its exercises", textView(screen(), "دفع الصدر على الجهاز"));
        assertNoTextOverflow("part");
        shot("2b-part-exercises");
        click("دفع الصدر على الجهاز");
        assertNotNull("the exercise did not open", textContains(screen(), "التمرين ١ من ١"));
        assertNull("a single exercise page offers a next", textView(screen(), "التالي"));
        assertNull("a single exercise page offers a way back", backArrow());
        assertNull("a single exercise page offers إنهاء", textView(screen(), "إنهاء"));
        assertNotNull("the X that closes a single exercise is missing",
                textView(screen(), "\u2715"));
        assertNotNull("the muscle is no longer named on the page",
                textContains(screen(), "الصدر"));
        click("\u2715");
        assertNotNull("the X did not land on the part's exercises",
                textView(screen(), "دفع الصدر على الجهاز"));
        pressBack();
        pressBack();
        openFromCatalog("البطن", "المستقيمة", "بلانك");
        assertNotNull("workout did not open on the tapped exercise", textView(screen(), "بلانك"));
        assertNotNull("counter", textContains(screen(), "التمرين ١ من ١"));
    }

    /** Every exercise in the tree draws something, gif or code, with no tile left empty. */
    @Test public void everyExerciseInTheTreeDraws() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        int undrawn = 0;
        for (Models.Exercise exercise : data.exercises()) {
            if (com.tamrin.anim.Movements.of(exercise.id) == null) {
                assertTrue("no gif and no drawing: " + exercise.id, exercise.imageFile.isEmpty());
                undrawn++;
                continue;
            }
            assertNotNull("the entry has no drawing: " + exercise.id,
                    com.tamrin.anim.ExerciseAnimations.get(exercise.id));
        }
        assertEquals("exercises still waiting for a drawing", 0, undrawn);
        for (Models.Exercise exercise : data.exercises()) {
            assertTrue("no sets for " + exercise.id, exercise.defaultSets > 0);
            assertTrue("more than four sets for " + exercise.id, exercise.defaultSets <= 4);
            assertTrue("reps are back for " + exercise.id,
                    exercise.defaultReps.isEmpty() || ArabicText.isHold(exercise.defaultReps));
            assertFalse("no Arabic description for " + exercise.id,
                    exercise.arabicDescription.isEmpty());
            assertFalse("no English description for " + exercise.id,
                    exercise.englishDescription.isEmpty());
        }
    }

    /** An exercise with no gif still fills its tile, from the code drawing. */
    /**
     * No visual type borrows from another: an exercise with no gif shows an empty tile
     * in «الصور», and the same exercise still draws in a type that has an asset for it.
     */
    @Test public void aMissingAssetNeverBorrowsAnotherVisualType() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        // an exercise the pack knows nothing about: no gif, no drawing, no RepDB picture
        Models.Exercise unknown = new Models.Exercise();
        unknown.id = "not-in-any-pack";
        unknown.imageFile = "";
        assertNull("a missing gif borrowed another type's picture",
                Figures.forExercise(data, unknown, 120));

        data.settings().figureMode = Models.Settings.FIGURE_REPDB;
        assertNull("the RepDB type borrowed a picture for an exercise it does not cover",
                Figures.forExercise(data, unknown, 120));

        data.settings().figureMode = Models.Settings.FIGURE_CODE;
        assertNull("the code type drew a movement it does not have",
                Figures.forExercise(data, unknown, 120));
    }

    /** Per type, how many of the catalogue's exercises have an asset, and which do not. */
    @Test public void everyVisualTypeReportsItsOwnCoverage() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        int gifs = 0;
        int drawings = 0;
        int repdb = 0;
        StringBuilder noGif = new StringBuilder();
        StringBuilder noDrawing = new StringBuilder();
        for (Models.Exercise exercise : data.exercises()) {
            if (!exercise.imageFile.isEmpty()) gifs++;
            else noGif.append(exercise.id).append(' ');
            if (com.tamrin.anim.Movements.of(exercise.id) != null) drawings++;
            else noDrawing.append(exercise.id).append(' ');
            if (RepDbFigure.has(exercise.id)) repdb++;
        }
        int total = data.exerciseCount();
        assertEquals("the catalogue changed size", 70, total);
        System.out.println("coverage gifs=" + gifs + "/" + total
                + " drawings=" + drawings + "/" + total + " repdb=" + repdb + "/" + total);
        System.out.println("no gif: " + noGif);
        System.out.println("no code drawing: " + noDrawing);
        // every exercise has a picture in this type: the dataset's, or one drawn for it
        assertEquals("the RepDB coverage changed", total, repdb);
    }

    /** Every id in plan.json finds its exercise, through the muscle tree. */
    @Test public void everyPlanIdResolvesThroughTheTree() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        assertTrue("the plan loaded no days", data.trainingDaysCount() > 0);
        int items = 0;
        for (int day = 0; day < 7; day++) {
            Models.TrainingDay trainingDay = data.todayOrNextDay(day);
            if (trainingDay == null) continue;
            for (Models.PlanItem item : trainingDay.items) {
                assertNotNull("a plan row lost its exercise", item.exercise);
                assertNotNull("no muscle for plan exercise " + item.exercise.id,
                        item.exercise.muscleName);
                assertFalse("no muscle for plan exercise " + item.exercise.id,
                        item.exercise.muscleName.isEmpty());
                items++;
            }
        }
        assertTrue("no plan rows read", items > 0);
    }

    /** The tree is whole: seven muscles, no bare part, every exercise filed once. */
    @Test public void theMuscleTreeIsWhole() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        assertEquals("muscles in exercises.json", 7, data.muscles().size());
        int parts = 0;
        for (Models.Muscle muscle : data.muscles()) {
            assertFalse("muscle with no parts: " + muscle.id, muscle.parts.isEmpty());
            assertFalse("muscle with no exercises: " + muscle.id, muscle.exerciseCount() == 0);
            for (Models.MusclePart part : muscle.parts) {
                assertFalse("bare part: " + muscle.id + "/" + part.id, part.exerciseCount() == 0);
                for (Models.Exercise exercise : part.exercises) {
                    assertNotNull("a tree id has no exercise", exercise);
                    assertEquals("the exercise is filed under the wrong muscle",
                            muscle.arabicName, exercise.muscleName);
                }
                parts++;
            }
        }
        assertEquals("parts in exercises.json", 39, parts);
        for (Models.Exercise exercise : data.exercises()) {
            assertFalse("an exercise has no muscle: " + exercise.id, exercise.muscleName.isEmpty());
        }
    }

    /** Every group opens, every part opens, and every exercise of it is a row. */
    @Test public void everyGroupAndPartOpensAndListsItsExercises() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        for (Models.Muscle muscle : data.muscles()) {
            click(muscle.arabicName);
            assertNotNull("no header for " + muscle.id, textView(screen(), muscle.arabicName));
            for (Models.MusclePart part : muscle.parts) {
                click(part.arabicName);
                int rows = 0;
                for (View view : all(screen())) {
                    if (view instanceof AnimatedArtView) rows++;
                }
                assertEquals("rows under " + muscle.id + "/" + part.id,
                        part.exerciseCount(), rows);
                click("رجوع");
            }
            click("رجوع");
        }
        assertNotNull("the note that the lists are choices", textContains(screen(), "تختار واحد"));
        assertNotNull("the count is written as a word", textContains(screen(), "٧ تمارين"));
        assertNoTextOverflow("home-groups");
        assertNoHorizontalOverflow("home-groups");
        shot("50-home-groups");
    }

    /** An exercise added for a bare muscle opens with the prescription the data gives it. */
    @Test public void anAddedExerciseOpensWithItsPrescription() throws Exception {
        launchCatalog();
        DataStore data = new DataStore(activity);
        assertFalse("the catalogue is empty", data.exercises().isEmpty());
        Models.Exercise added = data.exercises().get(0);
        openExercise(added.arabicName);
        assertNotNull("the added exercise did not open", textContains(screen(), "التمرين ١ من ١"));
        assertEquals("the ring does not show the exercise's sets",
                added.defaultSets, ring().totalForTest());
        assertNoTextOverflow("added-exercise");
        shot("52-added-exercise-no-figures");
        click("\u2715");
        assertNotNull("closing the only exercise did not end the session",
                textView(screen(), "التمارين"));
    }

    /** A flat exercises.json left by the first version is kept and replaced by the tree. */
    @Test public void theFlatExercisesFileIsReplacedByTheTree() throws Exception {
        launchCatalog();
        writeDataFile("exercises.json", "[" + System.lineSeparator()
                + "  {\"id\": \"plank\", \"name\": \"Plank\", \"ar\": \"بلانك\","
                + " \"img\": \"plank.gif\", \"muscle\": \"abs\", \"equip\": \"bodyweight\","
                + " \"sets\": 2, \"reps\": \"30-40 ثانية\"}" + System.lineSeparator() + "]");
        launchCatalog();
        DataStore data = new DataStore(activity);
        assertEquals("the tree did not take over", 7, data.muscles().size());
        File copy = new File(dataFolder(), "exercises-old.json");
        assertTrue("the old file was not kept", copy.isFile());
        assertNotNull("the catalog is empty after the change", textView(screen(), "الصدر"));
    }

    @Test public void loggingSetsMovesThroughTheDayAndEndsIt() throws Exception {
        launchCatalog();
        openTodaysSession();
        assertNotNull("counter", textContains(screen(), counter(1)));
        assertEquals("the ring does not start empty", 0, ring().doneForTest());
        clickRing();
        assertEquals("the set was not counted", 1, ring().doneForTest());
        while (!ring().isAtAStep()) clickRing();
        assertTrue("the ring never filled", ring().isAtAStep());
        clickRing();
        assertNotNull("the next exercise did not come up", textContains(screen(), counter(2)));
        shot("3-workout-second");

        pressBack();
        finishTodaysWorkout();
        assertNotNull("the workout did not end at home", textView(screen(), "الصدر"));
        assertFalse("the finished workout was left on disk",
                new File(dataFolder(), "workout.json").exists());
    }

    /** التالي records a set, and only moves to the next exercise once its sets are done. */
    @Test public void theNextButtonCountsSetsAndMovesOnWhenTheyAreDone() throws Exception {
        launchCatalog();
        openTodaysSession();
        assertNotNull("the first exercise is not on screen",
                textContains(screen(), counter(1)));
        clickRing();
        assertEquals("one set was not counted", 1, ring().doneForTest());
        assertNotNull("the page left the exercise before its sets were done",
                textContains(screen(), counter(1)));
        while (!ring().isAtAStep()) clickRing();
        assertTrue("the ring never filled", ring().isAtAStep());
        clickRing();
        assertNotNull("the filled ring did not move to the next exercise",
                textContains(screen(), counter(2)));
        assertEquals("the next exercise did not start at zero sets", 0, ring().doneForTest());
    }

    /**
     * Inside a sequence, back means the exercise before this one, and on the first
     * exercise it stays put instead of ending the workout. السابق does the same.
     */
    @Test public void backStepsToThePreviousExerciseAndStaysOnTheFirst() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة تلاتة", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE),
                "machine-chest-press", "plank", "leg-press"));
        launch();
        assertNotNull("the start screen did not open", textView(screen(), "بسم الله"));
        click("هيا نبدأ");
        assertNotNull("the workout did not open on the first exercise",
                textContains(screen(), "التمرين ١ من ٣"));
        assertNull("the first exercise offers السابق", textView(screen(), "السابق"));
        assertNotNull("the exercise has no set ring", ring());
        shot("75-workout-first");

        // التالي records sets; the exercise only changes once they are all done
        for (int step = 0; step < 12 && textView(screen(), "التمرين ٢ من ٣") == null; step++) {
            clickRing();
        }
        assertNotNull("the ring never moved to the next exercise",
                textContains(screen(), "التمرين ٢ من ٣"));
        assertNotNull("the second exercise has no السابق", textView(screen(), "السابق"));
        shot("75-workout-middle");

        // the gesture and السابق must land in the same place
        pressBack();
        assertNotNull("the gesture did not step back one exercise",
                textContains(screen(), "التمرين ١ من ٣"));
        for (int step = 0; step < 12 && textView(screen(), "التمرين ٢ من ٣") == null; step++) {
            clickRing();
        }
        assertNotNull("the second exercise did not come back",
                textContains(screen(), "التمرين ٢ من ٣"));
        click("السابق");
        assertNotNull("السابق did not step back one exercise",
                textContains(screen(), "التمرين ١ من ٣"));

        // on the first exercise back does nothing at all: no exit, no lost workout
        pressBack();
        assertNotNull("back on the first exercise ended the workout", ring());
        assertNotNull("back on the first exercise moved off it",
                textContains(screen(), "التمرين ١ من ٣"));
    }

    /**
     * A plan's workout owns the whole screen: the bottom bar is gone while he is in it,
     * and back the moment he leaves. A single exercise from the library keeps it.
     */
    @Test public void theBottomBarIsHiddenWhileAPlanWorkoutIsOnScreen() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة واحدة", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "plank"));
        launch();
        assertNotNull("the bottom bar is missing on the plans", tabBar());
        click("هيا نبدأ");
        assertNotNull("the workout did not open", ring());
        assertNull("the bottom bar is still on the workout page", tabBar());
        shot("81-workout-own-screen");
        click("\u2715");
        assertNotNull("the X did not leave the workout", tabBar());

        // the same on an exercise opened on its own from the library: he trains there too
        clickNav("التمارين");
        click("الصدر");
        click("الصدر الأوسط والسفلي");
        click("دفع الصدر على الجهاز");
        assertNotNull("the single exercise did not open", ring());
        assertNull("the bottom bar is still on a single exercise", tabBar());
        click("\u2715");
        assertNotNull("the X did not bring the bottom bar back", tabBar());
    }

    /**
     * The last set does not wait for a press: the completed ring is shown for a beat and
     * then the next exercise comes up by itself.
     */
    @Test public void theLastSetMovesOnByItselfAfterABeat() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة اتنين", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE),
                "machine-chest-press", "plank"));
        launch();
        click("هيا نبدأ");
        assertNotNull("the workout did not open on the first exercise",
                textContains(screen(), "التمرين ١ من ٢"));
        for (int step = 0; step < 12 && !ring().isAtAStep(); step++) {
            clickRing();
        }
        assertTrue("the ring never completed", ring().isAtAStep());
        assertNotNull("the completed ring did not stay for its beat",
                textContains(screen(), "التمرين ١ من ٢"));
        ShadowLooper.idleMainLooper(SetRingView.STEP_BEAT_MS + 200,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        layout();
        assertNotNull("the workout did not move on by itself",
                textContains(screen(), "التمرين ٢ من ٢"));
    }

    /**
     * The last exercise has no next block and no word in the ring: the ring fills, the
     * effects play, and the workout ends by itself.
     */
    @Test public void theLastExerciseEndsTheWorkoutWithFinish() throws Exception {
        launchCatalog();
        openTodaysSession();
        for (int step = 0; step < 60 && textContains(screen(), counter(dayCount())) == null; step++) {
            clickRing();
        }
        assertNotNull("the walk never reached the last exercise",
                textContains(screen(), counter(dayCount())));
        for (int step = 0; step < 20 && !ring().isAtAStep(); step++) {
            clickRing();
        }
        assertNull("the last exercise still offers a next exercise",
                textView(screen(), "التالي"));
        assertNull("the ring still says إنهاء", textContains(screen(), "إنهاء"));
        assertNull("the last exercise still says it is the last", textContains(screen(), "آخر تمرين في اليوم"));
        assertTrue("the last exercise's ring never filled", ring().isAtAStep());
        assertNotNull("the last exercise lost السابق", textView(screen(), "السابق"));
        assertNull("the skip link is still there", textView(screen(), "تخطّى التمرين"));
        shot("54-workout-last-exercise");
        // The beat after the last set, then the confetti, then out of the workout.
        int playedBefore = Celebration.playsForTest;
        ShadowLooper.idleMainLooper(SetRingView.STEP_BEAT_MS + 50,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue("the confetti never played for the finished workout",
                Celebration.playsForTest > playedBefore);
        ShadowLooper.idleMainLooper(Dimens.CELEBRATION_MS + 200,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        layout();
        assertNotNull("the finished workout did not leave by itself", textView(screen(), "الصدر"));
        assertNull("the missing-workout row must not be on the page",
                textView(screen(), "عندك تمرين ناقص"));
    }

    /**
     * The gym code round trip: he picks a picture, it is kept on the phone, the start
     * screen draws it, and it survives a relaunch; «إزالة» takes it away again.
     */
    @Test public void theGymCodeIsPickedKeptShownAndRemoved() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "plank"));
        launch();
        assertNotNull("the start screen did not open", textView(screen(), "بسم الله"));
        assertNull("a code card is drawn with no picture picked",
                activity.findViewById(R.id.gym_code));

        // he picks a picture, and the activity gets it back as the picker would return it
        java.io.File picture = new java.io.File(dataFolder(), "picked.png");
        android.graphics.Bitmap drawn = android.graphics.Bitmap.createBitmap(240, 240,
                android.graphics.Bitmap.Config.ARGB_8888);
        drawn.eraseColor(android.graphics.Color.WHITE);
        java.io.FileOutputStream out = new java.io.FileOutputStream(picture);
        drawn.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        android.content.Intent result = new android.content.Intent();
        result.setData(android.net.Uri.fromFile(picture));
        activity.onActivityResult(PlanTransfer.REQUEST_GYM_CODE, Activity.RESULT_OK, result);
        layout();

        clickNav("الإعدادات");
        assertNotNull("the gym code row does not say what it is",
                textView(screen(), "صورة الكود الذي تدخل به الجيم"));
        assertNull("the gym code row carries a status word", textContains(screen(), "متغيّر"));
        assertTrue("the picture was not kept on the phone",
                GymCode.file(new DataStore(activity)).isFile());
        shot("76-gym-code-set");

        // it is on the start screen, and it is still there after a restart
        // (leaving the start screen counts as لاحقًا, so the plan is written fresh)
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "plank"));
        launch();
        assertNotNull("the start screen lost the code after a restart",
                activity.findViewById(R.id.gym_code));
        shot("76-start-with-code");

        clickNav("الإعدادات");
        click("كود الجيم");
        clickInDialog(latestDialog(), "إزالة");
        assertFalse("the picture is still on the phone",
                GymCode.hasPicture(new DataStore(activity)));
        assertNotNull("the gym code row left the page", textView(screen(), "كود الجيم"));
        assertNull("the gym code row still carries a status word", textContains(screen(), "مش محدد"));
        assertNull("the gym code row still carries a status word", textContains(screen(), "متغيّر"));
    }

    /** The row that offered an unfinished workout is gone, and nothing is written for one. */
    @Test public void anUnfinishedWorkoutIsNeitherOfferedNorKept() throws Exception {
        launchCatalog();
        openTodaysSession();
        clickRing();
        assertEquals("set not counted", 1, ring().doneForTest());
        assertFalse("a workout file is still being written",
                new File(dataFolder(), "workout.json").exists());

        launch();
        assertNotNull("the app must open on خططي", textView(screen(), "خططي"));
        clickNav("التمارين");
        assertNotNull("the catalog must still be there", textView(screen(), "الصدر"));
        assertNull("the missing-workout row is still there",
                textView(screen(), "عندك تمرين ناقص"));
        assertNull("the missing-workout link is still there", textView(screen(), "كمّله ›"));
    }

    @Test public void aTimedHoldIsLabelledInSeconds() throws Exception {
        launchCatalog();
        openFromCatalog("البطن", "المستقيمة", "بلانك");
        assertNotNull("the hold length is missing",
                textContains(screen(), "٣٠\u200E-\u200E٤٠"));
        assertNotNull("a hold must be labelled in seconds", textContains(screen(), "ثانية"));
        assertNull("a hold is not a rep range", textContains(screen(), "التكرارات"));
        shot("44-plank-seconds");
    }

    @Test public void aDayWithNoExercisesIsSkippedAndAnEmptyPlanSaysSo() throws Exception {
        launchCatalog();
        String plan = readDataFile("plan.json");
        int at = plan.indexOf("\"exercises\": [");
        int end = plan.indexOf("]", at);
        writeDataFile("plan.json", plan.substring(0, at) + "\"exercises\": [" + plan.substring(end));

        launchCatalog();
        openSession(SATURDAY);
        assertNotNull("an empty day should be skipped for the next one",
                textContains(screen(), "التمرين ١ من ١٠"));
        new File(dataFolder(), "workout.json").delete();
        launchCatalog();

        writeDataFile("plan.json", "{\"days\": [{\"day\": \"saturday\", \"label\": \"السبت\", \"exercises\": []}]}");
        launchCatalog();
        assertNull("home must not carry a start link",
                textView(screen(), "ابدأ تمرين النهارده"));
        assertNotNull("and the catalog is still there", textView(screen(), "الصدر"));
        shot("47-empty-plan");
    }

    @Test public void aMissingSettingsFileStillRendersEveryRow() throws Exception {
        launchCatalog();
        File settings = new File(dataFolder(), "settings.json");
        assertTrue("settings.json should exist after the first launch", settings.delete());
        launchCatalog();
        clickNav("الإعدادات");
        assertNotNull("the figure row is blank", textView(screen(), "رسم الحركة"));
        assertNotNull("the version row is blank",
                textView(screen(), ArabicText.digits(AppVersion.name(activity))));
        assertNoTextOverflow("no-settings");
        shot("49-no-settings-file");
    }

    @Test public void theAboutRowCountsWhatTheLibraryShows() throws Exception {
        launchCatalog();
        clickNav("الإعدادات");
        click("عن التطبيق");
        Dialog about = latestDialog();
        assertNotNull("the catalog holds 70 exercises, the dialog must say 70",
                textContains(dialogRoot(about), "٧٠ تمرين في المكتبة"));
        assertNull("the dialog must not count the pack's alternative entries",
                textContains(dialogRoot(about), "٦٠ تمرين"));
        shotDialog(about, "42-about-counts");
        clickInDialog(about, "حسنًا");
    }

    @Test public void theCodeDrawingCanBeChosenAndSurvivesARelaunch() throws Exception {
        launchCatalog();
        AnimatedArtView before = viewOfType(screen(), AnimatedArtView.class);
        assertTrue("the gif should be the default drawing",
                before.figure() instanceof GifExerciseFigure);

        clickNav("الإعدادات");
        assertNotNull("the drawing choice is not on the account screen",
                textView(screen(), "رسم الحركة"));
        click("الستايل ١");
        assertNotNull("the choice dialog is missing", textView(dialogRoot(latestDialog()), "الستايل ٢"));
        shotDialog(latestDialog(), "26-figure-choice-dialog");
        clickInDialog(latestDialog(), "الستايل ٢");

        assertTrue("the choice was not saved: " + readDataFile("settings.json"),
                readDataFile("settings.json").contains("\"figure\": \"code\""));
        assertNotNull("the row should show the choice", textView(screen(), "الستايل ٢"));
        shot("25-settings-figure-row");

        launchCatalog();
        clickNav("الإعدادات");
        assertNotNull("the choice was lost on relaunch", textView(screen(), "الستايل ٢"));
        clickNav("التمارين");
        AnimatedArtView after = viewOfType(screen(), AnimatedArtView.class);
        assertTrue("home still draws the gif: " + after.figure(),
                after.figure() instanceof CanvasExerciseFigure);
        int firstFrame = after.currentFrameIndex();
        after.showNextFrame();
        assertTrue("the code drawing did not advance a frame",
                after.currentFrameIndex() != firstFrame);

        AnimatedArtView inLibrary = viewOfType(screen(), AnimatedArtView.class);
        assertTrue("the library still draws gifs: " + inLibrary.figure(),
                inLibrary.figure() instanceof CanvasExerciseFigure);
        shot("27-library-code-from-setting");
    }

    @Test public void theSameExerciseDrawsInBothModes() throws Exception {
        String exercise = "سحب أمامي عالي (لات)";
        launchCatalog();
        openExercise(exercise);
        assertNoTextOverflow("workout-gif");
        shot("17-workout-gif");

        clickNav("الإعدادات");
        click("الستايل ١");
        clickInDialog(latestDialog(), "الستايل ٢");
        clickNav("التمارين");
        openExercise(exercise);
        AnimatedArtView art = viewOfType(screen(), AnimatedArtView.class);
        assertTrue("the workout is not using the code drawing",
                art.figure() instanceof CanvasExerciseFigure);
        assertNoTextOverflow("workout-code");
        shot("18-workout-code");
    }

    @Test public void bothModesDrawAtTheSameSize() throws Exception {
        Object[][] samples = {
                {SATURDAY, "سحب أمامي عالي (لات)", "lat-pulldown"},
                {SATURDAY, "كيرل بالكابل", "cable-curl"},
                {MONDAY, "دفع الأرجل (ليج برس)", "leg-press"},
                {MONDAY, "بلانك", "plank"},
                {THURSDAY, "سحب مساعد", "assisted-pull-up"},
        };
        launchCatalog();
        for (int i = 0; i < samples.length; i++) {
            openExercise((String) samples[i][1]);
            shot("30-gif-" + samples[i][2]);
        }
        clickNav("الإعدادات");
        click("الستايل ١");
        clickInDialog(latestDialog(), "الستايل ٢");
        for (int i = 0; i < samples.length; i++) {
            clickNav("التمارين");
            openExercise((String) samples[i][1]);
            shot("40-code-" + samples[i][2]);
        }
    }

    @Test public void exerciseArtActuallyAnimates() throws Exception {
        launchCatalog();
        AnimatedArtView art = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("no art on the home screen", art);
        int firstFrame = art.currentFrameIndex();
        art.showNextFrame();
        assertTrue("the drawing did not advance a frame",
                art.currentFrameIndex() != firstFrame);
    }

    @Test public void everyScreenHasNoClippedTextOrOverflow() throws Exception {
        launchCatalog();
        assertNoTextOverflow("home");
        assertNoHorizontalOverflow("home");
        clickNav("التمارين");
        for (String tab : new String[]{"الإعدادات"}) {
            clickNav(tab);
            assertNoTextOverflow(tab);
            assertNoHorizontalOverflow(tab);
        }
        clickNav("التمارين");
        openTodaysSession();
        assertNoTextOverflow("workout");
        assertNoHorizontalOverflow("workout");
        shot("15-small-workout");
    }

    @Test public void everyControlOnEveryScreenIsWired() throws Exception {
        launchCatalog();
        assertAllControlsWired("home");
        click("البطن");
        assertAllControlsWired("group");
        click("المستقيمة");
        assertAllControlsWired("part");
        click("بلانك");
        assertAllControlsWired("workout");
        pressBack();
        clickNav("الإعدادات");
        assertAllControlsWired("settings");
        click("رسم الحركة");
        assertAllControlsWired("figure dialog", dialogRoot(latestDialog()));
        clickInDialog(latestDialog(), "الستايل ١");
        clickNav("التمارين");
        openTodaysSession();
        assertAllControlsWired("workout from the plan day");
    }

    private void assertAllControlsWired(String label) {
        assertAllControlsWired(label, screen());
    }

    private void assertAllControlsWired(String label, View root) {
        int controls = 0;
        for (View view : all(root)) {
            if (view instanceof EditText) continue;
            if (view.isClickable()) {
                controls++;
                assertTrue(label + ": a tappable " + view.getClass().getSimpleName()
                        + " has nothing wired to it", view.hasOnClickListeners());
            }
            if (view.hasOnClickListeners()) {
                assertTrue(label + ": a view reacts to taps but does not look tappable",
                        view.isClickable());
            }
        }
        assertTrue(label + ": no controls found at all", controls > 0);
    }

    // -------------------------------------------------------------- helpers

    /** Finishes every set of today's session. */
    private void finishTodaysWorkout() {
        openTodaysSession();
        for (int set = 0; set < 60; set++) {
            if (textView(screen(), "الصدر") != null) return;
            clickRing();
        }
        fail("the workout never ended");
    }

    /** Opens an exercise from the current screen, answering the chooser when one appears. */
    private void openRow(String label) {
        click(label);
        Dialog chooser = ShadowDialog.getLatestDialog();
        if (chooser != null && chooser.isShowing()) clickInDialog(chooser, label);
        layout();
    }

    /**
     * Draws a dialog's card on its own, at the width the dialog uses. The window itself
     * renders badly offscreen in this harness, so the card is measured and drawn directly.
     */
    private void shotDialog(Dialog dialog, String name) throws Exception {
        ViewGroup content = (ViewGroup) dialog.getWindow().getDecorView()
                .findViewById(android.R.id.content);
        View card = content.getChildAt(0);
        int cardWidth = Design.dp(activity, Dimens.DIALOG_WIDTH);
        card.measure(View.MeasureSpec.makeMeasureSpec(cardWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        card.layout(0, 0, card.getMeasuredWidth(), card.getMeasuredHeight());
        int margin = Design.dp(activity, 24);
        Bitmap bitmap = Bitmap.createBitmap(card.getMeasuredWidth() + 2 * margin,
                card.getMeasuredHeight() + 2 * margin, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Design.BACKGROUND);
        canvas.save();
        canvas.translate(margin, margin);
        card.draw(canvas);
        canvas.restore();
        SHOTS.mkdirs();
        FileOutputStream out = new FileOutputStream(new File(SHOTS, name + ".png"));
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
    }

    /** Prints every piece of text on a screen, in view order, for the audit. */
    private void dump(String label) {
        StringBuilder out = new StringBuilder("AUDIT " + label + " |");
        for (View view : all(screen())) {
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && text.length() > 0) out.append(" [").append(text).append("]");
            }
        }
        appendAudit(out.toString());
    }

    private void appendAudit(String line) {
        try {
            SHOTS.mkdirs();
            FileOutputStream out = new FileOutputStream(new File(SHOTS, "audit.txt"), true);
            out.write((line + "\n").getBytes("UTF-8"));
            out.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void dumpDialog(String label, Dialog dialog) {
        StringBuilder out = new StringBuilder("AUDIT " + label + " |");
        for (View view : all(dialogRoot(dialog))) {
            if (view instanceof TextView) {
                CharSequence text = ((TextView) view).getText();
                if (text != null && text.length() > 0) out.append(" [").append(text).append("]");
            }
        }
        appendAudit(out.toString());
    }

    private void pressBack() {
        activity.onBackPressed();
        layout();
    }

    /** Index into ArabicText.DAY_CODES for the days these tests open. */
    private static final int SATURDAY = 0;
    private static final int MONDAY = 2;
    private static final int THURSDAY = 4;

    /** Draws one plan day's home screen, whatever day it is today. */
    /** Home -> the group -> the part -> the exercise, the way he would get there. */
    private void openFromCatalog(String group, String part, String exercise) {
        click(group);
        click(part);
        click(exercise);
    }

    /**
     * Opens a plan day's session in the workout screen. Home no longer carries a
     * start link, so this is how a test drives a whole training day at once.
     */
    private void openSession(int dayIndex) {
        DataStore data = new DataStore(activity);
        Models.TrainingDay day = data.todayOrNextDay(dayIndex);
        assertNotNull("no training day to open", day);
        activity.openWorkout(WorkoutSession.of(day.items, 0,
                ArabicText.format(activity, R.string.library_title)));
        layout();
    }

    /** How many exercises today's (or the next) day holds. */
    private int dayCount() {
        DataStore data = new DataStore(activity);
        Models.TrainingDay day = data.todayOrNextDay(ArabicText.todayDayIndex());
        assertNotNull("no training day", day);
        return day.items.size();
    }

    /** «التمرين ١ من ٦» with the count the day actually has, so no test is day-bound. */
    private String counter(int position) {
        DataStore data = new DataStore(activity);
        Models.TrainingDay day = data.todayOrNextDay(ArabicText.todayDayIndex());
        assertNotNull("no training day to count", day);
        return ArabicText.format(activity, R.string.workout_counter,
                ArabicText.digits(position), ArabicText.digits(day.items.size()));
    }

    /** The session for today's day, or the next one when today is a rest day. */
    private void openTodaysSession() {
        openSession(ArabicText.todayDayIndex());
    }

    /** Opens an exercise from a day's list, tapping its row. */
    private void openExercise(String label) {
        clickNav("التمارين");
        DataStore data = new DataStore(activity);
        Models.Exercise target = null;
        for (Models.Exercise exercise : data.exercises()) {
            if (exercise.arabicName.equals(label)) target = exercise;
        }
        assertNotNull("no exercise called " + label, target);
        for (Models.Muscle muscle : data.muscles()) {
            for (Models.MusclePart part : muscle.parts) {
                if (part.exercises.contains(target)) {
                    openFromCatalog(muscle.arabicName, part.arabicName, label);
                    return;
                }
            }
        }
        fail("not filed in the tree: " + label);
    }

    /** Taps a bottom-bar tab, looking only inside the bar: a screen may carry the same word. */
    private void clickNav(String label) {
        clickIn(activity.findViewById(R.id.tab_bar), label);
    }

    // ---------------------------------------------------------------- plans

    /** Walks the three pickers: muscle, then part, then exercise. */
    private void addExercise(String group, String part, String exercise) {
        click("إضافة تمرين");
        clickInDialog(latestDialog(), group);
        clickInDialog(latestDialog(), part);
        clickInDialog(latestDialog(), exercise);
        layout();
    }

    /** Clicks a control inside the row that carries {@code rowText}. */
    private void clickInRow(String rowText, String control) {
        TextView label = textView(screen(), rowText);
        assertNotNull("no row saying " + rowText, label);
        View row = (View) label.getParent();
        clickIn(row, control);
    }

    private void pickWeekday(String name) {
        click("اليوم");
        clickInDialog(latestDialog(), name);
        layout();
    }

    private void pickTime(int hour, int minute) {
        click("الوقت");
        TimePickerDialog dialog = (TimePickerDialog) latestDialog();
        TimePicker picker = viewOfType(dialogRoot(dialog), TimePicker.class);
        assertNotNull("no time picker in the dialog", picker);
        picker.setHour(hour);
        picker.setMinute(minute);
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();
        layout();
    }

    /** plans.json as the app reads it, so a test can start from a plan already there. */
    private void writePlansFile(String plansJson) throws Exception {
        writeDataFile("plans.json", "{\"plans\": [" + plansJson + "]}");
    }

    private static String planJson(String id, String name, String weekday, int hour, int minute,
                                   String... ids) {
        StringBuilder exercises = new StringBuilder();
        for (String exerciseId : ids) {
            if (exercises.length() > 0) exercises.append(", ");
            exercises.append('"').append(exerciseId).append('"');
        }
        return "{\"id\": \"" + id + "\", \"name\": \"" + name + "\", \"weekday\": \"" + weekday
                + "\", \"hour\": " + hour + ", \"minute\": " + minute
                + ", \"exercises\": [" + exercises + "]}";
    }

    /** Today's weekday as the plan file writes it. */
    /** Every piece of text under a view, in one string, for reading a dialog whole. */
    private static String dumpText(View root) {
        StringBuilder all = new StringBuilder();
        for (View view : all(root)) {
            if (view instanceof TextView) {
                CharSequence content = ((TextView) view).getText();
                if (content != null) all.append(content).append('\n');
            }
        }
        return all.toString();
    }

    /** The solid colour of a view's background, or 0 when it has none. */
    private static int backgroundColor(View view) {
        assertNotNull("no view to read a colour from", view);
        android.graphics.drawable.Drawable background = view.getBackground();
        if (!(background instanceof android.graphics.drawable.GradientDrawable)) return 0;
        android.content.res.ColorStateList colour =
                ((android.graphics.drawable.GradientDrawable) background).getColor();
        return colour == null ? 0 : colour.getDefaultColor();
    }

    /** Writes a small picture where his gym code is kept, the way the picker would. */
    private void writeGymCodePicture() throws Exception {
        File images = new File(dataFolder(), "images");
        if (!images.isDirectory() && !images.mkdirs()) fail("could not make " + images);
        android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(40, 16,
                android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
        canvas.drawColor(android.graphics.Color.WHITE);
        java.io.FileOutputStream out = new java.io.FileOutputStream(
                new File(images, GymCode.FILE_NAME));
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
        out.close();
    }

    private static String todayCode() {
        return ArabicText.DAY_CODES[ArabicText.todayDayIndex()];
    }

    /**
     * A phone that seeded its data folder on an older catalogue: the copy has exercises
     * with no picture and the stored data version is behind. Opening the app must take
     * the bundled catalogue, keep the old one beside it, and give every exercise its
     * picture back — this is the path an upgrade takes.
     */
    @Test public void anOldCatalogueOnThePhoneIsRefreshedWithItsPictures() throws Exception {
        writeDataFile("exercises.json", "{\"version\": 2, \"exercises\": ["
                + "{\"id\": \"prone-y-raise\", \"name\": \"Prone Y raise\","
                + " \"ar\": \"بروني واي رايز\", \"img\": \"\", \"sets\": 3,"
                + " \"reps\": \"10-12\"}], \"muscles\": []}");
        writeDataFile("settings.json", "{\"dataVersion\": 3}");
        DataStore data = new DataStore(org.robolectric.RuntimeEnvironment.getApplication());
        Models.Exercise refreshed = data.exerciseById("prone-y-raise");
        assertNotNull("the exercise left the catalogue", refreshed);
        assertEquals("the picture was not taken from the bundled catalogue",
                "prone-y-raise.gif", refreshed.imageFile);
        Models.Exercise kept = data.exerciseById("lat-pulldown");
        assertEquals("the catalogue was not replaced by the bundled one",
                "lat-pulldown.gif", kept.imageFile);
        assertNotNull("the refreshed picture cannot be opened",
                data.openImage(data.exerciseById("lat-pulldown").imageFile));
        assertTrue("the old catalogue was not kept beside the new one",
                new File(dataFolder(), "exercises-old.json").isFile());
        assertEquals("the stored catalogue version was not moved forward",
                8, storedDataVersion());
    }

    /**
     * The audit: every exercise, every visual type, and whether a picture actually
     * resolves. Writes the whole table out, so what is empty is a list and not a guess.
     */
    @Test public void auditEveryExerciseInEveryVisualType() throws Exception {
        launch();
        DataStore data = new DataStore(activity);
        String[] modes = {Models.Settings.FIGURE_IMAGES, Models.Settings.FIGURE_CODE,
                Models.Settings.FIGURE_REPDB};
        StringBuilder out = new StringBuilder();
        int empty = 0;
        int total = 0;
        for (Models.Exercise exercise : data.exercises()) {
            out.append(exercise.id).append(" img=").append(exercise.imageFile).append('\n');
            for (String mode : modes) {
                data.settings().figureMode = mode;
                ExerciseFigure figure = Figures.forExercise(data, exercise,
                        Design.dp(activity, 120));
                boolean renders = figure != null;
                total++;
                if (!renders) empty++;
                out.append("   ").append(mode).append(renders ? "  OK" : "  EMPTY").append('\n');
            }
        }
        data.settings().figureMode = Models.Settings.FIGURE_IMAGES;
        out.append("total=").append(total).append(" empty=").append(empty).append('\n');
        java.io.FileOutputStream f = new java.io.FileOutputStream("/downloads/audit.txt");
        f.write(out.toString().getBytes("UTF-8"));
        f.close();
        System.out.println("AUDIT total=" + total + " empty=" + empty);
    }

    /**
     * The case that produced missing pictures on his phone: a catalogue written before an
     * exercise had a picture, with the newest version already recorded, so a version check
     * alone would never look at it again. The app must repair it anyway.
     */
    @Test public void aCatalogueWithoutPicturesIsRepairedEvenWhenItsVersionIsCurrent() throws Exception {
        writeDataFile("exercises.json", "{\"version\": 2, \"exercises\": ["
                + "{\"id\": \"prone-y-raise\", \"name\": \"Prone Y raise\","
                + " \"ar\": \"بروني واي رايز\", \"img\": \"\", \"sets\": 3,"
                + " \"reps\": \"10-12\"}], \"muscles\": []}");
        writeDataFile("settings.json", "{\"dataVersion\": 8}");
        DataStore data = new DataStore(org.robolectric.RuntimeEnvironment.getApplication());
        Models.Exercise repaired = data.exerciseById("prone-y-raise");
        assertNotNull("the exercise left the catalogue", repaired);
        assertEquals("the picture was not restored from the bundled catalogue",
                "prone-y-raise.gif", repaired.imageFile);
        assertEquals("the catalogue was not replaced by the bundled one", "lat-pulldown.gif",
                data.exerciseById("lat-pulldown").imageFile);
        assertNotNull("the restored picture cannot be opened",
                data.openImage("lat-pulldown.gif"));
    }

    /**
     * «الصوت»: a switch under الإشعارات that remembers what he chose, and the tone it
     * controls — a step higher per set, longer on the last one, silent when it is off.
     */
    @Test public void theSetRingHasAToneHeCanTurnOff() throws Exception {
        launch();
        clickNav("الإعدادات");
        assertNotNull("the sound row is missing", textView(screen(), "الصوت"));
        assertNotNull("the sound row has no line under it",
                textView(screen(), "نغمة مع كل مجموعة"));
        assertTrue("the sound does not start on", new DataStore(activity).settings().sound);
        click("الصوت");
        assertFalse("turning the row off did not reach the settings",
                new DataStore(activity).settings().sound);
        assertTrue("the choice was not written", readDataFile("settings.json")
                .contains("\"sound\": false"));
        click("الصوت");
        assertTrue("turning the row back on did not reach the settings",
                new DataStore(activity).settings().sound);
        shot("99b-settings-sound");

        // With the sound on, each set plays its own note and the last one is different.
        launchCatalog();
        openTodaysSession();
        int before = RingSound.playsForTest;
        clickRing();
        assertEquals("the first set made no tone", before + 1, RingSound.playsForTest);
        float first = RingSound.lastHzForTest;
        clickRing();
        assertTrue("the second set's tone is not higher than the first",
                RingSound.lastHzForTest > first);
        while (!ring().isAtAStep()) clickRing();
        assertTrue("the last set's tone is not the longer, higher one",
                RingSound.lastWasFinalForTest);

        // With the sound off, nothing is played.
        DataStore data = new DataStore(activity);
        data.settings().sound = false;
        data.saveSettings();
        int quiet = RingSound.playsForTest;
        clickRing();
        assertEquals("a tone played with the sound off", quiet, RingSound.playsForTest);
    }

    /**
     * The frame he cares about: his phone's own state — the newest catalogue version
     * already recorded, and a catalogue written before شفط البطن had a picture — then one
     * launch, then that exercise's page in «الصور». The picture has to be there.
     */
    @Test public void theStaleCatalogueIsRepairedOnLaunchAndThePictureShows() throws Exception {
        // The catalogue as 1.9.13 wrote it: every exercise, none of them naming a picture.
        String bundled = new String(readAllAssets("data/exercises.json"), "UTF-8");
        org.json.JSONObject root = new org.json.JSONObject(bundled);
        org.json.JSONArray exercises = root.getJSONArray("exercises");
        for (int i = 0; i < exercises.length(); i++) {
            exercises.getJSONObject(i).put("img", "");
        }
        writeDataFile("exercises.json", root.toString());
        writeDataFile("settings.json", "{\"dataVersion\": 8, \"figure\": \"images\"}");

        launch();
        openExercise("سحب أمامي عالي (لات)");
        assertNotNull("the exercise page did not open",
                textContains(screen(), "سحب أمامي عالي"));
        AnimatedArtView tile = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", tile);
        assertTrue("the picture is still missing after the repair", tile.hasFigure());
        assertFalse("the tile still carries the missing marker", tile.hasMarker());
        shot("A1-repaired-picture");

        // And the same exercise in the RepDB type: 1.9.24 drew its picture, so it is
        // no longer the empty one. Nothing in the map is left without art now.
        DataStore data = new DataStore(activity);
        data.settings().figureMode = Models.Settings.FIGURE_REPDB;
        data.saveSettings();
        launch();
        openExercise("شفط البطن");
        AnimatedArtView drawn = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", drawn);
        assertTrue("the RepDB type did not draw the picture 1.9.24 added",
                drawn.hasFigure());
        assertFalse("the tile still carries the missing marker", drawn.hasMarker());
        shot("A2-repdb-vacuum-drawn");
    }

    /** One bundled asset as bytes, for a test that has to rebuild a file from it. */
    private byte[] readAllAssets(String path) throws Exception {
        java.io.InputStream in = RuntimeEnvironment.getApplication().getAssets().open(path);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        int read;
        while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
        in.close();
        return out.toByteArray();
    }

    /**
     * The hole a count cannot see: the catalogue names all seventy pictures, but the
     * phone's copy of one of them is an empty file, which shadows the good one in the APK.
     * The app has to drop the broken file and show the bundled picture.
     */
    @Test public void anEmptyPictureInTheCopyFallsBackToTheBundledOne() throws Exception {
        // His state: the current catalogue, and a broken file sitting in the copy.
        java.io.File folder = new java.io.File(dataFolder(), "images");
        assertTrue("could not make the images folder", folder.isDirectory() || folder.mkdirs());
        java.io.File broken = new java.io.File(folder, "lat-pulldown.gif");
        new java.io.FileOutputStream(broken).close();
        assertTrue("the broken file is not empty", broken.isFile() && broken.length() == 0);
        writeDataFile("settings.json", "{\"dataVersion\": 8, \"figure\": \"images\"}");

        DataStore data = new DataStore(org.robolectric.RuntimeEnvironment.getApplication());
        assertTrue("the empty file was left in the copy to shadow the bundled picture",
                broken.isFile() && broken.length() > 0);
        assertNotNull("the picture cannot be read after the repair",
                data.openImage("lat-pulldown.gif"));
    }

    /**
     * The other half: a catalogue that names a picture nothing can supply — not the copy,
     * not the APK — is replaced by the bundled catalogue, whatever version it records.
     */
    @Test public void aCatalogueNamingADeadPictureIsReplaced() throws Exception {
        writeDataFile("exercises.json", "{\"version\": 3, \"exercises\": ["
                + "{\"id\": \"abdominal-vacuum\", \"name\": \"Vacuum\","
                + " \"ar\": \"شفط البطن\", \"img\": \"not-a-real-file.gif\","
                + " \"sets\": 2, \"reps\": \"30-40 ثانية\"}], \"muscles\": []}");
        writeDataFile("settings.json", "{\"dataVersion\": 8}");
        DataStore data = new DataStore(org.robolectric.RuntimeEnvironment.getApplication());
        Models.Exercise repaired = data.exerciseById("abdominal-vacuum");
        assertNotNull("the exercise left the catalogue", repaired);
        assertEquals("the dead picture name was kept", "", repaired.imageFile);
        assertEquals("the catalogue was not replaced by the bundled one", "lat-pulldown.gif",
                data.exerciseById("lat-pulldown").imageFile);
    }

    /**
     * His state, seeded as he has it: the current catalogue, the current dataVersion, and
     * the pictures added after 1.9.13 simply absent from the copy's images folder. One
     * launch has to put them back, and the exercise page has to draw the picture.
     */
    @Test public void picturesMissingFromTheCopyArePutBackOnLaunch() throws Exception {
        java.io.File folder = new java.io.File(dataFolder(), "images");
        assertTrue("could not make the images folder", folder.isDirectory() || folder.mkdirs());
        // The twenty-seven added after 1.9.13, absent from the copy.
        java.util.List<String> addedLater = new java.util.ArrayList<>();
        for (String name : new String[]{"lat-pulldown.gif", "plank.gif",
                "machine-chest-press.gif", "face-pull.gif"}) {
            java.io.File absent = new java.io.File(folder, name);
            assertFalse("the file is present before the test starts", absent.isFile());
            addedLater.add(name);
        }
        writeDataFile("settings.json", "{\"dataVersion\": 8, \"figure\": \"images\"}");

        DataStore data = new DataStore(org.robolectric.RuntimeEnvironment.getApplication());
        for (String name : addedLater) {
            java.io.File healed = new java.io.File(folder, name);
            assertTrue("the picture is still absent from the copy: " + name, healed.isFile());
            assertTrue("the picture was copied empty: " + name, healed.length() > 0);
        }
        assertNotNull("the healed picture cannot be read", data.openImage("lat-pulldown.gif"));

        // And through the screen he will look at.
        launch();
        openExercise("سحب أمامي عالي (لات)");
        AnimatedArtView tile = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", tile);
        assertTrue("the picture is still missing on the exercise page", tile.hasFigure());
        shot("A3-copy-healed");
    }

    /** Measures the ink every gif actually draws after the app's own decode and scale. */
    @Test public void everyGifDrawsInkAtTheSizeTheLibraryUses() throws Exception {
        launch();
        DataStore data = new DataStore(activity);
        StringBuilder out = new StringBuilder();
        int target = Design.dp(activity, Dimens.LIBRARY_TILE_SIZE);
        for (Models.Exercise exercise : data.exercises()) {
            if (exercise.imageFile.isEmpty()) continue;
            java.io.InputStream in = data.openImage(exercise.imageFile);
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) > 0) bytes.write(buffer, 0, read);
            in.close();
            GifAnimation animation = GifAnimation.decode(bytes.toByteArray());
            String line = exercise.id + " target=" + target;
            if (animation == null) {
                line += " DECODE-FAILED";
            } else {
                line += " frames=" + animation.frames.length;
                for (int f = 0; f < animation.frames.length; f++) {
                    android.graphics.Bitmap keyed =
                            GifExerciseFigure.keyOutBackground(animation.frames[f]);
                    android.graphics.Bitmap scaled =
                            GifExerciseFigure.scaleForLineArt(keyed, target);
                    int ink = 0;
                    for (int y = 0; y < scaled.getHeight(); y++) {
                        for (int x = 0; x < scaled.getWidth(); x++) {
                            if ((scaled.getPixel(x, y) >>> 24) > 40) ink++;
                        }
                    }
                    line += " ink" + f + "=" + ink;
                }
            }
            out.append(line).append('\n');
        }
        java.io.FileOutputStream f = new java.io.FileOutputStream("/downloads/ink.txt");
        f.write(out.toString().getBytes("UTF-8"));
        f.close();
    }

    /**
     * The twenty-seven the pack never had are out of «الصور» until a real picture exists:
     * their place is the honest empty tile, the same one RepDB shows. «بالكود» still draws
     * them, because that type never needed a file.
     */
    @Test public void anExerciseWithoutAPictureShowsTheEmptyTileInThePicturesType() throws Exception {
        launch();
        Models.Exercise vacuum = new DataStore(activity).exerciseById("abdominal-vacuum");
        assertNotNull("the exercise left the catalogue", vacuum);
        assertTrue("the catalogue still names a picture for it: " + vacuum.imageFile,
                vacuum.imageFile.isEmpty());

        openExercise("شفط البطن");
        AnimatedArtView tile = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", tile);
        assertFalse("«الصور» drew a picture for an exercise that has none", tile.hasFigure());
        assertTrue("the empty tile does not say why it is empty", tile.hasMarker());
        shot("B1-pictures-empty");

        // The same exercise in «بالكود» still draws.
        DataStore data = new DataStore(activity);
        data.settings().figureMode = Models.Settings.FIGURE_CODE;
        data.saveSettings();
        launch();
        openExercise("شفط البطن");
        AnimatedArtView drawn = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", drawn);
        assertTrue("«بالكود» stopped drawing the exercise", drawn.hasFigure());
        shot("B2-code-drawing");
    }

    /** A picture the app no longer uses is pruned from his copy; one it needs is copied in. */
    @Test public void theCopyIsPrunedAndFilledToMatchTheBundledCatalogue() throws Exception {
        java.io.File folder = new java.io.File(dataFolder(), "images");
        assertTrue("could not make the images folder", folder.isDirectory() || folder.mkdirs());
        java.io.File stale = new java.io.File(folder, "unused-old-picture.gif");
        writeBytes(stale, new byte[]{'G', 'I', 'F', '8', '9', 'a', 0, 0});
        java.io.File absent = new java.io.File(folder, "lat-pulldown.gif");
        assertFalse("the file is present before the test starts", absent.isFile());
        // His gym code is a picture the app wrote here and no catalogue names: it stays.
        java.io.File code = new java.io.File(folder, "gym-code.jpg");
        writeBytes(code, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0});
        // A picture he pointed at himself stays too.
        java.io.File hisOwn = new java.io.File(folder, "my-own-picture.gif");
        writeBytes(hisOwn, new byte[]{'G', 'I', 'F', '8', '9', 'a', 0, 0});
        writeDataFile("exercises.json", "{\"version\": 3, \"exercises\": ["
                + "{\"id\": \"plank\", \"name\": \"Plank\", \"ar\": \"بلانك\","
                + " \"img\": \"my-own-picture.gif\", \"sets\": 2, \"reps\": \"30-40 ثانية\"}],"
                + " \"muscles\": []}");
        writeDataFile("settings.json", "{\"dataVersion\": 8}");

        new DataStore(org.robolectric.RuntimeEnvironment.getApplication());
        assertFalse("the unused picture was left in the copy", stale.isFile());
        assertTrue("the picture the catalogue needs was not copied in", absent.isFile());
        assertTrue("his own picture was pruned", hisOwn.isFile());
        assertTrue("his gym code was pruned", code.isFile());
    }

    /** Writes a small file into the app's data folder. */
    private void writeBytes(java.io.File file, byte[] bytes) throws Exception {
        java.io.FileOutputStream out = new java.io.FileOutputStream(file);
        out.write(bytes);
        out.close();
    }

    /**
     * Upgrading from 1.9.17: the phone's copy predates the fifteen new pictures, and one
     * launch has to copy them in — no reinstall — while the twelve with no picture stay
     * on the honest empty tile.
     */
    @Test public void theFifteenNewPicturesReachTheCopyOnUpgrade() throws Exception {
        java.io.File folder = new java.io.File(dataFolder(), "images");
        assertTrue("could not make the images folder", folder.isDirectory() || folder.mkdirs());
        java.io.File newPicture = new java.io.File(folder, "barbell-curl.gif");
        assertFalse("the new picture is already in the copy", newPicture.isFile());
        writeDataFile("settings.json", "{\"dataVersion\": 8, \"figure\": \"images\"}");

        launch();
        assertTrue("the new picture was not copied into his copy", newPicture.isFile());
        assertTrue("the copied picture is empty", newPicture.length() > 0);
        openExercise("بايسبس بالبار");
        AnimatedArtView tile = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", tile);
        assertTrue("the new picture does not draw", tile.hasFigure());
        shot("C1-new-picture");

        // And one of the twelve that still has none.
        openExercise("شفط البطن");
        AnimatedArtView empty = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("the page has no picture tile", empty);
        assertFalse("«الستايل ١» drew a picture for an exercise that has none",
                empty.hasFigure());
        assertTrue("the empty tile does not say why it is empty", empty.hasMarker());
        shot("C2-still-empty");
    }

    @Test public void theAppOpensOnPlansAndThePageStartsEmpty() throws Exception {
        launch();
        assertNotNull("the app must open on خططي", textView(screen(), "خططي"));
        assertNotNull("the way to add a plan", floatingAdd());
        assertNotNull("the empty page says so", textContains(screen(), "لا توجد خطط بعد"));
        assertNull("there must be no plan rows yet", textView(screen(), "خطة ١"));
        assertAllControlsWired("plans");
        assertNoTextOverflow("plans");
        assertNoHorizontalOverflow("plans");
        shot("60-plans-empty");
    }

    /**
     * The way to add a plan floats over the list instead of sitting in the header: a
     * rounded square with a + in it, in the bottom corner this app's right-to-left
     * layout gives it, clear of the bottom bar, staying put while the list scrolls
     * under it, and never on top of the last card or of the sentence that says there
     * are no plans yet.
     */
    @Test public void theWayToAddAPlanFloatsOverTheListAndCoversNothing() throws Exception {
        launch();
        View button = floatingAdd();
        assertNotNull("خططي has no floating way to add a plan", button);
        assertTrue("the button cannot be pressed", button.isClickable());
        assertEquals("the button is not a square", button.getWidth(), button.getHeight());
        assertTrue("the button has no rounded surface of its own",
                button.getBackground() instanceof android.graphics.drawable.GradientDrawable);

        // The app is right to left, so the end of the line is the left of the screen.
        int[] at = new int[2];
        button.getLocationInWindow(at);
        assertTrue("the button is not in the bottom corner", at[0] + button.getWidth() <= width / 2);
        View bottomBar = activity.findViewById(R.id.tab_bar);
        assertNotNull("there is no bottom bar", bottomBar);
        int[] barAt = new int[2];
        bottomBar.getLocationInWindow(barAt);
        assertTrue("the button runs into the bottom bar",
                at[1] + button.getHeight() <= barAt[1]);

        assertFalse("the button sits on the sentence that says there are no plans",
                overlaps(button, textContains(screen(), "لا توجد خطط بعد")));
        shot("1.9.19-plans-empty-fab");

        clickFloatingAdd();
        assertNotNull("the button did not open the new-plan form",
                textView(screen(), "اسم الخطة"));

        // A list long enough to scroll: the button stays put and the last card can be
        // brought out from under it.
        StringBuilder plans = new StringBuilder();
        for (int i = 1; i <= 8; i++) {
            if (plans.length() > 0) plans.append(", ");
            plans.append(planJson("plan-" + i, "خطة " + i, todayCode(), 8 + i, 0,
                    "machine-chest-press", "plank"));
        }
        writePlansFile(plans.toString());
        launch();
        clickNav("خططي");
        TextView lastName = textView(screen(), "خطة 8");
        assertNotNull("the eighth plan is not in the list", lastName);
        View stillThere = floatingAdd();
        assertNotNull("the button left the page when the list got long", stillThere);
        shot("1.9.19-plans-list-fab");

        ScrollView scroller = viewOfType(screen(), ScrollView.class);
        assertNotNull("the list does not scroll", scroller);
        scroller.scrollTo(0, Math.max(0,
                scroller.getChildAt(0).getHeight() - scroller.getHeight()));
        ShadowLooper.idleMainLooper();
        layout();
        assertFalse("the button covers the last card at the end of the list",
                overlaps(stillThere, cardAround(lastName)));
        assertTrue("the button scrolled away with the list",
                stillThere.getTop() >= 0 && stillThere.getBottom() <= height);
        shot("1.9.19-plans-list-end");
    }

    /**
     * The search under the library's header: a name narrows the catalogue as he types,
     * an English name answers too, «ال» changes nothing, one filter narrows it further,
     * and clearing the field brings the muscle groups back.
     */
    @Test public void theExerciseListCanBeSearchedAndFiltered() throws Exception {
        launchCatalog();
        EditText field = viewOfType(screen(), EditText.class);
        assertNotNull("there is no search field", field);
        assertNotNull("the groups are not on the page", textView(screen(), "الصدر"));
        assertAllControlsWired("library");
        shot("1.9.19-search-empty");

        field.setText("بلانك");
        ShadowLooper.idleMainLooper();
        layout();
        assertNotNull("the search did not find the plank", textView(screen(), "بلانك"));
        assertNull("the muscle groups are still there while searching",
                textView(screen(), "الصدر"));
        shot("1.9.19-search-results");

        field.setText("press");
        ShadowLooper.idleMainLooper();
        layout();
        assertNull("an English name did not search at all", textView(screen(), "الصدر"));
        assertNotNull("an English name found nothing", textContains(screen(), "مجموعات"));

        field.setText("الصدر");
        ShadowLooper.idleMainLooper();
        layout();

        field.setText("");
        ShadowLooper.idleMainLooper();
        layout();
        assertNotNull("clearing the field did not bring the groups back",
                textView(screen(), "الصدر"));

        click("كابل");
        assertNull("the groups are still there with a filter on", textView(screen(), "الصدر"));
        assertNotNull("the filter found nothing at all", textContains(screen(), "مجموعات"));
        shot("1.9.19-search-filter");
    }

    /** The whole way in, on one page: name, exercises and their order, day and time. */
    @Test public void aPlanIsWrittenOnOnePageAndSurvivesARestart() throws Exception {
        launch();
        clickFloatingAdd();
        assertNotNull("the form did not open on the name", textView(screen(), "اسم الخطة"));
        assertNull("the form must not walk him to another step", textView(screen(), "متابعة"));
        assertAllControlsWired("plan form");
        click("حفظ الخطة");
        assertNotNull("an empty name must be refused",
                textView(screen(), "اكتب اسمًا للخطة أولًا"));
        EditText input = viewOfType(screen(), EditText.class);
        assertNotNull("no field for the name", input);
        input.setText("خطة ١");
        click("حفظ الخطة");
        assertNotNull("a plan with no exercises must be refused",
                textView(screen(), "أضف تمرينًا واحدًا على الأقل"));

        // the exercises come from the التمارين page itself, opened over the form
        click("إضافة تمرين");
        assertNotNull("the exercises page did not open over the form",
                textView(screen(), "الصدر"));
        assertNull("the old muscle chooser is still there", textView(screen(), "اختر عضلة"));
        View panel = activity.findViewById(R.id.exercise_panel);
        assertNotNull("the panel is not there", panel);
        assertTrue("the panel is not about three quarters of the screen: " + panel.getHeight()
                        + " of " + height,
                panel.getHeight() > height * 0.7 && panel.getHeight() < height * 0.8);
        int above = panel.getTop();
        int below = height - panel.getBottom();
        assertTrue("the panel is not centred: " + above + " above, " + below + " below",
                Math.abs(above - below) < height * 0.06);
        assertEquals("the panel does not use the day picker's side gap",
                Design.dp(activity, Dimens.DIALOG_WIDTH), panel.getWidth());
        shot("61-plan-picker");
        click("الصدر");
        click("الصدر الأوسط والسفلي");
        click("دفع الصدر على الجهاز");
        assertNotNull("the exercise was not added", textView(screen(), "دفع الصدر على الجهاز"));

        click("إضافة تمرين");
        click("البطن");
        click("المستقيمة");
        click("بلانك");
        assertNotNull("the second exercise is not listed", textView(screen(), "بلانك"));
        assertAllControlsWired("plan form with rows");
        shot("61-plan-exercises");

        dragRowBy("بلانك", -1);
        assertAbove("بلانك", "دفع الصدر على الجهاز");
        assertNotNull("the other row did not move down",
                textView(screen(), "دفع الصدر على الجهاز"));

        pickWeekday("الأحد");
        assertNotNull("the weekday is not shown", textContains(screen(), "الأحد"));
        pickTime(19, 30);
        assertNotNull("the time is not shown", textContains(screen(), "٧:٣٠ م"));
        assertNoTextOverflow("plan form");
        shot("62-plan-when");
        click("حفظ الخطة");

        assertNotNull("the plan is not on the page", textView(screen(), "خطة ١"));
        assertNull("the exact-alarm caveat is still rendered",
                textContains(screen(), "مش سامح بتنبيه دقيق"));
        String saved = readDataFile("plans.json");
        assertTrue("the plan was not written: " + saved, saved.contains("خطة ١"));
        assertTrue("the weekday was not written: " + saved, saved.contains("\"weekday\": \"sun\""));
        assertTrue("the time was not written: " + saved, saved.contains("\"hour\": 19"));
        assertTrue("the order was not kept: " + saved,
                saved.indexOf("plank") < saved.indexOf("machine-chest-press"));
        shot("63-plans-one");

        DataStore stored = new DataStore(activity);
        Models.Plan plan = stored.planById("plan-1");
        assertNotNull("the plan is not in the store", plan);
        ShadowAlarmManager alarms = Shadows.shadowOf(
                (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE));
        ShadowAlarmManager.ScheduledAlarm alarm = alarms.getNextScheduledAlarm();
        assertNotNull("no reminder was set for the plan", alarm);
        assertEquals("the reminder is not the lead time before the next Sunday",
                PlanTime.notifyAt(plan, System.currentTimeMillis(),
                        stored.settings().leadMinutes).getTimeInMillis(),
                alarm.triggerAtTime);

        ShadowActivity.PermissionsRequest asked = Shadows.shadowOf(activity).getLastRequestedPermission();
        assertNotNull("the notification permission was never asked for", asked);
        assertEquals("the wrong permission was asked for",
                android.Manifest.permission.POST_NOTIFICATIONS, asked.requestedPermissions[0]);

        launch();
        assertNotNull("the plan did not survive a restart", textView(screen(), "خطة ١"));
    }

    /** The ✕ in the plan page's own top bar leaves it for خططي and changes nothing. */
    @Test public void thePlanPageClosesBackToThePlansWithoutChangingThem() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        launch();
        click("خطة ١");
        assertNotNull("the plan's page did not open", viewDescribed("إغلاق"));
        String before = readDataFile("plans.json");
        clickDescribed("إغلاق");
        assertNotNull("✕ did not land on خططي", textView(screen(), "خططي"));
        assertNotNull("the plan left the list", textView(screen(), "خطة ١"));
        assertEquals("✕ changed the plan file", before, readDataFile("plans.json"));
    }

    @Test public void aPlanOpensItsOwnPageAndDeletesOnlyAfterAQuestion() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank", "leg-press"));
        launch();
        click("خطة ١");
        assertNotNull("the plan's page did not open", textView(screen(), "خطة ١"));
        assertNotNull("the exercises are not on it", textView(screen(), "١. بلانك"));
        assertNotNull("the reminder is not on it", textView(screen(), "التنبيه"));
        // The three actions sit in the page's own top bar now, shaped the way the
        // calendar's event page is: ✕, the pencil beside it, the red bin at the far end.
        assertNotNull("the close mark is missing", viewDescribed("إغلاق"));
        assertNotNull("the pencil is missing", viewDescribed("تعديل الخطة"));
        View bin = viewDescribed("حذف الخطة");
        assertNotNull("the red bin is missing", bin);
        View pencil = viewDescribed("تعديل الخطة");
        assertNotNull("the pencil is missing", pencil);
        View close = viewDescribed("إغلاق");
        assertNotNull("the close mark is missing", close);
        // Bare icons: the square is the touch target, not something drawn.
        assertNull("the close mark still has a box behind it", close.getBackground());
        assertNull("the pencil still has a box behind it", pencil.getBackground());
        assertNull("the bin still has a box behind it", bin.getBackground());
        assertEquals("the bin is not drawn in the app's own red", Design.DANGER,
                ((Buttons.DrawnIcon) bin).glyphColor());
        assertEquals("the pencil is not drawn in the page's ink", Design.TEXT_PRIMARY,
                ((Buttons.DrawnIcon) pencil).glyphColor());
        // ✕ alone at the right, the pencil beside the bin at the left.
        int[] closeAt = new int[2];
        int[] pencilAt = new int[2];
        int[] binAt = new int[2];
        close.getLocationInWindow(closeAt);
        pencil.getLocationInWindow(pencilAt);
        bin.getLocationInWindow(binAt);
        assertTrue("✕ is not to the right of the pencil", closeAt[0] > pencilAt[0]);
        assertTrue("the bin is not to the left of the pencil", binAt[0] < pencilAt[0]);
        assertTrue("the pencil is not beside the bin",
                pencilAt[0] - binAt[0] < 3 * bin.getWidth());
        assertNull("the edit button is still at the bottom",
                textView(screen(), "تعديل الخطة"));
        assertNull("the delete button is still at the bottom",
                textView(screen(), "حذف الخطة"));
        assertNotNull("ابدأ left the bottom of the page", textView(screen(), "ابدأ"));
        assertAllControlsWired("plan details");
        assertNoTextOverflow("plan details");
        shot("1.9.19-plan-top-bar");

        clickDescribed("حذف الخطة");
        assertNotNull("there was no question before deleting",
                textView(dialogRoot(latestDialog()), "تأكيد الحذف"));
        assertNull("the question still carries a second line",
                textContains(dialogRoot(latestDialog()), "ترجعها"));
        assertEquals("the حذف answer is not the delete red", Design.DANGER,
                backgroundColor(textView(dialogRoot(latestDialog()), "حذف")));
        assertNotEquals("إلغاء must not be red", Design.DANGER,
                backgroundColor(textView(dialogRoot(latestDialog()), "إلغاء")));
        shotDialog(latestDialog(), "69-plan-delete-confirm");
        clickInDialog(latestDialog(), "إلغاء");
        assertNotNull("إلغاء removed the plan anyway", viewDescribed("حذف الخطة"));

        clickDescribed("حذف الخطة");
        clickInDialog(latestDialog(), "حذف");
        assertNull("the plan is still on the page", textView(screen(), "خطة ١"));
        assertNotNull("the page is not the plans list", textView(screen(), "خططي"));
        assertFalse("the plan is still in the file", readDataFile("plans.json").contains("plank"));
    }

    /**
     * The plan form's exercise rows: arrows move a row, the red ✕ takes it out, and a
     * drag on the handle moves it as far as he takes it in one gesture.
     */
    @Test public void theExerciseRowsMoveByArrowByDeleteAndByDrag() throws Exception {
        launch();
        clickFloatingAdd();
        EditText input = viewOfType(screen(), EditText.class);
        assertNotNull("no field for the name", input);
        input.setText("خطة الترتيب");
        click("إضافة تمرين");
        click("البطن");
        click("المستقيمة");
        click("بلانك");
        click("إضافة تمرين");
        click("الأرجل");
        click("الفخذ الأمامي");
        click("تمديد الأرجل");
        assertNotNull("the second exercise is not listed", textView(screen(), "تمديد الأرجل"));

        // the arrows are gone: dragging is the way to reorder
        assertNull("the up arrow is still there", textView(screen(), "\u2191"));
        assertNull("the down arrow is still there", textView(screen(), "\u2193"));
        assertNotNull("the drag handle is missing", handleOfRow("بلانك"));

        // the drag is driven through the page's ScrollView, which is what stole the
        // gesture on his phone: the events go to the scroll container, not the handle
        dragRowBy("بلانك", 1);
        assertAbove("تمديد الأرجل", "بلانك");
        shot("79-plan-rows");

        // the red ✕ removes it
        clickInRow("بلانك", "\u2715");
        assertNull("the ✕ did not remove the row", textView(screen(), "بلانك"));
        assertNotNull("the other row is gone too", textView(screen(), "تمديد الأرجل"));
    }

    /**
     * Drags the row that carries {@code rowText} by {@code rows} rows, sending the
     * gesture through the page's ScrollView so the real interception path runs: a
     * handle that does not hold the gesture against the scroll container fails here.
     */
    private void dragRowBy(String rowText, int rows) {
        TextView handle = handleOfRow(rowText);
        assertNotNull("no drag handle on " + rowText, handle);
        ScrollView scroll = viewOfType(screen(), ScrollView.class);
        assertNotNull("the page has no scroll container", scroll);
        int[] handleAt = new int[2];
        handle.getLocationInWindow(handleAt);
        int[] scrollAt = new int[2];
        scroll.getLocationInWindow(scrollAt);
        float x = handleAt[0] - scrollAt[0] + handle.getWidth() / 2f;
        float y = handleAt[1] - scrollAt[1] + handle.getHeight() / 2f;
        int rowHeight = Design.dp(activity, Dimens.PLAN_EXERCISE_ROW_HEIGHT);
        long now = android.os.SystemClock.uptimeMillis();
        android.view.MotionEvent down = android.view.MotionEvent.obtain(now, now,
                android.view.MotionEvent.ACTION_DOWN, x, y, 0);
        android.view.MotionEvent move = android.view.MotionEvent.obtain(now, now + 40,
                android.view.MotionEvent.ACTION_MOVE, x, y + rows * rowHeight, 0);
        android.view.MotionEvent up = android.view.MotionEvent.obtain(now, now + 80,
                android.view.MotionEvent.ACTION_UP, x, y + rows * rowHeight, 0);
        scroll.dispatchTouchEvent(down);
        scroll.dispatchTouchEvent(move);
        scroll.dispatchTouchEvent(up);
        layout();
    }

    /** The ring fills to its new value instead of jumping there. */
    @Test public void theRingFillsToItsNewValue() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة واحدة", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "machine-chest-press"));
        launch();
        click("هيا نبدأ");
        SetRingView ring = ring();
        ring.showCount(2, 4, 1);
        assertEquals("the arc did not start from the count it was showing",
                1f, ring.shownForTest(), 0.05f);
        ShadowLooper.idleMainLooper(90, java.util.concurrent.TimeUnit.MILLISECONDS);
        shot("80-ring-filling");
        ShadowLooper.idleMainLooper(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals("the arc never reached the new count", 2f, ring.shownForTest(), 0.05f);
    }

    /**
     * Every exercise with a picture has a file for it, and no two share one — except the
     * one pair the dataset itself shares: its machine preacher curl is the same picture
     * the cable-curl entry already shows, which is how that exercise got a picture at all.
     */
    @Test public void everyPictureIsInTheBundleAndNoTwoExercisesShareOne() throws Exception {
        java.util.Set<String> slugs = new java.util.HashSet<>();
        java.util.List<String> duplicates = new java.util.ArrayList<>();
        // The one pair the dataset shares: its machine preacher curl is the same picture
        // the cable-curl entry already shows, and either of them may come first here.
        java.util.Set<String> sharedOnPurpose = new java.util.HashSet<>();
        sharedOnPurpose.add("machine-preacher-curl");
        sharedOnPurpose.add("machine-preacher-curl-alt-cablecurl");
        java.util.List<String> missing = new java.util.ArrayList<>();
        for (String exerciseId : RepDbFigure.IDS.keySet()) {
            String slug = RepDbFigure.IDS.get(exerciseId);
            boolean shared = "machine-preacher-curl".equals(slug)
                    && sharedOnPurpose.contains(exerciseId);
            if (!slugs.add(slug) && !shared) duplicates.add(exerciseId + " -> " + slug);
            boolean inBundle = false;
            for (String asset : RuntimeEnvironment.getApplication().getAssets().list("repdb")) {
                if (asset.equals(slug + ".webp")) inBundle = true;
            }
            if (!inBundle) missing.add(exerciseId + " -> " + slug);
        }
        assertTrue("a picture is mapped but not in the bundle: " + missing, missing.isEmpty());
        assertTrue("two exercises share one picture: " + duplicates, duplicates.isEmpty());
    }

    /** A range reads small to large on screen: the marks that hold its order are there. */
    @Test public void aRangeKeepsItsOrderOnScreen() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة نطاق", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "machine-chest-press"));
        launch();
        click("هيا نبدأ");
        assertEquals("the reps range is not written small to large",
                "١٠\u200E-\u200E١٢", ArabicText.digits("10-12"));
        assertEquals("a hold range is not written small to large",
                "٣٠\u200E-\u200E٤٠", ArabicText.digits("30-40"));
        assertEquals("a plain number lost its digits", "١٢", ArabicText.digits("12"));
        assertNotNull("the workout did not open", viewOfType(screen(), SetRingView.class));
        String shown = dumpText(screen());
        assertFalse("a rep range came back on the screen: " + shown,
                shown.contains("١٠‎-‎١٢"));
    }

    /** The corrected picture, and one of the exercises the dataset cannot show. */
    @Test public void theCorrectedPicturesAreOnTheirOwnScreens() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة صور", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE),
                "adductor-machine", "abdominal-vacuum"));
        launch();
        click("هيا نبدأ");
        assertNotNull("the first exercise did not open",
                textContains(screen(), "جهاز ضم الفخذ"));
        assertTrue("the adductor machine has no picture", RepDbFigure.has("adductor-machine"));
        shot("82-picture-adductor");
        for (int step = 0; step < 12 && !ring().isAtAStep(); step++) {
            clickRing();
        }
        ShadowLooper.idleMainLooper(SetRingView.STEP_BEAT_MS + 200,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        layout();
        assertNotNull("the workout did not move on to the vacuum",
                textContains(screen(), "شفط البطن"));
        assertTrue("the vacuum lost the picture drawn for it",
                RepDbFigure.has("abdominal-vacuum"));
        shot("83-picture-vacuum");
    }

    /** Settings scrolled to the end shows «عن التطبيق», and About carries the credit. */
    @Test public void settingsEndsWithAboutAndAboutCarriesTheCredit() throws Exception {
        launch();
        clickNav("الإعدادات");
        ScrollView scroller = viewOfType(screen(), ScrollView.class);
        assertNotNull("the settings page has no scroller", scroller);
        View body = scroller.getChildAt(0);
        scroller.scrollTo(0, body.getHeight());
        layout();
        assertNotNull("«عن التطبيق» is not at the end of Settings",
                textView(screen(), "عن التطبيق"));
        shot("84-settings-bottom");
        click("عن التطبيق");
        String box = dumpText(dialogRoot(latestDialog()));
        assertTrue("the RepDB credit is gone from About: " + box,
                box.contains("RepDB"));
        assertTrue("the credit does not link to repdb.co: " + box,
                box.contains("repdb.co"));
        // The gif pack's licence, with the work, the author, the source and the licence.
        assertTrue("the picture credit is missing from About: " + box,
                box.contains("Bryl Lim"));
        assertTrue("the credit does not name the library: " + box,
                box.contains("bryllim/workout-guide"));
        assertTrue("the credit does not name Everkinetic: " + box,
                box.contains("everkinetic/data"));
        assertTrue("the credit does not name the licence: " + box,
                box.contains("CC BY-SA 4.0")
                        && box.contains("creativecommons.org/licenses/by-sa/4.0"));
        shotDialog(latestDialog(), "D1-about-credit");
    }

    /** The exercise page follows the chosen visual type, so a picture is a picture. */
    @Test public void theExercisePageFollowsTheChosenVisualType() throws Exception {
        Calendar now = Calendar.getInstance();
        writeDataFile("settings.json", "{\"figure\": \"images\"}");
        writePlansFile(planJson("plan-1", "خطة صور", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE),
                "adductor-machine", "abdominal-vacuum"));
        launch();
        click("هيا نبدأ");
        assertNotNull("the adductor exercise did not open",
                textContains(screen(), "جهاز ضم الفخذ"));
        shot("86-adductor-images-mode");
        DataStore data = new DataStore(activity);
        assertEquals("the page did not keep the chosen visual type",
                Models.Settings.FIGURE_IMAGES, data.settings().figureMode);
        assertNotNull("picture mode drew nothing for an exercise that has a picture",
                Figures.forExercise(data, data.exerciseById("adductor-machine"), 300));
        // the twenty-seven the pack never had show the empty tile in this type
        assertNull("picture mode drew something for an exercise that has no picture",
                Figures.forExercise(data, data.exerciseById("abdominal-vacuum"), 300));
        for (int step = 0; step < 12 && !ring().isAtAStep(); step++) {
            clickRing();
        }
        ShadowLooper.idleMainLooper(SetRingView.STEP_BEAT_MS + 200,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        layout();
        assertNotNull("the workout did not move on", textContains(screen(), "شفط البطن"));
        shot("87-blank-images-mode");
    }

    /** The remapped RepDB picture, and one of the eight drawn for the app, in style 3. */
    @Test public void theRepDbPicturesAreTheCorrectedOnes() throws Exception {
        Calendar now = Calendar.getInstance();
        writeDataFile("settings.json", "{\"figure\": \"repdb\"}");
        writePlansFile(planJson("plan-1", "خطة صور", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE),
                "adductor-machine", "abdominal-vacuum"));
        launch();
        click("هيا نبدأ");
        assertNotNull("the adductor exercise did not open",
                textContains(screen(), "جهاز ضم الفخذ"));
        DataStore data = new DataStore(activity);
        assertEquals("the page did not keep the chosen visual type",
                Models.Settings.FIGURE_REPDB, data.settings().figureMode);
        assertEquals("the adductor machine is not on the adduction picture",
                "hip-adduction", RepDbFigure.IDS.get("adductor-machine"));
        assertNotNull("the adductor machine drew no RepDB picture",
                Figures.forExercise(data, data.exerciseById("adductor-machine"), 300));
        shot("89-adductor-repdb-mode");
        for (int step = 0; step < 12 && !ring().isAtAStep(); step++) {
            clickRing();
        }
        ShadowLooper.idleMainLooper(SetRingView.STEP_BEAT_MS + 200,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        layout();
        assertNotNull("the workout did not move on", textContains(screen(), "شفط البطن"));
        assertTrue("the drawn picture for the vacuum is not in the map",
                RepDbFigure.has("abdominal-vacuum"));
        assertNotNull("the vacuum drew no picture in style 3",
                Figures.forExercise(data, data.exerciseById("abdominal-vacuum"), 300));
        shot("90-vacuum-repdb-mode");
    }

    /** Every exercise names a picture, and that picture is really in the app. */
    @Test public void everyExerciseNamesAPictureThatExists() throws Exception {
        launch();
        DataStore data = new DataStore(activity);
        java.util.List<String> withoutImage = new java.util.ArrayList<>();
        java.util.List<String> missingFile = new java.util.ArrayList<>();
        java.util.List<String> notThreeFrames = new java.util.ArrayList<>();
        for (Models.Exercise exercise : data.exercises()) {
            if (exercise.imageFile == null || exercise.imageFile.isEmpty()) {
                withoutImage.add(exercise.id);
                continue;
            }
            java.io.InputStream in = null;
            try {
                in = RuntimeEnvironment.getApplication().getAssets()
                        .open("data/images/" + exercise.imageFile);
            } catch (java.io.IOException e) {
                missingFile.add(exercise.id + " -> " + exercise.imageFile);
                continue;
            } finally {
                if (in != null) in.close();
            }
            java.io.InputStream whole = RuntimeEnvironment.getApplication().getAssets()
                    .open("data/images/" + exercise.imageFile);
            byte[] head = new byte[6];
            int read = whole.read(head);
            whole.close();
            String magic = new String(head, 0, Math.max(0, read), "US-ASCII");
            if (!magic.startsWith("GIF8")) notThreeFrames.add(exercise.id + " is not a gif");
        }
        // The twelve the pack never had name no picture at all, and say so.
        java.util.List<String> knownWithout = new java.util.ArrayList<>();
        for (String id : new String[]{"full-can-raise", "cable-external-rotation",
                "cable-internal-rotation", "dumbbell-pronation", "dumbbell-supination",
                "single-leg-press", "reverse-calf-raise", "cable-hip-external-rotation",
                "cable-seated-twist", "abdominal-vacuum", "machine-neck-flexion",
                "machine-neck-extension"}) {
            knownWithout.add(id);
        }
        assertEquals("the exercises without a picture changed: " + withoutImage,
                knownWithout.size(), withoutImage.size());
        assertTrue("an exercise without a picture is not one of the known ones: " + withoutImage,
                knownWithout.containsAll(withoutImage));
        assertTrue("an exercise names a picture that is not in the app: " + missingFile,
                missingFile.isEmpty());
        assertTrue("a picture is not a three-frame movement: " + notThreeFrames,
                notThreeFrames.isEmpty());
    }

    /** How many texts the update row carries: one, because nothing is written beside it. */
    /** Texts in the update row other than its title and the line under the title. */
    private int updateRowTexts() {
        TextView label = textView(screen(), "تحديث التطبيق");
        assertNotNull("the update row is missing", label);
        String note = activity.getString(R.string.settings_note_update);
        int count = 0;
        for (View view : all((View) label.getParent())) {
            if (!(view instanceof TextView)) continue;
            String text = ((TextView) view).getText().toString();
            if (text.length() > 0 && !text.equals(note)) count++;
        }
        return count;
    }

    /** Presses the update row and waits for the check it starts. */
    private void pressUpdate() {
        Flash.resetForTest();
        click("تحديث التطبيق");
        // The check runs off the main thread and answers back on it: give it the moment
        // it needs, idling the main looper so the answer lands.
        for (int wait = 0; wait < 120; wait++) {
            ShadowLooper.idleMainLooper();
            try {
                Thread.sleep(5);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            if (UpdateState.status() != UpdateState.CHECKING) break;
        }
        for (int wait = 0; wait < 20; wait++) {
            ShadowLooper.idleMainLooper();
            try {
                Thread.sleep(5);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        layout();
    }

    /** What the app's short message was last asked to say. */
    private String flashText() {
        return Flash.lastMessageForTest;
    }

    /** The bottom bar, or null when the screen has hidden it. */
    private View tabBar() {
        View bar = activity.findViewById(R.id.tab_bar);
        if (bar == null) return null;
        View parent = (View) bar.getParent();
        return parent == null || parent.getVisibility() != View.VISIBLE ? null : parent;
    }

    /** The set ring on the exercise page. */
    private SetRingView ring() {
        SetRingView ring = viewOfType(screen(), SetRingView.class);
        assertNotNull("the exercise page has no set ring", ring);
        return ring;
    }

    /** Taps the ring: one set, or the step it offers once the sets are all in. */
    private void clickRing() {
        ring().performClick();
        layout();
    }

    /** The two named rows sit in this order down the page. */
    private void assertAbove(String upper, String lower) {
        TextView up = textView(screen(), upper);
        TextView down = textView(screen(), lower);
        assertNotNull("no row saying " + upper, up);
        assertNotNull("no row saying " + lower, down);
        assertTrue(upper + " should sit above " + lower,
                ((View) up.getParent()).getTop() < ((View) down.getParent()).getTop());
    }

    /** The drag handle of the row that carries {@code rowText}. */
    private TextView handleOfRow(String rowText) {
        TextView label = textView(screen(), rowText);
        assertNotNull("no row saying " + rowText, label);
        return viewWithDescription((View) label.getParent(), "اسحب لتغيير الترتيب");
    }

    /** The first view under {@code root} whose content description is {@code description}. */
    private static TextView viewWithDescription(View root, String description) {
        for (View view : all(root)) {
            if (view instanceof TextView && view.getContentDescription() != null
                    && description.contentEquals(view.getContentDescription())) {
                return (TextView) view;
            }
        }
        return null;
    }

    /** The system back gesture and the panel's رجوع walk out the same way, one level at a time. */
    @Test public void theBackGestureWalksOutOfThePanelOneLevelAtATime() throws Exception {
        launch();
        clickFloatingAdd();
        click("إضافة تمرين");
        assertNotNull("the panel did not open", activity.findViewById(R.id.exercise_panel));

        click("الأرجل");
        assertNotNull("the group did not open inside the panel",
                textView(screen(), "الفخذ الأمامي"));
        click("رجوع");
        assertNotNull("the panel's own رجوع closed the panel instead of popping a level",
                activity.findViewById(R.id.exercise_panel));
        assertNotNull("رجوع did not land on the muscle rows", textView(screen(), "الصدر"));

        click("الأرجل");
        pressBack();
        assertNotNull("the back gesture closed the panel instead of popping a level",
                activity.findViewById(R.id.exercise_panel));
        assertNotNull("the gesture did not land where رجوع lands", textView(screen(), "الصدر"));

        pressBack();
        assertNull("the gesture did not close the panel at its root",
                activity.findViewById(R.id.exercise_panel));
        assertNotNull("the form is not behind the panel", textView(screen(), "اسم الخطة"));
    }

    /** Coming back from the phone's settings must redraw the plan page, not keep the old line. */
    @Test public void thePlanPageReadsThePermissionAgainWhenItComesBack() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        launch();
        click("خطة ١");
        assertNotNull("the page does not say the reminder is off",
                textContains(screen(), "لن يتم تنبيهك"));

        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        controller.pause().resume();
        ShadowLooper.idleMainLooper();
        layout();
        assertNull("the page kept the old line after the permission changed",
                textContains(screen(), "لن يتم تنبيهك"));
        assertNotNull("the reminder line did not come back",
                textContains(screen(), "قبل الموعد"));
        assertNotNull("the page was lost on resume", viewDescribed("حذف الخطة"));
    }

    @Test public void aPlanIsEditedFromItsOwnPage() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        launch();
        click("خطة ١");
        clickDescribed("تعديل الخطة");
        assertNotNull("the form did not open on the name", textView(screen(), "اسم الخطة"));
        EditText input = viewOfType(screen(), EditText.class);
        assertNotNull("no field for the name", input);
        assertEquals("the plan's name did not come back", "خطة ١", input.getText().toString());
        assertNotNull("the stored exercise is not in the list", textView(screen(), "بلانك"));
        input.setText("خطة الصبح");
        click("حفظ الخطة");
        assertNotNull("the edited name is not on the page", textView(screen(), "خطة الصبح"));
        assertTrue("the edit was not written", readDataFile("plans.json").contains("خطة الصبح"));
    }

    @Test public void theAccountScreenTurnsNotificationsOnAndMovesThePlansFile() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        launch();
        clickNav("الإعدادات");
        assertNotNull("there is no notifications row", textView(screen(), "الإشعارات"));
        assertNotNull("the state is not shown", textContains(screen(), "مغلقة"));
        click("الإشعارات");
        ShadowActivity.PermissionsRequest asked = Shadows.shadowOf(activity).getLastRequestedPermission();
        assertNotNull("turning notifications on must ask Android", asked);
        assertEquals("the wrong permission was asked for",
                android.Manifest.permission.POST_NOTIFICATIONS, asked.requestedPermissions[0]);

        // Once Android stops letting the app ask, the row is the way to the phone's page.
        Notifications.rememberAsked(activity);
        clickNav("الإعدادات");
        assertNotNull("the row does not say only the phone can fix it",
                textContains(screen(), "مغلقة من إعدادات الهاتف"));
        shot("1.9.19-settings-notifications-off");
        click("الإشعارات");
        android.content.Intent settingsIntent = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("tapping a blocked reminder must open the phone's page", settingsIntent);
        assertEquals("android.settings.APP_NOTIFICATION_SETTINGS", settingsIntent.getAction());

        // While they work there is nothing to say, so the row goes away and the two
        // controls that only make sense with them stay where they are.
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        clickNav("الإعدادات");
        assertNull("the notifications row is still there while they work",
                textView(screen(), "الإشعارات"));
        assertNull("a row that only says they are fine is not wanted",
                textView(screen(), "مفعّلة"));
        assertNotNull("the sound row went with it", textView(screen(), "الصوت"));
        assertNotNull("the lead row went with it",
                textView(screen(), "وقت التنبيه"));
        assertAllControlsWired("settings");
        shot("1.9.19-settings-notifications-on");

        click("كود الجيم");
        android.content.Intent codePicker = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("the code row opened nothing", codePicker);
        assertTrue("the code picker is a folder browser, not the photo picker: "
                        + codePicker.getAction(),
                android.provider.MediaStore.ACTION_PICK_IMAGES.equals(codePicker.getAction())
                        || android.content.Intent.ACTION_PICK.equals(codePicker.getAction()));
        assertEquals("the code picker is not limited to pictures", "image/*",
                codePicker.getType());

        click("تصدير الخطط");
        android.content.Intent export = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("export did not open a file picker", export);
        assertEquals(android.content.Intent.ACTION_CREATE_DOCUMENT, export.getAction());
        assertEquals("application/json", export.getType());
        assertEquals("tamrin-plans.json", export.getStringExtra(android.content.Intent.EXTRA_TITLE));

        click("استيراد الخطط");
        android.content.Intent importIntent = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("import did not open a file picker", importIntent);
        assertEquals(android.content.Intent.ACTION_OPEN_DOCUMENT, importIntent.getAction());
    }

    /** الإعدادات chooses how long before the plan the reminder comes, and the plan reads it back. */
    @Test public void theReminderLeadIsHisChoice() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        launch();
        clickNav("الإعدادات");
        assertNotNull("there is no lead row", textView(screen(), "وقت التنبيه"));
        assertNotNull("the lead is not shown",
                textContains(screen(), "قبل الموعد بـ " + ArabicText.digits(15) + " دقيقة"));
        click("وقت التنبيه");
        clickInDialog(latestDialog(), "قبل الموعد بـ " + ArabicText.digits(30) + " دقيقة");
        assertTrue("the lead was not saved: " + readDataFile("settings.json"),
                readDataFile("settings.json").contains("\"lead\": 30"));

        clickNav("خططي");
        click("خطة ١");
        assertNotNull("the plan page does not read the lead back",
                textContains(screen(), "قبل الموعد بـ " + ArabicText.digits(30) + " دقيقة"));
        DataStore stored = new DataStore(activity);
        ShadowAlarmManager alarms = Shadows.shadowOf(
                (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE));
        ShadowAlarmManager.ScheduledAlarm alarm = alarms.getNextScheduledAlarm();
        assertNotNull("the reminder was not re-set for the new lead", alarm);
        assertEquals("the alarm still uses the old lead",
                PlanTime.notifyAt(stored.planById("plan-1"), System.currentTimeMillis(), 30)
                        .getTimeInMillis(), alarm.triggerAtTime);
    }

    /** ابدأ on the plan page runs it now; لاحقًا closes this week's prompt for good. */
    @Test public void aPlanCanBeStartedOnDemandAndAfterwardsItStaysQuiet() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "plank"));
        launch();
        assertNotNull("the start screen did not open at the plan's time",
                textView(screen(), "بسم الله"));
        click("لاحقًا");
        assertNotNull("لاحقًا did not go back to the plans", textView(screen(), "خططي"));
        assertTrue("the dismissal was not written",
                readDataFile("plans.json").contains("dismissedOn"));

        launch();
        assertNull("the start screen came back after لاحقًا", textView(screen(), "بسم الله"));
        assertNotNull("the app is not on the plans page", textView(screen(), "خططي"));

        click("خطة النهارده");
        click("ابدأ");
        assertNotNull("ابدأ did not show the start screen", textView(screen(), "بسم الله"));
        click("هيا نبدأ");
        assertNotNull("يلا did not start the workout", textContains(screen(), "التمرين ١ من ١"));
    }

    /** The comparison itself: newer offers, equal and older and unreadable never do. */
    @Test public void anUpdateIsOfferedOnlyWhenTheReleaseIsStrictlyNewer() throws Exception {
        assertTrue("a newer tag was not taken as newer",
                UpdateChecker.isNewer("v1.9.4", "1.9.3", 12));
        assertTrue("a newer major was not taken as newer",
                UpdateChecker.isNewer("2.0.0", "1.9.9", 10909));
        assertFalse("an equal tag offered an update",
                UpdateChecker.isNewer("v1.9.3", "1.9.3", 12));
        assertFalse("an older tag offered an update",
                UpdateChecker.isNewer("v1.8.0", "1.9.3", 12));
        assertFalse("a tag that is not a version offered an update",
                UpdateChecker.isNewer("nightly", "1.9.3", 12));
        assertFalse("an empty tag offered an update",
                UpdateChecker.isNewer("", "1.9.3", 12));
        assertFalse("a two-part tag below the build offered an update",
                UpdateChecker.isNewer("v1.2", "1.9.3", 12));
        // the version code decides too: the same name with a lower code is not newer
        assertFalse("a lower version code was taken as newer",
                UpdateChecker.isNewer("v1.9.3", "1.9.3", 999999));
        assertEquals("the code a version implies", 10904, UpdateChecker.code(new int[]{1, 9, 4}));
    }

    /** A newer release reaches the row and the box, with its notes, and offers the download. */
    @Test public void aNewerReleaseShowsInTheRowAndTheUpdateBox() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() {
                return "{\"tag_name\": \"v99.0.0\", \"body\": \"أسرع في الفتح، وأيقونة جديدة\","
                        + " \"html_url\": \"https://example.test/releases/v99.0.0\","
                        + " \"assets\": [{\"name\": \"tamrin.apk\","
                        + " \"browser_download_url\": \"https://example.test/tamrin.apk\"}]}";
            }
        };
        DataStore data = new DataStore(activity);
        assertEquals("the check did not end with an update on offer", UpdateState.AVAILABLE,
                UpdateChecker.checkNow(activity, data));
        assertEquals("the version on offer is not the release's", "99.0.0", UpdateState.version());

        clickNav("الإعدادات");
        assertNotNull("the update row is missing", textView(screen(), "تحديث التطبيق"));
        assertEquals("the update row says something beside it", 1, updateRowTexts());
        shot("73-settings-update-row");

        pressUpdate();
        String box = dumpText(dialogRoot(latestDialog()));
        assertTrue("the box does not say there is a new update: " + box,
                box.contains("يتوفر تحديث جديد"));
        assertTrue("the box has no تحديث button: " + box, box.contains("تحديث"));
        assertTrue("the box has no لاحقًا: " + box, box.contains("لاحقًا"));
        assertFalse("the box shows the release notes: " + box, box.contains("أسرع في الفتح"));
        assertFalse("the box names a version: " + box, box.contains("٩٩.٠.٠"));
        assertFalse("the box still has the mode row: " + box, box.contains("طريقة التحديث"));
        assertFalse("the box still has a حسنًا button: " + box, box.contains("حسنًا"));
        shotDialog(latestDialog(), "73-update-available");

        // لاحقًا closes it and does nothing else
        String before = readDataFile("settings.json");
        clickInDialog(latestDialog(), "لاحقًا");
        assertEquals("لاحقًا changed the settings", before, readDataFile("settings.json"));
    }

    /** An equal release is up to date; the box says so and offers no download. */
    @Test public void theSameVersionReadsAsUpToDate() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        final String installed = AppVersion.name(activity);
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() {
                return "{\"tag_name\": \"v" + installed + "\", \"body\": \"\", \"assets\": []}";
            }
        };
        assertEquals(UpdateState.UP_TO_DATE,
                UpdateChecker.checkNow(activity, new DataStore(activity)));
        clickNav("الإعدادات");
        assertEquals("the update row says something beside it", 1, updateRowTexts());
        pressUpdate();
        assertNull("a dialog opened for an up-to-date app", ShadowDialog.getLatestDialog());
        assertTrue("the short message does not say it is the newest: " + flashText(),
                flashText().contains("أنت على آخر تحديث"));
    }

    /** Offline, or a tag we cannot read, is «could not check», never «you are up to date». */
    @Test public void aFailedCheckNeverClaimsTheBuildIsCurrent() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        assertEquals("an offline check did not end as a failure", UpdateState.FAILED,
                UpdateChecker.checkNow(activity, new DataStore(activity)));
        clickNav("الإعدادات");
        pressUpdate();
        assertTrue("the short message does not say the check failed: " + flashText(),
                flashText().contains("تعذر التحقق"));
        assertFalse("a failed check claimed the build is current",
                flashText().contains("آخر تحديث"));
        shot("73-update-failed");

        // a tag that is not a version cannot be judged, so it is not an update either
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() {
                return "{\"tag_name\": \"nightly\", \"body\": \"x\", \"assets\": []}";
            }
        };
        assertEquals("an unreadable tag was treated as a real answer", UpdateState.FAILED,
                UpdateChecker.checkNow(activity, new DataStore(activity)));
    }

    /** A refused reply names its status code, so he can see a 403 from a rate limit. */
    @Test public void aRefusedReplyNamesItsStatusCode() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new UpdateChecker.CheckFailed(UpdateState.REASON_HTTP, "403");
            }
        };
        assertEquals("a 403 did not end as a failure", UpdateState.FAILED,
                UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("the reason is not the status code", UpdateState.REASON_HTTP,
                UpdateState.reason());
        clickNav("الإعدادات");
        pressUpdate();
        assertNull("a dialog opened for a failed check", ShadowDialog.getLatestDialog());
        assertTrue("the short message does not name the status code: " + flashText(),
                flashText().contains("٤٠٣"));
        shot("74-update-403");
    }

    /** A server that never answers says so, instead of a shrug. */
    @Test public void aTimeoutIsNamedAsATimeout() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new java.net.SocketTimeoutException("slow");
            }
        };
        assertEquals(UpdateState.FAILED, UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("a timeout was not read as a timeout", UpdateState.REASON_TIMEOUT,
                UpdateState.reason());
        clickNav("الإعدادات");
        pressUpdate();
        assertTrue("the short message does not say the server was slow: " + flashText(),
                flashText().contains("تأخر الخادم في الاستجابة"));
    }

    /**
     * The system's own idea of connectivity is never the gate: the request is made
     * even when Android reports no active network, and only what happened is shown.
     */
    @Test public void theCheckAlwaysMakesTheRequestAndNeverBlamersThePhonesNetwork() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        final int[] calls = {0};
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                calls[0]++;
                throw new java.net.UnknownHostException("api.github.com");
            }
        };
        Shadows.shadowOf((android.net.ConnectivityManager) RuntimeEnvironment.getApplication()
                .getSystemService(Context.CONNECTIVITY_SERVICE)).setActiveNetworkInfo(null);
        assertEquals(UpdateState.FAILED, UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("the system's no-network state was used as a gate", 2, calls[0]);
        clickNav("الإعدادات");
        pressUpdate();
        assertTrue("the short message does not name the real failure: " + flashText(),
                flashText().contains("لا يوجد اتصال بالإنترنت"));
        assertFalse("a phone with no network was blamed on the app",
                flashText().contains("غير مسموح"));
    }

    /**
     * A phone that blocks this app's network is its own case: the network is up, the
     * request fails at the name, and the row names the block and offers the screen.
     */
    @Test public void aBlockedAppIsNamedAsBlockedAndOffersTheScreen() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new java.net.UnknownHostException("api.github.com");
            }
        };
        assertEquals(UpdateState.FAILED, UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("a blocked app was not read as blocked",
                UpdateState.REASON_BLOCKED, UpdateState.reason());
        clickNav("الإعدادات");
        pressUpdate();
        String box = dumpText(dialogRoot(latestDialog()));
        assertTrue("the box does not say the app is blocked: " + box,
                box.contains("غير مسموح له باستخدام الإنترنت"));
        assertFalse("the box blames the phone for having no network: " + box,
                box.contains("لا يوجد نت"));
        assertTrue("the box does not offer the network screen: " + box,
                box.contains("افتح إعدادات الشبكة"));
        shotDialog(latestDialog(), "77-update-blocked");
        clickInDialog(latestDialog(), "افتح إعدادات الشبكة");
        android.content.Intent opened = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("the network button opened nothing", opened);
        assertTrue("the network button does not go to this app's settings: " + opened,
                opened.getData() != null
                        && opened.getData().toString().contains(activity.getPackageName()));

        // a refused connection on a working network is the same block
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new java.net.ConnectException("refused");
            }
        };
        assertEquals(UpdateState.FAILED, UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("a refused connection on a working network was not read as blocked",
                UpdateState.REASON_BLOCKED, UpdateState.reason());
    }

    /** With no network at all the row says offline, and never blames the app. */
    @Test public void aPhoneWithNoNetworkAtAllStillSaysOffline() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new java.net.UnknownHostException("api.github.com");
            }
        };
        Shadows.shadowOf((android.net.ConnectivityManager) RuntimeEnvironment.getApplication()
                .getSystemService(Context.CONNECTIVITY_SERVICE)).setActiveNetworkInfo(null);
        assertEquals(UpdateState.FAILED, UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("an offline phone was not read as offline",
                UpdateState.REASON_OFFLINE, UpdateState.reason());
        clickNav("الإعدادات");
        pressUpdate();
        assertTrue("the short message does not say there is no network: " + flashText(),
                flashText().contains("لا يوجد اتصال بالإنترنت"));
        assertFalse("an offline phone was blamed on the app",
                flashText().contains("غير مسموح"));
    }

    /** When the API is throttled the atom feed answers, and its page is the way in. */
    @Test public void theAtomFeedIsTheFallbackWhenTheApiFails() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                throw new UpdateChecker.CheckFailed(UpdateState.REASON_HTTP, "403");
            }
        };
        UpdateChecker.atom = new UpdateChecker.Releases() {
            @Override public String fetch() {
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<feed xmlns=\"http://www.w3.org/2005/Atom\">"
                        + "<entry><title>v99.1.0</title>"
                        + "<link rel=\"alternate\" type=\"text/html\""
                        + " href=\"https://github.com/MShokrDev/tamrin/releases/tag/v99.1.0\"/>"
                        + "<content type=\"html\">&lt;p&gt;أسرع وأخف&lt;/p&gt;</content>"
                        + "</entry></feed>";
            }
        };
        assertEquals("the fallback did not find the release", UpdateState.AVAILABLE,
                UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("the version is not the feed's", "99.1.0", UpdateState.version());
        assertTrue("the notes were not read out of the feed", UpdateState.notes().contains("أسرع"));
        assertEquals("the feed has no asset, so a page must be offered", "",
                UpdateState.apkUrl());
        assertTrue("the release page was not kept",
                UpdateState.pageUrl().contains("releases/tag/v99.1.0"));

        clickNav("الإعدادات");
        pressUpdate();
        String box = dumpText(dialogRoot(latestDialog()));
        assertTrue("the box does not say there is a new update: " + box,
                box.contains("يتوفر تحديث جديد"));
        assertTrue("the box has no تحديث button: " + box, box.contains("تحديث"));
        shotDialog(latestDialog(), "74-update-atom-fallback");
        clickInDialog(latestDialog(), "تحديث");
        android.content.Intent opened = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("تحديث opened nothing when there is no APK asset", opened);
        assertTrue("تحديث did not open the release page: " + opened,
                String.valueOf(opened.getData()).contains("releases/tag/v99.1.0"));
    }

    /** The real shapes GitHub sends today: the tag in the API, the release title in the feed. */
    @Test public void theRealGitHubRepliesAreReadCorrectly() throws Exception {
        String apiReply = "{\"tag_name\": \"v1.9.5\","
                + " \"html_url\": \"https://github.com/MShokrDev/tamrin/releases/tag/v1.9.5\","
                + " \"body\": \"زر الرجوع بقى بيرجعك للعضلة اللي جيت منها.\","
                + " \"assets\": [{\"name\": \"tamrin-1.9.5.apk\","
                + " \"browser_download_url\": \"https://github.com/MShokrDev/tamrin/releases/download/v1.9.5/tamrin-1.9.5.apk\"}]}";
        UpdateChecker.Release fromApi = UpdateChecker.readLatest(apiReply);
        assertEquals("the API tag was not read", "1.9.5", fromApi.version);
        assertTrue("the API asset was not found", fromApi.apkUrl.endsWith("tamrin-1.9.5.apk"));
        assertTrue("the API notes were not kept", fromApi.notes.contains("زر الرجوع"));

        String feed = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<feed xmlns=\"http://www.w3.org/2005/Atom\" xml:lang=\"en-US\">"
                + "<entry><id>tag:github.com,2008:Repository/1/v1.9.5</id>"
                + "<updated>2026-12-17T18:01:19Z</updated>"
                + "<link rel=\"alternate\" type=\"text/html\""
                + " href=\"https://github.com/MShokrDev/tamrin/releases/tag/v1.9.5\"/>"
                + "<title>تمرينتى 1.9.5</title>"
                + "<content type=\"html\">&lt;p&gt;زر الرجوع بقى بيرجعك للعضلة اللي جيت منها.&lt;/p&gt;</content>"
                + "</entry></feed>";
        UpdateChecker.Release fromFeed = UpdateChecker.readAtom(feed);
        assertEquals("the feed title did not give up its version", "1.9.5", fromFeed.version);
        assertTrue("the feed notes were not read", fromFeed.notes.contains("زر الرجوع"));
        assertTrue("the feed page was not kept", fromFeed.pageUrl.contains("tag/v1.9.5"));
        assertEquals("the feed has no asset", "", fromFeed.apkUrl);
    }

    /** A request that fails once is tried again before anything is reported. */
    @Test public void aFailedRequestIsTriedOnceMore() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"images\", \"updateMode\": \"manual\"}");
        launch();
        final int[] calls = {0};
        UpdateChecker.api = new UpdateChecker.Releases() {
            @Override public String fetch() throws IOException {
                calls[0]++;
                if (calls[0] == 1) throw new java.net.SocketTimeoutException("first");
                return "{\"tag_name\": \"v1.0.0\", \"body\": \"\", \"assets\": []}";
            }
        };
        assertEquals("the retry did not produce an answer", UpdateState.UP_TO_DATE,
                UpdateChecker.checkNow(activity, new DataStore(activity)));
        assertEquals("the request was not tried twice", 2, calls[0]);
    }

    /** Automatic is every few hours and quiet; manual never checks by itself. */
    @Test public void theAutomaticCheckRunsEveryFewHoursAndManualNeverDoes() throws Exception {
        long now = 1_700_000_000_000L;
        Models.Settings settings = new Models.Settings();
        assertTrue("automatic mode did not check on a fresh install",
                UpdateChecker.autoCheckDue(settings, now));
        settings.lastCheckMs = now;
        assertFalse("automatic mode checked again straight away",
                UpdateChecker.autoCheckDue(settings, now + 60_000L));
        assertFalse("automatic mode checked again too soon",
                UpdateChecker.autoCheckDue(settings, now + UpdateChecker.AUTO_INTERVAL_MS - 1));
        assertTrue("automatic mode stopped checking after a few hours",
                UpdateChecker.autoCheckDue(settings, now + UpdateChecker.AUTO_INTERVAL_MS));
        settings.updateMode = Models.Settings.UPDATE_MANUAL;
        assertFalse("manual mode checked by itself",
                UpdateChecker.autoCheckDue(settings, now + UpdateChecker.AUTO_INTERVAL_MS * 10));
    }

    /**
     * Browsing the library must not change where a workout opened from a plan goes
     * back to: it lands on التمارين, never inside a part he happened to visit before.
     */
    @Test public void aWorkoutFromAPlanGoesBackToTheLibraryNotToAPartHeBrowsedBefore() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE),
                "machine-chest-press", "plank"));
        launch();
        assertNotNull("the start screen did not open at the plan's time",
                textView(screen(), "بسم الله"));
        click("لاحقًا");

        // he looks through one part of the library first
        clickNav("التمارين");
        click("الصدر");
        click("الصدر الأوسط والسفلي");
        assertNotNull("the part's exercises did not open", textView(screen(), "دفع الصدر على الجهاز"));

        // then starts today's plan from خططي
        clickNav("خططي");
        click("خطة النهارده");
        click("ابدأ");
        assertNotNull("the start screen did not open from ابدأ", textView(screen(), "بسم الله"));
        click("هيا نبدأ");
        assertNotNull("the workout did not open", ring());

        for (int step = 0; step < 60 && textView(screen(), "الصدر") == null; step++) {
            clickRing();
            ShadowLooper.idleMainLooper(SetRingView.STEP_BEAT_MS + 50,
                    java.util.concurrent.TimeUnit.MILLISECONDS);
            ShadowLooper.idleMainLooper(Dimens.CELEBRATION_MS + 200,
                    java.util.concurrent.TimeUnit.MILLISECONDS);
            layout();
        }
        assertNotNull("the last set of the last exercise never ended the workout",
                textView(screen(), "الصدر"));
        assertNull("ending a plan workout landed inside the library part he browsed",
                textView(screen(), "دفع الصدر على الجهاز"));
        assertNotNull("ending a plan workout did not land on التمارين",
                textView(screen(), "الصدر"));
    }

    /**
     * Every level of التمارين steps back one level, and the gesture and رجوع land
     * in the same place: exercise → its part → the group → the seven groups → out.
     */
    @Test public void theBackGestureStepsBackOneLevelAtATimeThroughTheLibrary() throws Exception {
        launch();
        clickNav("التمارين");
        assertNotNull("the seven groups did not open", textView(screen(), "الصدر"));

        click("البطن");
        assertNull("the group's parts did not replace the groups", textView(screen(), "الصدر"));
        assertNotNull("the parts of البطن did not open", textView(screen(), "المستقيمة"));

        click("المستقيمة");
        assertNotNull("the part's exercises did not open", textView(screen(), "كرانش بالكابل"));

        click("كرانش بالكابل");
        assertNotNull("the exercise page did not open", textView(screen(), "\u2715"));
        shot("72-library-exercise");
        click("\u2715");
        assertNotNull("the X from an exercise did not land on its part",
                textView(screen(), "كرانش بالكابل"));

        pressBack();
        assertNull("the gesture from a part did not leave its exercises",
                textView(screen(), "كرانش بالكابل"));
        assertNull("the gesture from a part did not land on the group's parts",
                textView(screen(), "الصدر"));
        assertNotNull("the group page is not the one he came from",
                textView(screen(), "البطن"));

        pressBack();
        assertNotNull("the gesture from a group did not land on the seven groups",
                textView(screen(), "الصدر"));

        pressBack();
        assertNotNull("the gesture from the seven groups did not leave the page",
                textView(screen(), "خططي"));
        shot("72-library-back");
    }

    /**
     * Every settings row says what it does in one muted line under its title, smaller
     * than the title, and never more than one line.
     */
    @Test public void everySettingsRowSaysWhatItDoes() throws Exception {
        launch();
        clickNav("الإعدادات");
        String[] notes = {
                "شكل صورة التمرين في المكتبة",
                "صورة الكود الذي تدخل به الجيم",
                "تنبيه بمواعيد التمارين",
                "عدد الدقائق قبل الموعد",
                "حفظ خططك في ملف",
                "استعادة خططك من ملف",
                "للتحقق من وجود نسخة جديدة",
                "الإصدار والحقوق",
        };
        for (String note : notes) {
            TextView view = textView(screen(), note);
            assertNotNull("a settings row has no line under its title: " + note, view);
            assertEquals("the line under a title wraps: " + note, 1, view.getMaxLines());
            assertEquals("the line under a title is not muted: " + note,
                    Design.TEXT_MUTED, view.getCurrentTextColor());
            assertTrue("the line under a title is not smaller than the title: " + note,
                    view.getTextSize() < textView(screen(), "رسم الحركة").getTextSize());
        }
        shot("91-settings-notes");
    }

    /**
     * The estimate of how long a set, an exercise or a plan takes is worked out in one
     * place, and it is not shown anywhere in the app for now: the card, the plan's page
     * and the exercise page all keep it off screen while the numbers stay in the data.
     */
    @Test public void everyScreenTellsTheSameTime() throws Exception {
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(), 12, 30,
                "machine-chest-press", "plank"));
        launch();
        Models.Exercise press = new DataStore(activity).exerciseById("machine-chest-press");
        Models.Exercise plank = new DataStore(activity).exerciseById("plank");
        // The catalogue says a set of the press is 33 seconds and a set of the plank is 35.
        assertEquals("the press's set is not the catalogue's", 33, press.setSeconds);
        assertEquals("the plank's set is not the catalogue's", 35, plank.setSeconds);
        // 3 sets of 33 seconds, and a minute of rest between them.
        assertEquals("the press does not add up", 219, ExerciseTime.seconds(press));
        // 2 sets of 35 seconds, and one minute between them.
        assertEquals("the plank does not add up", 130, ExerciseTime.seconds(plank));
        clickNav("خططي");
        assertNull("the card still gives a length", textContains(screen(), "حوالي"));
        assertNotNull("the card lost its exercise count", textContains(screen(), "تمارين"));
        shot("93-plans-time");

        click("خطة النهارده");
        assertNull("the plan's page still gives an exercise's time",
                textContains(screen(), "حوالي"));
        assertNull("the plan's page still adds the plan up",
                textContains(screen(), "الخطة كلها"));
        assertNotNull("the plan's rows lost their sets", textContains(screen(), "مجموعات"));
        shot("94-plan-time");

        click("ابدأ");
        click("هيا نبدأ");
        assertNull("the exercise page still says how long it takes",
                textContains(screen(), "حوالي"));
        // The line where the duration used to be carries the movement now.
        assertNotNull("the exercise page does not say how the movement is done",
                textContains(screen(), "تجلس وظهرك مستند"));
        shot("95-exercise-time");
    }

    /**
     * Every small thumbnail is the same picture the big tile draws: the editor's rows,
     * the plan's own list and the card all call the one art tile.
     */
    @Test public void theEditorsThumbnailsUseTheChosenVisualType() throws Exception {
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(), 12, 30,
                "machine-chest-press", "plank"));
        launch();
        clickNav("خططي");
        click("خطة النهارده");
        clickDescribed("تعديل الخطة");
        assertNotNull("the editor did not open", textContains(screen(), "دفع الصدر على الجهاز"));
        assertEquals("the editor's rows do not use the app's art tile",
                2, viewsOfType(screen(), AnimatedArtView.class).size());
        shot("96-editor-thumbs");
    }

    /**
     * The ring's middle is the count with its unit under it, at three sizes of count:
     * none yet, one set, two sets.
     */
    @Test public void theRingShowsTheCountBigEnoughToRead() throws Exception {
        launchCatalog();
        openTodaysSession();
        assertTrue("the ring is not bigger than it was", Dimens.WORKOUT_RING_SIZE >= 200);
        assertTrue("the count is not bigger than it was", Dimens.WORKOUT_RING_LABEL >= 60);
        shot("97a-ring-zero");
        clickRing();
        assertEquals("the set was not counted", 1, ring().doneForTest());
        assertNotNull("the count has no unit under it", textView(screen(), "مجموعة"));
        shot("97b-ring-one");
        clickRing();
        assertEquals("the second set was not counted", 2, ring().doneForTest());
        assertNotNull("the count's unit does not change with the number",
                textView(screen(), "مجموعتين"));
        shot("97c-ring-two");
    }

    /** The plank's hold reads small to large, and its line is spaced like the reps line. */
    @Test public void aHoldRangeReadsSmallToLarge() throws Exception {
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(), 12, 30,
                "machine-chest-press", "plank"));
        launch();
        clickNav("خططي");
        click("خطة النهارده");
        TextView plank = textContains(screen(), "ثانية");
        assertNotNull("the hold's row is not on the page", plank);
        String line = plank.getText().toString();
        assertTrue("the hold's range is not small to large: " + line,
                line.indexOf('٣') >= 0 && line.indexOf("٣٠") < line.indexOf("٤٠"));
        assertNull("the hold's row still carries a length", textContains(screen(), "حوالي"));
        assertTrue("the hold's row lost its sets: " + line, line.contains("مجموعات"));
        shot("97d-plan-hold-row");
    }

    /** The confetti, caught mid-fall, in the app's own colours. */
    @Test public void theConfettiFallsInTheAppsOwnColours() throws Exception {
        launch();
        Celebration.play(activity, new Runnable() {
            @Override public void run() {
                // Nothing after: this test only wants the frame.
            }
        });
        ShadowLooper.idleMainLooper(Dimens.CELEBRATION_MS + 100,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        // The animator runs to its end in this harness, so the frame is drawn by hand.
        Celebration.showFrameForTest(activity, 0.45f);
        layout();
        shot("98-confetti");
    }

    /** الإعدادات scrolled to its end: the last rows carry their lines too. */
    @Test public void settingsEndsWithAboutAndItsLine() throws Exception {
        launch();
        clickNav("الإعدادات");
        TextView about = textView(screen(), "عن التطبيق");
        assertNotNull("عن التطبيق is not on the page", about);
        scrollTo(about, 600);
        assertNotNull("the last row lost its line", textView(screen(), "الإصدار والحقوق"));
        shot("99-settings-bottom");
    }

    /**
     * A plan in خططي is a card: its name, one line with the count, the length and the
     * schedule, and its first exercises as pictures at the card's edge.
     */
    @Test public void aPlanIsACardWithItsPicturesAndOneLine() throws Exception {
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(), 12, 30,
                "machine-chest-press", "lat-pulldown", "plank")
                + ", " + planJson("plan-2", "خطة تانية", todayCode(), 18, 0, "plank"));
        launch();
        clickNav("خططي");
        assertNotNull("the plan is not on the page", textView(screen(), "خطة النهارده"));
        assertNotNull("the card does not count its exercises",
                textContains(screen(), "٣ تمارين"));
        assertNull("the card still says how long it takes", textContains(screen(), "حوالي"));
        assertNotNull("the card does not say when it is due", textContains(screen(), "١٢:٣٠"));
        TextView meta = textContains(screen(), "تمارين");
        assertNotNull("the card has no meta line", meta);
        assertEquals("the meta line does not wrap to two lines", 2, meta.getMaxLines());
        assertNotNull("the meta line has no layout", meta.getLayout());
        assertEquals("the meta line is not two lines on screen", 2,
                meta.getLayout().getLineCount());
        for (int line = 0; line < 2; line++) {
            assertEquals("a meta line is cut off", 0,
                    meta.getLayout().getEllipsisCount(line));
        }
        assertEquals("the cards do not show one picture per exercise, up to three",
                4, viewsOfType(screen(), AnimatedArtView.class).size());
        shot("92-plans-cards");
    }

    /** A plan with no day and no time never asks and never reminds: ابدأ is the only way in. */
    @Test public void aPlanWithoutAnAppointmentNeverPromptsOrReminds() throws Exception {
        writePlansFile("{\"id\": \"plan-1\", \"name\": \"خطة مفتوحة\", \"weekday\": \"\","
                + " \"hour\": 0, \"minute\": 0, \"appointment\": false,"
                + " \"exercises\": [\"plank\"]}");
        launch();
        assertNull("a plan with no appointment still prompted", textView(screen(), "بسم الله"));
        clickNav("خططي");
        assertNotNull("the row does not say it has no appointment",
                textContains(screen(), "بدون موعد"));
        assertNotNull("the row does not say how it opens",
                textContains(screen(), "تُفتح في أي وقت"));
        ShadowAlarmManager alarms = Shadows.shadowOf(
                (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE));
        assertNull("an alarm was set for a plan with no appointment",
                alarms.getNextScheduledAlarm());
        shot("71-plan-no-appointment");

        click("خطة مفتوحة");
        assertNotNull("the plan page does not say the reminder is gone",
                textContains(screen(), "لا يوجد، هذه الخطة بدون موعد"));
        assertNull("a next-date row is on a plan with no appointment",
                textView(screen(), "التالي"));
        click("ابدأ");
        assertNotNull("ابدأ did not open the start screen", textView(screen(), "بسم الله"));
    }

    /** A plan keeps its day and time with the reminder off: it shows up, it never notifies. */
    @Test public void aPlanWithTheReminderOffKeepsItsTimeAndSendsNothing() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile("{\"id\": \"plan-1\", \"name\": \"خطة هادية\", \"weekday\": \""
                + todayCode() + "\", \"hour\": " + now.get(Calendar.HOUR_OF_DAY)
                + ", \"minute\": " + now.get(Calendar.MINUTE) + ", \"reminder\": false,"
                + " \"exercises\": [\"plank\"]}");
        launch();
        assertNotNull("the start screen did not open at the plan's time",
                textView(screen(), "بسم الله"));
        ShadowNotificationManager posted = Shadows.shadowOf((NotificationManager)
                activity.getSystemService(Context.NOTIFICATION_SERVICE));
        assertEquals("a notification went out with the reminder off", 0, posted.size());
        ShadowAlarmManager alarms = Shadows.shadowOf(
                (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE));
        assertNull("an alarm was set for a plan whose reminder is off",
                alarms.getNextScheduledAlarm());
        click("لاحقًا");
        click("خطة هادية");
        assertNotNull("the plan page does not say the reminder is off for it",
                textContains(screen(), "مغلق لهذه الخطة"));
        shot("71-plan-reminder-off");
    }

    /** Both choices are made on the form, and both reach the file. */
    @Test public void theFormCanDropTheAppointmentOrSwitchTheReminderOff() throws Exception {
        launch();
        clickFloatingAdd();
        EditText input = viewOfType(screen(), EditText.class);
        assertNotNull("no field for the name", input);
        input.setText("خطة من غير موعد");
        click("إضافة تمرين");
        click("البطن");
        click("المستقيمة");
        click("بلانك");
        assertNotNull("the appointment row is missing", textView(screen(), "الموعد"));
        assertNotNull("the timed value is missing", textContains(screen(), "يوم وساعة"));
        shot("71-plan-form-reminder-switch");
        click("الموعد");
        clickInDialog(latestDialog(), "بدون موعد");
        layout();
        assertNull("the day row is still on a plan with no appointment",
                textView(screen(), "اليوم"));
        assertNull("the reminder row is still on a plan with no appointment",
                textView(screen(), "التنبيه"));
        shot("71-plan-form-no-appointment");
        click("حفظ الخطة");
        String saved = readDataFile("plans.json");
        assertTrue("the appointment flag was not written: " + saved,
                saved.contains("\"appointment\": false"));

        click("خطة من غير موعد");
        clickDescribed("تعديل الخطة");
        click("الموعد");
        clickInDialog(latestDialog(), "يوم وساعة");
        layout();
        assertNotNull("the day row did not come back", textView(screen(), "اليوم"));
        assertNotNull("the reminder row did not come back", textView(screen(), "التنبيه"));
        ToggleView reminder = null;
        for (View view : all(screen())) {
            if (view instanceof ToggleView) reminder = (ToggleView) view;
        }
        assertNotNull("the reminder row has no switch", reminder);
        assertTrue("the reminder does not read as on", reminder.isOn());
        click("التنبيه");
        layout();
        assertFalse("the reminder does not read as off", reminder.isOn());
        click("حفظ الخطة");
        String again = readDataFile("plans.json");
        assertTrue("the reminder flag was not written: " + again,
                again.contains("\"reminder\": false"));
    }

    /**
     * Old update files do not pile up: a start keeps only the APK of the build that is
     * running, a new download starts from an empty folder, and a missing folder is fine.
     */
    @Test public void oldDownloadedApksAreClearedAndOnlyTheRunningOneIsKept() throws Exception {
        Context context = org.robolectric.RuntimeEnvironment.getApplication();
        File folder = ApkProvider.updatesDir(context);
        assertTrue("the update folder could not be made", folder.isDirectory() || folder.mkdirs());
        File old = new File(folder, ApkProvider.fileNameFor("1.0.0"));
        File running = new File(folder, ApkProvider.fileNameFor(AppVersion.name(context)));
        File notes = new File(folder, "notes.txt");
        writeFile(old, "old");
        writeFile(running, "running");
        writeFile(notes, "keep me");

        ApkProvider.prune(context, AppVersion.name(context));

        assertFalse("an old APK survived a start", old.exists());
        assertTrue("the running build's APK was deleted while the installer may need it",
                running.exists());
        assertTrue("a file that is not an APK was deleted", notes.exists());

        ApkProvider.clear(context);
        assertFalse("the download folder was not emptied", running.exists());
        assertTrue("clearing took the other files too", notes.exists());

        // a folder that is not there is not an error
        File gone = ApkProvider.updatesDir(context);
        assertTrue(notes.delete() || !notes.exists());
        assertTrue(gone.delete() || !gone.exists());
        ApkProvider.prune(context, AppVersion.name(context));
        ApkProvider.clear(context);
    }

    /** Writes a small text file, for the tests that only need something on disk. */
    private static void writeFile(File file, String text) throws Exception {
        java.io.OutputStream out = new java.io.FileOutputStream(file);
        try {
            out.write(text.getBytes("UTF-8"));
        } finally {
            out.close();
        }
    }

    /** Any way off the start screen that is not هيا نبدأ counts as لاحقًا. */
    @Test public void leavingTheStartScreenAnyWayCountsAsLater() throws Exception {
        Calendar now = Calendar.getInstance();
        String plan = planJson("plan-1", "خطة النهارده", todayCode(),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), "plank");
        writePlansFile(plan);
        launch();
        assertNotNull("the start screen did not open", textView(screen(), "بسم الله"));
        pressBack();
        assertNotNull("back did not land on the plans", textView(screen(), "خططي"));
        assertTrue("the back gesture did not record the dismissal",
                readDataFile("plans.json").contains("dismissedOn"));
        launch();
        assertNull("the prompt came back after the back gesture", textView(screen(), "بسم الله"));

        // a tab away counts the same way
        new File(dataFolder(), "plans.json").delete();
        writePlansFile(plan);
        launch();
        assertNotNull("the start screen did not open again", textView(screen(), "بسم الله"));
        clickNav("التمارين");
        assertTrue("leaving by a tab did not record the dismissal",
                readDataFile("plans.json").contains("dismissedOn"));
        launch();
        assertNull("the prompt came back after a tab", textView(screen(), "بسم الله"));
    }

    /**
     * The RepDB visual covers every exercise in the catalogue: each one has its picture
     * bundled, and the credit is on screen.
     */
    @Test public void theRepDbVisualCoversMostOfTheLibraryAndFallsBackCleanly() throws Exception {
        launch();
        DataStore data = new DataStore(activity);
        int covered = 0;
        int fallback = 0;
        for (Models.Exercise exercise : data.exercises()) {
            if (RepDbFigure.has(exercise.id)) {
                covered++;
                assertNotNull("no picture bundled for " + exercise.id,
                        RepDbFigure.picture(activity, exercise.id));
                // the asset is really in the apk, under the dataset's own id
                assertNotNull("the asset is missing for " + exercise.id,
                        activity.getAssets().open("repdb/" + datasetIdOf(exercise.id) + ".webp"));
            } else {
                fallback++;
            }
        }
        assertEquals("an exercise is still without a picture", 0, fallback);
        assertEquals("the number of covered exercises changed",
                data.exercises().size(), covered);
        assertTrue("the second leg press machine is not the seated horizontal one",
                "horizontal-leg-press".equals(datasetIdOf("leg-press")));
        assertTrue("single-leg press lost its own picture",
                "single-leg-press".equals(datasetIdOf("single-leg-press")));
    }

    /** Choosing the RepDB visual sticks, and an exercise without a picture still draws. */
    @Test public void theRepDbVisualCanBeChosenAndDrawsWhatItCan() throws Exception {
        launch();
        clickNav("الإعدادات");
        click("رسم الحركة");
        clickInDialog(latestDialog(), "الستايل ٣");
        layout();
        assertTrue("the choice was not saved: " + readDataFile("settings.json"),
                readDataFile("settings.json").contains("\"figure\": \"repdb\""));

        clickNav("التمارين");
        click("الصدر");
        click("الصدر الأوسط والسفلي");
        assertNotNull("the part's exercises did not open", textView(screen(), "دفع الصدر على الجهاز"));
        DataStore data = new DataStore(activity);
        Models.Exercise covered = data.exerciseById("machine-chest-press");
        ExerciseFigure figure = Figures.forExercise(data, covered, 300);
        assertNotNull("an exercise with a picture did not draw", figure);
        assertEquals("the RepDB picture is not a still frame", 1, figure.frameCount());
        // The eight drawn for the app draw in this type too, each its own picture.
        for (String id : new String[]{"prone-y-raise", "cable-internal-rotation",
                "dumbbell-pronation", "dumbbell-supination",
                "leg-press-calf-raise-alt-calfraise", "abdominal-vacuum",
                "machine-neck-flexion", "machine-neck-extension"}) {
            assertNotNull("nothing draws for " + id,
                    Figures.forExercise(data, data.exerciseById(id), 300));
        }
        shot("78-repdb-library");
    }

    /** The credit the licence asks for is in the about box, and it opens repdb.co. */
    @Test public void theAboutBoxCarriesTheRepDbCredit() throws Exception {
        launch();
        clickNav("الإعدادات");
        click("عن التطبيق");
        String box = dumpText(dialogRoot(latestDialog()));
        assertTrue("the RepDB credit is missing: " + box, box.contains("RepDB"));
        assertTrue("the credit does not name the site: " + box, box.contains("repdb.co"));
        clickInDialog(latestDialog(), "Exercise data by RepDB (repdb.co)");
        android.content.Intent opened = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull("the credit does not open anything", opened);
        assertEquals("the credit does not open repdb.co",
                "https://repdb.co", String.valueOf(opened.getData()));
    }

    /** Every minute offset says its minutes the way Arabic counts them. */
    @Test public void everyMinuteCountNextToTheWordForMinuteAgreesWithIt() throws Exception {
        launch();
        String d = ArabicText.digits(5);
        assertEquals("one minute", "قبل الموعد بـ دقيقة", ArabicText.lead(activity, 1));
        assertEquals("two minutes", "قبل الموعد بـ دقيقتين", ArabicText.lead(activity, 2));
        assertEquals("five minutes", "قبل الموعد بـ " + d + " دقائق", ArabicText.lead(activity, 5));
        assertEquals("ten minutes", "قبل الموعد بـ " + ArabicText.digits(10) + " دقائق",
                ArabicText.lead(activity, 10));
        assertEquals("twenty minutes", "قبل الموعد بـ " + ArabicText.digits(20) + " دقيقة",
                ArabicText.lead(activity, 20));
        assertEquals("two minutes standing alone", "دقيقتان",
                ArabicText.minutesPhrase(activity, 2, false));
        assertEquals("two minutes after «بـ»", "دقيقتين",
                ArabicText.minutesPhrase(activity, 2, true));
    }

    /** The reminder-times sheet offers three leads, and counts its minutes correctly. */
    @Test public void theReminderTimesSheetCountsItsMinutesCorrectly() throws Exception {
        launch();
        clickNav("الإعدادات");
        click("وقت التنبيه");
        java.util.List<String> options = dialogOptions(latestDialog());
        assertEquals("the sheet does not offer three leads: " + options, 3, options.size());
        assertEquals("fifteen minutes is not the first lead", "قبل الموعد بـ "
                + ArabicText.digits(15) + " دقيقة", options.get(0));
        assertEquals("thirty minutes is not the second lead", "قبل الموعد بـ "
                + ArabicText.digits(30) + " دقيقة", options.get(1));
        assertEquals("sixty minutes is not the third lead", "قبل الموعد بـ "
                + ArabicText.digits(60) + " دقيقة", options.get(2));
        String sheet = dumpText(dialogRoot(latestDialog()));
        assertFalse("an at-its-time choice is still offered: " + sheet,
                sheet.contains("في الموعد"));
        assertFalse("a ten-minute choice is still offered: " + sheet,
                sheet.contains(ArabicText.digits(10)));
        assertFalse("a one-minute choice is still offered: " + sheet,
                sheet.contains("قبل الموعد بـ دقيقة"));
        shotDialog(latestDialog(), "A4-lead-sheet");
    }

    /**
     * A lead saved before the sheet was cut to three still reminds him: it reads as the
     * nearest of the three, the row shows that one, and the alarm is set from it.
     */
    @Test public void anOldLeadThatIsNoLongerOfferedBecomesTheNearestOne() throws Exception {
        writeDataFile("settings.json", "{\"lead\": 10}");
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        launch();
        clickNav("الإعدادات");
        assertNotNull("the row does not show the lead it settled on",
                textContains(screen(), "قبل الموعد بـ " + ArabicText.digits(15) + " دقيقة"));
        DataStore data = new DataStore(activity);
        assertEquals("the stored lead did not settle on the nearest allowed one",
                15, data.settings().leadMinutes);
        ShadowAlarmManager alarms = Shadows.shadowOf(
                (AlarmManager) activity.getSystemService(Context.ALARM_SERVICE));
        ShadowAlarmManager.ScheduledAlarm alarm = alarms.getNextScheduledAlarm();
        assertNotNull("the plan lost its reminder", alarm);
        assertEquals("the alarm does not use the lead the row shows",
                PlanTime.notifyAt(data.planById("plan-1"), System.currentTimeMillis(), 15)
                        .getTimeInMillis(), alarm.triggerAtTime);
        assertEquals("the lead the app would use for a new plan is not one of the three",
                true, Models.Settings.nearestLead(Models.Settings.DEFAULT_LEAD_MINUTES)
                        == Models.Settings.DEFAULT_LEAD_MINUTES);
    }

    /**
     * The eight pictures drawn for the app, on the library pages they belong to, in the
     * RepDB visual: none of those rows is an empty tile any more.
     */
    @Test public void theEightDrawnPicturesShowInTheStyleThreeLibrary() throws Exception {
        writeDataFile("settings.json", "{\"figure\": \"repdb\"}");
        launch();
        String[][] places = {
                {"الظهر", "الترابيس السفلي", "prone-y-raise", "A5-repdb-prone-y-raise"},
                {"الأكتاف", "تحت الكتفية", "cable-internal-rotation",
                        "A5-repdb-cable-internal-rotation"},
                {"الدراعات", "البرونيشن", "dumbbell-pronation", "A5-repdb-dumbbell-pronation"},
                {"الدراعات", "السوبينيشن", "dumbbell-supination", "A5-repdb-dumbbell-supination"},
                {"الأرجل", "السمانة", "leg-press-calf-raise-alt-calfraise",
                        "A5-repdb-leg-press-calf-raise"},
                {"البطن", "المستعرضة", "abdominal-vacuum", "A5-repdb-abdominal-vacuum"},
                {"الرقبة", "الرقبة الأمامية", "machine-neck-flexion", "A5-repdb-neck-flexion"},
                {"الرقبة", "الرقبة الخلفية", "machine-neck-extension",
                        "A5-repdb-neck-extension"},
        };
        DataStore data = new DataStore(activity);
        for (String[] place : places) {
            clickNav("التمارين");
            click(place[0]);
            click(place[1]);
            assertNotNull("the part did not open: " + place[1], textView(screen(), place[1]));
            assertNotNull("the exercise is not on its part's page: " + place[2],
                    textContains(screen(), data.exerciseById(place[2]).arabicName));
            shot(place[3]);
        }
    }

    /** The dataset id an exercise maps to, read the way the app reads it. */
    private static String datasetIdOf(String exerciseId) throws Exception {
        java.lang.reflect.Field field = RepDbFigure.class.getDeclaredField("IDS");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<String, String> ids = (java.util.Map<String, String>) field.get(null);
        return ids.get(exerciseId);
    }

    /** The drawing plays once, stays on its last frame, and the corner button plays it again. */
    @Test public void theDrawingPlaysOnceAndTheCornerButtonReplaysIt() throws Exception {
        launchCatalog();
        openFromCatalog("البطن", "المستقيمة", "بلانك");
        AnimatedArtView art = viewOfType(screen(), AnimatedArtView.class);
        assertNotNull("no drawing on the workout screen", art);
        for (int step = 0; step < 200 && !art.isFinished(); step++) art.showNextFrame();
        assertTrue("the drawing never finished", art.isFinished());
        int lastFrame = art.currentFrameIndex();
        art.showNextFrame();
        assertEquals("a finished drawing kept moving", lastFrame, art.currentFrameIndex());

        click("\u21BB");
        assertEquals("the corner button did not play it again", 0, art.currentFrameIndex());
        assertFalse("the replay did not start the drawing", art.isFinished());
    }

    /** The about box: the app's own name, the live count, and no internal paths. */
    @Test public void theAboutBoxNamesTheAppAndCountsTheCatalogue() throws Exception {
        launch();
        clickNav("الإعدادات");
        click("عن التطبيق");
        String dialog = dumpText(dialogRoot(latestDialog()));
        assertTrue("the title still shows a raw placeholder: " + dialog,
                dialog.contains("عن تمرينتى"));
        assertFalse("a format placeholder is showing: " + dialog, dialog.contains("%1"));
        assertTrue("the exercise count is not the catalogue's: " + dialog,
                dialog.contains("٧٠ تمرين"));
        assertFalse("an internal path is on screen: " + dialog, dialog.contains("storage"));
        assertFalse("a stale training-day count is still in the box: " + dialog,
                dialog.contains("أيام تمرين"));
        assertFalse("a stale number of days is still in the box: " + dialog,
                dialog.contains("٤ أيام"));
        assertTrue("the box does not say what the app is: " + dialog,
                dialog.contains("خططك، وسجل جلساتك"));
        assertFalse("the data folder line is still there: " + dialog, dialog.contains("مجلد البيانات"));
        String installed = ArabicText.digits(AppVersion.name(activity));
        assertTrue("the build declares no version", installed.length() > 0);
        assertTrue("the version is not the installed one: " + dialog, dialog.contains(installed));
        shotDialog(latestDialog(), "70-about");

        // an old version string left in the data file cannot reach the screen any more
        writeDataFile("settings.json", "{\"figure\": \"images\", \"version\": \"10\"}");
        launch();
        clickNav("الإعدادات");
        assertNull("a stale version from the data file is on the settings row",
                textView(screen(), "١٠"));
        assertFalse("the settings row carries a count or a day number",
                dumpText(screen()).contains("أيام تمرين"));
        shot("70-settings-about-row");
        click("عن التطبيق");
        String again = dumpText(dialogRoot(latestDialog()));
        assertFalse("a stale version from the data file is in the about box",
                again.contains("١٠."));
        assertTrue("the about box lost the real version: " + again, again.contains(installed));
    }

    /** A phone on an older catalogue takes the new one, and keeps its old file. */
    @Test public void anOlderCatalogueOnTheDeviceIsReplacedOnce() throws Exception {
        writeDataFile("exercises.json", "{\"exercises\": [{\"id\": \"plank\", \"name\": \"Plank\","
                + " \"ar\": \"بلانك\", \"img\": \"plank.gif\"}], \"muscles\": []}");
        launch();
        DataStore data = new DataStore(activity);
        assertEquals("the device did not take the new catalogue", 70, data.exerciseCount());
        assertTrue("the old catalogue was not kept",
                new File(dataFolder(), "exercises-old.json").isFile());
        assertTrue("the catalogue version was not recorded",
                readDataFile("settings.json").contains("dataVersion"));
    }

    @Test public void exportingWithNoPlansSaysSoAndOpensNothing() throws Exception {
        launch();
        clickNav("الإعدادات");
        click("تصدير الخطط");
        assertNotNull("there was no answer at all", latestDialog());
        assertNotNull("the page did not say there are no plans",
                textContains(dialogRoot(latestDialog()), "لا توجد لديك خطط"));
        assertNull("a file picker opened with nothing to export",
                Shadows.shadowOf(activity).getNextStartedActivity());
        clickInDialog(latestDialog(), "حسنًا");
        assertNotNull("the settings page is gone", textView(screen(), "تصدير الخطط"));
    }

    /** The file the app writes is the file it reads: JSON, the same shape as plans.json. */
    @Test public void plansGoOutAndComeBackAsJson() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        launch();
        DataStore data = new DataStore(activity);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        assertTrue("the plans did not export", data.exportPlans(out));
        String exported = new String(out.toByteArray(), "UTF-8");
        assertTrue("the export is not JSON: " + exported, exported.contains("\"plans\""));
        assertTrue("the plan is not in the export", exported.contains("خطة ١"));

        String incoming = "{\"plans\": [" + planJson("plan-1", "خطة ١", "sun", 19, 30, "plank")
                + ", " + planJson("plan-2", "خطة ٢", "mon", 20, 0, "leg-press") + "]}";
        int[] counts = data.importPlans(
                new java.io.ByteArrayInputStream(incoming.getBytes("UTF-8")));
        assertNotNull("the import failed", counts);
        assertEquals("the plan already here must be updated, not doubled", 1, counts[0]);
        assertEquals("one plan was updated", 1, counts[1]);
        assertEquals("both plans should be here", 2, data.plans().size());
        assertNotNull("the imported plan is missing", data.planById("plan-2"));

        assertNull("a file that is not plans must be refused",
                data.importPlans(new java.io.ByteArrayInputStream("not json".getBytes("UTF-8"))));
        assertEquals("a bad file changed the plans", 2, data.plans().size());
    }

    /** At its time the app opens on بسم الله, his gym code, then the plan in his order. */
    @Test public void openingAtAPlansTimeShowsTheCodeAndThePlanInOrder() throws Exception {
        Calendar now = Calendar.getInstance();
        writePlansFile(planJson("plan-1", "خطة النهارده", todayCode(), now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE), "plank", "leg-press"));
        launch();
        assertNotNull("بسم الله is missing", textView(screen(), "بسم الله"));
        assertNull("a code area is shown although he has set no code",
                activity.findViewById(R.id.gym_code));
        assertNotNull("the plan's name is missing", textView(screen(), "خطة النهارده"));
        assertNotNull("the first exercise is missing", textView(screen(), "١. بلانك"));
        assertNotNull("the second exercise is missing", textView(screen(), "٢. دفع الأرجل (ليج برس)"));
        assertAllControlsWired("plan start");
        assertNoTextOverflow("plan start");
        assertNoHorizontalOverflow("plan start");
        shot("64-plan-start");

        writeGymCodePicture();
        launch();
        ImageView code = activity.findViewById(R.id.gym_code);
        assertNotNull("his own code picture is not shown", code);
        assertTrue("the code is not drawn as a picture",
                code.getDrawable() instanceof android.graphics.drawable.BitmapDrawable);
        assertTrue("the code is not as wide as the page allows: " + code.getWidth(),
                code.getWidth() > width * 0.8);
        shot("64b-plan-start-with-code");

        click("هيا نبدأ");
        assertNotNull("the session did not open", textContains(screen(), "التمرين ١ من ٢"));
        assertNotNull("the first exercise is not his first", textView(screen(), "بلانك"));
        shot("65-plan-session");
    }

    /** A reminder whose moment passed while the app was closed is shown, not swallowed. */
    @Test public void aMissedReminderIsShownWhenTheAppComesBack() throws Exception {
        // Due in ten minutes, on the day it actually falls: the reminder's moment is
        // then five minutes behind the app, whichever side of midnight that is.
        Calendar soon = Calendar.getInstance();
        soon.add(Calendar.MINUTE, 10);
        String dueDay = ArabicText.DAY_CODES[ArabicText.dayIndexForCalendar(
                soon.get(Calendar.DAY_OF_WEEK))];
        writePlansFile(planJson("plan-1", "خطة قريبة", dueDay, soon.get(Calendar.HOUR_OF_DAY),
                soon.get(Calendar.MINUTE), "plank"));
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        launch();
        NotificationManager manager =
                (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
        assertFalse("a reminder that was missed must not be silent",
                Shadows.shadowOf(manager).getAllNotifications().isEmpty());
        android.app.Notification reminder = Shadows.shadowOf(manager).getAllNotifications().get(0);
        assertEquals("the reminder is not using the app's own small icon",
                R.drawable.ic_notification, reminder.getSmallIcon().getResId());
    }

    @Test public void aPlanSaysWhenItsReminderCannotBeShown() throws Exception {
        writePlansFile(planJson("plan-1", "خطة ١", "sun", 19, 30, "plank"));
        Shadows.shadowOf(RuntimeEnvironment.getApplication())
                .denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        launch();
        assertNotNull("the row must say the reminder is off",
                textContains(screen(), "الإشعارات مغلقة"));
        shot("66-plans-no-permission");
    }

}
