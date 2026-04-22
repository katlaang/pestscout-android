package mofo.com.pestscout.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import mofo.com.pestscout.data.local.dao.*
import mofo.com.pestscout.data.local.entity.*

@Database(
    entities = [
        SessionEntity::class,
        ObservationEntity::class,
        FarmEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class PestScoutDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun observationDao(): ObservationDao
    abstract fun farmDao(): FarmDao
}
