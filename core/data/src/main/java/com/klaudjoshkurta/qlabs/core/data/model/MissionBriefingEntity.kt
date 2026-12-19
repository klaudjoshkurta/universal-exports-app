package com.klaudjoshkurta.qlabs.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mission_briefings")
data class MissionBriefingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val encryptedBody: String,
    val iv: String,
    val selfDestructTimerSeconds: Int,
    val createdAt: Long = System.currentTimeMillis()
)
