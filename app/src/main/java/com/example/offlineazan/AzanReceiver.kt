package com.example.offlineazan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AzanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (!AzanPrefs.isEnabled(context)) return

        AzanScheduler.schedule(context)

        ContextCompat.startForegroundService(
            context,
            Intent(context, AzanService::class.java)
        )
    }
}
