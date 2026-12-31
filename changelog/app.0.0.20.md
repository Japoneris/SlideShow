# v0.0.20 (versionCode 20)

Weather location lookup, automatic photo refresh, calendar day handling and dashboard fixes.

- Weather settings can now fill latitude, longitude and city name automatically:
  "Auto-discover location" estimates the location from the IP address via BigDataCloud
  (no GPS permission needed), while "Find a place by name" looks up a place via
  Photon (OpenStreetMap) and fills the coordinates without replacing a custom city label.
  All three fields remain editable by hand.
- Weather is off by default so the app makes no network request at first launch.
- Photo folders are rescanned silently every 30 seconds while the app is in the
  foreground and on resume, so newly copied photos appear without restarting;
  an unchanged folder no longer resets the slideshow position.
- Orientation subsetting filters out portrait or landscape photos using their
  EXIF-displayed dimensions (orientations 5..8 swap width and height).
- Calendar day/week/month views and event details use CalendarContract.Instances
  START_DAY/END_DAY, so all-day events appear on the right day and multi-day
  events span every day they occupy.
- The dashboard top bar splits into two rows below 600 dp so no action button is
  clipped on narrow phones.
- Broken images show a file-name placeholder instead of a blank frame, and help
  text for the sleep schedule and weather settings was extracted and covered by tests.
- Add JVM tests for image list refresh, orientation subsetting, location discovery,
  place search, broken-image text, sleep/weather settings text, calendar day ranges,
  EXIF orientation, widget sizing, settings persistence and weather polling
  (133 tests total).
