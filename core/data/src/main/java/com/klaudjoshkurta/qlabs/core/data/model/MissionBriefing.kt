package com.klaudjoshkurta.qlabs.core.data.model

data class MissionBriefing(
    val id: Long,
    val title: String,
    val body: String,
    val selfDestructTimerSeconds: Int,
    val createdAt: Long
)
