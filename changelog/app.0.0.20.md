# v0.0.20 (versionCode 20)

Weather location lookup and units, progressive photo scanning, automatic photo refresh,
calendar day handling and dashboard fixes.

- Weather settings can now fill latitude, longitude and display name automatically:
  "Auto-discover location" estimates the location from the IP address via BigDataCloud
  (no GPS permission needed), while "Find a place by name" looks up a place via
  Photon (OpenStreetMap) and fills the coordinates without replacing a custom display label.
  All three fields remain editable by hand.
- Weather is off by default so the app makes no network request at first launch.
- Photo folders are scanned progressively in batches of 20 deduplicated images:
  the first batch is shown as soon as it is found so the slideshow starts quickly
  on large collections, and the scan then continues silently in the background.
  The displayed photo's identity is latched from the first batch, so RANDOM order
  reshuffling on subsequent batches does not make the slideshow flicker through
  images; auto-advance resumes at the configured interval once the list settles.
- Photo folders are rescanned silently every 30 seconds while the app is in the
  foreground and on resume, so newly copied photos appear without restarting;
  an unchanged folder no longer resets the slideshow position.
- Slideshow Settings shows the number of indexed images and a "Sync now" button to
  rebuild the full collection (including removing deleted photos), in addition to
  the automatic 30-second foreground refresh.
- Orientation subsetting filters out portrait or landscape photos using their
  EXIF-displayed dimensions (orientations 5..8 swap width and height).
- Calendar day/week/month views and event details use CalendarContract.Instances
  START_DAY/END_DAY, so all-day events appear on the right day and multi-day
  events span every day they occupy.
- The dashboard top bar splits into two rows below 600 dp so no action button is
  clipped on narrow phones.
- Broken images show a file-name placeholder instead of a blank frame, and help
  text for the sleep schedule and weather settings was extracted and covered by tests.
- The "City Name" field in weather settings is now labelled "Display Name", since it
  only controls the label shown in the widget and does not affect the forecast.
  A clickable "Find or view coordinates on latitude.to" link was added next to the
  latitude and longitude fields as a manual coordinate lookup aid.
- The weather widget can display temperatures in Celsius (°C) or Fahrenheit (°F),
  for both the current temperature and the 3-day forecast.
- Weather settings now manage several named locations (add, edit or remove);
  the left and right arrows on the weather widget switch between them, with the
  active location's forecast fetched and cached per location.
- Image details show the absolute path on the device (including subfolders), or the
  subfolder path relative to the selected root for providers that expose no filesystem path.
- Fixed horizontal swipe navigation: the gesture listener previously captured a stale
  image index from an earlier composition, so repeated swipes kept jumping between the
  same two photos while automatic slideshow worked normally. Swipes now resolve the
  current index at gesture time, and all mutable state read inside the gesture
  coroutine uses updated values.
- Add JVM tests for image list refresh, orientation subsetting, location discovery,
  place search, broken-image text, sleep/weather settings text, calendar day ranges,
  EXIF orientation, widget sizing, settings persistence and weather polling, plus
  live-index swipe navigation, weather unit conversion, multi-location persistence and
  migration, latitude.to URL formatting, absolute path derivation, batched scan
  collection, incremental list merging and identity-based position resolution
  (161 tests total).
