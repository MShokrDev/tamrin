package com.mahamad.gym;

import android.app.Activity;
import android.view.View;

/**
 * Home: every exercise in the catalog, grouped by muscle and part. Tapping one
 * opens it, the same way a row does everywhere else.
 */
public final class HomeScreen {

    private HomeScreen() {}

    /**
     * @param todayIndex index into {@link ArabicText#DAY_CODES} for today, used only
     *                   to pick the training day the header's start action runs
     */
    public static View create(Activity activity, DataStore data, Navigation navigation,
                              int todayIndex) {
        return CatalogScreen.create(activity, data, navigation, data.todayOrNextDay(todayIndex));
    }
}
