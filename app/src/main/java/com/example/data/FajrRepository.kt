package com.example.data

import kotlinx.coroutines.flow.Flow

class FajrRepository(private val dao: FajrLogDao) {

    val allLogs: Flow<List<FajrLogEntity>> = dao.observeAllLogs()

    suspend fun confirmFajr(dateKey: String, photoUri: String? = null) {
        val existing = dao.getLogByDate(dateKey)
        val updated = FajrLogEntity(
            dateKey = dateKey,
            confirmedAtMillis = existing?.confirmedAtMillis ?: System.currentTimeMillis(),
            photoUri = photoUri ?: existing?.photoUri,
            sharedCount = existing?.sharedCount ?: 0
        )
        dao.upsertLog(updated)
    }

    suspend fun savePhotoForDate(dateKey: String, photoUri: String) {
        val existing = dao.getLogByDate(dateKey)
        val updated = FajrLogEntity(
            dateKey = dateKey,
            confirmedAtMillis = existing?.confirmedAtMillis ?: System.currentTimeMillis(),
            photoUri = photoUri,
            sharedCount = existing?.sharedCount ?: 0
        )
        dao.upsertLog(updated)
    }

    suspend fun recordShareForDate(dateKey: String) {
        val existing = dao.getLogByDate(dateKey)
        val updated = FajrLogEntity(
            dateKey = dateKey,
            confirmedAtMillis = existing?.confirmedAtMillis ?: System.currentTimeMillis(),
            photoUri = existing?.photoUri,
            sharedCount = (existing?.sharedCount ?: 0) + 1
        )
        dao.upsertLog(updated)
    }

    suspend fun removeLog(dateKey: String) {
        dao.deleteByDate(dateKey)
    }
}
