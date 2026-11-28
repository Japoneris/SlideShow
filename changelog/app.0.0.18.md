# v0.0.18 (versionCode 18)

F-Droid release preparation. No change to slideshow behaviour.

- Add Fastlane metadata under `fastlane/metadata/android/en-US/` (title, short and full descriptions, icon, feature graphic, changelog).
- Add the fdroiddata build recipe `metadata/io.github.japoneris.slideshow.yml`.
- Document both optional network services and the decision not to declare AntiFeatures in `docs/network-disclosure.md`.
- Verify reproducible builds for release 18.
- Move changelogs to tracked `changelog/` at the repository root; make `versions/` local-only and gitignored.
