# v0.0.18 (versionCode 18)

F-Droid release preparation, setup screen and reliability improvements.

- Add Fastlane metadata under `fastlane/metadata/android/en-US/` (title, short and full descriptions, icon, feature graphic, changelog).
- Add the fdroiddata build recipe `metadata/io.github.japoneris.slideshow.yml`.
- Document both optional network services and the decision not to declare AntiFeatures in `docs/network-disclosure.md`.
- Verify reproducible builds for release 18.
- Move changelogs to tracked `changelog/` at the repository root; make `versions/` local-only and gitignored.
- Add a first-run and empty-folder setup screen with folder picker and settings shortcut.
- Cache image metadata and read EXIF/dimensions in one pass where possible; cancel obsolete scans and show errors.
- Cache reverse-geocoding results and back off after failures; use one poller for automatic and manual weather refresh.
- Add nine JVM tests covering the new caches and setup-screen messages (49 tests total).
