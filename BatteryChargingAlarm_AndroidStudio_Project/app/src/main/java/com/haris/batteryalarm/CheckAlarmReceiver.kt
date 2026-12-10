package com.haris.batteryalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.BatteryManager

class CheckAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs=context.getSharedPreferences("settings",Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled",true)) return
        val battery=context.registerReceiver(null,android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level=battery?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1) ?: -1
        val scale=battery?.getIntExtra(BatteryManager.EXTRA_SCALE,100) ?: 100
        if(level>=0) {
            val percent=level*100/scale
            val custom=prefs.getInt("percent",80)
            val full=prefs.getBoolean("full",true)
            val last=prefs.getInt("last_triggered",-1)
            val target=if(full && percent>=100) 100 else custom
            if(percent>=target && last!=target) {
                prefs.edit().putInt("last_triggered",target).apply()
                val sound=prefs.getString("sound",null)?.let(Uri::parse)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                try {
                    val mp=MediaPlayer()
                    mp.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
                    mp.setDataSource(context,sound)
                    val vol=prefs.getInt("volume",75)/100f
                    mp.setVolume(vol,vol)
                    mp.setOnCompletionListener { it.release() }
                    mp.prepare()
                    mp.start()
                } catch (_: Exception) {}
            }
            if(percent < custom && percent < 100) prefs.edit().putInt("last_triggered",-1).apply()
        }
        AlarmScheduler.scheduleNext(context)
    }
}
