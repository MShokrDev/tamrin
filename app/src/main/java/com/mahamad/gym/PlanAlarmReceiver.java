package com.mahamad.gym;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Fires at the plan's lead time and shows the reminder. */
public final class PlanAlarmReceiver extends BroadcastReceiver {

    @Override public void onReceive(Context context, Intent intent) {
        String planId = intent.getStringExtra(PlanAlarms.EXTRA_PLAN_ID);
        if (planId == null) return;
        Models.Plan plan = new DataStore(context).planById(planId);
        if (plan == null) return; // the plan was deleted while the alarm waited
        PlanAlarms.notifyNow(context, plan);
    }
}
