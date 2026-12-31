# Network services and anti-feature decision

This document records every network endpoint contacted by SlideShow and the F-Droid anti-feature decision for release 0.0.18.

## Endpoints

| Endpoint | Source | Purpose | When it is called | Data sent | User control |
|---|---|---|---|---|---|
| `https://api.open-meteo.com/v1/forecast` | `app/src/main/java/com/example/slideshow/data/WeatherService.kt:29` | Current weather and daily forecast | Off by default; once the user enables it in Settings → Weather, on startup and every 30 minutes while enabled, plus manual refresh | Configured latitude and longitude | Weather is off by default and can be disabled again; the app works offline |
| `https://api.bigdatacloud.net/data/reverse-geocode-client` | `app/src/main/java/com/example/slideshow/data/GeocodingService.kt:21`, `app/src/main/java/com/example/slideshow/data/LocationDiscoveryService.kt:16` | Human-readable place name for GPS coordinates in the image info panel; approximate IP-based location for the weather settings | Only when the info panel is opened on a photo that has GPS EXIF data and "Photo Location" is enabled, or when the user taps "Auto-discover location" in Settings → Weather | Photo latitude and longitude, or no coordinates (IP geolocation fallback) | Off by default; photo geocoding must be enabled explicitly, and location discovery is triggered only by the button |
| `https://photon.komoot.io/api/` | `app/src/main/java/com/example/slideshow/data/PlaceSearchService.kt:16` | Forward geocoding of a place name into latitude and longitude for the weather settings | Only when the user submits a place name in Settings → Weather | The place name typed by the user | Triggered only by the "Look up" button or the IME "done" action |

Quick links may contain user-supplied URLs, but the app never opens them automatically; a network request occurs only when the user taps a link.

No other network endpoints are present in the source. No API keys, advertising identifiers, analytics events, crash reports or device identifiers are sent. The app contains no Google Play Services, Firebase, analytics or tracking libraries.

## Anti-feature decision

**No F-Droid AntiFeatures are declared.**

Rationale:

- `NonFreeNet` applies to apps that promote or depend entirely on a proprietary network service. The slideshow, clock, calendar and quick links work fully offline; weather is optional and geocoding is opt-in.
- `Tracking` applies when user or activity data is tracked or leaked by default. Neither endpoint is called by default, no analytics are present, and no behavioural data is collected. Weather uses only a configured location and is user-controlled.
- `TetheredNet` does not apply: neither service is required for the app to function, and both are replaceable without changing the device or an external server.

F-Droid references consulted: [Anti-Features](https://f-droid.org/docs/Anti-Features/), [Inclusion Policy](https://f-droid.org/docs/Inclusion_Policy/) and [Build Metadata Reference](https://f-droid.org/docs/Build_Metadata_Reference/).
