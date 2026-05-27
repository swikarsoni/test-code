package com.example.mygallery.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AlbumsScreen(viewModel: GalleryViewModel) {

    val albums by viewModel.albums.collectAsState()
    var albumName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Albums", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = albumName,
            onValueChange = { albumName = it },
            label = { Text("New album name") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (albumName.isNotBlank()) {
                    viewModel.createAlbum(albumName)
                    albumName = ""
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Create Album")
        }

        LazyColumn {
            items(albums) { album ->
                Text(
                    text = album.name,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}
