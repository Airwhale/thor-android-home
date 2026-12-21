# Thor Android Home

A small Android helper app for the **AYN Thor** dual-screen handheld running ES-DE as its home screen. It has two jobs.

## 1. Google UI on both screens

When ES-DE (through a home app such as Mjolnir) is the default home, there is no easy way back to the stock Android launcher. Opening this app's icon starts the stock launcher (Launcher3 Quickstep) on the top screen and its secondary-display launcher on every other screen. Both screens switch to the normal Google UI at once.

Press Home to go back to ES-DE.

## 2. RetroArch launcher shim for ES-DE

RetroArch 1.22 on Android has a bug: if RetroArch is still open in the background and is asked to open a different game, it tries to restart itself, fails, and quits. In ES-DE the first launch after another RetroArch game bounces straight back to the menu.

`RetroArchLaunch` sits between ES-DE and RetroArch:

1. It closes a RetroArch left in the background (`killBackgroundProcesses`).
2. It forwards ES-DE's launch intent unchanged to RetroArch on the same display.
3. It sends it once more a moment later, in case the first one landed while the old copy was still shutting down.

It also fixes one ES-DE detail. ES-DE builds the RetroArch config and core paths from `%ANDROIDPACKAGE%`, which expands to the package that was actually launched (this one). The shim rewrites those paths back to `com.retroarch.aarch64` before passing them on. Without that, RetroArch hangs on a black screen.

### Hooking it into ES-DE

Copy [`esde/es_find_rules.xml`](esde/es_find_rules.xml) to `ES-DE/custom_systems/es_find_rules.xml` and restart ES-DE. It puts the shim first in the RetroArch rule, with stock RetroArch as the fallback if this app isn't installed. Delete the file to undo.

## Install

Download `AndroidHome.apk` from [Releases](../../releases) and install it, or run `adb install AndroidHome.apk`.

## Build

`build.sh` builds and signs the APK without Gradle, using only the Android SDK command-line tools (aapt2, javac, d8, zipalign, apksigner). It expects a portable JDK 17 and SDK under `C:\game\tools\android-build`; change the `T=` line to point at yours. A signing key is created on the first build and is never committed.

Target SDK 33, minimum SDK 26.

## Licence

MIT
