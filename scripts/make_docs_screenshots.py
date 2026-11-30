#!/usr/bin/env python3
"""Regenerate the web-sized screenshots in docs/screenshots/ from Screenshots/.

Usage:  python3 scripts/make_docs_screenshots.py

Sources are the full-resolution device captures, grouped by release:
  Screenshots/v17/   previous release
  Screenshots/v19/   current release

Naming inside a release folder: Land_ = landscape, Port_ = portrait,
Settings_ = a settings screen.

Landscape output is 1024 px wide, portrait and settings output 500 px wide,
saved as progressive JPEG at quality 78. Add a new tuple to JOBS after taking
new captures, then update docs/index.html, docs/features.html and readme.md.

Requires Pillow (python3 -m pip install Pillow).
"""

import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
V17 = os.path.join(ROOT, "Screenshots", "v17")
V19 = os.path.join(ROOT, "Screenshots", "v19")
OUT = os.path.join(ROOT, "docs", "screenshots")

# output name -> (source folder, source file, output width in px)
JOBS = [
    # landscape
    ("dashboard-landscape.jpg", V19, "Land_agenda_weather_winter.jpg", 1024),
    ("weather-landscape.jpg", V17, "Landscape_weather.jpg", 1024),
    ("agenda-landscape.jpg", V17, "Landscape_agenda.jpg", 1024),
    ("photo-blurred-landscape.jpg", V19, "Land_winter_blured_border.jpg", 1024),
    ("image-info-landscape.jpg", V19, "Land_image_info.jpg", 1024),
    ("photo-only-landscape.jpg", V19, "Land_empty.jpg", 1024),
    ("settings-main.jpg", V19, "Settings_main.jpg", 1024),
    # portrait
    ("dashboard-portrait.jpg", V19, "Port_agenda_winter.jpg", 500),
    ("weather-portrait.jpg", V19, "Port_weather.jpg", 500),
    ("photo-only-portrait.jpg", V19, "Port_empty.jpg", 500),
    ("image-info-portrait.jpg", V19, "Port_image_info.jpg", 500),
    ("menu-portrait.jpg", V17, "Portrait_menu.jpg", 500),
    ("agenda-details-portrait.jpg", V17, "Portrait_widget_agenda_details.jpg", 500),
    ("settings-slideshow.jpg", V19, "Settings_slideshow.jpg", 500),
    ("settings-widget.jpg", V19, "Settings_widget.jpg", 500),
    ("settings-weather.jpg", V19, "Settings_weather.jpg", 500),
    ("settings-agenda.jpg", V19, "Settings_agenda.jpg", 500),
    ("settings-quick-links.jpg", V17, "Portrait_settings_quick_links.jpg", 500),
    ("agenda-portrait.jpg", V19, "Screenshot_2026-11-30-18-01-27-706_io.github.japoneris.slideshow.jpg", 500),
    ("weather-portrait-v2.jpg", V19, "Screenshot_2026-11-30-18-02-04-847_io.github.japoneris.slideshow.jpg", 500),
    ("both-portrait.jpg", V19, "Screenshot_2026-11-30-18-04-13-859_io.github.japoneris.slideshow.jpg", 500),
    ("weather-right-whale.jpg", V19, "Screenshot_2026-11-30-18-04-55-519_io.github.japoneris.slideshow.jpg", 500),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    missing = 0
    for name, folder, src, width in JOBS:
        path = os.path.join(folder, src)
        if not os.path.exists(path):
            print(f"MISSING  {path}")
            missing += 1
            continue
        with Image.open(path) as im:
            im = im.convert("RGB")
            w, h = im.size
            im = im.resize((width, round(h * width / w)), Image.Resampling.LANCZOS)
            dest = os.path.join(OUT, name)
            im.save(dest, "JPEG", quality=78, optimize=True, progressive=True)
        print(f"{name:34s} {width}x{round(h * width / w)} "
              f"{os.path.getsize(dest) // 1024:4d} KiB  <- {src}")
    if missing:
        print(f"{missing} source file(s) missing", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
