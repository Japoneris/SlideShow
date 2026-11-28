# app_v5

Fixes crash-on-startup from v4 and address remaining issues.

## 1. Version bump

- `versionCode` incremented from 1 → 2
- `versionName` bumped from `"1.0"` → `"1.1"`
- APK now properly upgrades over previous installs

## 2. Startup crash fix

v4's fullscreen/immersive mode implementation using `WindowInsetsController` (API 30+) caused a crash when toggling controls via tap, and in some cases at startup. The entire immersive mode system UI manipulation was removed:

- Removed `LocalView`, `WindowInsetsController`, `WindowInsets`, `View`, `Build` imports from `FrontpageView`
- Removed the `LaunchedEffect` that called `controller.hide()` / `controller.show()`
- Removed the `isFullscreenMode` field from `AppSettings` data class, its save/load in `MainActivity`, and its toggle UI in `SettingsView`
- Controls overlay auto-hides after 4s on any screen (no system bar interaction)

## 3. Widget readability on bright backgrounds

Both weather and calendar widget cards changed from `Color(0x1FFFFFFF)` (6% white, near-invisible on bright sky images) to `Color(0xCC0F172A)` (80% dark slate). The agenda section backgrounds were also darkened for consistent contrast.

## 4. Cleanup

- Removed unused imports (`clickable`, `GridCells`, `LazyVerticalGrid`)
- Fixed deprecated `Divider` → `HorizontalDivider` in `MainScreen`
- Replaced deprecated `Icons.Filled.ArrowBack` with `Icons.AutoMirrored.Filled.ArrowBack`
