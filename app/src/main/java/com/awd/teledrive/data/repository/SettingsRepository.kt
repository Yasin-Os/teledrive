package com.awd.teledrive.data.repository

import android.content.Context
import android.util.Log
import com.awd.teledrive.data.remote.TelegramClient
import com.awd.teledrive.data.secure.SecureSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val telegramClient: TelegramClient,
    private val secureSettings: SecureSettings,
    @param:ApplicationContext private val context: Context
) {
    data class CacheStatistics(
        val totalSize: Long = 0,
        val thumbnails: Long = 0,
        val mediaAndFiles: Long = 0,
        val database: Long = 0
    )

    // H13/M31: disk-touching cache work runs here, never on the main thread.
    // Always attach a CoroutineExceptionHandler so a background failure never
    // crashes the app process.
    private val ioExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e(TAG, "Unhandled error in SettingsRepository IO coroutine", throwable)
    }
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + ioExceptionHandler)
    private val startupCacheApplied = AtomicBoolean(false)

    // All StateFlow properties MUST be initialized before any coroutine or
    // startup helper reads them (launching applyCacheSettings() from an init
    // block above these declarations raced with EncryptedSharedPreferences
    // reads on the main thread and crashed with NullPointerException on
    // _cacheSizeLimit.value / _cacheAgeLimit.value).
    private val _cacheSizeLimit = MutableStateFlow(secureSettings.getLong(KEY_CACHE_SIZE_LIMIT, DEFAULT_CACHE_SIZE))
    val cacheSizeLimit = _cacheSizeLimit.asStateFlow()

    private val _cacheAgeLimit = MutableStateFlow(secureSettings.getInt(KEY_CACHE_AGE_LIMIT, DEFAULT_CACHE_AGE))
    val cacheAgeLimit = _cacheAgeLimit.asStateFlow()

    private val _cacheLimitEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val cacheLimitEvent = _cacheLimitEvent.asSharedFlow()

    private val _isThumbnailAutoDownloadEnabled = MutableStateFlow(secureSettings.getBoolean(KEY_THUMBNAIL_AUTO_DOWNLOAD, true))
    val isThumbnailAutoDownloadEnabled = _isThumbnailAutoDownloadEnabled.asStateFlow()

    private val _isBackupWifiOnlyEnabled = MutableStateFlow(secureSettings.getBoolean(KEY_BACKUP_WIFI_ONLY, true))
    val isBackupWifiOnlyEnabled = _isBackupWifiOnlyEnabled.asStateFlow()

    private val _isAutoBackupEnabled = MutableStateFlow(secureSettings.getBoolean(KEY_AUTO_BACKUP, false))
    val isAutoBackupEnabled = _isAutoBackupEnabled.asStateFlow()

    /**
     * Re-reads persisted settings after SecureSettings recovers from a
     * transient startup Keystore failure (mirrors ThemeRepository).
     */
    fun reloadFromStorage() {
        _cacheSizeLimit.value = secureSettings.getLong(KEY_CACHE_SIZE_LIMIT, DEFAULT_CACHE_SIZE)
        _cacheAgeLimit.value = secureSettings.getInt(KEY_CACHE_AGE_LIMIT, DEFAULT_CACHE_AGE)
        _isThumbnailAutoDownloadEnabled.value = secureSettings.getBoolean(KEY_THUMBNAIL_AUTO_DOWNLOAD, true)
        _isBackupWifiOnlyEnabled.value = secureSettings.getBoolean(KEY_BACKUP_WIFI_ONLY, true)
        _isAutoBackupEnabled.value = secureSettings.getBoolean(KEY_AUTO_BACKUP, false)
    }

    /**
     * H13: applies the stored cache limits once after TDLib reaches
     * AuthorizationStateReady, off the main thread, so OptimizeStorage is
     * never sent before SetTdlibParameters completes or while fields are
     * still initializing.
     */
    fun applyCacheSettingsOnTdlibReady() {
        if (!startupCacheApplied.compareAndSet(false, true)) return
        ioScope.launch {
            applyCacheSettings()
        }
    }

    fun setCacheSizeLimit(limitBytes: Long) {
        _cacheSizeLimit.value = limitBytes
        try {
            secureSettings.saveLong(KEY_CACHE_SIZE_LIMIT, limitBytes)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Could not persist cache size limit: secure storage unavailable", e)
        }
        ioScope.launch { applyCacheSettings() }
    }

    fun setCacheAgeLimit(limitSeconds: Int) {
        _cacheAgeLimit.value = limitSeconds
        try {
            secureSettings.saveInt(KEY_CACHE_AGE_LIMIT, limitSeconds)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Could not persist cache age limit: secure storage unavailable", e)
        }
        ioScope.launch { applyCacheSettings() }
    }

    fun setThumbnailAutoDownloadEnabled(enabled: Boolean) {
        _isThumbnailAutoDownloadEnabled.value = enabled
        try {
            secureSettings.saveBoolean(KEY_THUMBNAIL_AUTO_DOWNLOAD, enabled)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Could not persist thumbnail auto-download setting: secure storage unavailable", e)
        }
    }

    fun setBackupWifiOnlyEnabled(enabled: Boolean) {
        _isBackupWifiOnlyEnabled.value = enabled
        try {
            secureSettings.saveBoolean(KEY_BACKUP_WIFI_ONLY, enabled)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Could not persist backup Wi-Fi only setting: secure storage unavailable", e)
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        _isAutoBackupEnabled.value = enabled
        try {
            secureSettings.saveBoolean(KEY_AUTO_BACKUP, enabled)
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Could not persist auto-backup setting: secure storage unavailable", e)
        }
    }

    /**
     * Applies cache settings to TDLib and checks if a cleanup is suggested.
     * Returns true if the current usage exceeds the limit.
     */
    fun checkCacheLimit(): Boolean {
        val totalLimit = _cacheSizeLimit.value
        if (totalLimit == 0L) return false

        var currentUsage = 0L
        currentUsage += calculateDirectorySize(context.filesDir)
        currentUsage += calculateDirectorySize(context.cacheDir)
        context.externalCacheDir?.let { currentUsage += calculateDirectorySize(it) }

        return currentUsage > totalLimit
    }

    /**
     * H13: the old code sent two TDLib options that do not exist
     * ("storage_max_files_size" and "storage_max_time_from_last_access") —
     * TDLib silently ignored them, so the user's cache size/age limits did
     * nothing. The real mechanism is the storage optimizer: enable it, then
     * run OptimizeStorage with the user's limits. Never pass size 0 (that
     * means "clear everything"); an unlimited size uses a huge-but-int53-safe
     * value (2^53 - 1). Only runs when a limit is actually set.
     */
    fun applyCacheSettings() {
        try {
            val totalLimit = _cacheSizeLimit.value
            val ageLimit = _cacheAgeLimit.value
            if (totalLimit <= 0L && ageLimit <= 0) return
            if (!telegramClient.isClientAlive()) return

            telegramClient.send(TdApi.SetOption("use_storage_optimizer", TdApi.OptionValueBoolean(true)))

            val size = if (totalLimit > 0L) totalLimit else (1L shl 53) - 1
            val ttl = if (ageLimit > 0) ageLimit else 0
            telegramClient.send(TdApi.OptimizeStorage(
                size,
                ttl,
                0, // count 0: no count limit
                0, // immunityDelay 0
                null, // all file types
                null, // all chats
                null, // no excluded chats
                false, // no need for the deleted-file statistics here
                0
            ))
        } catch (e: Exception) {
            Log.e(TAG, "applyCacheSettings failed", e)
        }
    }

    fun triggerCacheCheck() {
        _cacheLimitEvent.tryEmit(Unit)
    }

    private fun calculateDirectorySize(directory: java.io.File): Long {
        var size: Long = 0
        directory.listFiles()?.forEach { file ->
            size += if (file.isDirectory) calculateDirectorySize(file) else file.length()
        }
        return size
    }

    fun clearCacheAggrersively(onComplete: () -> Unit = {}) {
        // Aggressive clearing: delete all files except for some essential ones if needed.
        // TdApi.OptimizeStorage parameters:
        // size, ttl, count, immunityDelay, fileTypes, chatIds, excludeChatIds, returnDeletedFileStatistics, chatLimit
        telegramClient.send(TdApi.OptimizeStorage(
            0, // size 0 means clear everything possible
            0, // ttl 0 means no time immunity
            0, // count 0 means delete all files
            0, // immunityDelay 0
            null, // all file types
            null, // all chats
            null, // no excluded chats
            true,
            0
        )) {
            onComplete()
        }
    }

    fun getStorageStatistics(onResult: (CacheStatistics) -> Unit) {
        telegramClient.send(TdApi.GetStorageStatistics(100)) { result ->
            if (result is TdApi.StorageStatistics) {
                onResult(mapStatistics(result))
            } else {
                onResult(CacheStatistics())
            }
        }
    }

    private fun mapStatistics(result: TdApi.StorageStatistics): CacheStatistics {
        var thumbnails = 0L
        var photos = 0L
        var videos = 0L
        var audio = 0L
        var documents = 0L
        var others = 0L

        result.byChat.forEach { chatStat ->
            chatStat.byFileType.forEach { stat ->
                when (stat.fileType) {
                    is TdApi.FileTypeThumbnail -> thumbnails += stat.size
                    is TdApi.FileTypePhoto -> photos += stat.size
                    is TdApi.FileTypeVideo, is TdApi.FileTypeVideoNote -> videos += stat.size
                    is TdApi.FileTypeAudio, is TdApi.FileTypeVoiceNote -> audio += stat.size
                    is TdApi.FileTypeDocument -> documents += stat.size
                    else -> others += stat.size
                }
            }
        }

        // L18: the old maths double-counted the cache dirs (they were in
        // totalSize AND in "thumbnails"), and "database" was really just
        // "everything in filesDir that isn't TDLib media" — the Room DB
        // lives in the databases/ dir, which was counted nowhere.
        val cacheSize = calculateDirectorySize(context.cacheDir) +
            (context.externalCacheDir?.let { calculateDirectorySize(it) } ?: 0L)
        val databasesSize = context.getDatabasePath("placeholder").parentFile
            ?.let { calculateDirectorySize(it) } ?: 0L
        val totalRawSize = calculateDirectorySize(context.filesDir) + cacheSize + databasesSize

        val mediaAndFilesTotal = photos + videos + audio + documents + others

        return CacheStatistics(
            totalSize = totalRawSize,
            // The "Thumbnails" clear button clears TDLib thumbnails plus
            // the Android cache dirs, so this bucket matches that button.
            thumbnails = thumbnails + cacheSize,
            mediaAndFiles = mediaAndFilesTotal,
            database = databasesSize
        )
    }

    fun clearCacheByType(fileType: TdApi.FileType?, isMediaAndFiles: Boolean = false, onResult: (CacheStatistics) -> Unit) {
        val fileTypes = if (isMediaAndFiles) {
            arrayOf(
                TdApi.FileTypePhoto(),
                TdApi.FileTypeVideo(),
                TdApi.FileTypeAudio(),
                TdApi.FileTypeDocument(),
                TdApi.FileTypeNone()
            )
        } else if (fileType != null && fileType !is TdApi.FileTypeNone) {
            arrayOf(fileType)
        } else {
            null
        }
        
        // If thumbnails or "all" (null) are selected, manually clear Android cache dirs too.
        // M31: this used to run on the calling (main) thread and deleted
        // everything — including "updates" (the downloaded update APK, so
        // clearing cache broke the next update) and "image_cache" (Coil's
        // active disk cache). It now runs on IO and skips both.
        if (fileType == null || fileType is TdApi.FileTypeThumbnail || (fileType is TdApi.FileTypeNone && !isMediaAndFiles)) {
            ioScope.launch {
                try {
                    // L16: "Clear cache" used to delete in-flight upload
                    // temps too (upload_parts/, send_/enc_/saf_/decrypt_/
                    // prev_dec_/thumb_ files), breaking uploads in progress.
                    val keepUploadTemp: (String) -> Boolean = { name ->
                        name == "upload_parts" || name == "split_downloads" ||
                            name.startsWith("send_") || name.startsWith("enc_") ||
                            name.startsWith("saf_") || name.startsWith("decrypt_") ||
                            name.startsWith("prev_dec_") || name.startsWith("thumb_")
                    }
                    context.cacheDir.listFiles()?.forEach {
                        if (it.name != "updates" && it.name != "image_cache" && it.name != "image_thumb_cache" && !keepUploadTemp(it.name)) it.deleteRecursively()
                    }
                    context.externalCacheDir?.listFiles()?.forEach {
                        if (it.name != "updates" && it.name != "image_cache" && it.name != "image_thumb_cache" && !keepUploadTemp(it.name)) it.deleteRecursively()
                    }
                    Log.d(TAG, "Android cache contents cleared manually")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to clear Android cache contents", e)
                }
            }
        }

        telegramClient.send(TdApi.OptimizeStorage(
            0, 0, 0, 0, fileTypes, null, null, true, 0
        )) { result ->
            if (result is TdApi.StorageStatistics) {
                onResult(mapStatistics(result))
            } else {
                getStorageStatistics(onResult)
            }
        }
    }

    companion object {
        private const val TAG = "SettingsRepository"
        const val KEY_CACHE_SIZE_LIMIT = "cache_size_limit"
        const val KEY_CACHE_AGE_LIMIT = "cache_age_limit"
        const val KEY_THUMBNAIL_AUTO_DOWNLOAD = "thumbnail_auto_download"
        const val KEY_BACKUP_WIFI_ONLY = "backup_wifi_only"
        const val KEY_AUTO_BACKUP = "auto_backup_enabled"

        // Default: 512MB
        const val DEFAULT_CACHE_SIZE = 512 * 1024 * 1024L
        // Default: 1 month (in seconds)
        const val DEFAULT_CACHE_AGE = 30 * 24 * 60 * 60 
        
        val CACHE_SIZE_OPTIONS = listOf(
            512 * 1024 * 1024L,   // 512MB
            1024 * 1024 * 1024L,  // 1GB
            2048 * 1024 * 1024L,  // 2GB
            5120 * 1024 * 1024L,  // 5GB
            10240 * 1024 * 1024L, // 10GB
            0L                    // Unlimited
        )

        val CACHE_AGE_OPTIONS = listOf(
            7 * 24 * 60 * 60,      // 1 week
            30 * 24 * 60 * 60,     // 1 month
            90 * 24 * 60 * 60,     // 3 months
            365 * 24 * 60 * 60,    // 1 year
            0                      // Forever
        )
    }
}
