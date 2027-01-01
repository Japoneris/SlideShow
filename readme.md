<p align="center">
  <img src="docs/logo.png" alt="SlideShow logo" width="180">
</p>

# SlideShow

This is a SlideShow app. It is made to run on a tablet.

[See for visuals](https://japoneris.github.io/SlideShow/)

It turns a tablet into a simple photo frame: choose a folder of pictures, let them cycle on the screen, and keep a small dashboard with the time, date, weather and agenda visible over the photo. The app is designed for a personal, always-on tablet — no account, no tracking, no cloud service required. It works offline; weather and photo-location lookup are optional.

SlideShow is Free and Open Source Software (MIT) and is prepared for publication on F-Droid.

## Why

did I build that?

I bought for my GrandMa a Frameo Tablet.
This was a VERY BAD EXPERIENCE.

- All my photo were grouped into folder with dedicated naming => Frameo cannot explore subfolder. All your photo should be in the root directory.
- I live 500 km away from my grandma. I wanted to update easily photo => Frameo do it via their private app. You need to pay for managing the photo.
- When you think about a tablet, you think about moving it wherever you want whenever you want. Frameo tablet has no battery.

For all these reason, I decided to build a better app. This can run in a very cheap tablet.

## Features

### Slideshow and images

- Reads images recursively from a folder chosen with the Android document picker (SAF).
- Adjustable display interval: 15 seconds, 30 seconds, or a custom value.
- Play/pause control; swipe left or right to go to the previous or next photo.
- Sort by file name, date added, EXIF capture date, or shuffle with a fresh seed on every launch.
- Three display modes: crop to fill the screen, fit with black borders, or fit over a darkened blurred background.
- Optional orientation filter: show only landscape photos on a landscape screen and portrait photos on a portrait screen.
- Image info panel with resolution, file size, dates and EXIF camera/GPS details.

### Dashboard widgets

- Always-visible clock and date, with configurable formats.
- Weather widget using Open-Meteo: current conditions and a three-day forecast, with no API key.
- Calendar widget backed by the Android calendar provider, intended for DAVx⁵-synced CalDAV calendars; day, week and month views with event details.
- Quick links panel for user-defined shortcuts such as web pages or `tel:` links.
- Tapping the empty screen hides the widgets; the play/pause button stays next to the widget buttons.
- First-run and empty-folder setup screen with a folder picker and a settings shortcut.

### Tablet behaviour

- Keeps the screen on while the slideshow runs.
- Configurable daily sleep schedule using a software black overlay; double-tap temporarily overrides it.
- Settings split into sub-menus: slideshow, quick links, weather and agenda.

### Privacy

- No analytics, advertising, Firebase or Google Play Services.
- The slideshow works without network access; weather is opt-in through the widget setting.
- GPS reverse geocoding for the info panel is off by default and must be enabled explicitly.
- Calendar access is read-only.

## Screenshots

Device captures from a 10-inch tablet, downscaled for a quick preview:

<p align="center">
  <img src="docs/screenshots/dashboard-landscape.jpg" alt="Dashboard in landscape" width="420">
  <img src="docs/screenshots/weather-landscape.jpg" alt="Weather widget" width="420">
  <img src="docs/screenshots/agenda-landscape.jpg" alt="Calendar widget" width="420">
</p>
<p align="center">
  <img src="docs/screenshots/dashboard-portrait.jpg" alt="Dashboard in portrait" width="260">
  <img src="docs/screenshots/menu-portrait.jpg" alt="Menu and settings access" width="260">
  <img src="docs/screenshots/image-info-portrait.jpg" alt="Image info panel" width="260">
</p>

The full set used for F-Droid metadata is in
`fastlane/metadata/android/en-US/images/tenInchScreenshots/`.

## Documentation

- [Architecture](docs/architecture.md)
- [Build and development notes](AGENTS.md)

## Ideas for later

These are ideas, not implemented features:

- Image tags, using file names and folder names as a simple tag source.
- Folder-based collections, including nested folders.
- Updating photos remotely through Syncthing or Tailscale.

## License

Released under the MIT License. See [LICENSE](LICENSE) for the full text.
