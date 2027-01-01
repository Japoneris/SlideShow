# v0.0.21 (versionCode 21)

Slideshow navigation fix, weather locations and temperature units, and full image paths in photo details.

- Fixed horizontal swipe navigation: the gesture listener previously captured a stale
  image index from an earlier composition, so repeated swipes kept jumping between the
  same two photos while automatic slideshow worked normally. Swipes now resolve the
  current index at gesture time, and all mutable state read inside the gesture
  coroutine uses updated values.
- The weather widget can display temperatures in Celsius (°C) or Fahrenheit (°F);
  the selected unit applies to the current temperature and to the 3-day forecast.
- Weather settings now manage several named locations. Add, edit or remove locations;
  use the left and right arrows on the weather widget to switch between them. The
  active location's forecast is fetched and cached per location.
- The "City Name" field in weather settings is now labelled "Display Name", since it
  only controls the label shown in the widget and does not affect the forecast.
- Added a clickable "Find or view coordinates on latitude.to" link next to the
  latitude and longitude fields, alongside the existing Photon place search and
  BigDataCloud IP-based location discovery.
- Image details now show the absolute path on the device (including subfolders),
  or the subfolder path relative to the selected root for providers that do not
  expose a filesystem path.
- Added JVM tests for live-index swipe navigation, weather unit conversion,
  multi-location JSON persistence and migration from a single legacy location,
  weather refresh keys, latitude.to URL formatting and absolute path derivation.
