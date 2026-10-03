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
- **Calendar:** read-only queries to `CalendarContract` (provider synced by external DAVx⁵ app), **Settings:** `SharedPreferences`
- **minSdk** 26, **targetSdk/compileSdk** 34, **Gradle** 8.7, **AGP** 8.3.2
- No network libs (OkHttp/Retrofit)

## Source layout

```
app/src/main/java/com/example/slideshow/
├── MainActivity.kt        # entrypoint: SAF picker, settings load/save, image scan
├── data/
│   ├── AppSettings.kt     # data class + SortOrder enum (NAME, DATE_ADDED, DATE_IMAGE, RANDOM)
│   ├── CalendarService.kt # READ_CALENDAR → CalendarContract.Instances → List<CalendarEvent>
│   ├── ImageLoader.kt     # recursive SAF directory scan → List<ImageItem>
│   └── WeatherService.kt  # Open-Meteo → WeatherInfo + 5-day forecast
└── ui/
    ├── MainScreen.kt      # router (FRONTPAGE/SETTINGS) + drawer + sleep overlay
    ├── FrontpageView.kt   # slideshow+dashboard: auto-advance + clock/weather/calendar + controls
    └── SettingsView.kt    # folder, interval, sort, weather, sleep, datetime config
```

## Architecture

- `MainActivity` stores settings + image list as `mutableStateOf`; passes them to `MainScreen`
- `MainScreen` sorts/shuffles images based on `settings.sortOrder` (with fresh `Random.nextLong()` seed each app start for RANDOM — regenerated in `loadSettings()` on every `onCreate`, not persisted; menu open/close keeps current order and index)
- `currentImageIndex` lives in `MainScreen` (not `FrontpageView`) so it persists across screen switches
- `FrontpageView` receives `currentImageIndex`, `onPrevImage`, `onNextImage` as parameters
- Dashboard top bar (menu, clock/date, calendar/weather/info buttons) is always visible over the slideshow; no tap needed to reveal buttons
- Tap on empty screen hides any open widgets; horizontal swipe (beyond touch slop) navigates prev/next
- Slideshow auto-advances always; paused only while the info panel is open
- Calendar: `CalendarService` queries `CalendarContract.Instances` (recurring events pre-expanded) with `ContentUris.appendId` range; permission requested at runtime (`READ_CALENDAR`); sync itself is done by DAVx⁵ (external, F-Droid) against self-hosted CalDAV (Nextcloud/Radicale/Baïkal)
- Calendar widget: tapping a day (month/week view) drills down into the day view (back arrow returns to the previous view); tapping an event opens a details panel (bottom in portrait, left in landscape, like the image info panel); `CalendarEvent` carries description/organizer/availability for the details panel
- Calendar card: 460dp tall (portrait and landscape) with fixed 42dp day cells so 6-row months are never squeezed; landscape widgets align to the left edge (not centered) so they don't block the photo
- Drawer opens only via hamburger (`gesturesEnabled = false`); no edge swipe
- Sleep mode: software black overlay with double-tap override — not real device sleep
- Icons: only adaptive icons defined (`mipmap-anydpi-v26/`), no legacy densities

## Key gotchas

- `formatDate()`: `LocalDate` cannot format `HH:mm` (throws `UnsupportedTemporalTypeException`). Use `Instant.ofEpochMilli().atZone().toLocalDateTime()` instead.
- When adding a new setting field: update `AppSettings`, `loadSettings()` (SharedPreferences read), `saveSettings()` (SharedPreferences write), and `SettingsView` UI.

## Versioning

- `versionCode` and `versionName` in `app/build.gradle.kts`
- APK → `versions/apk/app_v<N>.apk`, changelog → `versions/changelog/app_v<N>.md`. Write the changelog when you are done with the build.
- When build is done, copy the latest apk to `versions/apk/app_v<N>.apk`.
- Known issues go in `versions/problems/app_<N>.md`. This is written by the user, the feedback about current bugs and new feature to develop.

## Testing

No tests written — JUnit 4 + Compose UI test deps declared but unused.
