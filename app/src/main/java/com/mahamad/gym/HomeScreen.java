package com.mahamad.gym;

import android.app.Activity;
import android.view.View;

/**
 * Home: the muscle groups, one row each. A group opens its parts, a part opens
 * its exercises.
 */
public final class HomeScreen {

    private HomeScreen() {}

    public static View create(Activity activity, DataStore data, Navigation navigation) {
        return CatalogScreen.home(activity, data, navigation);
    }
}
