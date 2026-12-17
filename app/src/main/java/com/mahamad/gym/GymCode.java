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
 * His gym's code: the picture he picked himself, on white so the bars stay black
 * on white and the gym's reader can scan it. Nothing is shipped in the app; the
 * picture lives in the data folder and is optional. With no picture there is no
 * code area at all.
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

    /** The file his picture is kept in, inside the data folder's images. */
    public static java.io.File file(DataStore data) {
        return new java.io.File(new java.io.File(data.dataFolder(), "images"), FILE_NAME);
    }

    /** True when he has set a picture. */
    public static boolean hasPicture(DataStore data) {
        return picture(data) != null;
    }

    /** Copies the picture he picked into the data folder, replacing any old one. */
    public static boolean store(DataStore data, InputStream in) {
        java.io.File target = file(data);
        java.io.File folder = target.getParentFile();
        if (folder != null && !folder.isDirectory() && !folder.mkdirs()) return false;
        java.io.OutputStream out = null;
        try {
            out = new java.io.FileOutputStream(target);
            byte[] buffer = new byte[8 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            return true;
        } catch (java.io.IOException e) {
            return false;
        } finally {
            try {
                if (out != null) out.close();
            } catch (java.io.IOException ignored) {
                // The write already happened or already failed.
            }
        }
    }

    /** Takes his picture away; the start screen goes back to بسم الله only. */
    public static void clear(DataStore data) {
        java.io.File target = file(data);
        if (target.isFile() && !target.delete()) {
            android.util.Log.w("GymCode", "could not delete " + target);
        }
    }

    private static Bitmap picture(DataStore data) {
        java.io.File target = file(data);
        if (!target.isFile()) return null;
        Bitmap bitmap = BitmapFactory.decodeFile(target.getAbsolutePath());
        return bitmap != null && bitmap.getWidth() > 0 ? bitmap : null;
    }
}
