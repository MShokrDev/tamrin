package com.mahamad.gym;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Alarms do not survive a restart, so the phone coming back up sets them again.
 * A reminder whose moment passed while the phone was off is shown right away.
 */
public final class BootReceiver extends BroadcastReceiver {

    @Override public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        DataStore data = new DataStore(context);
        PlanAlarms.syncAll(context, data.plans());
    }
}
