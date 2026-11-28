# SlideShow — Android App

## Build & Run

```bash
./gradlew assembleDebug          # debug APK → app/build/outputs/apk/debug/
./gradlew installDebug           # build + adb install
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew lintDebug              # Android lint checks
```

Requires JDK 21, Android SDK (`sdk.dir` in `local.properties`).

## Stack

- **Language:** Kotlin 1.9.23, **UI:** Jetpack Compose (BOM 2024.02.02), **Image loading:** Coil 2.6, **Async:** kotlinx-coroutines
- **Weather:** raw `HttpURLConnection` → Open-Meteo API (free, no key), **Settings:** `SharedPreferences` via `SettingsRepository`
- **Calendar:** read-only queries to `CalendarContract` (provider synced by external DAVx⁵ app)
- **Geocoding:** optional, opt-in BigDataCloud reverse geocode of photo GPS
- **minSdk** 26, **targetSdk/compileSdk** 34, **Gradle** 8.7, **AGP** 8.3.2
- No network libs (OkHttp/Retrofit)

## Source layout

```
app/src/main/java/com/example/slideshow/
├── MainActivity.kt                # entrypoint: SAF picker, settings delegation, image scan
├── data/
│   ├── AppSettings.kt             # settings data class + enums (SortOrder, ImageFitMode)
│   ├── SettingsRepository.kt      # single SharedPreferences mapping + store adapters
│   ├── ImageLoader.kt             # recursive SAF scan → List<ImageItem> (incl. EXIF capture date)
│   ├── WeatherService.kt          # Open-Meteo → WeatherInfo + forecast
│   ├── WeatherPoller.kt           # testable fetch/refresh scheduling
│   ├── CalendarService.kt         # CalendarContract.Instances → events
│   ├── CalendarRange.kt           # pure calendar date math + CalendarViewMode
│   ├── ExifMetadata.kt            # EXIF date / rational / GPS parsing
│   ├── ImageSorter.kt             # pure sort orders (NAME, DATE_ADDED, DATE_IMAGE, RANDOM)
│   ├── ImagePresentation.kt       # settings → crop / fit / blurred presentation
│   ├── PlaybackState.kt           # independent pause reasons (manual, info panel, sleep)
│   ├── SleepSchedule.kt           # pure sleep-window check
│   ├── QuickLink.kt / TimeInput.kt / GeocodingService.kt
│   └── ...                        # small pure helpers and value types
└── ui/
    ├── MainScreen.kt              # router (FRONTPAGE/SETTINGS), drawer, sleep overlay, playback state
    ├── FrontpageView.kt           # slideshow shell + gesture handling
    ├── DashboardOverlay.kt        # clock/date and widget/info/play controls
    ├── MainScreen.kt              # also owns weather refresh key and currentImageIndex
    ├── widgets/                   # WeatherWidget, CalendarWidget, CalendarViews
    ├── panels/                    # ImageInfoPanel, EventDetailsPanel
    ├── quicklinks/                # QuickLinkComponents, QuickLinkEditDialog
    ├── settings/                  # SettingsView router + one file per sub-screen
    └── theme/AppColors.kt         # single palette for hardcoded colors
```

## Architecture

- `MainActivity` stores settings + images as `mutableStateOf` and delegates all preference reads/writes to `SettingsRepository`
- `MainScreen` sorts via `ImageSorter`, owns `currentImageIndex`, sleep overlay, playback state and the weather refresh key; `WeatherPoller` does one fetch at startup / location change and then every 30 minutes
- `FrontpageView` hosts the image, gestures and dashboard; widgets and panels live under `ui/widgets/` and `ui/panels/`
- Auto-advance is blocked by any active `PauseReason`; a manual pause survives opening/closing the info panel and screen switches
- Settings UI is a router with sub-screens; text fields commit on blur / IME done via `CommittedTextField`, toggles save immediately
- Dashboard top bar (menu, clock/date, play/pause, calendar/weather/links/info buttons) is always visible; tap on empty screen hides widgets; horizontal swipe navigates
- Calendar: `CalendarService` queries `CalendarContract.Instances` with `ContentUris.appendId`; DAVx⁵ performs the CalDAV sync; day/week/month drill-down and event details panels are in `ui/widgets/`
- Photo metadata: EXIF capture date is read during the SAF scan and used for DATE_IMAGE sorting; GPS location names are only resolved when `isGeocodingEnabled` is on
- Sleep mode is a software black overlay with double-tap override, not real device sleep
- Drawer opens only via hamburger (`gesturesEnabled = false`)

## Key gotchas

- `formatDate()`: use `Instant.ofEpochMilli().atZone().toLocalDateTime()` — `LocalDate` cannot format `HH:mm`.
- When adding a setting field, update `AppSettings`, **both** `load()` and `save()` in `SettingsRepository`, and the relevant `ui/settings/` screen. Missing one of these silently drops the setting.
- `Modifier.blur` is a no-op below Android 12 (RenderEffect limitation).
- Weather fetch keys are `(lat, lon, enabled)` only; adding a whole `settings` object as a `LaunchedEffect` key caused repeated fetches.

## Versioning

- The trailing number N in release files is the single source of truth: `versionCode = N`, `versionName = "0.0.N"`, git tag `v0.0.N`. Example: 18 → versionCode 18, versionName 0.0.18, tag v0.0.18.
- Changelogs are tracked at the repository root in `changelog/app.<versionName>.md` (e.g. `changelog/app.0.0.18.md`). Legacy `app_vN.md` files there are historical only; do not create new files with that pattern.
- Do not introduce a parallel version scheme (for example 1.8). Every metadata, changelog or build-file edit must keep `versionCode = N` and `versionName = "0.0.N"` aligned with the release number. F-Droid builds from tags and versionCode drives updates, so a second scheme causes metadata drift.
- Android `applicationId` and `namespace` are `io.github.japoneris.slideshow`. Kotlin source packages remain `com.example.slideshow.*`; that is legal, but the manifest activity is fully qualified (`com.example.slideshow.MainActivity`) because a relative name would resolve against the namespace. The published app ID is not the Kotlin package.
- The whole `versions/` tree is local-only and gitignored. It holds local APK artifacts under `versions/apk/` and the user's known-issues/next-feature notes under `versions/problems/app_<N>.md`.
- Build outputs are gitignored; copy the APK manually after a release build to the local `versions/apk/app.<versionName>.apk` path.

## Testing

- `./gradlew testDebugUnitTest` — 33 JVM unit tests covering settings persistence, scheduling, sorting, calendar math, EXIF parsing, playback state and JSON round-trips
- JUnit 4 + `org.json:json` on the test classpath; no Compose UI tests yet
