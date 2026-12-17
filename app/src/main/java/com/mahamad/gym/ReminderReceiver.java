package com.mahamad.gym;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Posts the workout reminder and lines up the next one. */
public final class ReminderReceiver extends BroadcastReceiver {

    @Override public void onReceive(Context context, Intent intent) {
        ReminderScheduler.showNotification(context);
        if (new DataStore(context).settings().reminderEnabled) {
            ReminderScheduler.scheduleNext(context);
        }
    }
}
