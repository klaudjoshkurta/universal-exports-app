package com.klaudjoshkurta.qlabs.core.data.di

import android.content.Context
import androidx.room.Room
import com.klaudjoshkurta.qlabs.core.data.QLabsDatabase
import com.klaudjoshkurta.qlabs.core.data.dao.DeadDropDao
import com.klaudjoshkurta.qlabs.core.data.dao.MissionBriefingDao
import com.klaudjoshkurta.qlabs.core.data.dao.MissionProgressDao
import com.klaudjoshkurta.qlabs.core.security.DataWiper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideQLabsDatabase(
        @ApplicationContext context: Context
    ): QLabsDatabase {
        return Room.databaseBuilder(
            context,
            QLabsDatabase::class.java,
            "qlabs_database"
        )
            .addMigrations(QLabsDatabase.MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideMissionBriefingDao(
        database: QLabsDatabase
    ): MissionBriefingDao {
        return database.missionBriefingDao()
    }

    @Provides
    @Singleton
    fun provideDeadDropDao(
        database: QLabsDatabase
    ): DeadDropDao {
        return database.deadDropDao()
    }

    @Provides
    @Singleton
    fun provideMissionProgressDao(
        database: QLabsDatabase
    ): MissionProgressDao {
        return database.missionProgressDao()
    }

    @Provides
    fun provideDataWiper(database: QLabsDatabase): DataWiper = DataWiper { database.clearAllTables() }
}
