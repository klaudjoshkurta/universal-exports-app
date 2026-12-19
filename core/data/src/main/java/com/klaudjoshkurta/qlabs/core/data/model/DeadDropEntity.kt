package com.klaudjoshkurta.qlabs.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dead_drops")
data class DeadDropEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val latitude: Double,
    val longitude: Double,
    val encryptedNote: String,
    val iv: String,
    val creator: String,
    val createdAt: Long = System.currentTimeMillis()
)
