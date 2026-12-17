---
name: adb-frame
description: Drive a person's Android phone over adb politely, with Frame showing an orange border on their screen the whole time. Use before any adb input on a real phone (taps, typing, keys, opening apps), not for an emulator.
---

# adb-frame

Frame (`io.github.sigmasd.adbframe`) draws an orange border around the phone's screen and shows a
notification while it runs, so the person holding the phone sees it's being used. Taps go through it and
the screen stays on. It ends by itself 3 minutes after the last start.

## Once per phone

Install the APK from https://github.com/sigmaSd/adb-frame/releases/latest, then let it draw over apps and
notify:

```bash
adb install adb-frame.apk
adb shell appops set io.github.sigmasd.adbframe SYSTEM_ALERT_WINDOW allow
adb shell pm grant io.github.sigmasd.adbframe android.permission.POST_NOTIFICATIONS
```

## Every time

1. **Start it before the first input,** and again before each later command (that keeps it 3 more minutes).
   Set the permission each time too: some phones (Xiaomi's HyperOS) switch it back off.

   ```bash
   adb shell "appops set io.github.sigmasd.adbframe SYSTEM_ALERT_WINDOW allow; am start-foreground-service -n io.github.sigmasd.adbframe/.Frame --es text 'Claude is using your phone'"
   ```

2. **Check it's on screen** before tapping, and stop if it isn't. Right after installing, the first start
   can miss: start it once more.

   ```bash
   adb shell dumpsys window windows | grep -A30 'Window{.*adb frame' | grep -q isOnScreen=true
   ```

3. **Stop it when done:** `adb shell am stopservice -n io.github.sigmasd.adbframe/.Frame`

## While driving

- **Check what's in front right before every tap or key**, Back included
  (`adb shell dumpsys activity activities | grep -m1 topResumedActivity`). The person may have switched
  apps since your last look: never send input to an app you didn't mean.
- Open apps with `am start`, not `monkey`: monkey can change settings such as the rotation lock.
- `input text` drops the end of long text: type it in pieces of about 40 characters (spaces as `%s`) and
  read the field back from `uiautomator dump`.
- Find what to tap in `uiautomator dump` (by its text or content-desc) rather than guessing coordinates.
- In share sheets and contact pickers, never tap a person: those send things.
- Android hides the frame over its own file picker and permission dialogs (other apps' overlays aren't
  allowed there). Don't tap through them: ask the person to choose and tap, then go on.
- Keep it short. Someone is holding the phone; finish, stop the frame, and say what you did.
- Screenshots (`screencap`) show their notifications, chats and apps: keep them to yourself unless they
  ask, and never publish one.
