package mofo.com.pestscout.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val farmId: String,
    val sessionDate: String,
    val weekNumber: Int?,
    val status: String,
    val scoutId: String?,
    val crop: String?,
    val variety: String?,
    val temperatureCelsius: Double?,
    val relativeHumidityPercent: Double?,
    val notes: String?,
    val farmName: String?,
    val syncStatus: String = "SYNCED",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "observations",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class ObservationEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val sessionTargetId: String,
    val speciesCode: String?,
    val speciesDisplayName: String?,
    val category: String?,
    val bayIndex: Int,
    val bayTag: String?,
    val benchIndex: Int,
    val benchTag: String?,
    val spotIndex: Int,
    val count: Int,
    val notes: String?,
    val syncStatus: String = "SYNCED",
    val deleted: Boolean = false
)

@Entity(tableName = "farms")
data class FarmEntity(
    @PrimaryKey val id: String,
    val name: String,
    val farmTag: String?,
    val description: String?,
    val country: String?,
    val subscriptionStatus: String,
    val subscriptionTier: String,
    val structureType: String?,
    val defaultBayCount: Int?,
    val defaultBenchesPerBay: Int?
)
