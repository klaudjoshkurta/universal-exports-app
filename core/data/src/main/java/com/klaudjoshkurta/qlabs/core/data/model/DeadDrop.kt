package com.klaudjoshkurta.qlabs.core.data.model

data class DeadDrop(
    val id: Long,
    val latitude: Double,
    val longitude: Double,
    val note: String,
    val creator: String,
    val createdAt: Long
)
