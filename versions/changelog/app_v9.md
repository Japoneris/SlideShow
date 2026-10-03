# app_v9

Seven fixes following v8 feedback.

## 1. Weather widget — height tuning

- Collapsed height increased from 120dp → 140dp so temperature text is no longer cropped
- Expanded height reduced from 320dp → 260dp to eliminate empty space

## 2. Auto-resume delay — 4s → 10s

The delay before the slideshow auto-resumes (after tapping to show controls) was too short. Increased from 4000ms to 10000ms for a more comfortable read.

## 3. Hide widgets when controls visible

When the user taps to reveal the controls overlay (pausing the slideshow), the weather and calendar widgets are now hidden to provide a clean, unobstructed image view. Works in both portrait and landscape orientations.

## 4. Darker top info bar background

The control bar background was `Color(0x80000000)` (roughly 50% opaque), making date text hard to read against light image areas. Changed to `Color(0xCC000000)` (~80% opaque) for better contrast.

## 5. GPS coordinates in More Info dialog

The "More Info" dialog now shows GPS latitude/longitude (6 decimal places) when available in the image's EXIF data. The GPS rational values (stored as fraction pairs like "46/1,54/1,228/10") are parsed manually and converted to decimal degrees, with S/W hemispheres yielding negative values.

Restricted the dialog to the requested fields: resolution, ISO, and GPS position only.

## 6. Landscape weather — constrained width

In landscape mode, when the calendar widget is disabled, the weather widget was stretching to fill the entire width — far too wide for its content. Now it's centered with a maximum width of 400dp.

## 7. Weather widget title

Changed title from "Weather" to "<city> Weather" (e.g. "Lucerne Weather") for a friendlier label. Removed the redundant city name line below the weather description since the city is now in the title.

## 8. Version bump

- `versionCode` incremented from 5 → 6
- `versionName` bumped from `"1.4"` → `"1.5"`
- APK: `versions/apk/app_v9.apk`
