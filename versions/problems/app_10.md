# app_v10 issues

## Image information display

- In previous problem log (v9), we asked to get a button to get image info. We did not get it, instead, when clicking on the screen we have widget and image info displaying, which is not the expected behavior.
- When the image info display, there is an extra button to get all image metadata

New expected behavior for a better UI:
- We need an info button on top right where when clicked, display all image info.
- When I mean all image info, it is the location, the name, the collections (if any), and all the extra metadata
- This mean that we do not have an extra button for getting more info
- When pressing the button for image info, we can have either in portrait mode a pannel appearing from bellow (to keep part of the image visible), while in paysage mode a right pannel with the info
- When the image pannel shows up, the slideshow does not switch images anymore. We need to close the pannel to start the slideshow again

## Widgets

- In the config menu, we should have somewhere a way to opt in / opt out for the widget. For instance, as the calendar is non-functionnal, we may want to not display it
- For displaying the widget, we would like to do the same: to have one button to show the widget as for image metadata (if activated in the settings). 
    - If we click on the "agenda" icon, we display the calendar widget
    - If we click on the "cloud/sun" icon, we display the weather widget
This way, the screen will be cleaner, and info easy to access


- For the calendar, we should be able, in the widget, to easily specify the view: day view, week view, or month view, and have left/right buttons to switch from previous to next
