package com.example.slideshow.ui

/** User-facing copy explaining the weather setting and the city display label. */
object WeatherSettingsText {
    const val ENABLE_HELP =
        "Off by default so the app makes no network request at first launch. Turn on to show the weather button on the dashboard."

    const val CITY_NAME_HELP =
        "Display name only — weather is fetched from the latitude and longitude below. " +
            "Use Auto-discover location or Look up a place to fill them in, or look up the coordinates and enter them there to change the forecast."

    const val PLACE_SEARCH_LABEL = "Find a place by name"
    const val PLACE_SEARCH_BUTTON = "Look up"
    const val PLACE_SEARCHING = "Looking up…"
    const val PLACE_SEARCH_HELP =
        "Looks up a place name via Photon (OpenStreetMap) and fills the coordinates below. " +
            "Your city name is kept so you can use a custom label."
    const val PLACE_SEARCH_SUCCESS =
        "Coordinates found. You can edit the city name and coordinates below."
    const val PLACE_SEARCH_FAILURE =
        "No matching place found, or the lookup failed. Check your connection and try again."

    const val DISCOVER_BUTTON = "Auto-discover location"
    const val DISCOVERING = "Discovering…"
    const val DISCOVER_HELP =
        "Estimates your location from your IP address via BigDataCloud (no GPS permission needed). " +
            "The result is approximate; you can edit the fields afterwards."
    const val DISCOVERY_SUCCESS = "Location found. Latitude, longitude and city name updated."
    const val DISCOVERY_FAILURE =
        "Could not discover location. Check your connection and try again."
}
