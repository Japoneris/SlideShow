# SlideShow — Architecture

Android wall-tablet slideshow app (Kotlin 1.9.23, Jetpack Compose, minSdk 26).
Single activity, Compose UI split by concern, and small stateless data services.

## Layered overview

```
Activity   MainActivity — settingsState/imagesState, SAF picker, SettingsRepository, image scan
UI         MainScreen  — router, drawer, sleep overlay, playback state, weather key
           FrontpageView + DashboardOverlay — slideshow shell, gestures, controls
           ui/widgets/ (WeatherWidget, CalendarWidget, CalendarViews)
           ui/panels/  (ImageInfoPanel, EventDetailsPanel)
           ui/settings/ (router + per-subscreen files), ui/theme/AppColors.kt
Data       SettingsRepository / SharedPreferences adapters
           ImageLoader, WeatherService, WeatherPoller, CalendarService, CalendarRange
           ExifMetadata, ImageSorter, ImagePresentation, SleepSchedule, PlaybackState
Platform   SAF DocumentsProvider · CalendarContract (DAVx⁵-synced) · Open-Meteo · BigDataCloud (opt-in)
```

## Component graph

```mermaid
flowchart LR
    MA["MainActivity<br/>SAF picker · settings state · image scan"]

    subgraph ui["ui/ — Jetpack Compose"]
        MS["MainScreen<br/>router · drawer · sleep · playback · weather key"]
        FV["FrontpageView / DashboardOverlay<br/>image · gestures · controls"]
        W["widgets/<br/>weather + calendar"]
        P["panels/<br/>image info + event details"]
        SV["settings/<br/>sub-screens + CommittedTextField"]
    end

    subgraph data["data/ — pure logic + I/O services"]
        SR["SettingsRepository"]
        IL["ImageLoader / ExifMetadata / ImageSorter"]
        WS["WeatherService / WeatherPoller"]
        CS["CalendarService / CalendarRange"]
        PS["PlaybackState / SleepSchedule / ImagePresentation"]
    end

    SP[("SharedPreferences")]
    COIL["Coil 2.6"]

    MA -->|settings + images| MS
    MA -->|load/save| SR --> SP
    MA -->|scanDirectory, IO| IL
    MS --> FV
    MS -->|fetch/refresh| WS
    MS -->|pause reasons| PS
    FV --> W
    FV --> P
    FV --> COIL
    SV -->|onSettingsChanged| MA
    W -->|queryEvents, IO| CS
    P -->|optional reverse geocode| GS["GeocodingService"]
```

## Runtime flows

```
Images    SAF picker → MainActivity → ImageLoader (dimensions + EXIF date) → ImageSorter → Coil
Weather   WeatherRefreshKey(lat, lon, enabled) → WeatherPoller → WeatherService → widget
          Manual refresh uses the same service; unrelated settings changes do not refetch.
Calendar  CalendarWidgetCard → permission → CalendarRange.queryRange → CalendarService
          → day/week/month views → tap day → day view → tap event → details panel
Settings  settings sub-screen → onSettingsChanged → MainActivity → SettingsRepository → prefs
          Text fields commit on blur/IME done; toggles commit immediately.
EXIF/GPS  info panel → loadImageMetadata (IO) → ExifMetadata; GeocodingService only if opted in
Playback  PauseReason set (manual / info panel / sleep) → isPlaying → auto-advance timer
```

## UI navigation

```mermaid
stateDiagram-v2
    [*] --> Frontpage
    Frontpage --> Settings: hamburger → drawer → Settings
    Settings --> Frontpage: back arrow
    Frontpage --> Frontpage: swipe prev/next · play/pause · info/widget panels
    Frontpage --> SleepOverlay: sleep schedule active
    SleepOverlay --> Frontpage: double-tap (1 h override)
```

Calendar drill-down: Month/Week → Day (tap day) → EventDetails (tap event); back arrow returns to the originating view.

## State ownership & threading

| State | Owner | Notes |
|---|---|---|
| `settingsState`, `imagesState` | `MainActivity` | settings persisted through `SettingsRepository` |
| `currentImageIndex` | `MainScreen` | survives screen switches; reset when the list shrinks or orientation subsetting changes |
| playback pause reasons | `MainScreen` (`pausedManually` saved) | manual, info-panel and sleep reasons compose independently |
| weather info / loading | `MainScreen` | driven by `WeatherPoller` in `LaunchedEffect(weatherKey)` |
| widget/panel visibility | `FrontpageView` | hidden by tap on empty screen |
| calendar view mode / anchor | `CalendarWidgetCard` | `rememberSaveable` |

All network and provider I/O runs on `Dispatchers.IO`; results are posted to Compose state on the main thread. Bitmaps are decoded and cached by Coil.

## Testing

`./gradlew testDebugUnitTest` runs JVM unit tests for settings codec, scheduling, sorting, calendar math, EXIF parsing, JSON and playback logic. UI behaviour is verified by compilation, lint and manual use; Compose UI tests are not set up yet.
