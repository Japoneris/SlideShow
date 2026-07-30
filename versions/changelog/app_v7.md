# app_v7

Three user-facing improvements following the v6 stability fixes.

## 1. Randomness & image navigation

- **New seed each app start**: RANDOM sort now generates a fresh shuffle using `kotlin.random.Random.nextLong()` every time the app launches
- **Permutation-based browsing**: The shuffled order is a fixed permutation of all images — swiping left then right returns to the original image (no re-shuffling on each navigation)
- **Position preserved across screens**: `currentImageIndex` lifted from `FrontpageView` (Composable-local `remember`) to `MainScreen` scope, so navigating to Settings and back no longer resets to the first image

## 2. Gesture navigation & drawer

- **Edge swipe disabled**: `ModalNavigationDrawer(gesturesEnabled = false)` — the drawer now opens only via the hamburger button
- **Swipe left/right to navigate**: Combined tap+swipe gesture handler on the root `Box`. A short tap toggles controls; a horizontal swipe beyond touch slop triggers `onPrevImage` / `onNextImage`. Swipe left → next image, swipe right → previous image.

## 3. Weather widget expand/collapse

- Added `verticalScroll(rememberScrollState())` to the weather card's inner `Column`, so the forecast content is fully reachable when expanded and properly hides on collapse — the toggle button now works reliably both ways.

## 4. Version bump

- `versionCode` incremented from 3 → 4
- `versionName` bumped from `"1.2"` → `"1.3"`
- APK: `versions/apk/app_v7.apk`
