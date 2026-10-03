# app_v11

Fixes for the v10 feedback: reworked image info display and widget controls.

## 1. Info button top-right

The image info no longer appears when tapping the screen (that was the v9/v10 complaint). Instead, an info button (ℹ️) sits on the top right of the dashboard, in both the minimal and controls overlays. Clicking it opens the full image info panel.

## 2. Full image info panel

Removed the old AlertDialog and the redundant "more info" button — the panel shows *everything* in one place:

- Name, collection, source folder, date modified, file size
- Resolution
- Location (reverse-geocoded place name, e.g. "Paris, Île-de-France, France") with raw GPS coordinates below
- Camera make/model, ISO, exposure time, aperture, focal length, date taken, orientation

Panel orientation behavior:

- **Portrait:** panel slides up from the bottom (62% of screen height) so part of the image stays visible
- **Landscape:** panel slides in from the right edge
- Close via the ✕ button, tapping the scrim, or the system back button

## 3. Slideshow pauses while the info panel is open

The slideshow no longer advances while the info panel is open, and swipe navigation is ignored so the image cannot change under the panel. Closing the panel restarts the slideshow automatically.

## 4. Location lookup — new GeocodingService

New `data/GeocodingService.kt`: reverse-geocodes GPS coordinates into a human readable place name using the free BigDataCloud client API (no API key, plain `HttpURLConnection` like WeatherService). Falls back to raw GPS coordinates when offline or when no place name is found.

## 5. Widgets shown on demand via icon buttons

The dashboard is now clean by default: no widgets are displayed when the controls appear. Two icon buttons were added to the top bar (only if the widget is enabled in settings):

- 📅 Calendar icon → toggles the calendar widget
- ☁️ Weather icon → toggles the weather widget

The active icon is tinted blue while its widget is displayed. Widgets reset to hidden each time the controls reappear.

## 6. Calendar widget — day / week / month views

The calendar widget was rebuilt with a Day / Week / Month view selector and left/right arrow buttons to navigate to the previous/next period:

- **Day view:** full date header + agenda list (sample events for today, "no events" otherwise)
- **Week view:** Monday-start week strip with today highlighted
- **Month view:** month grid with today highlighted

Month navigation is safe across month lengths (e.g. Jan 31 → Feb 28 without drifting).

## 7. Settings descriptions updated

The "Widgets Configuration" toggles (already present in v10) now describe the new behavior: they control whether the calendar/weather icon appears on the dashboard to open the widget.

## 8. Version bump

- `versionCode` incremented from 6 → 7
- `versionName` bumped from `"1.5"` → `"1.6"`
- APK: `versions/apk/app_v11.apk`
