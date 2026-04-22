package mofo.com.pestscout.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import mofo.com.pestscout.data.local.entity.FarmEntity
import mofo.com.pestscout.data.local.entity.ObservationEntity
import mofo.com.pestscout.data.local.entity.SessionEntity

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE farmId = :farmId ORDER BY sessionDate DESC")
    fun getSessionsByFarm(farmId: String): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSession(sessionId: String): SessionEntity?

    @Query("SELECT * FROM sessions WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSyncSessions(): List<SessionEntity>

    @Upsert
    suspend fun upsert(session: SessionEntity)

    @Upsert
    suspend fun upsertAll(sessions: List<SessionEntity>)

    @Delete
    suspend fun delete(session: SessionEntity)

    @Query("UPDATE sessions SET syncStatus = :status WHERE id = :sessionId")
    suspend fun updateSyncStatus(sessionId: String, status: String)
}

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observations WHERE sessionId = :sessionId AND deleted = 0 ORDER BY bayIndex, benchIndex, spotIndex")
    fun getObservationsBySession(sessionId: String): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations WHERE syncStatus = 'PENDING_UPLOAD' AND deleted = 0")
    fun getPendingUpload(): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations WHERE syncStatus != 'SYNCED' AND deleted = 0")
    suspend fun getPendingSyncObservations(): List<ObservationEntity>

    @Upsert
    suspend fun upsert(observation: ObservationEntity)

    @Upsert
    suspend fun upsertAll(observations: List<ObservationEntity>)

    @Query("UPDATE observations SET deleted = 1, syncStatus = 'PENDING_UPLOAD' WHERE id = :observationId")
    suspend fun softDelete(observationId: String)

    @Query("UPDATE observations SET syncStatus = :status WHERE id = :observationId")
    suspend fun updateSyncStatus(observationId: String, status: String)
}

@Dao
interface FarmDao {
    @Query("SELECT * FROM farms ORDER BY name ASC")
    fun getAllFarms(): Flow<List<FarmEntity>>

    @Query("SELECT * FROM farms WHERE id = :farmId")
    suspend fun getFarm(farmId: String): FarmEntity?

    @Upsert
    suspend fun upsert(farm: FarmEntity)

    @Upsert
    suspend fun upsertAll(farms: List<FarmEntity>)
}
