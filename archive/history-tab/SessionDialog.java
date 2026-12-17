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

/** Details of one logged session: when, how long, and each exercise with its sets and weight. */
public final class SessionDialog {

    private SessionDialog() {}

    public static void show(final Activity activity, DataStore data, Models.Session session) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS, Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);

        content.addView(UiKit.text(activity, ArabicText.longDate(activity, session.isoDate),
                Dimens.DIALOG_TITLE_SIZE, Design.TEXT_PRIMARY, Design.BOLD));
        content.addView(UiKit.text(activity,
                        ArabicText.format(activity, R.string.history_session_meta, session.focus,
                                ArabicText.digits(session.entries.size()),
                                ArabicText.digits(session.minutes)),
                        Dimens.DIALOG_META_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.WORKOUT_META_TOP_GAP));

        for (Models.SessionEntry entry : session.entries) {
            content.addView(entryLine(activity, data, entry),
                    UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.DIALOG_ITEM_GAP));
        }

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

    /** "· سحب مساعد · ٣ مجموعات · ٣٠ كجم" */
    private static TextView entryLine(Activity activity, DataStore data, Models.SessionEntry entry) {
        Models.Exercise exercise = data.exerciseById(entry.exerciseId);
        String name = exercise == null
                ? entry.exerciseId : ArabicText.choiceLabel(exercise.arabicName);
        StringBuilder line = new StringBuilder("· ").append(name);
        if (entry.sets > 0) {
            line.append(" · ").append(ArabicText.format(activity, R.string.session_sets_value,
                    ArabicText.digits(entry.sets)));
        }
        if (entry.weightKg != null) {
            line.append(" · ").append(ArabicText.format(activity, R.string.session_weight_value,
                    ArabicText.digits(entry.weightKg)));
        }
        return UiKit.text(activity, line.toString(), Dimens.DIALOG_ITEM_SIZE, Design.TEXT_PRIMARY,
                Design.REGULAR);
    }
}
