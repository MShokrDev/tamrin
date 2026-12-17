package com.mahamad.gym;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;

/**
 * His gym's code: the barcode picture exactly as it was given, on white so the
 * bars stay black on white and the gym's reader can scan it. The file is read
 * from the data folder first, so he can replace it with a new picture without
 * a new build.
 */
public final class GymCode {

    /** The picture, inside the data folder. */
    public static final String FILE_NAME = "gym-code.jpg";

    private GymCode() {}

    /** The code on its white card, as wide as the page allows. */
    public static LinearLayout create(Activity activity, DataStore data) {
        LinearLayout card = UiKit.verticalColumn(activity);
        card.setGravity(Gravity.CENTER);
        card.setBackground(UiKit.roundedBackground(activity, Dimens.PLAN_CODE_RADIUS, Color.WHITE));
        card.setLayoutParams(UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        Bitmap bitmap = picture(data);
        if (bitmap == null) {
            TextView missing = UiKit.text(activity,
                    ArabicText.format(activity, R.string.plan_code_missing),
                    Dimens.PLAN_QR_TEXT_SIZE, Design.TEXT_MUTED, Design.REGULAR);
            missing.setGravity(Gravity.CENTER);
            missing.setSingleLine(false);
            int padding = Design.dp(activity, Dimens.PLAN_CODE_PADDING);
            missing.setPadding(padding, padding, padding, padding);
            card.addView(missing, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return card;
        }

        ImageView image = new ImageView(activity);
        image.setId(R.id.gym_code);
        image.setImageBitmap(bitmap);
        image.setBackgroundColor(Color.WHITE);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setAdjustViewBounds(true);
        int padding = Design.dp(activity, Dimens.PLAN_CODE_PADDING);
        image.setPadding(padding, padding, padding, padding);
        card.addView(image, UiKit.layoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    /** True when the picture is on the device and readable. */
    public static boolean hasPicture(DataStore data) {
        return picture(data) != null;
    }

    private static Bitmap picture(DataStore data) {
        InputStream in = data.openImage(FILE_NAME);
        if (in == null) return null;
        try {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            return bitmap != null && bitmap.getWidth() > 0 ? bitmap : null;
        } finally {
            try {
                in.close();
            } catch (java.io.IOException ignored) {
                // Nothing to do about a stream that will not close.
            }
        }
    }
}
