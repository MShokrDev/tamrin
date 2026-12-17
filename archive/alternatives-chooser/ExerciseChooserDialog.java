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

import java.util.List;

/**
 * Asks which version of an exercise to do: the one plan.json names, or one of
 * the pack's alternatives for it. Every option shows its drawing, name and
 * prescription, and picking one is what the workout then opens on.
 */
public final class ExerciseChooserDialog {

    /** Called with the exercise he picked. */
    public interface Listener {
        void onExerciseChosen(Models.Exercise exercise);
    }

    private ExerciseChooserDialog() {}

    public static void show(final Activity activity, final DataStore data, CharSequence title,
                            final List<Models.Exercise> options, int sets, String reps,
                            final Listener listener) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout content = UiKit.verticalColumn(activity);
        content.setBackground(UiKit.roundedBackground(activity, Dimens.DIALOG_RADIUS, Design.SURFACE_CARD));
        int padding = Design.dp(activity, Dimens.DIALOG_PADDING);
        content.setPadding(padding, padding, padding, padding);

        content.addView(UiKit.text(activity, title, Dimens.DIALOG_TITLE_SIZE,
                Design.TEXT_PRIMARY, Design.BOLD));
        content.addView(UiKit.text(activity,
                        ArabicText.format(activity, R.string.chooser_hint),
                        Dimens.DIALOG_META_SIZE, Design.TEXT_MUTED, Design.REGULAR),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Dimens.DIALOG_ITEM_GAP));

        for (final Models.Exercise option : options) {
            View row = optionRow(activity, data, option, sets, reps);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    dialog.dismiss();
                    listener.onExerciseChosen(option);
                }
            });
            content.addView(row, UiKit.layoutParamsWithTopMargin(activity,
                    ViewGroup.LayoutParams.MATCH_PARENT, Design.dp(activity, Dimens.ROW_HEIGHT),
                    Dimens.DIALOG_ITEM_GAP));
        }

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Design.dp(activity, Dimens.DIALOG_WIDTH), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static View optionRow(Activity activity, DataStore data, Models.Exercise option,
                                  int sets, String reps) {
        LinearLayout row = UiKit.horizontalRow(activity);
        row.setClickable(true);
        row.setFocusable(true);
        row.addView(UiKit.artTile(activity, data, option, Dimens.ROW_TILE_SIZE,
                Dimens.ROW_TILE_RADIUS, Dimens.ROW_TILE_PADDING));

        LinearLayout textColumn = UiKit.verticalColumn(activity);
        textColumn.setGravity(Gravity.CENTER_VERTICAL);
        textColumn.addView(UiKit.fixedText(activity, ArabicText.choiceLabel(option.arabicName),
                Dimens.ROW_TITLE_SIZE, Design.TEXT_PRIMARY, Design.BOLD, Dimens.ROW_TITLE_BOX));
        textColumn.addView(UiKit.fixedText(activity, prescription(activity, option, sets, reps),
                        Dimens.ROW_SUBTITLE_SIZE, Design.TEXT_MUTED, Design.REGULAR,
                        Dimens.ROW_SUBTITLE_BOX),
                UiKit.layoutParamsWithTopMargin(activity, ViewGroup.LayoutParams.MATCH_PARENT,
                        Design.dp(activity, Dimens.ROW_SUBTITLE_BOX), Dimens.ROW_TITLE_SUBTITLE_GAP));
        LinearLayout.LayoutParams columnParams = UiKit.layoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        columnParams.setMarginStart(Design.dp(activity, Dimens.ROW_TEXT_INSET));
        row.addView(textColumn, columnParams);
        return row;
    }

    /**
     * "الأصلي · ٣ مجموعات × ٨-١٠". Both versions of an exercise carry the same
     * name, so the tag is what tells them apart, and the prescription is the
     * slot's: a substitute does the same sets and reps as the exercise it replaces.
     */
    private static String prescription(Activity activity, Models.Exercise exercise, int sets,
                                       String reps) {
        int tag = exercise.isAlternative()
                ? R.string.chooser_tag_alternative
                : R.string.chooser_tag_original;
        String planned = ArabicText.format(activity, R.string.row_sets_reps,
                ArabicText.digits(sets), ArabicText.leftToRight(ArabicText.digits(reps)));
        return ArabicText.format(activity, R.string.chooser_option_line,
                ArabicText.format(activity, tag), planned);
    }
}
