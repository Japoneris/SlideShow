# Android SlideShow App Prototype Walkthrough

We have successfully implemented the prototype for the Android SlideShow app as a fully native Kotlin and Jetpack Compose project. The implementation matches all P0 requirements and has zero external dependencies on cross-platform frameworks like Expo/React Native.

---

## What Was Built

### 1. Build & Configuration Files
- [settings.gradle.kts](file:///home/japoneris/Code/Python/SlideShow/settings.gradle.kts): Repository and project name settings.
- [build.gradle.kts](file:///home/japoneris/Code/Python/SlideShow/build.gradle.kts): Top-level plugins configuration.
- [app/build.gradle.kts](file:///home/japoneris/Code/Python/SlideShow/app/build.gradle.kts): Declares SDK targets, enables Jetpack Compose, and includes dependencies:
  - **Coil** (`io.coil-kt:coil-compose`) to load and cache local image URIs.
  - **Kotlin Coroutines** for background weather fetching and recursive image scanning.
- [app/src/main/AndroidManifest.xml](file:///home/japoneris/Code/Python/SlideShow/app/src/main/AndroidManifest.xml): Declares permissions (`INTERNET`, `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `WAKE_LOCK`) and uses a native material theme.
- [gradle/wrapper/gradle-wrapper.properties](file:///home/japoneris/Code/Python/SlideShow/gradle/wrapper/gradle-wrapper.properties): Configures standard Gradle 8.7 build wrappers.

### 2. Core Logic & Services
- [WeatherService.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/data/WeatherService.kt): Fetches current weather and a 3-day forecast from the free **Open-Meteo API** on a background thread.
- [ImageLoader.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/data/ImageLoader.kt): Uses Android's **Storage Access Framework (SAF)** to scan directories recursively, tracking subfolders as distinct collections.
- [AppSettings.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/data/AppSettings.kt): Standard settings schema supporting interval timers, sorting, coordinate config, and sleep intervals.

### 3. User Interface Components (Jetpack Compose)
- [MainActivity.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/MainActivity.kt): Persistent settings loader (using `SharedPreferences`), SAF directory launcher, and runtime background thread trigger.
- [MainScreen.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/ui/MainScreen.kt): App router and controller that implements the **Simulated Sleep Mode** (blacking out the screen and intercepting touches, with double-tap override support).
- [FrontpageView.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/ui/FrontpageView.kt): Clock/lock page showcasing date, live clock, custom calendar day grid, daily agenda cards, and weather updates.
- [SlideshowView.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/ui/SlideshowView.kt): Responsive photo frame displaying image pages, handling user skips/scrolls, managing transition timers, and calling `keepScreenOn = true` to prevent tablet standby.
- [SettingsView.kt](file:///home/japoneris/Code/Python/SlideShow/app/src/main/java/com/example/slideshow/ui/SettingsView.kt): UI for choosing target directories, transitions, weather coordinates, and sleep window times.

---

## How to Compile & Run on Android

To compile the prototype, you must have Java 17+ or 21 installed (which you do!), and the Android SDK command-line tools.

### Step 1: Set up the Gradle Wrapper (if not already installed)
To generate the local binary Gradle wrapper, run:
```bash
gradle wrapper
```

### Step 2: Build the Debug APK
Run the following build command in the root directory:
```bash
./gradlew assembleDebug
```
This downloads target libraries and compiles the application, outputting the APK file to:
`app/build/outputs/apk/debug/app-debug.apk`

### Step 3: Install the APK on Your Tablet
Ensure your tablet is connected and has USB Debugging enabled in developer settings. Then install using `adb`:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```
Once installed, launch **SlideShow** from your app drawer. Go to settings and select the folder where Syncthing synchronizes your photographs.
