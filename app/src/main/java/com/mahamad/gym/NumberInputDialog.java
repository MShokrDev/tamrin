package com.mahamad.gym;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Asks for a whole number, for weights and body numbers. */
public final class NumberInputDialog {

    public interface Listener {
        void onValue(int value);
    }

    /** For values that are not whole, such as a body weight of 67.5 kg. */
    public interface DecimalListener {
        void onValue(double value);
    }

    /** A whole number, such as a height in centimetres. */
    public static void show(final Activity activity, CharSequence title, int initialValue,
                            final int minimum, final int maximum, final Listener listener) {
        showDecimal(activity, title, initialValue, minimum, maximum, new DecimalListener() {
            @Override public void onValue(double value) {
                listener.onValue((int) Math.rint(value));
            }
        });
    }

    /** A number with one decimal, such as a body weight. */
    public static void showDecimal(final Activity activity, CharSequence title, double initialValue,
                                   final int minimum, final int maximum,
                                   final DecimalListener listener) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS, Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);

        content.addView(UiKit.text(activity, title, Dimens.DIALOG_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));

        final EditText field = new EditText(activity);
        field.setText(ArabicText.decimal(initialValue));
        field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        field.setTextColor(Design.TEXT_PRIMARY);
        field.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, Dimens.DIALOG_TITLE_SIZE);
        field.setGravity(Gravity.CENTER);
        field.setBackground(UiKit.roundedBackground(activity, Dimens.WORKOUT_ALTERNATIVE_RADIUS,
                Design.SURFACE_CHIP));
        field.setPadding(0, 0, 0, 0);
        field.setLayoutParams(UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.INPUT_FIELD_HEIGHT),
                Dimens.DIALOG_ITEM_GAP));
        field.setSelectAllOnFocus(true);
        content.addView(field);

        LinearLayout buttons = UiKit.horizontalRow(activity);
        buttons.addView(dialogButton(activity, R.string.settings_cancel, Design.SURFACE_CHIP,
                        Design.TEXT_PRIMARY, new View.OnClickListener() {
                            @Override public void onClick(View view) {
                                dialog.dismiss();
                            }
                        }),
                UiKit.layoutParams(0, Design.dp(activity, Dimens.DIALOG_CLOSE_HEIGHT), 1f));
        View save = dialogButton(activity, R.string.settings_save, Design.TEXT_PRIMARY,
                Design.TEXT_ON_LIGHT, new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        double value = parseDecimal(field.getText().toString(), initialValue,
                                minimum, maximum);
                        dialog.dismiss();
                        listener.onValue(value);
                    }
                });
        LinearLayout.LayoutParams saveParams = UiKit.layoutParams(0,
                Design.dp(activity, Dimens.DIALOG_CLOSE_HEIGHT), 1f);
        saveParams.setMarginStart(Design.dp(activity, Dimens.DAY_CHIP_GAP));
        buttons.addView(save, saveParams);
        content.addView(buttons, UiKit.layoutParamsWithTopMargin(activity,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Dimens.DIALOG_CLOSE_TOP_GAP));

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Design.dp(activity, Dimens.INPUT_DIALOG_WIDTH),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialog.show();
    }

    /** Accepts Arabic-Indic or Western digits and a decimal point, kept inside the range. */
    static double parseDecimal(String text, double fallback, int minimum, int maximum) {
        if (text == null) return fallback;
        StringBuilder western = new StringBuilder();
        boolean point = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character >= '\u0660' && character <= '\u0669') {
                western.append((char) ('0' + (character - '\u0660')));
            } else if (character >= '0' && character <= '9') {
                western.append(character);
            } else if ((character == '.' || character == '\u066B') && !point) {
                western.append('.');
                point = true;
            }
        }
        if (western.length() == 0) return fallback;
        try {
            double value = Double.parseDouble(western.toString());
            return Math.max(minimum, Math.min(maximum, value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Accepts Arabic-Indic or Western digits and keeps the value inside its range. */
    static int parseValue(String text, int fallback, int minimum, int maximum) {
        if (text == null) return fallback;
        StringBuilder western = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character >= '\u0660' && character <= '\u0669') {
                western.append((char) ('0' + (character - '\u0660')));
            } else if (character >= '0' && character <= '9') {
                western.append(character);
            }
        }
        if (western.length() == 0) return fallback;
        try {
            int value = Integer.parseInt(western.toString());
            return Math.max(minimum, Math.min(maximum, value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static TextView dialogButton(Activity activity, int labelRes, int background,
                                         int textColor, View.OnClickListener listener) {
        TextView button = UiKit.text(activity, ArabicText.format(activity, labelRes),
                Dimens.BUTTON_TEXT_SIZE, textColor, Design.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackground(UiKit.roundedBackground(activity,
                Dimens.DIALOG_CLOSE_HEIGHT / 2f, background));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);
        return button;
    }
}
