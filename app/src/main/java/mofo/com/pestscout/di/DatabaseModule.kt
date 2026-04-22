package mofo.com.pestscout.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import mofo.com.pestscout.data.local.dao.*
import mofo.com.pestscout.data.local.database.PestScoutDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): PestScoutDatabase = Room.databaseBuilder(
        context,
        PestScoutDatabase::class.java,
        "pestscout.db"
    )
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideSessionDao(db: PestScoutDatabase): SessionDao = db.sessionDao()
    @Provides
    fun provideObservationDao(db: PestScoutDatabase): ObservationDao = db.observationDao()
    @Provides
    fun provideFarmDao(db: PestScoutDatabase): FarmDao = db.farmDao()
}
