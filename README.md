# me.pitstopo.ar

This is an Android app. The app is empty now. The goal is to control Spotify from an Android device.

## Requirements

Use a Linux computer with these tools:

- JDK 25
- Gradle 9.9
- Android SDK with the Android 36 platform and build tools 36.0.0
- An Android phone with USB debugging, and a USB cable, for the run steps

You can use SDKMAN to install Java and Gradle.

## Set up the environment

1. Install JDK 25.
2. Install Gradle 9.9.
3. Install Android SDK command line tools.
4. Install the SDK parts:

```
sdkmanager "platforms;android-36" "build-tools;36.0.0"
```

5. Set `ANDROID_HOME` to the SDK folder:

```
export ANDROID_HOME=$HOME/Android/Sdk
```

6. Add this line to `~/.zshrc` or `~/.bashrc`. Then open a new terminal.

## Develop

Main files:

- Kotlin code: `src/main/java/me/pitstopo/ar/MainActivity.kt`
- App manifest: `src/main/AndroidManifest.xml`
- Build file: `build.gradle.kts`
- Settings file: `settings.gradle.kts`

Use this loop after each change:

1. Save the file.
2. Connect the phone. See "Run" for device setup.
3. Build and install the new app:

```
gradle installDebug --no-daemon
```

4. Start the app:

```
adb shell am start -n me.pitstopo.ar/.MainActivity
```

5. Look at the phone screen. The screen now shows your change.
6. See log messages and errors:

```
adb logcat
```

Press Ctrl+C to stop logcat.

If the build fails, read the error text in the terminal. Gradle shows the file and the line. Fix the file. Run step 3 again.

If a change does not appear, run:

```
gradle clean installDebug --no-daemon
```

Gradle reads `build.gradle.kts` and `settings.gradle.kts` on the next command. When you change a version, Gradle downloads the new file. You do not need an extra step. When you change the application ID, remove the old app from the phone first.

Keep one Git commit for each case in `spec.md`.

## Build

Open a terminal in the project folder. Run:

```
gradle assembleDebug --no-daemon
```

The APK is at:

```
build/outputs/apk/debug/me.pitstopo.ar-debug.apk
```

## Run

1. Enable USB debugging on the phone.
2. Connect the phone to the computer with a USB cable.
3. Check the connection:

```
adb devices
```

4. Install the APK:

```
adb install -r build/outputs/apk/debug/me.pitstopo.ar-debug.apk
```

5. Start the app:

```
adb shell monkey -p me.pitstopo.ar -c android.intent.category.LAUNCHER 1
```

You can use an Android emulator instead of a phone.
