package com.example.mygallery.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GalleryDao {

    @Query("SELECT * FROM media ORDER BY timestamp DESC")
    fun observeMedia(): Flow<List<MediaEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMedia(media: List<MediaEntity>)

    @Delete
    suspend fun deleteMedia(media: MediaEntity)

    @Query("SELECT * FROM albums ORDER BY name ASC")
    fun observeAlbums(): Flow<List<AlbumEntity>>

    @Insert
    suspend fun insertAlbum(album: AlbumEntity)
}
