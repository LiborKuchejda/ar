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

- Kotlin code: `src/main/java/me/pitstopo/ar/MainActivity.kt`
- App manifest: `src/main/AndroidManifest.xml`
- Build file: `build.gradle.kts`

After each code change, run the build command below. Keep one Git commit for each case in `spec.md`.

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
