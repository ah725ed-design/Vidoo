package com.vidoo.tv.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidoo.tv.data.model.VideoItem
import com.vidoo.tv.ui.components.AddToPlaylistDialog
import com.vidoo.tv.ui.components.CreatePlaylistDialog
import com.vidoo.tv.ui.components.SortDialog
import com.vidoo.tv.ui.components.VideoDetailsDialog
import com.vidoo.tv.ui.components.VideoGridItem
import com.vidoo.tv.ui.components.VideoGridSkeleton
import com.vidoo.tv.ui.components.VideoListItem
import com.vidoo.tv.ui.components.VideoListSkeleton
import com.vidoo.tv.ui.theme.VidooBlack
import com.vidoo.tv.ui.theme.VidooCardBg
import com.vidoo.tv.ui.theme.VidooOrange
import com.vidoo.tv.ui.theme.VidooOrangeVariant
import com.vidoo.tv.ui.theme.VidooSurfaceVariant
import com.vidoo.tv.ui.theme.VidooTextPrimary
import com.vidoo.tv.ui.theme.VidooTextSecondary
import com.vidoo.tv.ui.theme.VidooTextTertiary
import com.vidoo.tv.ui.theme.iosPressScale
import com.vidoo.tv.ui.viewmodel.VideoPlayerViewModel
import com.vidoo.tv.util.LocalAppStrings

@Composable
fun VideosScreen(
    viewModel: VideoPlayerViewModel,
    onPlayVideo: (VideoItem) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    gridState: LazyGridState = rememberLazyGridState()
) {
    val uiState by viewModel.uiState.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val strings = LocalAppStrings.current

    LaunchedEffect(Unit) {
        viewModel.loadVideosAfterFirstFrame()
    }

    var showSortDialog by remember { mutableStateOf(false) }
    var videoForPlaylist by remember { mutableStateOf<VideoItem?>(null) }
    var videoForDetails by remember { mutableStateOf<VideoItem?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    var localSearchQuery by remember { mutableStateOf(uiState.searchQuery) }

    LaunchedEffect(uiState.searchQuery) {
        if (localSearchQuery != uiState.searchQuery) {
            localSearchQuery = uiState.searchQuery
        }
    }

    LaunchedEffect(localSearchQuery) {
        if (localSearchQuery != uiState.searchQuery) {
            kotlinx.coroutines.delay(100)
            viewModel.setSearchQuery(localSearchQuery)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VidooBlack)
    ) {
        // iOS Spotlight Search & Frosted Action Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                var isSearchFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSearchFocused) VidooSurfaceVariant else VidooCardBg)
                        .padding(horizontal = 12.dp)
                        .testTag("video_search_input"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = strings.searchVideosPlaceholder,
                        tint = if (isSearchFocused) VidooOrangeVariant else VidooTextTertiary,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (localSearchQuery.isEmpty()) {
                            Text(
                                text = strings.searchVideosPlaceholder,
                                color = VidooTextTertiary,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = localSearchQuery,
                            onValueChange = { localSearchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = VidooTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            cursorBrush = SolidColor(VidooOrange),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isSearchFocused = it.isFocused }
                        )
                    }

                    if (localSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                localSearchQuery = ""
                                viewModel.setSearchQuery("")
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = strings.clear,
                                tint = VidooTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Sort Pill Button
                val sortInteraction = remember { MutableInteractionSource() }
                val sortPressed by sortInteraction.collectIsPressedAsState()
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .iosPressScale(sortPressed, pressedScale = 0.90f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VidooCardBg)
                        .clickable(
                            interactionSource = sortInteraction,
                            indication = null,
                            onClick = { showSortDialog = true }
                        )
                        .testTag("sort_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sort,
                        contentDescription = strings.sortVideos,
                        tint = VidooOrangeVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Grid / List Toggle Pill Button
                val viewInteraction = remember { MutableInteractionSource() }
                val viewPressed by viewInteraction.collectIsPressedAsState()
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .iosPressScale(viewPressed, pressedScale = 0.90f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VidooCardBg)
                        .clickable(
                            interactionSource = viewInteraction,
                            indication = null,
                            onClick = { viewModel.toggleGridView() }
                        )
                        .testTag("toggle_view_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (uiState.isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = strings.toggleView,
                        tint = VidooTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Active folder filter pill
            if (uiState.selectedFolder != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { viewModel.selectFolder(null) },
                        shape = CircleShape,
                        color = VidooOrange.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${strings.folderPrefix}: ${uiState.selectedFolder}",
                                color = VidooOrangeVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.clear,
                                tint = VidooOrangeVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = "${uiState.filteredVideos.size} ${if (uiState.filteredVideos.size == 1) strings.videoCountSingle else strings.videoCountPlural}",
                        color = VidooTextTertiary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Video Content Area with fluid crossfade and 60fps spring item placement
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = uiState.isLoading,
                animationSpec = tween(durationMillis = 240),
                label = "videos_content_fade"
            ) { loading ->
                if (loading) {
                    if (uiState.isGridView) {
                        VideoGridSkeleton()
                    } else {
                        VideoListSkeleton()
                    }
                } else if (uiState.filteredVideos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 84.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(VidooSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = VidooTextTertiary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (uiState.searchQuery.isNotEmpty()) strings.noMatchingVideos else strings.noVideosFound,
                                color = VidooTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (uiState.searchQuery.isNotEmpty()) strings.noMatchingVideosDesc else strings.noVideosFoundDesc,
                                color = VidooTextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    if (uiState.isGridView) {
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 110.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.filteredVideos, key = { it.id }) { video ->
                                VideoGridItem(
                                    video = video,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                                    ),
                                    onVideoClick = {
                                        viewModel.setPlaybackQueue(uiState.filteredVideos)
                                        viewModel.recordVideoPlayed(video.id)
                                        onPlayVideo(video)
                                    },
                                    onAddToPlaylistClick = { videoForPlaylist = it },
                                    onDetailsClick = { videoForDetails = it }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 110.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.filteredVideos, key = { it.id }) { video ->
                                VideoListItem(
                                    video = video,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                                    ),
                                    onVideoClick = {
                                        viewModel.setPlaybackQueue(uiState.filteredVideos)
                                        viewModel.recordVideoPlayed(video.id)
                                        onPlayVideo(video)
                                    },
                                    onAddToPlaylistClick = { videoForPlaylist = it },
                                    onDetailsClick = { videoForDetails = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortDialog) {
        SortDialog(
            currentSort = uiState.sortOption,
            onSortSelected = { viewModel.setSortOption(it) },
            onDismiss = { showSortDialog = false }
        )
    }

    videoForPlaylist?.let { video ->
        AddToPlaylistDialog(
            video = video,
            playlists = playlists,
            onPlaylistSelected = { playlist ->
                viewModel.addVideoToPlaylist(playlist.id, video)
            },
            onCreateNewClick = {
                showCreatePlaylistDialog = true
            },
            onDismiss = { videoForPlaylist = null }
        )
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onConfirm = { name ->
                viewModel.createPlaylist(name)
                showCreatePlaylistDialog = false
            },
            onDismiss = { showCreatePlaylistDialog = false }
        )
    }

    videoForDetails?.let { video ->
        VideoDetailsDialog(
            video = video,
            onDismiss = { videoForDetails = null }
        )
    }
}
