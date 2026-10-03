# SlideShow — Architecture

Android wall-tablet slideshow app (Kotlin 1.9.23, Jetpack Compose, minSdk 26).
Single-activity app: one entry point owns the state, a small UI layer renders it,
and stateless data services fetch from Android providers and free HTTP APIs.

## Layered overview

```
┌──────────────────────────────────────────────────────────────────────┐
│ Activity layer                                                       │
├──────────────────────────────────────────────────────────────────────┤
│ MainActivity — entrypoint & single source of truth                   │
│   · settingsState / imagesState as mutableStateOf                    │
│   · SAF folder picker, settings load/save, image scan                │
│   · fresh Random seed every app start (RANDOM order)                 │
├──────────────────────────────────────────────────────────────────────┤
│ UI layer — ui/ (Jetpack Compose)                                     │
├──────────────────────────────────────────────────────────────────────┤
│ MainScreen      router (FRONTPAGE / SETTINGS), drawer, sleep         │
│ FrontpageView   slideshow + dashboard + widgets + panels             │
│ SettingsView    configuration UI (edits flow up to the activity)     │
├──────────────────────────────────────────────────────────────────────┤
│ Data layer — data/ (stateless Kotlin objects, read-only)             │
├──────────────────────────────────────────────────────────────────────┤
│ ImageLoader       recursive SAF scan → List<ImageItem>               │
│ CalendarService   CalendarContract.Instances → events                │
│ WeatherService    Open-Meteo → WeatherInfo + 5-day forecast          │
│ GeocodingService  BigDataCloud → place name (reverse geocode)        │
├──────────────────────────────────────────────────────────────────────┤
│ Platform / external                                                  │
├──────────────────────────────────────────────────────────────────────┤
│ SAF DocumentsProvider · CalendarContract (DAVx⁵-synced)              │
│ SharedPreferences · api.open-meteo.com · api.bigdatacloud.net        │
└──────────────────────────────────────────────────────────────────────┘
```

## Component graph (who calls whom)

```mermaid
flowchart LR
    MA["MainActivity (root package)<br/>entrypoint · owns settingsState + imagesState<br/>SAF picker · settings load/save · image scan"]

    subgraph ui["ui/ — Jetpack Compose"]
        MS["MainScreen<br/>router FRONTPAGE/SETTINGS · drawer · sleep overlay<br/>sort/shuffle · owns currentImageIndex · weather fetch"]
        FV["FrontpageView<br/>slideshow + dashboard: clock/weather/calendar widgets<br/>image info panel · calendar drill-down"]
        SV["SettingsView<br/>folder · interval · sort · weather · sleep · datetime"]
    end

    subgraph data["data/ — stateless services (read-only)"]
        IL["ImageLoader"]
        CS["CalendarService"]
        WS["WeatherService"]
        GS["GeocodingService"]
        AS["AppSettings + SortOrder"]
    end

    COIL["Coil 2.6"]
    SP[("SharedPreferences")]

    MA -->|passes settings + images| MS
    MS --> FV
    MS --> SV
    SV -->|onSettingsChanged| MA
    MA -->|scanDirectory, IO| IL
    MS -->|fetchWeather, IO| WS
    FV -->|queryEvents, IO| CS
    FV -->|getWeatherDescription| WS
    FV -->|reverseGeocode, IO| GS
    FV -->|AsyncImage| COIL
    SV -->|hasReadPermission| CS
    MS -.->|reads| AS
    FV -.->|reads| AS
    SV -->|edits/copies| AS
    MA -.->|load/save| SP
```

## Runtime data flows

```
Images    SAF picker → MainActivity.scanImages (IO) → ImageLoader → imagesState
          → MainScreen sort/shuffle (fresh seed per app start) → FrontpageView (Coil)

Weather   settings change / 30-min timer / manual refresh → MainScreen
          → WeatherService (IO) → weatherInfo → widget (current + forecast)

Calendar  CalendarWidgetCard → runtime permission → CalendarService (IO)
          → CalendarContract.Instances (provider synced by DAVx⁵)
          → day/week/month views → tap day → day view → tap event → details panel

Settings  SettingsView → onSettingsChanged → MainActivity → settingsState
          → persisted to SharedPreferences

EXIF/GPS  info panel open → loadImageMetadata (IO)
          → ExifInterface (+ GeocodingService for GPS) → panel rows
```

## UI navigation

```mermaid
stateDiagram-v2
    [*] --> Frontpage
    Frontpage --> Settings: hamburger → drawer
    Settings --> Frontpage: back arrow
    Frontpage --> SleepOverlay: sleep schedule active
    SleepOverlay --> Frontpage: double-tap (1 h override)
    Frontpage --> Frontpage: swipe prev/next · auto-advance
```

Calendar widget drill-down (inside `CalendarWidgetCard`):

```mermaid
stateDiagram-v2
    direction LR
    Month --> Day: tap day
    Week --> Day: tap day
    Day --> Month: back arrow (remembers origin)
    Day --> Week: back arrow (remembers origin)
    Day --> EventDetails: tap event
    EventDetails --> Day: close · scrim tap · system back
```

## State ownership & threading

| State | Owner | Notes |
|---|---|---|
| `settingsState` | `MainActivity` | persisted to SharedPreferences on every change |
| `imagesState` | `MainActivity` | replaced by folder scans (Dispatchers.IO) |
| `currentImageIndex` | `MainScreen` | survives FRONTPAGE/SETTINGS switches; reset to 0 when the sort order changes |
| widget/panel state (`showWeatherWidget`, `showCalendarWidget`, `selectedCalendarEvent`, `showInfoPanel`, …) | `FrontpageView` | widget-local; hidden by tap on empty screen |
| calendar view mode / anchor / drill-down | `CalendarWidgetCard` | `rememberSaveable` |

All network and provider I/O runs on `Dispatchers.IO` (`WeatherService`, `GeocodingService`,
`ImageLoader`, `CalendarService` queries); results are posted back to the main thread via
coroutines/Compose state. Image bitmaps are decoded and cached by Coil, off the main thread.
