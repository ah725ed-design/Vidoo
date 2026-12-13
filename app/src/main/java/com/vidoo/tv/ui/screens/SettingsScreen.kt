package com.vidoo.tv.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidoo.tv.R
import com.vidoo.tv.data.repository.VideoSortOption
import com.vidoo.tv.ui.theme.NotoSansArabic
import com.vidoo.tv.ui.theme.PlusJakartaSans
import com.vidoo.tv.ui.theme.VidooBlack
import com.vidoo.tv.ui.theme.VidooBorder
import com.vidoo.tv.ui.theme.VidooCardBg
import com.vidoo.tv.ui.theme.VidooGreen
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
import java.util.Locale

@Composable
fun SettingsScreen(
    viewModel: VideoPlayerViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val settings by viewModel.settings.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var showClearHistoryDialog by remember { mutableStateOf(false) }

    val storageStats = remember { getStorageStats() }
    val totalVideosSize = remember(uiState.allVideos) {
        uiState.allVideos.sumOf { it.sizeBytes }
    }
    val totalVideosCount = uiState.allVideos.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VidooBlack)
            .verticalScroll(scrollState)
            .padding(top = 6.dp, bottom = 112.dp)
    ) {
        // 1. قسم التشغيل
        IosSectionHeader(title = strings.sectionPlayback)

        IosGroupedCard {
            IosToggleRow(
                title = strings.resumePlaybackTitle,
                subtitle = strings.resumePlaybackSubtitle,
                checked = settings.resumePlayback,
                onCheckedChange = { viewModel.setResumePlayback(it) },
                testTag = "resume_playback_switch"
            )

            IosHairlineDivider()

            IosActionRow(
                title = strings.clearHistoryTitle,
                subtitle = strings.clearHistorySubtitle,
                actionText = strings.clear,
                onClick = { showClearHistoryDialog = true },
                testTag = "clear_history_button"
            )

            IosHairlineDivider()

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.defaultSpeedTitle,
                    color = VidooTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = strings.defaultSpeedSubtitle,
                    color = VidooTextTertiary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                    speeds.forEach { speed ->
                        IosOptionPill(
                            text = "${speed}x",
                            isSelected = settings.defaultPlaybackSpeed == speed,
                            onClick = { viewModel.setDefaultPlaybackSpeed(speed) }
                        )
                    }
                }
            }

            IosHairlineDivider()

            IosToggleRow(
                title = strings.autoLockTitle,
                subtitle = strings.autoLockSubtitle,
                checked = settings.autoLock,
                onCheckedChange = { viewModel.setAutoLock(it) },
                testTag = "auto_lock_switch"
            )

            AnimatedVisibility(
                visible = settings.autoLock,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VidooSurfaceVariant.copy(alpha = 0.75f))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = VidooOrangeVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.autoLockTimeoutTitle,
                            color = VidooOrangeVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val timeouts = listOf(15 to "15 ث", 30 to "30 ث", 60 to "1 د", 120 to "2 د")
                        timeouts.forEach { (sec, label) ->
                            IosOptionPill(
                                text = label,
                                isSelected = settings.autoLockTimeoutSec == sec,
                                onClick = { viewModel.setAutoLockTimeoutSec(sec) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 2. قسم المكتبة
        IosSectionHeader(title = strings.sectionLibrary)

        IosGroupedCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.sortOrderTitle,
                    color = VidooTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = strings.sortOrderSubtitle,
                    color = VidooTextTertiary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                val currentSort = uiState.sortOption
                val sortOptions = listOf(
                    VideoSortOption.DATE_DESC to strings.sortNewest,
                    VideoSortOption.NAME_ASC to strings.sortNameAsc,
                    VideoSortOption.SIZE_DESC to strings.sortSizeLargest
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sortOptions.forEach { (option, label) ->
                        IosOptionPill(
                            text = label,
                            isSelected = currentSort == option,
                            onClick = { viewModel.setSortOption(option) }
                        )
                    }
                }
            }

            IosHairlineDivider()

            IosToggleRow(
                title = strings.hideShortVideosTitle,
                subtitle = strings.hideShortVideosSubtitle,
                checked = settings.hideShortVideos,
                onCheckedChange = { viewModel.setHideShortVideos(it) },
                testTag = "hide_short_videos_switch"
            )

            AnimatedVisibility(
                visible = settings.hideShortVideos,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VidooSurfaceVariant.copy(alpha = 0.75f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = strings.shortDurationThresholdTitle,
                        color = VidooOrangeVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val thresholds = listOf(30 to "< 30 ث", 60 to "< 60 ث", 120 to "< 2 د")
                        thresholds.forEach { (sec, label) ->
                            IosOptionPill(
                                text = label,
                                isSelected = settings.shortVideoThresholdSec == sec,
                                onClick = { viewModel.setShortVideoThresholdSec(sec) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 3. قسم التخزين
        IosSectionHeader(title = strings.sectionStorage)

        IosGroupedCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.storageUsageTitle,
                        color = VidooTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Surface(
                        shape = CircleShape,
                        color = VidooOrange.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${(storageStats.usedRatio * 100).toInt()}% ${strings.storageUsed}",
                            color = VidooOrangeVariant,
                            fontFamily = PlusJakartaSans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${storageStats.usedFormatted} / ${storageStats.totalFormatted} • ${storageStats.availableFormatted} ${strings.storageFree}",
                    color = VidooTextSecondary,
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(VidooSurfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(storageStats.usedRatio)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(VidooOrange, VidooOrangeVariant)
                                )
                            )
                    )
                }
            }

            IosHairlineDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(VidooOrange.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = VidooOrangeVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.storageTotalVideosSizeTitle,
                        color = VidooTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val formattedVideoSize = formatByteSize(totalVideosSize)
                    Text(
                        text = "$formattedVideoSize • $totalVideosCount ${if (totalVideosCount == 1) strings.videoCountSingle else strings.videoCountPlural}",
                        color = VidooOrangeVariant,
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 4. قسم حول التطبيق والتواصل مع المطور
        IosSectionHeader(title = strings.sectionAbout)

        IosGroupedCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VidooSurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_vidoo_symbol),
                        contentDescription = "شعار Vidoo",
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vidoo",
                        color = VidooTextPrimary,
                        fontFamily = NotoSansArabic,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.appDescription,
                        color = VidooTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = VidooOrange.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${strings.versionLabel} 1.0",
                        color = VidooOrangeVariant,
                        fontFamily = PlusJakartaSans,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            IosHairlineDivider()

            val waInteraction = remember { MutableInteractionSource() }
            val waPressed by waInteraction.collectIsPressedAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosPressScale(waPressed, pressedScale = 0.975f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = waInteraction,
                        indication = null
                    ) {
                        try {
                            val waIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://wa.me/201271203502")
                            )
                            context.startActivity(waIntent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "تعذر فتح واتساب", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .padding(vertical = 2.dp)
                    .testTag("contact_developer_whatsapp"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(VidooGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = strings.contactLabel,
                        tint = VidooGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.contactLabel,
                        color = VidooTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.contactWhatsAppSubtitle,
                        color = VidooGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = VidooTextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = VidooCardBg,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = strings.clearHistoryDialogTitle,
                    color = VidooTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.clearHistoryDialogDesc,
                    color = VidooTextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearHistoryDialog = false
                        Toast.makeText(context, strings.clearHistorySubtitle, Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(strings.clear, color = VidooRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(strings.cancel, color = VidooTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun IosSectionHeader(title: String) {
    Text(
        text = title,
        color = VidooTextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 7.dp)
    )
}

@Composable
private fun IosGroupedCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        color = VidooCardBg
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun IosHairlineDivider() {
    HorizontalDivider(
        color = VidooBorder,
        thickness = 0.5.dp
    )
}

@Composable
private fun IosToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                color = VidooTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = VidooTextTertiary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = VidooGreen,
                uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
                uncheckedTrackColor = VidooSurfaceVariant,
                uncheckedBorderColor = Color.Transparent
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun IosActionRow(
    title: String,
    subtitle: String,
    actionText: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                color = VidooTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = VidooTextTertiary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = VidooRed.copy(alpha = 0.14f),
            modifier = Modifier.testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CleaningServices,
                    contentDescription = null,
                    tint = VidooRed,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = actionText,
                    color = VidooRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun IosOptionPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isSelected) VidooOrange else VidooSurfaceVariant
    ) {
        Text(
            text = text,
            color = Color.White,
            fontFamily = PlusJakartaSans,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

private data class DeviceStorageStats(
    val totalBytes: Long,
    val usedBytes: Long,
    val availableBytes: Long,
    val usedFormatted: String,
    val totalFormatted: String,
    val availableFormatted: String,
    val usedRatio: Float
)

private fun getStorageStats(): DeviceStorageStats {
    return try {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong
        val totalBytes = (totalBlocks * blockSize).coerceAtLeast(1L)
        val availableBytes = availableBlocks * blockSize
        val usedBytes = (totalBytes - availableBytes).coerceAtLeast(0L)
        val ratio = (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        DeviceStorageStats(
            totalBytes = totalBytes,
            usedBytes = usedBytes,
            availableBytes = availableBytes,
            usedFormatted = formatByteSize(usedBytes),
            totalFormatted = formatByteSize(totalBytes),
            availableFormatted = formatByteSize(availableBytes),
            usedRatio = ratio
        )
    } catch (_: Exception) {
        DeviceStorageStats(0L, 0L, 0L, "0 GB", "0 GB", "0 GB", 0f)
    }
}

private fun formatByteSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    val tb = gb / 1024.0
    return when {
        tb >= 1.0 -> String.format(Locale.US, "%.1f TB", tb)
        gb >= 1.0 -> String.format(Locale.US, "%.1f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        else -> String.format(Locale.US, "%.0f KB", kb)
    }
}
