package com.klaudjoshkurta.qlabs.core.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.klaudjoshkurta.qlabs.core.data.dao.DeadDropDao
import com.klaudjoshkurta.qlabs.core.data.dao.MissionBriefingDao
import com.klaudjoshkurta.qlabs.core.data.dao.MissionProgressDao
import com.klaudjoshkurta.qlabs.core.data.model.DeadDropEntity
import com.klaudjoshkurta.qlabs.core.data.model.MissionBriefingEntity
import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity

@Database(
    entities = [MissionBriefingEntity::class, DeadDropEntity::class, MissionProgressEntity::class],
    version = 3,
    exportSchema = false
)
abstract class QLabsDatabase : RoomDatabase() {
    abstract fun missionBriefingDao(): MissionBriefingDao
    abstract fun deadDropDao(): DeadDropDao
    abstract fun missionProgressDao(): MissionProgressDao

    companion object {
        /** Adds mission progress and leaves existing briefings and drops alone. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `mission_progress` (" +
                        "`missionId` TEXT NOT NULL, `acceptedAt` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, `objectivesDone` INTEGER NOT NULL, " +
                        "`signalDecoded` INTEGER NOT NULL, PRIMARY KEY(`missionId`))"
                )
            }
        }
    }
}
