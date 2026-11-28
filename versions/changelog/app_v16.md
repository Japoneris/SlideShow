# v1.8 (v16)

## Bug fixes

- Fixed duplicate "Quick Links" sections in settings
- Fixed duplicate Weather and Calendar Connection sections in settings

## Features

### Settings sub-menus

Settings is now organized into dedicated sub-menus for easier navigation:

- **Slideshow** — folder picker, transition interval, sort order, image display mode, image subsetting, datetime configuration, sleep schedule
- **Quick Links** — enable/disable toggle and link management (add, edit, delete, reorder)
- **Weather** — enable/disable toggle and location configuration (city, lat, lon)
- **Agenda** — enable/disable toggle and DAVx5 connection info

### Image display mode

New setting to control how images are displayed on screen:

- **Zoom** (default) — crop to fill the screen
- **Black Border** — fit the image with black bars
- **Blurred Background** — fit the image with a darkened, blurred background fill

### Image subsetting by orientation

New toggle that filters images based on current screen orientation:

- Landscape screen → only landscape images
- Portrait screen → only portrait images
- Disables the image display mode setting while active
- Resets to the first image on rotation (does not preserve current image)
