package mofo.com.pestscout.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import mofo.com.pestscout.data.local.dao.ObservationDao
import mofo.com.pestscout.data.local.dao.SessionDao
import mofo.com.pestscout.data.remote.api.PestScoutApi
import mofo.com.pestscout.data.remote.dto.UpsertObservationRequestDto
import java.util.concurrent.TimeUnit

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val api: PestScoutApi,
    private val sessionDao: SessionDao,
    private val observationDao: ObservationDao
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "pestscout_sync"
        private const val TAG = "SyncWorker"

        fun enqueuePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<SyncWorker>(
                15, TimeUnit.MINUTES,
                5, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }

        fun enqueueOneTimeSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(
                    "${WORK_NAME}_immediate",
                    ExistingWorkPolicy.REPLACE,
                    request
                )
        }
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting sync cycle")

        var syncedObservations = 0
        var failedObservations = 0

        try {
            // Sync pending observations
            val pendingObservations = observationDao.getPendingSyncObservations()
            Log.d(TAG, "Found ${pendingObservations.size} pending observations")

            for (observation in pendingObservations) {
                try {
                    val request = UpsertObservationRequestDto(
                        sessionTargetId = observation.sessionTargetId,
                        speciesCode = observation.speciesCode,
                        bayIndex = observation.bayIndex,
                        bayTag = observation.bayTag,
                        benchIndex = observation.benchIndex,
                        benchTag = observation.benchTag,
                        spotIndex = observation.spotIndex,
                        count = observation.count,
                        notes = observation.notes,
                        clientRequestId = observation.id
                    )

                    val response = api.upsertObservation(observation.sessionId, request)

                    if (response.isSuccessful && response.body() != null) {
                        val serverObs = response.body()!!
                        observationDao.upsert(
                            observation.copy(
                                id = serverObs.id,
                                syncStatus = "SYNCED"
                            )
                        )
                        syncedObservations++
                    } else {
                        Log.w(TAG, "Failed to sync observation ${observation.id}: ${response.code()}")
                        failedObservations++
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error syncing observation ${observation.id}", e)
                    failedObservations++
                }
            }

            Log.d(TAG, "Sync complete: $syncedObservations synced, $failedObservations failed")

            return if (failedObservations > 0) Result.retry() else Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Sync worker failed", e)
            return if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
