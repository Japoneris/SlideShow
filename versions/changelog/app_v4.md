# app_v4

Implements all points from `versions/problems/app_3.md`:

## 1. Datetime configuration

- **Show Time toggle** — settings switch to hide/show the clock on the dashboard
- **Show Seconds toggle** — switches `HH:mm:ss` ↔ `HH:mm` (visible only when time is enabled)
- **Show Date toggle** — settings switch to hide/show the date
- **Date Format selector** — radio buttons with 5 formats: full (`Monday, 1 January 2026`), abbreviated, DD/MM/YYYY, MM/DD/YYYY, YYYY-MM-DD
- New **Datetime Configuration** card in Settings section

## 2. Image metadata & collection label fix

- **Bottom "Active Collection" text removed** — only the "Select a source folder" warning appears when no folder is configured
- **Top controls overlay** now correctly shows `Active Collection: <folderPathText>` instead of the incorrect `Collection: all photos`
- **Image metadata** — the top controls bar displays the modification date below the collection name
- **"More Info" button** (ℹ️ icon) opens an `AlertDialog` with full metadata: collection name, active collection, modification date, and file size (scanned via `DocumentsContract.COLUMN_SIZE`)

## 3. Image display grayish fix

- Changed `AsyncImage` `alpha` from `0.5f` to `1.0f` — images now display at full brightness
- Widget cards use semi-transparent dark backgrounds (`Color(0xCC0F172A)`) for readability over any image

## 4. Optimized weather widget

- **Collapsible** — shows only current temperature + condition + city name by default; tap ▼ to expand the 3-day forecast
- **City label** — "Weather" header replaces `"Weather: Paris"`; city name shown as small text below the condition description
- Refresh and expand/collapse buttons in the widget header row

## 5. Fullscreen mode (removed in v4.1)

Initial implementation used `WindowInsetsController` (API 30+) to hide system bars, but it crashed on tap. Removed in favor of simpler control overlay without system UI manipulation. The `isFullscreenMode` setting was removed from `AppSettings` and Settings.

## 6. Icon updated

- Replaced `ic_launcher_foreground.png` with `icon_v2.png`
- Background changed from `#0F172A` to `#FFFFFF` (white) per request
