package com.klaudjoshkurta.qlabs.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.klaudjoshkurta.qlabs.core.data.model.MissionBriefingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MissionBriefingDao {

    @Query("SELECT * FROM mission_briefings ORDER BY createdAt DESC")
    fun getAllBriefings(): Flow<List<MissionBriefingEntity>>

    @Query("SELECT * FROM mission_briefings WHERE id = :id")
    suspend fun getBriefingById(id: Long): MissionBriefingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBriefing(briefing: MissionBriefingEntity): Long

    @Query("DELETE FROM mission_briefings WHERE id = :id")
    suspend fun deleteBriefing(id: Long)
}
