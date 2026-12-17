package com.mahamad.gym;

import android.app.Activity;
import android.view.View;

/**
 * Home: the muscle groups, one row each. A group opens its parts, a part opens
 * its exercises.
 */
public final class HomeScreen {

    private HomeScreen() {}

    /**
     * @param todayIndex index into {@link ArabicText#DAY_CODES} for today, used only
     *                   to pick the training day the header's start action runs
     */
    public static View create(Activity activity, DataStore data, Navigation navigation,
                              int todayIndex) {
        return CatalogScreen.home(activity, data, navigation, data.todayOrNextDay(todayIndex));
    }
}
