package com.example.mygallery.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mygallery.data.GalleryDatabase
import com.example.mygallery.data.GalleryRepository
import com.example.mygallery.data.MediaEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MediaFilter {
    ALL, IMAGES, VIDEOS
}

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GalleryRepository(
        GalleryDatabase.getDatabase(application).dao()
    )

    private val filter = MutableStateFlow(MediaFilter.ALL)

    val mediaItems = combine(
        repository.observeMedia(),
        filter
    ) { media, currentFilter ->
        when (currentFilter) {
            MediaFilter.ALL -> media
            MediaFilter.IMAGES -> media.filter { it.type == "image" }
            MediaFilter.VIDEOS -> media.filter { it.type == "video" }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val albums = repository.observeAlbums()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(mediaFilter: MediaFilter) {
        filter.value = mediaFilter
    }

    fun addPickedUris(uris: List<Uri>) {
        viewModelScope.launch {
            val media = uris.map { uri ->
                val mimeType = getApplication<Application>()
                    .contentResolver
                    .getType(uri)
                    .orEmpty()

                val type = if (mimeType.startsWith("video")) "video" else "image"

                MediaEntity(
                    uri = uri.toString(),
                    type = type
                )
            }

            repository.addMedia(media)
        }
    }

    fun deleteMedia(media: MediaEntity) {
        viewModelScope.launch {
            repository.removeMedia(media)
        }
    }

    fun createAlbum(name: String) {
        viewModelScope.launch {
            repository.createAlbum(name)
        }
    }
}
