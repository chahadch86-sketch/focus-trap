package com.focustrap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED &&
            context.getSharedPreferences("focus", Context.MODE_PRIVATE).getBoolean("enabled",false)) {
            AlarmScheduler.schedule(context)
        }
    }
}
