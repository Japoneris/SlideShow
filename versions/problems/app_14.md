# Bug

No bugs found so far, everything OK

# Features

## Quicklinks dedicated menu

In the menu, there is only one setting menu for all.
We would like instead one config menu per widget, so the access is easier.
- One menu to configure the quicklinks, 
- One menu to configure the weather
- One menu for the agenda
- One menu for the main settings


## Image configuration

Today, the normal behavior is "random slideshow, when we rotate, keep the same image".

### Image order

Current is random.
We want to have in the menu a way to select:
- random
- alphabetical order (folder + filename)
- date order

## Image adjustment

The current behavior is "If the image is portrait but screen is landscape, then we zoom on the image to get no border.
We want to add in the config a way for the user to customize:
- zoom 
- black border
- blurred background (the image is zoomed and blured + darken) so that the background looks consistent.

## Image subsetting

Related to the previous point, we would like another option which is a kind of "filter by rotation".

- In landscape mode, only show landscape image
- In portrait mode, only show portrait image

We should have a dedicated switch for that, which deactivate the image adjustment part.
In that case, when we rotate the screen, we should not preserve the current image, as it is breaking the rule of this specific mode. This is tricky to implement, be carefull to not break things when implementing this mode