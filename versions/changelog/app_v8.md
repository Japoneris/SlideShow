# app_v8

Three usability improvements following v7 feedback.

## 1. Weather widget — dynamic sizing

The weather widget now starts small (120dp collapsed) showing only current conditions. Clicking the expand arrow grows the box to 320dp and reveals the 3-day forecast. The `weatherExpanded` state was lifted from `WeatherWidgetCard` to `FrontpageView` so the parent container can adjust its height. Landscape mode keeps the weighted fill approach but also passes the expand state for future use.

## 2. Controls & slideshow interaction

- **Bottom button bar removed**: The prev / play-pause / next buttons and the image counter have been removed. Swipe left/right handles image navigation, making the dedicated buttons redundant.
- **Tap pauses slideshow**: Showing the controls overlay (tap) now sets `isPlaying = false`, pausing the auto-advance timer. When controls auto-hide after 4 seconds, `isPlaying` resets to `true` and the slideshow resumes.
- This replaces the dedicated play/pause button with a simpler tap-to-pause / tap-to-resume interaction.

## 3. More Info — resolution & ISO

The "More Info" dialog now shows two additional fields when available:
- **Resolution**: Loaded via `BitmapFactory.Options(inJustDecodeBounds = true)` (works for JPEG, PNG, WEBP)
- **ISO**: Read from EXIF metadata using `ExifInterface.getAttributeInt(TAG_PHOTOGRAPHIC_SENSITIVITY)` (JPEG only, loaded on demand when the dialog opens)

Added `androidx.exifinterface:exifinterface:1.3.7` dependency.

## 4. Version bump

- `versionCode` incremented from 4 → 5
- `versionName` bumped from `"1.3"` → `"1.4"`
- APK: `versions/apk/app_v8.apk`
