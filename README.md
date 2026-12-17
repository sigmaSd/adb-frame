# Phone border

A colored frame around an Android phone's screen while an assistant drives it over adb, so you can see it.
Taps go through it, and the screen stays on while it shows. It goes away 3 minutes after the last start.

```bash
adb shell appops set io.github.sigmasd.phoneborder SYSTEM_ALERT_WINDOW allow
adb shell am start-foreground-service -n io.github.sigmasd.phoneborder/.Border
adb shell am stopservice -n io.github.sigmasd.phoneborder/.Border
```

Build: `./gradlew assembleDebug`.
