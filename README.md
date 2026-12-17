# adb-frame

**Frame** draws an orange border around an Android phone's screen while something drives it over adb, an
AI assistant say, so the person holding the phone can see it. A skill tells the assistant how to use it.

<img src="docs/screenshot.png" width="240" alt="Frame's orange border around a phone screen">

## Get it

Download the APK from [Releases](https://github.com/sigmaSd/adb-frame/releases/latest), then:

```bash
adb install adb-frame.apk
adb shell appops set io.github.sigmasd.adbframe SYSTEM_ALERT_WINDOW allow
adb shell pm grant io.github.sigmasd.adbframe android.permission.POST_NOTIFICATIONS
```

For Claude Code and other agents, copy [`skill/`](skill/SKILL.md) into your skills folder
(`~/.claude/skills/adb-frame/`).

## Features

- A border around the whole screen and an ongoing notification ("Your phone is being used over adb", or your
  own text with `--es text`)
- Taps go through it, and the screen stays on while it shows
- Ends by itself 3 minutes after the last start, so a stopped assistant doesn't leave it on
- 20 KB, no permissions beyond drawing over apps and notifications

```bash
adb shell am start-foreground-service -n io.github.sigmasd.adbframe/.Frame --es text 'Claude is using your phone'
adb shell am stopservice -n io.github.sigmasd.adbframe/.Frame
```

## Build

```bash
./gradlew assembleRelease
```

## License

GPL-3.0
