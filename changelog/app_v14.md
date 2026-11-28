# app_v14

Fixes for the v13 feedback: no reshuffle on rotation, plus a new Quick Links feature.

## 1. Fix — rotation no longer reshuffles the slideshow

Rotating the screen used to rebuild the entire shuffled list (the activity was recreated and a fresh random seed was generated). Now:

- The activity handles orientation changes itself (`configChanges` in the manifest), so rotation does not recreate it — the current image, its position in the list and the shuffle order are all kept. Rotating simply re-lays out the UI (portrait ↔ landscape panels adapt automatically).
- As a defensive layer, the random seed is persisted in `savedInstanceState` and `currentImageIndex` is now saveable, so even after a process restore the same order and image are kept.
- A truly fresh app start (launcher tap) still generates a new seed, so RANDOM still starts from a different image each launch.

## 2. New feature — Quick Links

A new button (🔗) sits in the top bar next to the calendar and weather buttons. Tapping it opens a panel listing the user-configured shortcuts:

- Each link shows an **icon in a colored circle** (both optional), a **display name** (the main, always visible) and the **URI underneath the name** — no hidden info.
- Tapping a link opens it via an `ACTION_VIEW` intent: browser URLs (`https://...`), phone numbers (`tel:...`) or app deep links. Unopenable URIs show a toast instead of crashing.
- Panel orientation (mirrored compared to the image info panel):
  - **Portrait:** panel slides in from the right edge
  - **Landscape:** panel slides up from the bottom
  - Close via the ✕ button, tapping the scrim, or the system back button
- The button is tinted blue while the panel is open and only appears when the widget is enabled.

## 3. Quick Links settings

New "Quick Links" section in the settings, with full management:

- **Add** via the "Add Quick Link" button → dialog with display name, URI, icon picker (16 Material icons) and color picker (10 preset swatches, custom hex input, or no color) with a live preview.
- **Edit** (pencil) any existing link, including its icon/color.
- **Remove** (trash) any link.
- **Reorder** with up/down arrow buttons.
- The "Widgets Configuration" card gained an "Enable Quick Links" toggle, consistent with the calendar/weather toggles.

Links are persisted as JSON in `SharedPreferences` (new `data/QuickLink.kt` with `(de)serialization`, applied to `AppSettings`, `loadSettings()` and `saveSettings()`).

## 4. Version bump

- `versionCode` incremented from 7 → 8
- `versionName` bumped from `"1.6"` → `"1.7"`
- APK: `versions/apk/app_v14.apk`
