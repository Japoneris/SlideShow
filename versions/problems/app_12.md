# APP v12 issues

## Random image start

- The app always start with the same random image all the time.
- We should start from a new image when the app start, (but not when we close a menu, where we should continue where we left)



## Calendar view

Calendar works OK, sync OK
We should be able, in a month/week view to click on a day to get the details of this day.

In the day view, we can see the list of events, yet, we cannot see the details

What is expected:
- When clicking on a day, we should get the view on that day. To go back to the month/week view, we should click on a back or close arrow. Design is left to you for the best UI
- When clicking on an event in a day, we should get access to the details. Possibly, as we do for image metadata, to open on the left / from the bottom a pannel showing the details

## Calendar size

In portrait mode, the calendar height is too small. Over a month, the last row is squeezed. We need to increase a bit the size

## Landscape mode

In landscape mode, the widget should be placed on the left, not in the top middle (blocking the view) to image.
