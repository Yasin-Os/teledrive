package com.awd.teledrive.data.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.awd.teledrive.data.repository.DriveRepository
import com.awd.teledrive.data.repository.SettingsRepository
import com.awd.teledrive.data.secure.SecureSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.combine

@Singleton
class TeleDriveWorkerManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val secureSettings: dagger.Lazy<SecureSettings>,
    private val settingsRepository: dagger.Lazy<SettingsRepository>,
    private val driveRepository: dagger.Lazy<DriveRepository>
) {
    fun scheduleBackup(enabled: Boolean) {
        try {
            if (!enabled) {
                WorkManager.getInstance(context).cancelUniqueWork("media_backup_worker")
                return
            }

            val lastBackupTime = secureSettings.get().getLong("last_backup_time", 0L)
            val data = Data.Builder()
                .putLong("last_backup_time", lastBackupTime)
                .build()

            // Wi-Fi Only চালু থাকলে শুধু unmetered (সাধারণত Wi-Fi)
            // নেটওয়ার্কে ব্যাকআপ চলবে; বন্ধ থাকলে যেকোনো সংযোগে চলবে।
            val requiredNetworkType = if (settingsRepository.get().isBackupWifiOnlyEnabled.value) {
                NetworkType.UNMETERED
            } else {
                NetworkType.CONNECTED
            }

            val backupRequest = PeriodicWorkRequestBuilder<MediaBackupWorker>(1, TimeUnit.HOURS)
                .setInputData(data)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_DELAY_SECONDS, TimeUnit.SECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(requiredNetworkType)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "media_backup_worker",
                ExistingPeriodicWorkPolicy.UPDATE,
                backupRequest
            )

            // ব্যাকআপ চালু করলে সাথে সাথে একবার ফোল্ডার স্ক্যান ও আপলোড শুরু করবে
            driveRepository.get().runImmediateFolderBackup()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun triggerOneTimeBackup() {
        try {
            // H7: this used to ALSO run the backup immediately in-process
            // (runImmediateFolderBackup) before enqueueing the worker —
            // and BackupViewModel ran it a third time. The manual worker
            // below is now the single backup run: it scans, uploads and
            // reports progress through its foreground notification.
            // এটি ম্যানুয়াল "Backup Now" — ব্যবহারকারীর স্পষ্ট নির্দেশ বলে
            // Auto Backup টগল ও Wi-Fi Only এখানে প্রযোজ্য নয়।
            val lastBackupTime = secureSettings.get().getLong("last_backup_time", 0L)
            val data = Data.Builder()
                .putLong("last_backup_time", lastBackupTime)
                .putBoolean("manual", true)
                .build()

            val backupRequest = OneTimeWorkRequestBuilder<MediaBackupWorker>()
                .setInputData(data)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_DELAY_SECONDS, TimeUnit.SECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "manual_backup_worker",
                ExistingWorkPolicy.REPLACE,
                backupRequest
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // P1-14: সব ব্যাকআপ ওয়ার্কে exponential backoff (সর্বনিম্ন 30s);
    // retry-এর সংখ্যা প্রতিটি Worker-এ runAttemptCount দিয়ে সীমাবদ্ধ।
    companion object {
        private const val BACKOFF_DELAY_SECONDS = 30L
    }

    fun scheduleCoreRefresh() {
        // P1-14: আগে এই 6-ঘণ্টার রিফ্রেশ কেউ schedule করত না (dead
        // code) — এখন অ্যাপ চালুর সময় TeleDriveApplication থেকে
        // ডাকা হয়। fetchFiles() নেটওয়ার্ক লাগে বলে CONNECTED
        // constraint দেওয়া হয়েছে।
        val refreshRequest = PeriodicWorkRequestBuilder<BackupWorker>(6, TimeUnit.HOURS)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_DELAY_SECONDS, TimeUnit.SECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "core_refresh_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            refreshRequest
        )
    }

    fun getBackupWorkInfo(): kotlinx.coroutines.flow.Flow<List<WorkInfo>> {
        return WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow("media_backup_worker")
    }

    // H7: the manual "Backup Now" run lives under its own unique-work
    // name; the BackupViewModel watches it to refresh the displayed
    // last-backup time when the run finishes.
    fun getManualBackupWorkInfo(): kotlinx.coroutines.flow.Flow<List<WorkInfo>> {
        return WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow("manual_backup_worker")
    }

    // M33: "Backup Now" enqueues a one-time "manual_backup_worker", but the
    // progress UI only watched "media_backup_worker", so a manual backup
    // never showed progress. This combines both workers' info. The
    // periodic-only getBackupWorkInfo() above stays as-is for nextBackupTime.
    fun getAllBackupWorkInfo(): kotlinx.coroutines.flow.Flow<List<WorkInfo>> {
        return combine(getBackupWorkInfo(), getManualBackupWorkInfo()) { periodic, manual ->
            periodic + manual
        }
    }
}
