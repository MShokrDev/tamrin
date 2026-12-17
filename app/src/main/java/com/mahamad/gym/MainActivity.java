package com.mahamad.gym;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The single activity. It owns the tab bar, which screen is showing, the insets
 * and the one piece of routing that is not a screen's business: a finished
 * workout is written to the log once, then shown its closing screen.
 */
public class MainActivity extends Activity implements Navigation {

    private static final int[] TAB_LABELS = {
            R.string.nav_plans, R.string.nav_home, R.string.nav_account};

    private DataStore data;
    private FrameLayout content;
    /** The whole window, which the exercises panel covers so it can be centred on it. */
    private FrameLayout root;
    private LinearLayout tabBar;
    private View[] tabIcons = new View[TAB_LABELS.length];
    private TextView[] tabLabels = new TextView[TAB_LABELS.length];
    private int activeTab = TAB_PLANS;
    private boolean showingWorkout;
    private boolean showingLibrary;
    private boolean showingPlanStart;
    private boolean showingPlanDetails;
    /** Which plan's page is on screen, so coming back from the phone's settings can redraw it. */
    private String planDetailsId;
    private boolean showingEditor;
    /** The plan being written or edited. */
    private PlanDraft planDraft;
    /** The exercises panel, when one is open over the form. */
    private ExercisePicker.Panel exercisePanel;
    /** The plan whose start screen is on screen, so leaving it can count as «بعدين». */
    private Models.Plan planStartPlan;
    /** 0 home (groups), 1 a group's parts, 2 a part's exercises. */
    private int level;
    private Models.Muscle levelGroup;
    private Models.MusclePart levelPart;
    /**
     * The part whose exercise list is on screen, so a workout opened from it can go
     * back there. Set by {@link #openPart} and cleared by every other screen: a
     * workout started from a plan must never return into a part he browsed earlier.
     */
    private Models.Muscle partReturnGroup;
    private Models.MusclePart partReturnPart;
    private WorkoutSession workoutSession;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        data = new DataStore(this);
        setUpWindow();
        setContentView(buildRoot());
        PlanAlarms.ensureChannel(this);
        showTab(openPlanFromIntent());
        maybeShowPlanStart();
        pruneDownloadedApks();
    }

    /**
     * Old update files do not stay on the phone: once a build is running, only its own
     * downloaded APK is worth keeping, and even that is only kept because the installer
     * may still be holding it. Off the main thread, and it never fails the start.
     */
    private void pruneDownloadedApks() {
        final String running = AppVersion.name(this);
        new Thread(new Runnable() {
            @Override public void run() {
                ApkProvider.prune(MainActivity.this, running);
            }
        }, "apk-cache").start();
    }

    /** The tab a notification tap asked for, or the first tab. */
    private int openPlanFromIntent() {
        Models.Plan plan = planFromIntent();
        if (plan == null) return TAB_PLANS;
        openPlanStart(plan);
        return TAB_PLANS;
    }

    /** The plan a notification was about, when the app was opened from one. */
    private Models.Plan planFromIntent() {
        android.content.Intent intent = getIntent();
        if (intent == null) return null;
        String planId = intent.getStringExtra(PlanAlarms.EXTRA_PLAN_ID);
        if (planId == null) return null;
        intent.removeExtra(PlanAlarms.EXTRA_PLAN_ID);
        return data.planById(planId);
    }

    @Override protected void onResume() {
        super.onResume();
        if (data == null) return;
        data.reload();
        PlanAlarms.syncAll(this, data.plans());
        if (showingPlanDetails) {
            redrawPlanDetails();
        } else if (!showingWorkout && !showingLibrary && !showingEditor && !showingPlanStart) {
            showTab(activeTab);
        }
        maybeShowPlanStart();
        maybeCheckForUpdates();
    }

    /**
     * The automatic update check: at most once every few hours, off the main
     * thread, and silent when it fails. It never blocks a screen.
     */
    private void maybeCheckForUpdates() {
        // The first launch always checks once, in either mode: a phone that blocks this
        // app's network would otherwise never say so. It only shows in the update row.
        boolean neverChecked = data.settings().lastCheckMs == 0;
        if (!neverChecked
                && !UpdateChecker.autoCheckDue(data.settings(), System.currentTimeMillis())) {
            return;
        }
        UpdateChecker.checkInBackground(this, data, new Runnable() {
            @Override public void run() {
                if (activeTab == TAB_ACCOUNT && !showingWorkout && !showingEditor
                        && !showingPlanStart && !showingPlanDetails) {
                    showTab(TAB_ACCOUNT);
                }
            }
        });
    }

    /**
     * Draws the plan's page again from the data and the phone's current state. It is
     * called on every resume, because he may have changed the notification permission
     * in the phone's settings while the app was behind it, and the page must not keep
     * saying the old thing.
     */
    private void redrawPlanDetails() {
        Models.Plan plan = planDetailsId == null ? null : data.planById(planDetailsId);
        if (plan == null) {
            openPlans();
            return;
        }
        openPlan(plan);
    }

    /**
     * When he opens the app at a plan's time, the plan comes first: بسم الله, the
     * QR code, then its exercises. Never over a workout he is already in.
     */
    private void maybeShowPlanStart() {
        if (showingWorkout || showingEditor || showingPlanStart) return;
        long now = System.currentTimeMillis();
        for (Models.Plan plan : data.plans()) {
            if (PlanTime.dismissedToday(plan, now)) continue;
            if (PlanTime.isDueNow(plan, now)) {
                openPlanStart(plan);
                return;
            }
        }
    }

    private void setUpWindow() {
        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Design.BACKGROUND);
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    private View buildRoot() {
        LinearLayout column = UiKit.verticalColumn(this);
        column.setBackgroundColor(Design.BACKGROUND);

        content = new FrameLayout(this);
        content.setId(R.id.screen_container);
        content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        column.addView(content, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        column.addView(buildTabBar());

        root = new FrameLayout(this);
        root.setBackgroundColor(Design.BACKGROUND);
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public android.view.WindowInsets onApplyWindowInsets(View view,
                                                                            android.view.WindowInsets insets) {
                android.graphics.Insets bars = systemBars(insets);
                content.setPadding(0, bars.top, 0, 0);
                tabBar.setPadding(0, 0, 0, bars.bottom);
                return insets;
            }
        });
        return root;
    }

    private android.graphics.Insets systemBars(android.view.WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsets(android.view.WindowInsets.Type.systemBars());
        }
        int fallback = Design.dp(this, Dimens.STATUS_BAR_FALLBACK);
        return android.graphics.Insets.of(0, fallback, 0, 0);
    }

    private View buildTabBar() {
        tabBar = UiKit.verticalColumn(this);
        tabBar.setBackgroundColor(Design.BACKGROUND);

        View divider = new View(this);
        divider.setBackgroundColor(Design.DIVIDER);
        tabBar.addView(divider, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(this, Dimens.NAV_DIVIDER_HEIGHT)));

        LinearLayout items = UiKit.horizontalRow(this);
        items.setId(R.id.tab_bar);
        for (int tab = 0; tab < TAB_LABELS.length; tab++) {
            items.addView(buildTabItem(tab), UiKit.layoutParams(0,
                    Design.dp(this, Dimens.NAV_ITEM_HEIGHT), 1f));
        }
        tabBar.addView(items, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Design.dp(this, Dimens.NAV_ITEM_HEIGHT)));
        return tabBar;
    }

    private View buildTabItem(final int tab) {
        LinearLayout item = UiKit.verticalColumn(this);
        item.setGravity(Gravity.CENTER);

        UiKit.TabIconView icon = new UiKit.TabIconView(this, tab, Design.TEXT_MUTED);
        TextView label = UiKit.text(this, ArabicText.format(this, TAB_LABELS[tab]),
                Dimens.NAV_LABEL_SIZE, Design.TEXT_MUTED, Design.REGULAR);
        label.setGravity(Gravity.CENTER);

        int iconSize = Design.dp(this, Dimens.NAV_ICON_SIZE);
        item.addView(icon, UiKit.layoutParams(iconSize, iconSize));
        item.addView(label, UiKit.layoutParamsWithTopMargin(this,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.NAV_ICON_LABEL_GAP));

        tabIcons[tab] = icon;
        tabLabels[tab] = label;
        item.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                openTab(tab);
            }
        });
        return item;
    }

    // ----------------------------------------------------------- navigation

    @Override public void openTab(int tab) {
        showTab(tab);
    }

    @Override public void goHome() {
        showTab(TAB_HOME);
    }

    /**
     * One step out of a workout. Opened from a part, it lands back on that part's
     * exercises; opened from a plan, it lands on التمارين as it always did. The
     * رجوع link under the workout and the back gesture both come through here.
     */
    @Override public void backFromWorkout() {
        if (!showingWorkout || workoutSession == null) return;
        if (workoutSession.hasPrevious()) {
            // Back means the exercise before this one, the same as السابق.
            workoutSession.moveToPrevious();
            setContent(WorkoutScreen.create(this, data, this, workoutSession));
            return;
        }
        // On the first exercise back stays put: leaving a workout by accident is worse
        // than a gesture that does nothing. The tabs and إنهاء are the ways out.
    }

    /** True for one exercise opened on its own from a part's list. */
    private boolean closesBackToPart(WorkoutSession session) {
        return session != null && session.size() == 1
                && partReturnGroup != null && partReturnPart != null;
    }

    @Override public void closeWorkout() {
        if (!showingWorkout) return;
        leaveWorkout();
    }

    /** Ends the workout on screen and returns to the page he started it from. */
    private void leaveWorkout() {
        showingWorkout = false;
        if (partReturnGroup != null && partReturnPart != null) {
            openPart(partReturnGroup, partReturnPart);
        } else {
            goHome();
        }
    }

    @Override public void openPlans() {
        leavePlanStart();
        showTab(TAB_PLANS);
    }

    @Override public void editPlan(PlanDraft draft) {
        leavePlanStart();
        partReturnGroup = null;
        partReturnPart = null;
        planDraft = draft;
        showingEditor = true;
        showingPlanDetails = false;
        showingWorkout = false;
        showingLibrary = false;
        showingPlanStart = false;
        setContent(PlanEditorScreen.create(this, data, this, draft));
        highlightTab(TAB_PLANS);
    }

    @Override public void pickExercises(final ExercisePicker.Listener listener) {
        final View overlay = ExercisePicker.overlay(this, data, listener,
                new Runnable() {
                    @Override public void run() {
                        closeExercisePanel();
                    }
                });
        exercisePanel = (ExercisePicker.Panel) overlay.getTag();
        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void closeExercisePanel() {
        exercisePanel = null;
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View child = root.getChildAt(i);
            if (child.getTag() instanceof ExercisePicker.Panel) {
                root.removeViewAt(i);
                return;
            }
        }
    }

    @Override public void openPlan(Models.Plan plan) {
        leavePlanStart();
        partReturnGroup = null;
        partReturnPart = null;
        showingPlanDetails = true;
        planDetailsId = plan.id;
        showingPlanStart = false;
        showingEditor = false;
        showingWorkout = false;
        showingLibrary = false;
        setContent(PlanDetailsScreen.create(this, data, this, plan));
        highlightTab(TAB_PLANS);
    }

    @Override public void dismissPlanStart(Models.Plan plan) {
        leavePlanStart();
        openPlans();
    }

    /**
     * Leaving the start screen any way at all counts as «بعدين»: the button, the back
     * gesture, a tab, a row. Only starting the workout does not. Every path out of the
     * screen goes through here, so there is one place that records it.
     */
    private void leavePlanStart() {
        if (!showingPlanStart) return;
        Models.Plan plan = planStartPlan;
        showingPlanStart = false;
        planStartPlan = null;
        if (plan == null) return;
        java.util.Calendar today = PlanTime.todayOccurrence(plan, System.currentTimeMillis());
        if (today != null) {
            plan.dismissedOn = PlanTime.isoDay(today);
            data.updatePlan(plan);
        }
        PlanAlarms.cancel(this, plan.id);
    }

    @Override public void openPlanStart(Models.Plan plan) {
        partReturnGroup = null;
        partReturnPart = null;
        showingPlanDetails = false;
        showingPlanStart = true;
        planStartPlan = plan;
        showingEditor = false;
        showingWorkout = false;
        showingLibrary = false;
        setContent(PlanStartScreen.create(this, data, this, plan));
        highlightTab(TAB_PLANS);
    }

    @Override public void openGroup(Models.Muscle muscle) {
        leavePlanStart();
        showingWorkout = false;
        showingEditor = false;
        showingPlanStart = false;
        level = 1;
        levelGroup = muscle;
        levelPart = null;
        partReturnGroup = null;
        partReturnPart = null;
        setContent(CatalogScreen.parts(this, data, this, muscle));
        highlightTab(TAB_HOME);
    }

    @Override public void openPart(Models.Muscle muscle, Models.MusclePart part) {
        leavePlanStart();
        showingWorkout = false;
        showingEditor = false;
        showingPlanStart = false;
        level = 2;
        levelGroup = muscle;
        levelPart = part;
        partReturnGroup = muscle;
        partReturnPart = part;
        setContent(CatalogScreen.exercises(this, data, this, muscle, part));
        highlightTab(TAB_HOME);
    }

    @Override public void openWorkout(WorkoutSession session) {
        showingPlanStart = false;
        planStartPlan = null;
        showingWorkout = true;
        showingLibrary = false;
        showingEditor = false;
        showingPlanStart = false;
        workoutSession = session;
        if (session.isFinished()) {
            // The last set of the last exercise: the confetti plays over the page and
            // then the workout leaves, so finishing reads as an end and not a jump.
            Celebration.play(this, new Runnable() {
                @Override public void run() {
                    leaveWorkout();
                }
            });
            return;
        }
        // The exercise screen is the whole screen, whether the workout came from a plan
        // or from the library: he is training on it either way.
        setContent(WorkoutScreen.create(this, data, this, session, closesBackToPart(session)),
                true);
        highlightTab(TAB_HOME);
    }

    private void showTab(int tab) {
        leavePlanStart();
        partReturnGroup = null;
        partReturnPart = null;
        showingWorkout = false;
        showingLibrary = false;
        showingEditor = false;
        showingPlanStart = false;
        showingPlanDetails = false;
        planDetailsId = null;
        switch (tab) {
            case TAB_PLANS:
                setContent(PlansScreen.create(this, data, this));
                break;
            case TAB_ACCOUNT:
                setContent(SettingsScreen.create(this, data, this));
                break;
            default:
                level = 0;
                levelGroup = null;
                levelPart = null;
                setContent(HomeScreen.create(this, data, this));
                break;
        }
        highlightTab(tab);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode,
                                              android.content.Intent result) {
        super.onActivityResult(requestCode, resultCode, result);
        if (resultCode != RESULT_OK || result == null || result.getData() == null) return;
        android.net.Uri uri = result.getData();
        if (requestCode == PlanTransfer.REQUEST_EXPORT) {
            note(exportPlansTo(uri));
        } else if (requestCode == PlanTransfer.REQUEST_IMPORT) {
            note(importPlansFrom(uri));
        } else if (requestCode == PlanTransfer.REQUEST_GYM_CODE) {
            storeGymCode(uri);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                                     int[] granted) {
        super.onRequestPermissionsResult(requestCode, permissions, granted);
        Notifications.rememberAsked(this);
        showTab(TAB_ACCOUNT);
    }

    /** Keeps the picture he picked as his gym code, and redraws the settings page. */
    private void storeGymCode(android.net.Uri uri) {
        java.io.InputStream in = null;
        try {
            in = getContentResolver().openInputStream(uri);
            if (in == null || !GymCode.store(data, in)) {
                note(ArabicText.format(this, R.string.plan_transfer_failed));
            }
        } catch (java.io.IOException e) {
            note(ArabicText.format(this, R.string.plan_transfer_failed));
        } finally {
            closeQuietly(in);
        }
        showTab(TAB_ACCOUNT);
    }

    /** Writes every plan into the file he picked. */
    private CharSequence exportPlansTo(android.net.Uri uri) {
        java.io.OutputStream out = null;
        try {
            out = getContentResolver().openOutputStream(uri);
            if (out == null || !data.exportPlans(out)) {
                return ArabicText.format(this, R.string.plan_transfer_failed);
            }
            return ArabicText.format(this, R.string.plan_export_done);
        } catch (java.io.IOException e) {
            return ArabicText.format(this, R.string.plan_transfer_failed);
        } finally {
            closeQuietly(out);
        }
    }

    /** Reads the plans out of the file he picked, and says what changed. */
    private CharSequence importPlansFrom(android.net.Uri uri) {
        java.io.InputStream in = null;
        try {
            in = getContentResolver().openInputStream(uri);
            int[] counts = in == null ? null : data.importPlans(in);
            if (counts == null) return ArabicText.format(this, R.string.plan_transfer_failed);
            PlanAlarms.syncAll(this, data.plans());
            return ArabicText.format(this, R.string.plan_import_done,
                    ArabicText.digits(counts[0]), ArabicText.digits(counts[1]));
        } catch (java.io.IOException e) {
            return ArabicText.format(this, R.string.plan_transfer_failed);
        } finally {
            closeQuietly(in);
        }
    }

    private static void closeQuietly(java.io.Closeable stream) {
        if (stream == null) return;
        try {
            stream.close();
        } catch (java.io.IOException ignored) {
            // The write already happened or already failed; closing changes neither.
        }
    }

    /** Says what the file operation did, in one line he can dismiss. */
    private void note(CharSequence message) {
        ChoiceDialog.show(this, message,
                new String[]{ArabicText.format(this, R.string.dialog_ok)},
                new ChoiceDialog.Listener() {
                    @Override public void onChoice(int index) {
                        showTab(TAB_ACCOUNT);
                    }
                });
    }

    private void setContent(View screen) {
        setContent(screen, false);
    }

    /** {@code fullScreen} hides the bottom bar, which a plan's workout does. */
    private void setContent(View screen, boolean fullScreen) {
        tabBar.setVisibility(fullScreen ? View.GONE : View.VISIBLE);
        content.removeAllViews();
        content.addView(screen, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void highlightTab(int tab) {
        activeTab = tab;
        for (int i = 0; i < tabLabels.length; i++) {
            int color = i == tab ? Design.TEXT_PRIMARY : Design.TEXT_MUTED;
            tabLabels[i].setTextColor(color);
            ((UiKit.TabIconView) tabIcons[i]).setColor(color);
        }
    }

    @Override public void onBackPressed() {
        if (exercisePanel != null) {
            // The gesture does exactly what the corner link inside the panel does.
            exercisePanel.back();
            return;
        }
        if (showingPlanDetails) {
            openPlans();
            return;
        }
        if (showingPlanStart) {
            leavePlanStart();
            openPlans();
            return;
        }
        if (showingEditor) {
            openPlans();
            return;
        }
        if (showingWorkout) {
            backFromWorkout();
            return;
        }
        if (level == 2 && levelGroup != null) {
            openGroup(levelGroup);
            return;
        }
        if (level == 1) {
            goHome();
            return;
        }
        if (showingLibrary || activeTab != TAB_PLANS) {
            showTab(TAB_PLANS);
            return;
        }
        super.onBackPressed();
    }
}
