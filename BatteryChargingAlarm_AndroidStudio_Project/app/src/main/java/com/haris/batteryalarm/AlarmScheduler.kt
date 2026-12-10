package com.haris.batteryalarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmScheduler {
    fun schedule(context: Context) {
        val prefs=context.getSharedPreferences("settings",Context.MODE_PRIVATE)
        val am=context.getSystemService(AlarmManager::class.java)
        val pi=PendingIntent.getBroadcast(context,100,Intent(context,CheckAlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi)
        if (!prefs.getBoolean("enabled",true)) return
        // Recheck every 15 minutes. No foreground service or permanent notification.
        val first=System.currentTimeMillis()+60_000L
        if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,first,pi)
        else am.set(AlarmManager.RTC_WAKEUP,first,pi)
    }
    fun scheduleNext(context: Context) {
        val prefs=context.getSharedPreferences("settings",Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled",true)) return
        val am=context.getSystemService(AlarmManager::class.java)
        val pi=PendingIntent.getBroadcast(context,100,Intent(context,CheckAlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val next=System.currentTimeMillis()+15*60_000L
        if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi)
        else am.set(AlarmManager.RTC_WAKEUP,next,pi)
    }
}
