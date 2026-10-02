# SlideShow — Android App

## Build & Run

```bash
./gradlew assembleDebug     # debug APK → app/build/outputs/apk/debug/
./gradlew installDebug      # build + adb install
./gradlew lintDebug         # Android lint checks
```

Requires JDK 21, Android SDK (`sdk.dir` in `local.properties`).

## Stack

- **Language:** Kotlin 1.9.23, **UI:** Jetpack Compose (BOM 2024.02.02), **Image loading:** Coil 2.6, **Async:** kotlinx-coroutines
- **Weather:** raw `HttpURLConnection` → Open-Meteo API (free, no key), **Settings:** `SharedPreferences`
- **minSdk** 26, **targetSdk/compileSdk** 34, **Gradle** 8.7, **AGP** 8.3.2
- No network libs (OkHttp/Retrofit)

## Source layout

```
app/src/main/java/com/example/slideshow/
├── MainActivity.kt        # entrypoint: SAF picker, settings load/save, image scan
├── data/
│   ├── AppSettings.kt     # data class + SortOrder enum (NAME, DATE_ADDED, DATE_IMAGE, RANDOM)
│   ├── ImageLoader.kt     # recursive SAF directory scan → List<ImageItem>
│   └── WeatherService.kt  # Open-Meteo → WeatherInfo + 5-day forecast
└── ui/
    ├── MainScreen.kt      # router (FRONTPAGE/SETTINGS) + drawer + sleep overlay
    ├── FrontpageView.kt   # slideshow+dashboard: auto-advance + clock/weather/calendar + controls
    └── SettingsView.kt    # folder, interval, sort, weather, sleep, datetime config
```

## Architecture

- `MainActivity` stores settings + image list as `mutableStateOf`; passes them to `MainScreen`
- `MainScreen` sorts/shuffles images based on `settings.sortOrder` (with fresh `Random.nextLong()` seed each app start for RANDOM)
- `currentImageIndex` lives in `MainScreen` (not `FrontpageView`) so it persists across screen switches
- `FrontpageView` receives `currentImageIndex`, `onPrevImage`, `onNextImage` as parameters
- Tap on root Box toggles controls overlay; horizontal swipe (beyond touch slop) navigates prev/next
- Drawer opens only via hamburger (`gesturesEnabled = false`); no edge swipe
- Sleep mode: software black overlay with double-tap override — not real device sleep
- Icons: only adaptive icons defined (`mipmap-anydpi-v26/`), no legacy densities

## Key gotchas

- `formatDate()`: `LocalDate` cannot format `HH:mm` (throws `UnsupportedTemporalTypeException`). Use `Instant.ofEpochMilli().atZone().toLocalDateTime()` instead.
- When adding a new setting field: update `AppSettings`, `loadSettings()` (SharedPreferences read), `saveSettings()` (SharedPreferences write), and `SettingsView` UI.

## Versioning

- `versionCode` and `versionName` in `app/build.gradle.kts`
- APK → `versions/apk/app_v<N>.apk`, changelog → `versions/changelog/app_v<N>.md`
- Known issues go in `versions/problems/app_<N>.md`

## Testing

No tests written — JUnit 4 + Compose UI test deps declared but unused.
