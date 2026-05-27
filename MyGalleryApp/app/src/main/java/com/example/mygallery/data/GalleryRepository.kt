package com.example.mygallery.data

import kotlinx.coroutines.flow.Flow

class GalleryRepository(private val dao: GalleryDao) {

    fun observeMedia(): Flow<List<MediaEntity>> = dao.observeMedia()

    fun observeAlbums(): Flow<List<AlbumEntity>> = dao.observeAlbums()

    suspend fun addMedia(items: List<MediaEntity>) {
        dao.insertMedia(items)
    }

    suspend fun removeMedia(item: MediaEntity) {
        dao.deleteMedia(item)
    }

    suspend fun createAlbum(name: String) {
        dao.insertAlbum(AlbumEntity(name = name))
    }
}
