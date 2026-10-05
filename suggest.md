# Feature suggestions & improvements

Ideas for future versions of the SlideShow app. Organized by category, roughly ordered by value. The guiding principle stays the same: a display-only photo frame app — show information, never bloat.

## 1. Slideshow & image display

### Transitions
- Currently images switch instantly. Add configurable transitions: **crossfade** (default), slide, and a subtle **Ken Burns** (slow zoom/pan) effect which looks great on a photo frame.
- Per-transition duration setting (e.g. 1–3 s), separate from the display interval.

### Ken Burns / smart cropping
- Landscape photos shown in portrait are overzoomed (a known pain since v1). A slow pan across the image instead of static center-crop would let the whole picture be "visited" over time.
- Optional "match orientation" filter: only display images whose orientation fits the current screen orientation.

### Multiple folders
- Currently a single SAF folder. Allow **multiple source folders**, each toggleable, with per-folder settings (include subfolders or not).
- Exclude-list: hide specific subfolders (e.g. screenshots, private albums) without moving them.

### Video support
- Play short videos (mp4) in the slideshow with sound on/off setting, auto-advance at video end.
- Coil can handle frames; `ExoPlayer` (media3) would be needed for full playback — consider as a stretch goal.

### Smarter shuffle
- "No repeat until everything shown" mode: like RANDOM, but guarantees each image appears once per cycle.
- "Start at" rule: always begin from a specific sort position (e.g. newest photo) with an option in settings.

## 2. Dashboard widgets

### Today's agenda card
- The calendar is currently only accessible through the drill-down widget. Add a compact **"up next" strip**: next 1–3 events of the day (time + title + color) always visible on the frontpage, with the full calendar one tap away.

### Weather enrichment (Open-Meteo, still free/no key)
- **Sunrise / sunset** times (already in the API response, just display it).
- Wind speed & direction, UV index, "feels like" temperature in the expanded widget.
- **Air quality** widget via the separate Open-Meteo air-quality API.

### Battery widget
- Wall-mounted tablets run on battery/USB — show a small battery % + charging icon in the top bar (it existed in early versions when tapping; make it a permanent, optional element).

### Other ideas (pick by interest)
- **RSS / news feed** widget: raw `HttpURLConnection` fetch of a user-configured feed, one line ticker.
- **Music / radio widget**: simple streaming radio player (one preset URL), play/pause button.
- **Notes / todo widget**: plain text file on the device (or a shared note) displayed as a checklist.
- **Birthday countdowns**: parsed from calendar events, "X days until…" banner.

## 3. Sleep mode & display

### Real screen-off sleep
- Current sleep is a software black overlay. Use `DevicePolicyManager.lockNow()` (requires device admin) or drop brightness to 0 + `FLAG_KEEP_SCREEN_ON` removal for true screen off, saving OLED burn-in and power.
- Wake on touch, with an option to require a swipe/pin to fully wake.

### Auto-dim
- Ambient light sensor (if present) or time-based **brightness curve**: full brightness by day, dim at night — nicer than a hard sleep cut-off.

### Keep screen on
- A simple "never let the screen sleep" toggle (`FLAG_KEEP_SCREEN_ON`) for permanently plugged frames — currently probably relying on the system setting.

### Daydream / screensaver integration
- Register as a system **Daydream** service so the slideshow can run when the device is docked/idle.

## 4. Technical & robustness

### Image preloading
- Prefetch the next 2–3 images with Coil (`ImageRequest` with `preload`), so transitions are instant even over slow storage/network (if folders are on SMB/cloud in the future).

### Settings backup / restore
- Export/import all settings (and quick links) as a JSON file via SAF. Makes moving to a new device or reinstalling painless.

### Folder re-scan
- Currently the image list is scanned once at startup (probably). Re-scan periodically (WorkManager) or on a manual "refresh" button so newly added photos appear without an app restart.

### Crash resilience
- Auto-restart the activity after an unexpected crash (crash handler + restart intent) — important for an always-on frame device.

### Remote control (stretch goal)
- Tiny embedded HTTP server (e.g. NanoHTTPD or a raw socket, in line with the no-network-libs constraint) exposing a web page on the LAN: change folder, skip image, pause, edit quick links from a phone/browser. Very handy for a wall-mounted frame.

## 5. UX polish

- Text size scaling option for widgets (bigger clock/weather for far-away viewing).
- Double-tap anywhere to toggle pause (quick, discoverable) — distinct from the sleep override.
- Show a subtle progress indicator (thin line) for time until next image.
- Per-widget background opacity setting (some photos need a darker scrim behind text than others).

## 6. Accessibility

- Content descriptions audit for all icons (screen readers).
- Minimum touch target check for small buttons (reorder arrows in settings, etc.).
- Support for system font scale in all text.
