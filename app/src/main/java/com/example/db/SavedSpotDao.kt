package com.example.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedSpotDao {
    @Query("SELECT * FROM saved_spots ORDER BY savedAt DESC")
    fun getAllSavedSpots(): Flow<List<SavedSpot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedSpot(spot: SavedSpot)

    @Query("DELETE FROM saved_spots WHERE spotId = :spotId")
    suspend fun deleteSavedSpotById(spotId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_spots WHERE spotId = :spotId)")
    fun isSpotSaved(spotId: String): Flow<Boolean>
}
