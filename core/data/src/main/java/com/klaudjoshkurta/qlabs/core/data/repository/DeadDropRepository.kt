package com.klaudjoshkurta.qlabs.core.data.repository

import com.klaudjoshkurta.qlabs.core.data.dao.DeadDropDao
import com.klaudjoshkurta.qlabs.core.data.model.DeadDrop
import com.klaudjoshkurta.qlabs.core.data.model.DeadDropEntity
import com.klaudjoshkurta.qlabs.core.security.KeyStoreCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeadDropRepository @Inject constructor(
    private val deadDropDao: DeadDropDao,
    private val keyStoreCipher: KeyStoreCipher
) {
    val deadDrops: Flow<List<DeadDrop>> = deadDropDao.getAllDeadDrops().map { entities ->
        entities.map { entity ->
            val decryptedNote = try {
                keyStoreCipher.decrypt(entity.encryptedNote, entity.iv)
            } catch (e: Exception) {
                "[DECRYPTION FAILED]"
            }
            DeadDrop(
                id = entity.id,
                latitude = entity.latitude,
                longitude = entity.longitude,
                note = decryptedNote,
                creator = entity.creator,
                createdAt = entity.createdAt
            )
        }
    }

    suspend fun createDeadDrop(latitude: Double, longitude: Double, note: String, creator: String): Long {
        val encrypted = keyStoreCipher.encrypt(note)
        val entity = DeadDropEntity(
            latitude = latitude,
            longitude = longitude,
            encryptedNote = encrypted.cipherText,
            iv = encrypted.iv,
            creator = creator
        )
        return deadDropDao.insertDeadDrop(entity)
    }

    suspend fun deleteDeadDrop(id: Long) {
        deadDropDao.deleteDeadDrop(id)
    }
}
