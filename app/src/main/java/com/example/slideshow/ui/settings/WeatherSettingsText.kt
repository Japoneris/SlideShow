package com.example.slideshow.ui

/** User-facing copy explaining the weather settings, locations and display label. */
object WeatherSettingsText {
    const val ENABLE_HELP =
        "Off by default so the app makes no network request at first launch. Turn on to show the weather button on the dashboard."

    const val UNIT_TITLE = "Temperature unit"
    const val CELSIUS_LABEL = "Celsius (°C)"
    const val FAHRENHEIT_LABEL = "Fahrenheit (°F)"

    const val LOCATIONS_TITLE = "Locations"
    const val LOCATIONS_HELP =
        "Add several locations; use the left and right arrows on the weather widget to switch between them. " +
            "Select a location below to edit its display name and coordinates."

    const val ADD_LOCATION_BUTTON = "Add location"
    const val DELETE_LOCATION_DESCRIPTION = "Remove location"
    const val EDIT_LOCATION_TITLE = "Edit location"

    const val DISPLAY_NAME_LABEL = "Display Name"
    const val DISPLAY_NAME_HELP =
        "Display name only — weather is fetched from the latitude and longitude below. " +
            "Use Auto-discover location, Look up a place, or the latitude.to link to find them."

    const val COORDINATE_LINK_LABEL = "Find or view coordinates on latitude.to"
    const val COORDINATE_LINK_HELP =
        "Opens the coordinates above on latitude.to, where you can search an address or drag the marker to read its coordinates."

    const val PLACE_SEARCH_LABEL = "Find a place by name"
    const val PLACE_SEARCH_BUTTON = "Look up"
    const val PLACE_SEARCHING = "Looking up…"
    const val PLACE_SEARCH_HELP =
        "Looks up a place name via Photon (OpenStreetMap) and fills the coordinates below. " +
            "Your display name is kept so you can use a custom label."
    const val PLACE_SEARCH_SUCCESS =
        "Coordinates found. You can edit the display name and coordinates below."
    const val PLACE_SEARCH_FAILURE =
        "No matching place found, or the lookup failed. Check your connection and try again."

    const val DISCOVER_BUTTON = "Auto-discover location"
    const val DISCOVERING = "Discovering…"
    const val DISCOVER_HELP =
        "Estimates your location from your IP address via BigDataCloud (no GPS permission needed). " +
            "The result is approximate; you can edit the fields afterwards."
    const val DISCOVERY_SUCCESS = "Location found. Latitude, longitude and display name updated."
    const val DISCOVERY_FAILURE =
        "Could not discover location. Check your connection and try again."
}
