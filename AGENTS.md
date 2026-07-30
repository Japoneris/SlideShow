# SlideShow — Android App

## Build & Run

```bash
./gradlew assembleDebug          # debug APK → app/build/outputs/apk/debug/
./gradlew installDebug           # build + adb install
./gradlew lintDebug              # Android lint checks
```

Requires JDK 21, Android SDK (set `sdk.dir` in `local.properties` if missing).

## Stack

- **Language:** Kotlin 1.9.23, **UI:** Jetpack Compose (BOM 2024.02.02), **Image loading:** Coil 2.6, **Async:** kotlinx-coroutines
- **Weather:** raw `HttpURLConnection` → Open-Meteo API (free, no key), **Settings:** `SharedPreferences`
- **minSdk** 26, **targetSdk/compileSdk** 34, **Gradle** 8.7, **AGP** 8.3.2
- No network/client libs (OkHttp/Retrofit) — uses `java.net.HttpURLConnection` directly

## Source layout

```
app/src/main/java/com/example/slideshow/
├── MainActivity.kt          # entrypoint: SAF picker, settings load/save, image scan trigger
├── data/
│   ├── AppSettings.kt       # data class + SortOrder enum (NAME, DATE_ADDED, DATE_IMAGE, RANDOM)
│   ├── ImageLoader.kt       # recursive SAF directory scan → List<ImageItem>
│   └── WeatherService.kt    # Open-Meteo fetch → WeatherInfo + 5-day forecast
└── ui/
    ├── MainScreen.kt        # router (Frontpage/Settings) + navigation drawer + sleep overlay
    ├── FrontpageView.kt     # merged slideshow+dashboard: auto-advancing images + clock/weather/calendar + controls
    └── SettingsView.kt      # folder selector, interval/sort/weather/sleep config
```

## Architecture notes

Controlled by `MainActivity` (stores settings + image list as `mutableStateOf`), passes callbacks. `MainScreen` routes between two screens via `enum Screen` (FRONTPAGE, SETTINGS). No separate slideshow mode — the frontpage auto-advances images when a folder is selected, with widgets overlaid. Sleep mode is a software black overlay with double-tap override — not a real device sleep.

## Known issues

See `defects.md` (French).

## Testing

No tests written — only JUnit 4 + Compose UI test deps declared but unused.

## When done

When you have build a new APK, write in versions/changelogs/<app_123>.md a changelog explaining what you have done, how you addressed the problem. In one session, you are unlikely to build more than 1 new version, so iterate over the last one. The user will ask you when the version is validate and will do the tests.