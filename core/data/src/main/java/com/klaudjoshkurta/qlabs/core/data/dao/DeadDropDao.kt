package com.klaudjoshkurta.qlabs.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.klaudjoshkurta.qlabs.core.data.model.DeadDropEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeadDropDao {
    @Query("SELECT * FROM dead_drops ORDER BY createdAt DESC")
    fun getAllDeadDrops(): Flow<List<DeadDropEntity>>

    @Query("SELECT * FROM dead_drops WHERE id = :id")
    suspend fun getDeadDropById(id: Long): DeadDropEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadDrop(entity: DeadDropEntity): Long

    @Query("DELETE FROM dead_drops WHERE id = :id")
    suspend fun deleteDeadDrop(id: Long)
}
