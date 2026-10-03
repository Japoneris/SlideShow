# app_v11 issues

## main buttons

In the last issue file, (app_10), I asked to get a button to get info for the images, and for the widget, to tap first on the screen, before the widget button appear.
Everything has been correctly implemented, yet, in term of user experience, typing on the screen to get the widget buttons, then to to click on the widget button, this is a bit inefficient. 
Therefore, I would like:
the slideshow behavior is unchanged, if we asked for image info, it is paused
The button for image info, weather widget, calendar are always visible (instead of typing on the screen)

## Display in landscape mode

In landscape  mode, the widget takes almost all the space.
For weather, the box should be large enough to display the forecast, nothing more
For the agenda, we need to reduce a bit the size also. Size in landscape  mode should be similar to size in portrait mode.

## Connection to existing calendar

We do not want to implement a calendar app. Only a way to display a calendar.
We may not want to connect to google calendar. We want to be able to connect to opensource calendar.
The app should sync to get data and display. We should not implement functions to edit it.
You should implement a menu with instruction to connect with the calendar

