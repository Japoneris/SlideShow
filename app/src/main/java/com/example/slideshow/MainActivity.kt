package com.example.slideshow

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.slideshow.data.AppSettings
import com.example.slideshow.data.FolderOverlap
import com.example.slideshow.data.FolderPaths
import com.example.slideshow.data.ImageFolder
import com.example.slideshow.data.ImageItem
import com.example.slideshow.data.ImageListRefresh
import com.example.slideshow.data.ImageLoader
import com.example.slideshow.data.ImageHashCache
import com.example.slideshow.data.SettingsRepository
import com.example.slideshow.data.SharedPreferencesSettingsStore
import com.example.slideshow.data.TagStore
import com.example.slideshow.ui.MainScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class FolderWarning(val folder: ImageFolder, val relation: FolderOverlap)

private enum class ScanMode { INITIAL, BACKGROUND, MANUAL }

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"

    private companion object {
        const val KEY_RANDOM_SEED = "random_seed"
    }

    private var settingsState by mutableStateOf(AppSettings())
    private var imagesState by mutableStateOf<List<ImageItem>>(emptyList())
    private var isScanningState by mutableStateOf(false)
    private var setupMessageState by mutableStateOf<String?>(null)
    private var folderWarningState by mutableStateOf<FolderWarning?>(null)
    private var scanJob: Job? = null
    private var scanGeneration = 0
    private var hasResumed = false

    private val settingsStore by lazy {
        SharedPreferencesSettingsStore(
            getSharedPreferences(SettingsRepository.PREFS_NAME, MODE_PRIVATE)
        )
    }
    private val tagStore by lazy { TagStore(settingsStore) }

    // Result launcher for SAF directory picker
    private val openDirectoryLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        // Remote SAF providers (for instance DAVx⁵ WebDAV mounts) do network I/O
        // inside their provider calls, so resolve the display name off the main thread.
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                val documentId = DocumentsContract.getTreeDocumentId(uri)
                val folder = ImageFolder(
                    uriString = uri.toString(),
                    documentId = documentId,
                    displayPath = resolveFolderDisplayName(uri, documentId)
                )
                withContext(Dispatchers.Main) { offerFolder(folder) }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to take persistable URI permission or parse folder name", e)
                withContext(Dispatchers.Main) {
                    setupMessageState = "Could not access that folder. Please choose another one."
                }
            }
        }
    }

    private fun resolveFolderDisplayName(treeUri: Uri, documentId: String): String {
        val documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
        val projection = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        contentResolver.query(documentUri, projection, null, null, null)?.use { cursor ->
            val nameColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            if (nameColumn >= 0 && cursor.moveToFirst()) {
                cursor.getString(nameColumn)?.takeIf { it.isNotBlank() }?.let { return it }
            }
        }
        return FolderPaths.displayPath(documentId)
    }

    private fun offerFolder(folder: ImageFolder) {
        val relation = FolderPaths.relationToAll(
            settingsState.folders.map { it.documentId },
            folder.documentId
        )
        if (relation == FolderOverlap.NONE) {
            addFolder(folder)
        } else {
            folderWarningState = FolderWarning(folder, relation)
        }
    }

    private fun addFolder(folder: ImageFolder) {
        settingsState = settingsState.copy(folders = settingsState.folders + folder)
        setupMessageState = null
        folderWarningState = null
        saveSettings()
        scanImages()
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

        // Rescan the selected folders while the app is in the foreground so newly
        // added photos appear without restarting the app. Background scans are
        // silent and do not replace the list unless its contents changed.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    delay(ImageListRefresh.INTERVAL_MS)
                    scanImages(ScanMode.BACKGROUND)
                }
            }
        }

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
                        tagStore = tagStore,
                        onSettingsChanged = { updatedSettings ->
                            val foldersChanged = updatedSettings.folders.map { it.uriString } !=
                                settingsState.folders.map { it.uriString }
                            settingsState = updatedSettings
                            saveSettings()
                            if (foldersChanged) {
                                ImageHashCache.clear()
                                scanImages(ScanMode.INITIAL)
                            }
                        },
                        onPickFolder = {
                            openDirectoryLauncher.launch(null)
                        },
                        onSyncImages = { scanImages(ScanMode.MANUAL) }
                    )
                }
                folderWarningState?.let { warning ->
                    val isDuplicate = warning.relation == FolderOverlap.SAME
                    AlertDialog(
                        onDismissRequest = { folderWarningState = null },
                        title = {
                            Text(if (isDuplicate) "Folder already added" else "Overlapping folders")
                        },
                        text = {
                            Text(
                                if (isDuplicate) {
                                    "\"${warning.folder.displayPath}\" is already a photo source."
                                } else {
                                    "\"${warning.folder.displayPath}\" overlaps a folder already selected. Images in the overlap will be shown only once. Add it anyway?"
                                }
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    if (isDuplicate) folderWarningState = null else addFolder(warning.folder)
                                }
                            ) {
                                Text(if (isDuplicate) "OK" else "Add anyway")
                            }
                        },
                        dismissButton = if (isDuplicate) null else {
                            {
                                TextButton(onClick = { folderWarningState = null }) {
                                    Text("Cancel")
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    /**
     * Progressive scan: [ScanMode.INITIAL] publishes the first batch immediately so
     * the slideshow starts before a large folder tree has been fully read, then
     * continues silently in the background. [ScanMode.BACKGROUND] (every 30 s and
     * on resume) streams newly copied photos into the list as batches arrive and
     * reconciles deletions at the end. [ScanMode.MANUAL] rebuilds the whole list.
     */
    private fun scanImages(mode: ScanMode = ScanMode.INITIAL) {
        val folders = settingsState.folders
        // A background refresh must not cancel an already-running explicit scan.
        if (mode == ScanMode.BACKGROUND && scanJob?.isActive == true) return
        scanJob?.cancel()
        val generation = ++scanGeneration

        if (folders.isEmpty()) {
            scanJob = null
            isScanningState = false
            imagesState = emptyList()
            setupMessageState = null
            return
        }

        if (mode != ScanMode.BACKGROUND) {
            isScanningState = true
            setupMessageState = null
        }
        scanJob = lifecycleScope.launch(Dispatchers.IO) {
            var setupHidden = mode != ScanMode.INITIAL
            val list = try {
                ImageLoader.scanDirectories(
                    context = this@MainActivity,
                    folders = folders,
                    onBatch = onBatch@{ batch ->
                        if (generation != scanGeneration || !isActive || mode == ScanMode.MANUAL) {
                            return@onBatch
                        }
                        withContext(Dispatchers.Main) {
                            if (generation != scanGeneration) return@withContext
                            if (!setupHidden && batch.isNotEmpty()) {
                                setupHidden = true
                                isScanningState = false
                                setupMessageState = null
                            }
                            imagesState = ImageListRefresh.mergeNew(
                                imagesState, batch
                            ) { it.uri.toString() }
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error scanning directory", e)
                emptyList()
            }
            if (!isActive || generation != scanGeneration) return@launch
            withContext(Dispatchers.Main) {
                if (generation != scanGeneration) return@withContext
                isScanningState = false
                if (ImageListRefresh.shouldReplace(imagesState, list)) {
                    imagesState = list
                }
                setupMessageState = if (imagesState.isEmpty()) {
                    "No images were found in the selected folders."
                } else {
                    null
                }
                Log.d(TAG, "Scanned ${list.size} images from ${folders.size} folders.")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // onCreate already scans on first launch; rescan when returning to the app
        // so photos copied over while it was in the background show up immediately.
        if (hasResumed) scanImages(ScanMode.BACKGROUND)
        hasResumed = true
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
