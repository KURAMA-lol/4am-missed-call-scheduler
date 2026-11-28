# 4AM Missed Call Scheduler (test prototype)

A small offline Android app that schedules a daily outgoing call at a chosen local time.

## Important limitations

- The alarm and schedule are stored locally; internet is not needed after installation.
- A phone call still needs mobile service/SIM connectivity.
- Android may restrict exact alarms and background call launching depending on OS version and device manufacturer.
- This prototype initiates a call using Android Telecom. It **does not automatically hang up**; Android restricts third-party call termination. Confirm the call UI and end it manually for initial testing.
- Do not use this to call emergency numbers or repeatedly contact anyone without their consent.

## Build

Open this repository in Android Studio, or use the GitHub Actions workflow to build a debug APK. The artifact is named `scheduler-debug-apk`.

Install the APK, grant phone and exact-alarm permissions if prompted, enter the target number and time, and tap **Save daily schedule**. Test with a time a few minutes ahead before relying on 4:00 AM.

## Reliability

The app reschedules after each alarm and restores the schedule after reboot. Disable battery optimization for the app if your device delays alarms. Exact alarm behavior can vary by Android release and manufacturer.