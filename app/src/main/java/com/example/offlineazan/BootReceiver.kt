package com.example.offlineazan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (AzanPrefs.isEnabled(context)) {
            AzanScheduler.schedule(context)
        }
    }
}
