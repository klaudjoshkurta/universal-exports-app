package com.klaudjoshkurta.qlabs.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.klaudjoshkurta.qlabs.core.data.model.MissionProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MissionProgressDao {

    @Query("SELECT * FROM mission_progress ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :missionId")
    suspend fun get(missionId: String): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(progress: MissionProgressEntity)

    @Query("DELETE FROM mission_progress WHERE missionId = :missionId")
    suspend fun delete(missionId: String)

    /** Reads and writes in one transaction so quick taps can't overwrite each other. */
    @Transaction
    suspend fun change(missionId: String, now: Long, edit: (MissionProgressEntity) -> MissionProgressEntity) {
        val current = get(missionId) ?: MissionProgressEntity(missionId, acceptedAt = now, updatedAt = now)
        save(edit(current).copy(updatedAt = now))
    }
}
