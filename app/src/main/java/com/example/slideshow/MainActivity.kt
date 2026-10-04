package com.example.slideshow

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.ImageLoader
import com.example.slideshow.data.QuickLink
import com.example.slideshow.data.SortOrder
import com.example.slideshow.data.quickLinksFromJson
import com.example.slideshow.data.quickLinksToJson
import com.example.slideshow.ui.MainScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"

    private companion object {
        const val KEY_RANDOM_SEED = "random_seed"
    }

    private var settingsState by mutableStateOf(AppSettings())
    private var imagesState by mutableStateOf<List<ImageItem>>(emptyList())

    // Result launcher for SAF directory picker
    private val openDirectoryLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                // Grant persistent read access to the directory
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(uri, takeFlags)

                // Get user friendly path representation
                val docPath = uri.path ?: ""
                val folderName = docPath.substringAfterLast("/").substringAfterLast(":")
                val folderDisplay = if (folderName.isEmpty()) "Root Folder" else folderName

                settingsState = settingsState.copy(
                    folderUri = uri,
                    folderPathText = folderDisplay
                )
                saveSettings()
                scanImages()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to take persistable URI permission or parse folder name", e)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Rotation is handled by the activity (configChanges in the manifest) so the
        // activity is not recreated and the current image order/index is kept. When a
        // recreation still happens (process restore), reuse the persisted seed so the
        // shuffled order is not reshuffled.
        loadSettings(savedInstanceState?.getLong(KEY_RANDOM_SEED))

        // Scan images on launch if a folder is already configured
        scanImages()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        settings = settingsState,
                        images = imagesState,
                        onSettingsChanged = { updatedSettings ->
                            settingsState = updatedSettings
                            saveSettings()
                        },
                        onPickFolder = {
                            openDirectoryLauncher.launch(null)
                        }
                    )
                }
            }
        }
    }

    private fun scanImages() {
        val uri = settingsState.folderUri ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            val list = ImageLoader.scanDirectory(this@MainActivity, uri)
            withContext(Dispatchers.Main) {
                imagesState = list
                Log.d(TAG, "Scanned ${list.size} images from directory.")
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_RANDOM_SEED, settingsState.randomSeed)
    }

    private fun loadSettings(seedOverride: Long? = null) {
        val prefs = getSharedPreferences("slideshow_prefs", MODE_PRIVATE)
        val uriStr = prefs.getString("folder_uri", null)
        val folderPathText = prefs.getString("folder_path_text", "No folder selected")
        val interval = prefs.getInt("interval", 15)
        val sortOrderName = prefs.getString("sort_order", SortOrder.RANDOM.name)
        val lat = prefs.getFloat("weather_lat", 48.8566f).toDouble()
        val lon = prefs.getFloat("weather_lon", 2.3522f).toDouble()
        val city = prefs.getString("weather_city", "Paris") ?: "Paris"
        val sleepEnabled = prefs.getBoolean("sleep_enabled", false)
        val sleepStartH = prefs.getInt("sleep_start_h", 22)
        val sleepStartM = prefs.getInt("sleep_start_m", 0)
        val sleepEndH = prefs.getInt("sleep_end_h", 7)
        val sleepEndM = prefs.getInt("sleep_end_m", 0)
        val calendarEnabled = prefs.getBoolean("calendar_enabled", true)
        val weatherEnabled = prefs.getBoolean("weather_enabled", true)
        val timeEnabled = prefs.getBoolean("time_enabled", true)
        val showSeconds = prefs.getBoolean("show_seconds", false)
        val dateEnabled = prefs.getBoolean("date_enabled", true)
        val dateFormat = prefs.getString("date_format", "EEEE, d MMMM yyyy") ?: "EEEE, d MMMM yyyy"
        val quickLinks = quickLinksFromJson(prefs.getString("quick_links", null))
        val quickLinksEnabled = prefs.getBoolean("quick_links_enabled", true)
        val folderUri = uriStr?.let { Uri.parse(it) }

        val parsedSortOrder = try {
            SortOrder.valueOf(sortOrderName ?: SortOrder.RANDOM.name)
        } catch (e: Exception) {
            SortOrder.RANDOM
        }

        // Fresh random seed on every app start so RANDOM order starts from a
        // different image each launch; rotation keeps the current seed (either via
        // configChanges or the savedInstanceState override) so no reshuffle happens.
        val newRandomSeed = seedOverride ?: kotlin.random.Random.nextLong()

        settingsState = AppSettings(
            folderUri = folderUri,
            folderPathText = folderPathText ?: "No folder selected",
            transitionIntervalSec = interval,
            sortOrder = parsedSortOrder,
            weatherLat = lat,
            weatherLon = lon,
            weatherCity = city,
            isSleepScheduleEnabled = sleepEnabled,
            sleepStartHour = sleepStartH,
            sleepStartMinute = sleepStartM,
            sleepEndHour = sleepEndH,
            sleepEndMinute = sleepEndM,
            isCalendarEnabled = calendarEnabled,
            isWeatherEnabled = weatherEnabled,
            isTimeEnabled = timeEnabled,
            showSeconds = showSeconds,
            isDateEnabled = dateEnabled,
            dateFormat = dateFormat,
            isQuickLinksEnabled = quickLinksEnabled,
            quickLinks = quickLinks,
            randomSeed = newRandomSeed,
        )
    }

    private fun saveSettings() {
        val prefs = getSharedPreferences("slideshow_prefs", MODE_PRIVATE)
        prefs.edit().apply {
            putString("folder_uri", settingsState.folderUri?.toString())
            putString("folder_path_text", settingsState.folderPathText)
            putInt("interval", settingsState.transitionIntervalSec)
            putString("sort_order", settingsState.sortOrder.name)
            putFloat("weather_lat", settingsState.weatherLat.toFloat())
            putFloat("weather_lon", settingsState.weatherLon.toFloat())
            putString("weather_city", settingsState.weatherCity)
            putBoolean("sleep_enabled", settingsState.isSleepScheduleEnabled)
            putInt("sleep_start_h", settingsState.sleepStartHour)
            putInt("sleep_start_m", settingsState.sleepStartMinute)
            putInt("sleep_end_h", settingsState.sleepEndHour)
            putInt("sleep_end_m", settingsState.sleepEndMinute)
            putBoolean("calendar_enabled", settingsState.isCalendarEnabled)
            putBoolean("weather_enabled", settingsState.isWeatherEnabled)
            putBoolean("time_enabled", settingsState.isTimeEnabled)
            putBoolean("show_seconds", settingsState.showSeconds)
            putBoolean("date_enabled", settingsState.isDateEnabled)
            putString("date_format", settingsState.dateFormat)
            putBoolean("quick_links_enabled", settingsState.isQuickLinksEnabled)
            putString("quick_links", quickLinksToJson(settingsState.quickLinks))
            apply()
        }
    }
}
