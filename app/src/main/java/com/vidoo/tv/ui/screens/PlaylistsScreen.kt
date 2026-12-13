package com.vidoo.tv.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidoo.tv.data.db.PlaylistEntity
import com.vidoo.tv.data.db.PlaylistItemEntity
import com.vidoo.tv.data.model.VideoItem
import com.vidoo.tv.ui.components.CreatePlaylistDialog
import com.vidoo.tv.ui.theme.VidooBlack
import com.vidoo.tv.ui.theme.VidooCardBg
import com.vidoo.tv.ui.theme.VidooOrange
import com.vidoo.tv.ui.theme.VidooOrangeVariant
import com.vidoo.tv.ui.theme.VidooRed
import com.vidoo.tv.ui.theme.VidooSurfaceVariant
import com.vidoo.tv.ui.theme.VidooTextPrimary
import com.vidoo.tv.ui.theme.VidooTextSecondary
import com.vidoo.tv.ui.theme.VidooTextTertiary
import com.vidoo.tv.ui.theme.iosPressScale
import com.vidoo.tv.ui.viewmodel.VideoPlayerViewModel
import com.vidoo.tv.util.LocalAppStrings

@Composable
fun PlaylistsScreen(
    viewModel: VideoPlayerViewModel,
    onPlayVideo: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val playlists by viewModel.playlists.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()
    val playlistItems by viewModel.playlistItems.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current

    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VidooBlack)
    ) {
        AnimatedContent(
            targetState = selectedPlaylist,
            transitionSpec = {
                fadeIn(tween(200)).togetherWith(fadeOut(tween(150)))
            },
            label = "playlist_detail_transition"
        ) { playlist ->
            if (playlist != null) {
                PlaylistDetailView(
                    playlist = playlist,
                    items = playlistItems,
                    onBack = { viewModel.selectPlaylist(null) },
                    onPlayAll = {
                        if (playlistItems.isNotEmpty()) {
                            val queue = playlistItems.map { item ->
                                uiState.allVideos.find { it.contentUri == item.videoUri }
                                    ?: VideoItem(
                                        id = 0L,
                                        contentUri = item.videoUri,
                                        title = item.videoTitle,
                                        displayName = item.videoTitle,
                                        durationMs = item.durationMs,
                                        sizeBytes = item.sizeBytes,
                                        dateModified = 0L,
                                        folderName = "قائمة التشغيل"
                                    )
                            }
                            viewModel.setPlaybackQueue(queue)
                            onPlayVideo(queue.first())
                        }
                    },
                    onPlayItem = { item ->
                        val queue = playlistItems.map { pi ->
                            uiState.allVideos.find { it.contentUri == pi.videoUri }
                                ?: VideoItem(
                                    id = 0L,
                                    contentUri = pi.videoUri,
                                    title = pi.videoTitle,
                                    displayName = pi.videoTitle,
                                    durationMs = pi.durationMs,
                                    sizeBytes = pi.sizeBytes,
                                    dateModified = 0L,
                                    folderName = "قائمة التشغيل"
                                )
                        }
                        viewModel.setPlaybackQueue(queue)
                        val targetVideo = queue.find { it.contentUri == item.videoUri } ?: queue.first()
                        onPlayVideo(targetVideo)
                    },
                    onDeleteItem = { item ->
                        viewModel.removePlaylistItem(item.itemId)
                    },
                    onDeletePlaylist = {
                        viewModel.deletePlaylist(playlist.id)
                    }
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (playlists.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 84.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(32.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(VidooSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlaylistPlay,
                                        contentDescription = null,
                                        tint = VidooTextTertiary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = strings.noPlaylistsYet,
                                    color = VidooTextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.noPlaylistsYetDesc,
                                    color = VidooTextSecondary,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 110.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(playlists, key = { it.id }) { item ->
                                PlaylistItemCard(
                                    playlist = item,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                                    ),
                                    onClick = { viewModel.selectPlaylist(item) },
                                    onDelete = { viewModel.deletePlaylist(item.id) }
                                )
                            }
                        }
                    }

                    // Floating iOS Glass Create FAB positioned neatly above the liquid bottom island
                    val fabInteraction = remember { MutableInteractionSource() }
                    val fabPressed by fabInteraction.collectIsPressedAsState()
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(end = 20.dp, bottom = 96.dp)
                            .size(54.dp)
                            .iosPressScale(fabPressed, pressedScale = 0.9f)
                            .shadow(16.dp, CircleShape, spotColor = VidooOrange.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(VidooOrangeVariant, VidooOrange)
                                )
                            )
                            .clickable(
                                interactionSource = fabInteraction,
                                indication = null,
                                onClick = { showCreateDialog = true }
                            )
                            .testTag("create_playlist_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.createPlaylist,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onConfirm = { name ->
                viewModel.createPlaylist(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }
}

@Composable
fun PlaylistItemCard(
    playlist: PlaylistEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .iosPressScale(isPressed, pressedScale = 0.975f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        color = VidooCardBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                VidooOrange.copy(alpha = 0.24f),
                                VidooOrangeVariant.copy(alpha = 0.14f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlaylistPlay,
                    contentDescription = null,
                    tint = VidooOrangeVariant,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    color = VidooTextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.customPlaylistSubtitle,
                    color = VidooTextTertiary,
                    fontSize = 12.sp
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.deletePlaylist,
                    tint = VidooTextTertiary
                )
            }
        }
    }
}

@Composable
fun PlaylistDetailView(
    playlist: PlaylistEntity,
    items: List<PlaylistItemEntity>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayItem: (PlaylistItemEntity) -> Unit,
    onDeleteItem: (PlaylistItemEntity) -> Unit,
    onDeletePlaylist: () -> Unit
) {
    val strings = LocalAppStrings.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.close,
                    tint = VidooOrangeVariant
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    color = VidooTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${items.size} ${if (items.size == 1) strings.videoCountSingle else strings.videoCountPlural}",
                    color = VidooTextTertiary,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onDeletePlaylist) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.deletePlaylist,
                    tint = VidooRed
                )
            }
        }

        if (items.isNotEmpty()) {
            Button(
                onClick = onPlayAll,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VidooOrange,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(46.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("${strings.playAll} (${items.size})", fontWeight = FontWeight.SemiBold)
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 32.dp, end = 32.dp, bottom = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.emptyPlaylistDesc,
                    color = VidooTextSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 110.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.itemId }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VidooCardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = tween(220),
                                fadeOutSpec = tween(160),
                                placementSpec = spring(dampingRatio = 0.82f, stiffness = 380f)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onPlayItem(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(VidooOrange.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = VidooOrangeVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = item.videoTitle,
                                color = VidooTextPrimary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteItem(item) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.deletePlaylistItem,
                                    tint = VidooTextTertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
