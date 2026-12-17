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

/** A short list of options to pick one from. */
public final class ChoiceDialog {

    public interface Listener {
        void onChoice(int index);
    }

    private ChoiceDialog() {}

    public static void show(final Activity activity, CharSequence title, String[] options,
                            final Listener listener) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS, Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);
        content.addView(UiKit.text(activity, title, Dimens.DIALOG_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            TextView option = UiKit.text(activity, options[i], Dimens.SETTINGS_LABEL_SIZE,
                    Design.TEXT_PRIMARY, Design.REGULAR);
            option.setGravity(Gravity.CENTER);
            option.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_ALTERNATIVE_RADIUS,
                    Design.SURFACE_CHIP));
            option.setClickable(true);
            option.setFocusable(true);
            option.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    dialog.dismiss();
                    listener.onChoice(index);
                }
            });
            content.addView(option, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Design.dp(activity, Dimens.DIALOG_CLOSE_HEIGHT), Dimens.DIALOG_ITEM_GAP));
        }

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Design.dp(activity, Dimens.DIALOG_WIDTH), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }
}
