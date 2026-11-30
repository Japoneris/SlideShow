# v0.0.19 (versionCode 19)

Several photo folders, a configurable dashboard layout and image tags.

- Select several source folders at once; photos from overlapping folders are shown only once.
  WebDAV mounts exposed by DAVx⁵ and other folder-capable SAF providers can be picked as
  sources, and remote folders skip the per-image EXIF read so a scan does not download every
  original. A scan indicator shows when a folder is still being read.
- Give each screen orientation its own widget arrangement (stacked or side by side), with a
  horizontal alignment and a width percentage for the weather and agenda widgets.
- Widget widths are percentages of the screen width, so showing or hiding the quick links bar
  no longer resizes the widgets. The bar still gets its own space on screen for placement.
- Quick links became a compact bar on the edge you choose, sized to its content, with a
  configurable background opacity and a dashboard button to hide or show it.
- Add image tags: label the photo currently on screen from the dashboard, or import a
  validated JSON file keyed by image MD5. Imports fill the gaps left by manual tags and
  overwrite them only on request; export the same JSON any time to move tags to another device.
- The tag now sits closer to the bottom of the screen and its background opacity is
  configurable (Settings → Image Tags).
- Publish the GitHub Pages site with home, features, install, privacy and changelog pages,
  and refresh its screenshots from the current build.
- Add JVM tests for folder JSON and paths, image hashing, tag parsing, import and store, and
  widget sizing (98 tests total).
