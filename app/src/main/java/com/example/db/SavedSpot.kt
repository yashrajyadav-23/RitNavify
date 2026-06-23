package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_spots")
data class SavedSpot(
    @PrimaryKey val spotId: String,
    val savedAt: Long = System.currentTimeMillis()
)
