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
    private LinearLayout tabBar;
    private View[] tabIcons = new View[TAB_LABELS.length];
    private TextView[] tabLabels = new TextView[TAB_LABELS.length];
    private int activeTab = TAB_PLANS;
    private boolean showingWorkout;
    private boolean showingLibrary;
    private boolean showingPlanStart;
    private boolean showingEditor;
    /** The plan being written or edited, and which of its three steps is on screen. */
    private PlanDraft planDraft;
    private int planStep;
    /** 0 home (groups), 1 a group's parts, 2 a part's exercises. */
    private int level;
    private Models.Muscle levelGroup;
    private Models.MusclePart levelPart;
    private WorkoutSession workoutSession;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        data = new DataStore(this);
        setUpWindow();
        setContentView(buildRoot());
        PlanAlarms.ensureChannel(this);
        showTab(openPlanFromIntent());
        maybeShowPlanStart();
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
        if (!showingWorkout && !showingLibrary && !showingEditor && !showingPlanStart) {
            showTab(activeTab);
        }
        maybeShowPlanStart();
    }

    /**
     * When he opens the app at a plan's time, the plan comes first: بسم الله, the
     * QR code, then its exercises. Never over a workout he is already in.
     */
    private void maybeShowPlanStart() {
        if (showingWorkout || showingEditor || showingPlanStart) return;
        long now = System.currentTimeMillis();
        for (Models.Plan plan : data.plans()) {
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

        FrameLayout root = new FrameLayout(this);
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

    @Override public void openPlans() {
        showTab(TAB_PLANS);
    }

    @Override public void editPlan(PlanDraft draft, int step) {
        planDraft = draft;
        planStep = step;
        showingEditor = true;
        showingWorkout = false;
        showingLibrary = false;
        showingPlanStart = false;
        setContent(PlanEditorScreen.create(this, data, this, draft, step));
        highlightTab(TAB_PLANS);
    }

    @Override public void openPlanStart(Models.Plan plan) {
        showingPlanStart = true;
        showingEditor = false;
        showingWorkout = false;
        showingLibrary = false;
        setContent(PlanStartScreen.create(this, data, this, plan));
        highlightTab(TAB_PLANS);
    }

    @Override public void openGroup(Models.Muscle muscle) {
        showingWorkout = false;
        showingEditor = false;
        showingPlanStart = false;
        level = 1;
        levelGroup = muscle;
        levelPart = null;
        setContent(CatalogScreen.parts(this, data, this, muscle));
        highlightTab(TAB_HOME);
    }

    @Override public void openPart(Models.Muscle muscle, Models.MusclePart part) {
        showingWorkout = false;
        showingEditor = false;
        showingPlanStart = false;
        level = 2;
        levelGroup = muscle;
        levelPart = part;
        setContent(CatalogScreen.exercises(this, data, this, muscle, part));
        highlightTab(TAB_HOME);
    }

    /**
     * Shows the workout, or its closing screen once it is finished. A finished
     * session is written to history.json exactly once, here.
     */
    @Override public void openSavedWorkout() {
        if (!restoreWorkout()) goHome();
    }

    /**
     * Picks up a workout the app was closed in the middle of, with the sets already
     * done. Only ever called from home's continue row, never on launch.
     */
    private boolean restoreWorkout() {
        WorkoutSession restored = WorkoutSession.restore(data.savedWorkout(), data);
        if (restored == null || restored.isFinished()) {
            if (restored != null) data.clearSavedWorkout();
            return false;
        }
        openWorkout(restored);
        return true;
    }

    @Override public void openWorkout(WorkoutSession session) {
        showingWorkout = true;
        showingLibrary = false;
        showingEditor = false;
        showingPlanStart = false;
        workoutSession = session;
        if (session.isFinished()) {
            data.clearSavedWorkout();
            showTab(TAB_HOME);
            return;
        }
        data.saveWorkout(session.toJson().toString());
        setContent(WorkoutScreen.create(this, data, this, session));
        highlightTab(TAB_HOME);
    }

    private void showTab(int tab) {
        showingWorkout = false;
        showingLibrary = false;
        showingEditor = false;
        showingPlanStart = false;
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

    private void setContent(View screen) {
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
        if (showingPlanStart) {
            openPlans();
            return;
        }
        if (showingEditor) {
            if (planStep > 0) {
                editPlan(planDraft, planStep - 1);
            } else {
                openPlans();
            }
            return;
        }
        if (showingWorkout) {
            goHome();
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
