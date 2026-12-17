package com.mahamad.gym;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

/** What this build is, and where its editable data lives. */
public final class AboutDialog {

    /** Where the credit line goes when he taps it. */
    static final String REPDB_URL = "https://repdb.co";

    private AboutDialog() {}

    public static void show(final Activity activity, DataStore data) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS, Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);

        content.addView(UiKit.text(activity, ArabicText.format(activity, R.string.about_title,
                        ArabicText.format(activity, R.string.app_name)),
                Dimens.DIALOG_TITLE_SIZE, Design.TEXT_PRIMARY, Design.BOLD));
        String version = AppVersion.name(activity);
        if (version.length() > 0) {
            content.addView(info(activity, ArabicText.format(activity, R.string.about_version,
                    ArabicText.digits(version))));
        }
        content.addView(info(activity, ArabicText.format(activity, R.string.about_counts,
                ArabicText.digits(data.exerciseCount()))));
        content.addView(info(activity, ArabicText.format(activity, R.string.about_purpose)));
        content.addView(credit(activity));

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
        content.addView(close, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.DIALOG_CLOSE_HEIGHT),
                Dimens.DIALOG_CLOSE_TOP_GAP));

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Design.dp(activity, Dimens.DIALOG_WIDTH), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    /**
     * The credit the RepDB licence requires, on screen and openable: the dataset's
     * pictures are used inside this app under its free tier.
     */
    private static TextView credit(final Activity activity) {
        TextView view = info(activity, ArabicText.format(activity, R.string.about_repdb));
        view.setTextColor(Design.TEXT_PRIMARY);
        view.setPaintFlags(view.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        view.setClickable(true);
        view.setFocusable(true);
        view.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View clicked) {
                android.content.Intent intent = new android.content.Intent(
                        android.content.Intent.ACTION_VIEW, android.net.Uri.parse(REPDB_URL));
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(intent);
            }
        });
        return view;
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
}
