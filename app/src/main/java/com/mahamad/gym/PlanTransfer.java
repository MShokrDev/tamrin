package com.mahamad.gym;

import android.app.Activity;
import android.content.Intent;

/**
 * Moving his plans in and out as a file.
 *
 * <p>JSON, the same shape plans.json already has: the app reads and writes it
 * without a library, he can open it in any text editor, and a round trip loses
 * nothing. The file goes through Android's own document picker, so it lands in
 * his Downloads folder and comes back from wherever he keeps it, with no storage
 * permission and no network.</p>
 */
public final class PlanTransfer {

    /** What the exported file is called before he renames it. */
    public static final String DEFAULT_FILE_NAME = "tamrin-plans.json";
    public static final String MIME_TYPE = "application/json";

    public static final int REQUEST_EXPORT = 7101;
    public static final int REQUEST_IMPORT = 7102;
    public static final int REQUEST_GYM_CODE = 7103;

    private PlanTransfer() {}

    /** Lets him choose where the file goes. */
    public static Intent exportIntent(String suggestedName) {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(MIME_TYPE);
        intent.putExtra(Intent.EXTRA_TITLE, suggestedName);
        return intent;
    }

    /** Lets him pick a file to read plans from. */
    public static Intent importIntent() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[]{MIME_TYPE, "text/plain", "application/octet-stream"});
        return intent;
    }

    /**
     * His gym code comes from his pictures, not from a folder browser: Android's own
     * photo picker on 13 and later, the gallery on older phones.
     */
    public static Intent gymCodeIntent() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            Intent picker = new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES);
            picker.setType("image/*");
            return picker;
        }
        Intent gallery = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        gallery.setType("image/*");
        return gallery;
    }

    /**
     * Opens the photo picker, and only falls back to the file browser when the phone
     * has no picker at all, so he never lands in a folder list by default.
     */
    public static void startGymCodePicker(android.app.Activity activity) {
        try {
            activity.startActivityForResult(gymCodeIntent(), REQUEST_GYM_CODE);
        } catch (android.content.ActivityNotFoundException e) {
            Intent fallback = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            fallback.addCategory(Intent.CATEGORY_OPENABLE);
            fallback.setType("image/*");
            activity.startActivityForResult(fallback, REQUEST_GYM_CODE);
        }
    }

    /** Runs a picker, keeping the activity's result for {@link MainActivity}. */
    public static void start(Activity activity, Intent intent, int requestCode) {
        activity.startActivityForResult(intent, requestCode);
    }
}
