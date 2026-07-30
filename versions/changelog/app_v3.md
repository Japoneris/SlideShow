# app_v3

Fixes both V1 defects from `defects.md`:

## 1. Weather widget disableable on demand

`FrontpageView` now checks `settings.isWeatherEnabled` to conditionally show the `WeatherWidgetCard` in both landscape and portrait layouts. The toggle in Settings was already present but not wired to the frontpage display.

## 2. Slideshow merged into frontpage

- Removed the separate `SlideshowView` and `Screen.SLIDESHOW` route.
- The frontpage now auto-advances images in the background with widgets (clock, weather, calendar) always overlaid.
- Tap anywhere to reveal/hide slideshow controls (prev/play-pause/next + page counter).
- Removed the "Start Slideshow" button — images play automatically when a folder is selected.
- `FLAG_KEEP_SCREEN_ON` in `MainActivity.onCreate` keeps the screen awake from launch.

## 3. Launcher icon

- Added adaptive icon using `icon.png` (512×512) as foreground with `#0F172A` (Slate 900) background.
- Resources placed in `res/drawable/` (foreground PNG + background color) and `res/mipmap-anydpi-v26/` (adaptive icon XML).
- Manifest updated with `android:icon` and `android:roundIcon`.
