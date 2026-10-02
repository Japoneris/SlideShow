# Issues

- When we rotate the screen, from paysage to portrait or the other way around, it shuffle the image, while the behavior should be "keep the same image, just rotate". It also re-shuffle completely the image order. Moving from portrait to paysage to portrait does not bring back the same image.
- In portrait mode, the widget takes all the space available, leaving no room for image view. For portrait, it is fine.
- There is redundant settings buttons: on the left, a hamburger, on the right, a screw/wheel. We should keep only the hamburger to access the menu.

Current model
- The current mode if we do not touch the screen is "slide show in background and widget expanded on top of them. to get the view on the full image, we need to click on the screen. And it display image metadata.
Expected mode:
We want the default behavior to be slideshow with no metadata. Metadata should be displayed on a tap over a button (maybe replace our wheel button by an info button). We should type on the screen to remove metadata
When we tap on the screen, widgets should appear, and disapear either with a tap outside their box, or waiting for 15 secs.