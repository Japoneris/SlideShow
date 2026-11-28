# Project Goals

The goal of the project is to provide an Android App allowing to slide show photographs.

# Features

## P0

- Display photo in a slideshow mode
- Can configure how much time an image should stay on screen (15 sec, 30 sec, custom)
- The user can slide back to see the previous photograph, or skip the current if needed.
- The user can configure the frontpage with the following:
    - Date
    - Time
    - Current Weather
    - Weather forecast
    - Calendar
- Mode to turn off / on the tablet on a regular basis can be customized
- When the slideshow is on, the android table should not turn the screen off.
- The order of the images can be configured:
    - by added date
    - by image date
    - by image name
    - at random

## P1


### Image Tags

- The images can be tagged.
- The name of the image and / or the folder name can be used as a tag.
- It should be easy to configure the tag DB from any OS. File description should be made available so that any experience user can update the file with its own scripts.

### Image Collections

- If an image is in a folder, it it considered as a collection.
- Several hierarchies of folders corresponds to several collections. 
    Ie, if A is a folder, which contains folder B and C, then A, B, and C are three collections.

### Remote Connection

- We should provide a way to simply update the images
- synchting is the first app of choice.
- Connecting through tailscale for long distance can be a good choice.

# License

Released under the MIT License. See [LICENSE](LICENSE) for the full text.

