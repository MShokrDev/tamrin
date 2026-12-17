package com.mahamad.gym;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;

/**
 * تحديث التطبيق: the version he is on, what the last check found, the notes of a
 * newer build, and the way to fetch and install it. The dialog redraws itself
 * from {@link UpdateState}, so a check that finishes while it is open shows up.
 */
public final class UpdateDialog {

    /** Notes can be long: this is the most of the box they may take. */
    private static final float NOTES_MAX_HEIGHT_RATIO = 0.28f;

    private UpdateDialog() {}

    /**
     * The row in Settings: check quietly, then either say there is nothing to do or ask
     * the one question. Nothing opens for "you are up to date".
     */
    public static void show(final Activity activity, final DataStore data) {
        if (UpdateState.status() == UpdateState.CHECKING) return;
        UpdateChecker.checkInBackground(activity, data, new Runnable() {
            @Override public void run() {
                answer(activity, data);
            }
        });
    }

    /** One line and one question when there is a newer build; a short word otherwise. */
    private static void answer(final Activity activity, final DataStore data) {
        switch (UpdateState.status()) {
            case UpdateState.AVAILABLE:
                ask(activity, data, ArabicText.format(activity, R.string.update_new),
                        R.string.update_do, new Runnable() {
                            @Override public void run() {
                                openDownload(activity);
                            }
                        });
                return;
            case UpdateState.FAILED:
                if (UpdateState.reason() == UpdateState.REASON_BLOCKED) {
                    ask(activity, data, UpdateText.failure(activity),
                            R.string.update_open_network_settings, new Runnable() {
                                @Override public void run() {
                                    openNetworkSettings(activity);
                                }
                            });
                    return;
                }
                Flash.show(activity, UpdateText.failure(activity));
                return;
            case UpdateState.UP_TO_DATE:
                Flash.show(activity, ArabicText.format(activity, R.string.update_current));
                return;
            default:
                Flash.show(activity, ArabicText.format(activity, R.string.update_never));
        }
    }

    /**
     * The box: one line, «تحديث» and «بعدين». Nothing else is on it, and the download
     * keeps its own progress line for the seconds it needs.
     */
    private static void ask(final Activity activity, final DataStore data, CharSequence line,
                            int actionRes, final Runnable action) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS,
                Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);

        TextView title = UiKit.text(activity, line, Dimens.DIALOG_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD);
        title.setSingleLine(false);
        content.addView(title);

        final TextView status = UiKit.text(activity, "", Dimens.DIALOG_ITEM_SIZE,
                Design.TEXT_MUTED, Design.REGULAR);
        status.setVisibility(View.GONE);
        content.addView(status);

        final TextView doIt = Buttons.primary(activity,
                ArabicText.format(activity, actionRes));
        doIt.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (action != null) {
                    action.run();
                } else {
                    dialog.dismiss();
                }
            }
        });
        content.addView(doIt, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.BUTTON_HEIGHT),
                Dimens.DIALOG_ITEM_GAP));

        TextView later = Buttons.secondary(activity,
                ArabicText.format(activity, R.string.update_later));
        later.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                dialog.dismiss();
            }
        });
        content.addView(later, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.BUTTON_HEIGHT),
                Dimens.DIALOG_ITEM_GAP));

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Design.dp(activity, Dimens.DIALOG_WIDTH),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        pending = new Download(activity, dialog, status);
    }

    /** The box on screen, so the download can put its progress on it. */
    private static Download pending;

    /** The dialog a download reports to: its status line and the box it lives in. */
    private static final class Download {
        private final Activity activity;
        private final Dialog dialog;
        private final TextView status;

        Download(Activity activity, Dialog dialog, TextView status) {
            this.activity = activity;
            this.dialog = dialog;
            this.status = status;
        }
    }

    private static void openDownload(Activity activity) {
        Download download = pending;
        if (download == null) return;
        if (UpdateState.apkUrl().isEmpty()) {
            openPage(activity);
            download.dialog.dismiss();
            return;
        }
        downloadAndInstall(download.activity, download.dialog, download.status);
    }

    /**
     * The screen where this phone allows or blocks an app's network. Only the phone
     * can grant it; the app just takes him there in one tap.
     */
    private static void openNetworkSettings(Activity activity) {
        android.content.Intent details = new android.content.Intent(
                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + activity.getPackageName()));
        details.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            activity.startActivity(details);
        } catch (android.content.ActivityNotFoundException e) {
            // A phone without that screen: the app list is one tap further, never a crash.
            android.content.Intent list = new android.content.Intent(
                    android.provider.Settings.ACTION_APPLICATION_SETTINGS);
            list.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(list);
        }
    }

    /** No asset in the feed: the release page is where he can take the APK himself. */
    private static void openPage(Activity activity) {
        if (UpdateState.pageUrl().isEmpty()) return;
        android.content.Intent intent = new android.content.Intent(
                android.content.Intent.ACTION_VIEW, android.net.Uri.parse(UpdateState.pageUrl()));
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }

    /** Fetches the APK with a visible percentage, then opens the phone's installer. */
    private static void downloadAndInstall(final Activity activity, final Dialog dialog,
                                           final TextView status) {
        status.setVisibility(View.VISIBLE);
        if (!UpdateInstaller.allowed(activity)) {
            status.setText(ArabicText.format(activity, R.string.update_allow_install));
            UpdateInstaller.askForPermission(activity);
            return;
        }
        File folder = ApkProvider.updatesDir(activity);
        if (!folder.exists() && !folder.mkdirs()) {
            status.setText(ArabicText.format(activity, R.string.update_download_failed));
            return;
        }
        final File target = new File(folder, ApkProvider.fileNameFor(UpdateState.version()));
        status.setText(ArabicText.format(activity, R.string.update_downloading,
                ArabicText.digits(0)));
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    // One APK at a time: whatever an older update left behind goes now,
                    // before this download writes its own file.
                    ApkProvider.clear(activity);
                    UpdateChecker.download(UpdateState.apkUrl(), target,
                            new UpdateChecker.Progress() {
                                @Override public void onProgress(final int percent) {
                                    main.post(new Runnable() {
                                        @Override public void run() {
                                            status.setText(ArabicText.format(activity,
                                                    R.string.update_downloading,
                                                    ArabicText.digits(percent)));
                                        }
                                    });
                                }
                            });
                    main.post(new Runnable() {
                        @Override public void run() {
                            dialog.dismiss();
                            UpdateInstaller.install(activity, target);
                        }
                    });
                } catch (final IOException e) {
                    main.post(new Runnable() {
                        @Override public void run() {
                            status.setText(ArabicText.format(activity,
                                    R.string.update_download_failed));
                        }
                    });
                }
            }
        }, "update-download").start();
    }

    private static TextView info(Activity activity, CharSequence text) {
        TextView view = UiKit.text(activity, text, Dimens.DIALOG_ITEM_SIZE, Design.TEXT_MUTED,
                Design.REGULAR);
        view.setSingleLine(false);
        view.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.DIALOG_ITEM_GAP));
        return view;
    }

    private static TextView secondary(Activity activity, int labelRes) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.BUTTON_TEXT_SIZE, Design.TEXT_PRIMARY, Design.MEDIUM);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity, Dimens.BUTTON_HEIGHT / 2f,
                Design.SURFACE_CHIP));
        button.setClickable(true);
        Buttons.press(button);
        button.setFocusable(true);
        return button;
    }

    private static TextView closeButton(final Activity activity, final Dialog dialog) {
        TextView close = UiKit.text(activity, ArabicText.format(activity, R.string.dialog_close),
                Dimens.BUTTON_TEXT_SIZE, Design.TEXT_ON_LIGHT, Design.BOLD);
        close.setGravity(Gravity.CENTER);
        close.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_CLOSE_HEIGHT / 2f,
                Design.TEXT_PRIMARY));
        close.setClickable(true);
        Buttons.press(close);
        close.setFocusable(true);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                dialog.dismiss();
            }
        });
        close.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.DIALOG_CLOSE_HEIGHT),
                Dimens.DIALOG_CLOSE_TOP_GAP));
        return close;
    }
}
