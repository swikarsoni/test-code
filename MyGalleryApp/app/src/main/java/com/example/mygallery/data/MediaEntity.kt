package com.example.mygallery.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uri: String,
    val type: String,
    val timestamp: Long = System.currentTimeMillis(),
    val albumId: Long? = null
)
