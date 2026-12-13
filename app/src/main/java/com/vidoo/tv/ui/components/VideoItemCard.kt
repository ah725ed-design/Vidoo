package com.vidoo.tv.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidoo.tv.data.model.VideoItem
import com.vidoo.tv.ui.theme.PlusJakartaSans
import com.vidoo.tv.ui.theme.VidooCardBg
import com.vidoo.tv.ui.theme.VidooOrange
import com.vidoo.tv.ui.theme.VidooOrangeVariant
import com.vidoo.tv.ui.theme.VidooSurfaceVariant
import com.vidoo.tv.ui.theme.VidooTextPrimary
import com.vidoo.tv.ui.theme.VidooTextSecondary
import com.vidoo.tv.ui.theme.VidooTextTertiary
import com.vidoo.tv.ui.theme.iosPressScale
import com.vidoo.tv.util.LocalAppStrings
import com.vidoo.tv.util.VideoThumbnailHelper

@Composable
fun VideoListItem(
    video: VideoItem,
    onVideoClick: (VideoItem) -> Unit,
    onAddToPlaylistClick: (VideoItem) -> Unit,
    onDetailsClick: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var thumbnail by remember(video.id) { mutableStateOf<Bitmap?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(video.id) {
        thumbnail = VideoThumbnailHelper.getThumbnail(context, video.id, video.contentUri)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .iosPressScale(isPressed, pressedScale = 0.975f)
            .testTag("video_card_${video.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onVideoClick(video) }
            ),
        shape = RoundedCornerShape(18.dp),
        color = VidooCardBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 16:9 Thumbnail with iOS frosted duration pill
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VidooSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail!!.asImageBitmap(),
                        contentDescription = video.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF1E222E), Color(0xFF13151C))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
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
                    }
                }

                // Frosted duration badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = video.formattedDuration(),
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title + 3-dots top row, File Size + Quality badge bottom row
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 74.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = video.displayName,
                        color = VidooTextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                    )

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = strings.videoDetails,
                                tint = VidooTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(VidooSurfaceVariant)
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.playVideo, color = VidooTextPrimary, fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = VidooOrangeVariant)
                                },
                                onClick = {
                                    showMenu = false
                                    onVideoClick(video)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.addToPlaylist, color = VidooTextPrimary, fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, tint = VidooOrange)
                                },
                                onClick = {
                                    showMenu = false
                                    onAddToPlaylistClick(video)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.videoDetails, color = VidooTextPrimary, fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Info, contentDescription = null, tint = VidooTextSecondary)
                                },
                                onClick = {
                                    showMenu = false
                                    onDetailsClick(video)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom row: File size + Quality badge under the 3 dots aligned with duration level
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.formattedSize(),
                        color = VidooTextTertiary,
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    video.resolutionText()?.let { res ->
                        Surface(
                            color = VidooOrange.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = res,
                                color = VidooOrangeVariant,
                                fontFamily = PlusJakartaSans,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoGridItem(
    video: VideoItem,
    onVideoClick: (VideoItem) -> Unit,
    onAddToPlaylistClick: (VideoItem) -> Unit,
    onDetailsClick: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var thumbnail by remember(video.id) { mutableStateOf<Bitmap?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(video.id) {
        thumbnail = VideoThumbnailHelper.getThumbnail(context, video.id, video.contentUri)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .iosPressScale(isPressed, pressedScale = 0.965f)
            .testTag("video_grid_card_${video.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onVideoClick(video) }
            ),
        shape = RoundedCornerShape(18.dp),
        color = VidooCardBg
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(VidooSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail!!.asImageBitmap(),
                        contentDescription = video.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF1E222E), Color(0xFF13151C))
                                )
                            ),
                        contentAlignment = Alignment.Center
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
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = video.formattedDuration(),
                        color = Color.White,
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = video.displayName,
                        color = VidooTextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = strings.videoDetails,
                                tint = VidooTextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(VidooSurfaceVariant)
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.playVideo, color = VidooTextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.PlayArrow, null, tint = VidooOrangeVariant) },
                                onClick = {
                                    showMenu = false
                                    onVideoClick(video)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.addToPlaylist, color = VidooTextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = VidooOrange) },
                                onClick = {
                                    showMenu = false
                                    onAddToPlaylistClick(video)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.videoDetails, color = VidooTextPrimary) },
                                leadingIcon = { Icon(Icons.Outlined.Info, null, tint = VidooTextSecondary) },
                                onClick = {
                                    showMenu = false
                                    onDetailsClick(video)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = video.formattedSize(),
                        color = VidooTextTertiary,
                        fontFamily = PlusJakartaSans,
                        fontSize = 11.sp
                    )

                    video.resolutionText()?.let { res ->
                        Surface(
                            color = VidooOrange.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = res,
                                color = VidooOrangeVariant,
                                fontFamily = PlusJakartaSans,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
