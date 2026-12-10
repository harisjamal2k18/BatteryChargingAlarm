# Battery Charging Alarm (Kotlin)

Open this folder in Android Studio and let Gradle sync. Run on your Android phone.

Features:
- Custom threshold percentage from 1 to 100
- Separate 100% full-charge alert toggle
- System alarm ringtone picker
- Playback volume slider
- Enable/disable alarm
- Re-schedules after device reboot
- No foreground service and no ongoing notification
- Offline settings, no account or network required

## Important Android limitation
This project deliberately does not use a persistent foreground service. It uses an AlarmManager check, initially after 1 minute and then approximately every 15 minutes while enabled. Android Doze, manufacturer battery management, and exact-alarm restrictions can delay checks. Therefore this no-service design cannot promise an immediate alert at the exact percentage. If you need reliably immediate threshold detection, Android generally requires a continuously registered battery-change listener or a foreground service, which conflicts with the no-persistent-background requirement.

The Android system may require the user to grant "Alarms & reminders" access for exact scheduling. The app offers a button to open that setting, but its default checks are inexact and power-friendly.

Custom alarm audio is played with the selected URI. Volume is an app playback multiplier and does not change the phone's global alarm volume.

This is a clean starter project. Build/install it, then test while charging and with battery optimization enabled/disabled on your device.
