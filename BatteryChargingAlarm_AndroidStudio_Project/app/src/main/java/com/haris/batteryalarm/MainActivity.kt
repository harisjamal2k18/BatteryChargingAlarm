package com.haris.batteryalarm

import android.app.Activity
import android.app.AlertDialog
import android.content.*
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.widget.*
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private lateinit var percent: EditText
    private lateinit var volume: SeekBar
    private lateinit var volumeText: TextView
    private lateinit var status: TextView
    private var soundUri: Uri? = null
    private var player: MediaPlayer? = null

    private val soundPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            soundUri = result.data?.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            prefs.edit().putString("sound", soundUri?.toString()).apply()
            Toast.makeText(this, "Alarm sound saved", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundUri = prefs.getString("sound", null)?.let(Uri::parse)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 24)
        }
        fun label(s: String) { layout.addView(TextView(this).apply { text=s; textSize=17f; setPadding(0,18,0,8) }) }
        layout.addView(TextView(this).apply { text="Battery Charging Alarm"; textSize=24f; setPadding(0,0,0,18) })
        status = TextView(this).apply { textSize=16f }
        layout.addView(status)
        label("Custom alert percentage (1 to 100)")
        percent = EditText(this).apply {
            inputType=android.text.InputType.TYPE_CLASS_NUMBER
            setText(prefs.getInt("percent", 80).toString())
            hint="80"
        }
        layout.addView(percent)
        label("Alarm playback volume")
        volumeText = TextView(this)
        layout.addView(volumeText)
        volume = SeekBar(this).apply {
            max=100; progress=prefs.getInt("volume", 75)
            setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) { volumeText.text="$p%" }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) { prefs.edit().putInt("volume", progress).apply() }
            })
        }
        layout.addView(volume)
        val full = CheckBox(this).apply { text="Alarm at 100%"; isChecked=prefs.getBoolean("full", true) }
        layout.addView(full)
        val enabled = CheckBox(this).apply { text="Enable charging alarm"; isChecked=prefs.getBoolean("enabled", true) }
        layout.addView(enabled)
        fun button(s: String, action: () -> Unit) {
            layout.addView(Button(this).apply { text=s; setOnClickListener { action() } })
        }
        button("Choose custom ringtone") {
            val intent=Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_ALARM)
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose charging alarm")
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, soundUri)
            }
            soundPicker.launch(intent)
        }
        button("Test alarm sound") { playAlarm() }
        button("Save settings and enable") {
            val n=percent.text.toString().toIntOrNull()
            if (n == null || n !in 1..100) {
                percent.error="Enter a value from 1 to 100"
                return@button
            }
            prefs.edit().putInt("percent",n).putBoolean("full",full.isChecked)
                .putBoolean("enabled",enabled.isChecked).putInt("volume",volume.progress).apply()
            AlarmScheduler.schedule(this)
            Toast.makeText(this,"Settings saved",Toast.LENGTH_LONG).show()
            refreshBattery()
        }
        button("Allow exact alarm (optional)") {
            if (Build.VERSION.SDK_INT >= 31 && !getSystemService(android.app.AlarmManager::class.java).canScheduleExactAlarms()) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            } else Toast.makeText(this,"Exact alarm permission is available",Toast.LENGTH_SHORT).show()
        }
        setContentView(ScrollView(this).apply { addView(layout) })
        refreshBattery()
    }

    private fun refreshBattery() {
        val b=registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level=b?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1) ?: -1
        val scale=b?.getIntExtra(BatteryManager.EXTRA_SCALE,100) ?: 100
        status.text="Current battery: ${if(level>=0) level*100/scale else "?"}%"
    }

    private fun playAlarm() {
        try {
            player?.release()
            val uri=soundUri ?: android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
            player=MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                setDataSource(this@MainActivity,uri)
                setVolume(volume.progress/100f,volume.progress/100f)
                setOnCompletionListener { it.release(); player=null }
                prepare()
                start()
            }
        } catch (e: Exception) {
            Toast.makeText(this,"Could not play selected sound",Toast.LENGTH_SHORT).show()
        }
    }
    override fun onDestroy() { player?.release(); super.onDestroy() }
}
