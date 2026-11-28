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
import com.example.slideshow.data.SettingsRepository
import com.example.slideshow.data.SharedPreferencesSettingsStore
import com.example.slideshow.ui.MainScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"

    private companion object {
        const val KEY_RANDOM_SEED = "random_seed"
    }

    private var settingsState by mutableStateOf(AppSettings())
    private var imagesState by mutableStateOf<List<ImageItem>>(emptyList())
    private var isScanningState by mutableStateOf(false)
    private var setupMessageState by mutableStateOf<String?>(null)
    private var scanJob: Job? = null

    private val settingsStore by lazy {
        SharedPreferencesSettingsStore(
            getSharedPreferences(SettingsRepository.PREFS_NAME, MODE_PRIVATE)
        )
    }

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
                setupMessageState = null
                saveSettings()
                scanImages()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to take persistable URI permission or parse folder name", e)
                setupMessageState = "Could not access that folder. Please choose another one."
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
                        isScanning = isScanningState,
                        setupMessage = setupMessageState,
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
        val uri = settingsState.folderUri
        scanJob?.cancel()

        if (uri == null) {
            isScanningState = false
            return
        }

        isScanningState = true
        setupMessageState = null
        scanJob = lifecycleScope.launch(Dispatchers.IO) {
            val list = try {
                ImageLoader.scanDirectory(this@MainActivity, uri)
            } catch (e: Exception) {
                Log.e(TAG, "Error scanning directory", e)
                emptyList()
            }
            if (!isActive) return@launch
            withContext(Dispatchers.Main) {
                isScanningState = false
                imagesState = list
                setupMessageState = if (list.isEmpty()) {
                    "No images were found in the selected folder."
                } else {
                    null
                }
                Log.d(TAG, "Scanned ${list.size} images from directory.")
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_RANDOM_SEED, settingsState.randomSeed)
    }

    private fun loadSettings(seedOverride: Long? = null) {
        settingsState = SettingsRepository.load(settingsStore, seedOverride)
    }

    private fun saveSettings() {
        SettingsRepository.save(settingsStore, settingsState)
    }
}
