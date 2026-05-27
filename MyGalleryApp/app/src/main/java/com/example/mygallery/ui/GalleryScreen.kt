package com.example.mygallery.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mygallery.data.MediaEntity

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GalleryScreen(viewModel: GalleryViewModel) {

    val mediaItems by viewModel.mediaItems.collectAsState()
    var selectedMedia by remember { mutableStateOf<MediaEntity?>(null) }
    var currentTab by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(MediaFilter.ALL) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        viewModel.addPickedUris(uris)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Gallery") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    label = { Text("Photos") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    label = { Text("Albums") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    label = { Text("Settings") },
                    icon = {}
                )
            }
        }
    ) { padding ->

        Box(modifier = Modifier.padding(padding)) {
            when (currentTab) {
                0 -> PhotosContent(
                    mediaItems = mediaItems,
                    selectedFilter = selectedFilter,
                    onPickClick = {
                        pickerLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageAndVideo
                            )
                        )
                    },
                    onFilterChange = {
                        selectedFilter = it
                        viewModel.setFilter(it)
                    },
                    onMediaClick = { selectedMedia = it }
                )

                1 -> AlbumsScreen(viewModel)
                2 -> SettingsScreen()
            }

            selectedMedia?.let { item ->
                ViewerScreen(
                    media = item,
                    onBack = { selectedMedia = null },
                    onDelete = {
                        viewModel.deleteMedia(item)
                        selectedMedia = null
                    }
                )
            }
        }
    }
}

@Composable
private fun PhotosContent(
    mediaItems: List<MediaEntity>,
    selectedFilter: MediaFilter,
    onPickClick: () -> Unit,
    onFilterChange: (MediaFilter) -> Unit,
    onMediaClick: (MediaEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        Button(
            onClick = onPickClick,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text("Pick Photos")
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == MediaFilter.ALL,
                onClick = { onFilterChange(MediaFilter.ALL) },
                label = { Text("All") }
            )
            FilterChip(
                selected = selectedFilter == MediaFilter.IMAGES,
                onClick = { onFilterChange(MediaFilter.IMAGES) },
                label = { Text("Images") }
            )
            FilterChip(
                selected = selectedFilter == MediaFilter.VIDEOS,
                onClick = { onFilterChange(MediaFilter.VIDEOS) },
                label = { Text("Videos") }
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mediaItems) { item ->
                AsyncImage(
                    model = item.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onMediaClick(item) }
                )
            }
        }
    }
}
