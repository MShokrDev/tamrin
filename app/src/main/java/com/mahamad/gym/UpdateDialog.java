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

    public static void show(final Activity activity, final DataStore data) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS,
                Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);

        fill(activity, data, dialog, content);
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Design.dp(activity, Dimens.DIALOG_WIDTH),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    /** Draws the box from the current state; called again after a check or a download. */
    private static void fill(final Activity activity, final DataStore data, final Dialog dialog,
                             final LinearLayout content) {
        content.removeAllViews();
        content.addView(UiKit.text(activity, ArabicText.format(activity, R.string.update_title),
                Dimens.DIALOG_TITLE_SIZE, Design.TEXT_PRIMARY, Design.BOLD));
        content.addView(info(activity, ArabicText.format(activity, R.string.update_installed,
                ArabicText.digits(AppVersion.name(activity)))));
        content.addView(info(activity, statusText(activity)));

        if (UpdateState.status() == UpdateState.AVAILABLE && !UpdateState.notes().isEmpty()) {
            content.addView(notesBox(activity, UpdateState.notes()));
        }

        final TextView status = info(activity, "");
        status.setVisibility(View.GONE);
        content.addView(status);

        if (UpdateState.status() == UpdateState.AVAILABLE) {
            final boolean canDownload = !UpdateState.apkUrl().isEmpty();
            TextView download = UiKit.primaryButton(activity, ArabicText.format(activity,
                    canDownload ? R.string.update_download : R.string.update_open_page));
            download.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    if (canDownload) {
                        downloadAndInstall(activity, dialog, status);
                    } else {
                        openPage(activity);
                    }
                }
            });
            content.addView(download, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.BUTTON_HEIGHT),
                    Dimens.DIALOG_ITEM_GAP));

            TextView later = secondary(activity, R.string.update_later);
            later.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    data.settings().skippedVersion = UpdateState.version();
                    data.saveSettings();
                    dialog.dismiss();
                }
            });
            content.addView(later, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.BUTTON_HEIGHT),
                    Dimens.DIALOG_ITEM_GAP));
        } else {
            if (UpdateState.status() == UpdateState.FAILED
                    && UpdateState.reason() == UpdateState.REASON_BLOCKED) {
                TextView network = UiKit.primaryButton(activity,
                        ArabicText.format(activity, R.string.update_open_network_settings));
                network.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        openNetworkSettings(activity);
                    }
                });
                content.addView(network, UiKit.layoutParamsWithTopMargin(activity,
                        ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.BUTTON_HEIGHT),
                        Dimens.DIALOG_ITEM_GAP));
            }
            TextView check = UiKit.primaryButton(activity,
                    ArabicText.format(activity, R.string.update_check));
            check.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    UpdateState.set(UpdateState.CHECKING, "", "", "", "");
                    fill(activity, data, dialog, content);
                    UpdateChecker.checkInBackground(activity, data, new Runnable() {
                        @Override public void run() {
                            fill(activity, data, dialog, content);
                        }
                    });
                }
            });
            content.addView(check, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.BUTTON_HEIGHT),
                    Dimens.DIALOG_ITEM_GAP));
        }

        content.addView(modeRow(activity, data, dialog, content));
        content.addView(closeButton(activity, dialog));
    }

    /** «تلقائي» or «يدوي», changed here and stored in settings.json. */
    private static View modeRow(final Activity activity, final DataStore data,
                                final Dialog dialog, final LinearLayout content) {
        LinearLayout row = UiKit.valueRow(activity,
                ArabicText.format(activity, R.string.update_mode_row),
                ArabicText.format(activity, Models.Settings.UPDATE_AUTO
                        .equals(data.settings().updateMode)
                        ? R.string.update_mode_auto : R.string.update_mode_manual));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                ChoiceDialog.show(activity, ArabicText.format(activity, R.string.update_mode_row),
                        new String[]{ArabicText.format(activity, R.string.update_mode_auto),
                                ArabicText.format(activity, R.string.update_mode_manual)},
                        new ChoiceDialog.Listener() {
                            @Override public void onChoice(int index) {
                                data.settings().updateMode = index == 0
                                        ? Models.Settings.UPDATE_AUTO
                                        : Models.Settings.UPDATE_MANUAL;
                                data.saveSettings();
                                fill(activity, data, dialog, content);
                            }
                        });
            }
        });
        return row;
    }

    private static CharSequence statusText(Activity activity) {
        switch (UpdateState.status()) {
            case UpdateState.CHECKING:
                return ArabicText.format(activity, R.string.update_checking);
            case UpdateState.AVAILABLE:
                return ArabicText.format(activity, R.string.update_available,
                        ArabicText.digits(UpdateState.version()));
            case UpdateState.UP_TO_DATE:
                return ArabicText.format(activity, R.string.update_current);
            case UpdateState.FAILED:
                return UpdateText.failure(activity);
            default:
                return ArabicText.format(activity, R.string.update_never);
        }
    }

    /** Notes long enough to need scrolling rather than a box that grows off the screen. */
    private static final int NOTES_SCROLL_OVER = 240;

    /** The release notes, in the language the release wrote them in, scrolled if long. */
    private static View notesBox(Activity activity, String notes) {
        TextView text = UiKit.text(activity, notes, Dimens.DIALOG_ITEM_SIZE, Design.TEXT_PRIMARY,
                Design.REGULAR);
        text.setSingleLine(false);
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        text.setPadding(padding, padding, padding, padding);
        if (notes.length() <= NOTES_SCROLL_OVER) {
            text.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS,
                    Design.BACKGROUND));
            text.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Dimens.DIALOG_ITEM_GAP));
            return text;
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(text, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        int height = Math.round(activity.getResources().getDisplayMetrics().heightPixels
                * NOTES_MAX_HEIGHT_RATIO);
        scroll.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, height, Dimens.DIALOG_ITEM_GAP));
        scroll.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS,
                Design.BACKGROUND));
        return scroll;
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
