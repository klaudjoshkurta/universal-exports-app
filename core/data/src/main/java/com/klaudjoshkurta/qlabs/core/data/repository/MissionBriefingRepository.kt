package com.klaudjoshkurta.qlabs.core.data.repository

import com.klaudjoshkurta.qlabs.core.data.dao.MissionBriefingDao
import com.klaudjoshkurta.qlabs.core.data.model.MissionBriefing
import com.klaudjoshkurta.qlabs.core.data.model.MissionBriefingEntity
import com.klaudjoshkurta.qlabs.core.security.KeyStoreCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionBriefingRepository @Inject constructor(
    private val missionBriefingDao: MissionBriefingDao,
    private val keyStoreCipher: KeyStoreCipher
) {
    val briefings: Flow<List<MissionBriefing>> = missionBriefingDao.getAllBriefings().map { entities ->
        entities.map { entity ->
            val decryptedBody = try {
                keyStoreCipher.decrypt(entity.encryptedBody, entity.iv)
            } catch (e: Exception) {
                "[DECRYPTION FAILED]"
            }
            MissionBriefing(
                id = entity.id,
                title = entity.title,
                body = decryptedBody,
                selfDestructTimerSeconds = entity.selfDestructTimerSeconds,
                createdAt = entity.createdAt
            )
        }
    }

    suspend fun getBriefingById(id: Long): MissionBriefing? {
        val entity = missionBriefingDao.getBriefingById(id) ?: return null
        val decryptedBody = try {
            keyStoreCipher.decrypt(entity.encryptedBody, entity.iv)
        } catch (e: Exception) {
            "[DECRYPTION FAILED]"
        }
        return MissionBriefing(
            id = entity.id,
            title = entity.title,
            body = decryptedBody,
            selfDestructTimerSeconds = entity.selfDestructTimerSeconds,
            createdAt = entity.createdAt
        )
    }

    suspend fun createBriefing(title: String, body: String, selfDestructTimerSeconds: Int): Long {
        val encryptedData = keyStoreCipher.encrypt(body)
        val entity = MissionBriefingEntity(
            title = title,
            encryptedBody = encryptedData.cipherText,
            iv = encryptedData.iv,
            selfDestructTimerSeconds = selfDestructTimerSeconds
        )
        return missionBriefingDao.insertBriefing(entity)
    }

    suspend fun deleteBriefing(id: Long) {
        missionBriefingDao.deleteBriefing(id)
    }
}
