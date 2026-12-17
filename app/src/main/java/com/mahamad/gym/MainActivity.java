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

    static final int REQUEST_NOTIFICATIONS = 42;

    private static final int[] TAB_LABELS = {
            R.string.nav_home, R.string.nav_progress, R.string.nav_history, R.string.nav_account};

    private DataStore data;
    private FrameLayout content;
    private LinearLayout tabBar;
    private View[] tabIcons = new View[TAB_LABELS.length];
    private TextView[] tabLabels = new TextView[TAB_LABELS.length];
    private int activeTab = TAB_HOME;
    private boolean showingWorkout;
    private boolean showingLibrary;
    private WorkoutSession workoutSession;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        data = new DataStore(this);
        setUpWindow();
        setContentView(buildRoot());
        if (!restoreWorkout()) showTab(TAB_HOME);
    }

    @Override protected void onResume() {
        super.onResume();
        if (data == null) return;
        data.reload();
        if (data.settings().reminderEnabled) ReminderScheduler.scheduleNext(this);
        if (!showingWorkout && !showingLibrary) showTab(activeTab);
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
     * Shows the workout, or its closing screen once it is finished. A finished
     * session is written to history.json exactly once, here.
     */
    /** Picks up a workout the app was closed in the middle of, with the sets already done. */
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
        workoutSession = session;
        if (session.isFinished()) {
            if (!session.isLogged()) {
                data.logSession(session.buildLog(this, data));
                session.markLogged();
            }
            data.clearSavedWorkout();
            setContent(WorkoutFinishedScreen.create(this, data, this, session));
        } else {
            data.saveWorkout(session.toJson().toString());
            setContent(WorkoutScreen.create(this, data, this, session));
        }
        highlightTab(TAB_HOME);
    }

    @Override public void openLibrary() {
        showingLibrary = true;
        showingWorkout = false;
        setContent(ExercisesScreen.create(this, data, this));
        highlightTab(TAB_HOME);
    }

    @Override public void showSessionDetails(Models.Session session) {
        SessionDialog.show(this, data, session);
    }

    private void showTab(int tab) {
        showingWorkout = false;
        showingLibrary = false;
        switch (tab) {
            case TAB_HISTORY:
                setContent(HistoryScreen.create(this, data, this));
                break;
            case TAB_PROGRESS:
                setContent(ProgressScreen.create(this, data, this));
                break;
            case TAB_ACCOUNT:
                setContent(SettingsScreen.create(this, data, this));
                break;
            default:
                setContent(HomeScreen.create(this, data, this, ArabicText.todayDayIndex()));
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

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                                    int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_NOTIFICATIONS) return;
        boolean granted = grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;
        if (granted) {
            data.settings().reminderEnabled = true;
            data.saveSettings();
            ReminderScheduler.setEnabled(this, true);
        } else {
            android.widget.Toast.makeText(this,
                    ArabicText.format(this, R.string.reminder_permission_needed),
                    android.widget.Toast.LENGTH_LONG).show();
        }
        showTab(TAB_ACCOUNT);
    }

    @Override public void onBackPressed() {
        if (showingWorkout || showingLibrary || activeTab != TAB_HOME) {
            showTab(TAB_HOME);
            return;
        }
        super.onBackPressed();
    }
}
