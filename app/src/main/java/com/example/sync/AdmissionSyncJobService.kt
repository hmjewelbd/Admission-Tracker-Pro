package com.example.sync

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.NoticeEntity
import com.example.data.local.PreferencesManager
import com.example.data.remote.LiveWebSyncService
import com.example.data.remote.configureAppCheck
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val SYNC_JOB_ID = 4102
private const val TAG = "AdmissionSyncJob"

class AdmissionSyncJobService : JobService() {

    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        configureAppCheck(applicationContext, null)
        activeJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesManager(applicationContext)
                if (!prefs.autoSyncEnabled.first()) {
                    jobFinished(params, false)
                    return@launch
                }
                val db = AppDatabase.getInstance(applicationContext)
                val dao = db.admissionDao()
                val syncService = LiveWebSyncService()
                val result = syncService.syncFromAdmissionWebsites()
                result.onSuccess { fetched ->
                    if (fetched.isNotEmpty()) {
                        val existingIds = dao.observeNotices().first().map { it.id }.toSet()
                        val newNotices = fetched.filter { it.id !in existingIds }
                        dao.upsertNotices(fetched.map { NoticeEntity.fromDomain(it) })
                        prefs.updateLastSyncMillis()
                        if (newNotices.isNotEmpty() && prefs.notificationsEnabled.first()) {
                            val first = newNotices.first()
                            NotificationHelper.showNotification(
                                context = applicationContext,
                                channelId = NotificationHelper.CHANNEL_ALERTS,
                                notificationId = first.id.hashCode(),
                                title = "নতুন ভর্তি বিজ্ঞপ্তি (${first.universityShort})",
                                body = "${first.title} — আবেদনের শেষ তারিখ: ${first.applicationDeadline}"
                            )
                        }
                    }
                }
                jobFinished(params, false)
            } catch (e: Exception) {
                Log.w(TAG, "Background sync error: ${e.message}")
                jobFinished(params, true)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        activeJob?.cancel()
        return true
    }

    companion object {
        fun schedulePeriodicSync(context: Context) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            if (scheduler.getPendingJob(SYNC_JOB_ID) != null) return
            val component = ComponentName(context, AdmissionSyncJobService::class.java)
            val jobInfo = JobInfo.Builder(SYNC_JOB_ID, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(6 * 60 * 60 * 1000L)
                .setPersisted(true)
                .build()
            scheduler.schedule(jobInfo)
        }
    }
}
