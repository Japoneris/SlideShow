# v0.0.17 (versionCode 17)

This build contains the F-Droid readiness work prepared during the latest development session.

## Fixes

- Image display mode and orientation subsetting survive restarts; the v16 settings are no longer lost.
- Weather fetches no longer repeat on unrelated settings changes, and polling respects the enable flag.
- DATE_IMAGE sorting uses EXIF capture date with a last-modified fallback.
- "Blurred Background" now applies a real blur instead of only alpha and a dark scrim.
- HTTP connections are closed after use; image selection no longer uses a forced null unwrap.
- Unused manifest permissions were removed.

## Features

- Play/pause button; a manual pause survives info-panel and Settings navigation.
- GPS reverse geocoding is opt-in and off by default.
- Settings text fields commit on blur or IME "done" instead of on every keystroke.
- New Play + Mountain adaptive icon and a 512x512 icon export for F-Droid metadata.

## Engineering

- 33 JVM unit tests covering settings persistence, scheduling, sorting, calendar math, EXIF parsing, playback state, JSON and time formatting.
- UI split into widget, panel and settings modules, with a shared color palette.
- Application ID changed to `io.github.japoneris.slideshow`.
- README rewritten with the logo, a short introduction, clear feature bullets and the motivation behind the app.
- Reproducible build verified for the previous release; F-Droid submission work tracked in the local TODO folder.
