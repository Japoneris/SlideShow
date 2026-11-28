# app_v6

Fixes the startup crash (`Unsupported field: HourOfDay`) and the adaptive icon mismatch.

## 1. Startup crash fix (`Unsupported field: HourOfDay`)

`formatDate()` in `FrontpageView.kt` used `LocalDate.ofEpochDay()` which cannot format `HH:mm` fields. Replaced with `Instant.ofEpochMilli().atZone().toLocalDateTime()` which supports time formatting.

## 2. Adaptive icon compliance

The foreground PNG (icon_v2) had content (512×321) exceeding the adaptive icon safe zone (inner 66% = 466×466). This caused the device mask (circle/squircle) to clip the icon, making it look different from the source file.

- Resized and recentered content to 396×248 (85% of safe zone)
- Content bbox now (152,226)–(547,473), fully within the safe zone
- Background remains white (`#FFFFFFFF`)

## 3. Version bump

- `versionCode` incremented from 2 → 3
- `versionName` bumped from `"1.1"` → `"1.2"`
- APK: `versions/apk/app_v6.apk`
