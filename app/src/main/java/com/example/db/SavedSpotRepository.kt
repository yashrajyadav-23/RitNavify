package com.example.db

import kotlinx.coroutines.flow.Flow

class SavedSpotRepository(private val savedSpotDao: SavedSpotDao) {

    val allSavedSpots: Flow<List<SavedSpot>> = savedSpotDao.getAllSavedSpots()

    suspend fun saveSpot(spotId: String) {
        savedSpotDao.insertSavedSpot(SavedSpot(spotId))
    }

    suspend fun unsaveSpot(spotId: String) {
        savedSpotDao.deleteSavedSpotById(spotId)
    }

    fun isSpotSaved(spotId: String): Flow<Boolean> {
        return savedSpotDao.isSpotSaved(spotId)
    }
}
