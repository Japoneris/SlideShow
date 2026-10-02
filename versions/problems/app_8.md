# app_v8 issues

## 1. Weather widget sizing
- Minimal size too small (temperature is cropped at 120dp)
- Expanded size too big (320dp, one or two lines of text could be added)
- Need better values: collapsed ~140dp, expanded ~260dp

## 2. Auto-resume delay
- 4 seconds is too short before hiding controls and resuming slideshow
- Should be 10 seconds

## 3. More Info — add GPS position
- Restrict to what was asked (resolution, ISO) + add GPS position from EXIF
- Remove any extra info not requested

## 4. Weather widget visibility while paused
- When tap to pause and see image, weather widget (and calendar) must disappear
- Clean screen to view the image

## 5. Header bar background
- Top info bar (file title, collection) background is too light, overlaps with date
- Make it darker for readability
