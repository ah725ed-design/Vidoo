package com.vidoo.tv

import android.animation.ObjectAnimator
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vidoo.tv.data.model.VideoItem
import com.vidoo.tv.ui.components.PermissionRequestCard
import com.vidoo.tv.ui.screens.FoldersScreen
import com.vidoo.tv.ui.screens.PlayerScreen
import com.vidoo.tv.ui.screens.PlaylistsScreen
import com.vidoo.tv.ui.screens.SettingsScreen
import com.vidoo.tv.ui.screens.VideosScreen
import com.vidoo.tv.ui.theme.MyApplicationTheme
import com.vidoo.tv.ui.theme.NotoSansArabic
import com.vidoo.tv.ui.theme.VidooBlack
import com.vidoo.tv.ui.theme.VidooMotion
import com.vidoo.tv.ui.theme.VidooOrange
import com.vidoo.tv.ui.theme.VidooOrangeVariant
import com.vidoo.tv.ui.theme.VidooSurfaceVariant
import com.vidoo.tv.ui.theme.VidooTextPrimary
import com.vidoo.tv.ui.theme.VidooTextTertiary
import com.vidoo.tv.ui.theme.iosPressScale
import com.vidoo.tv.ui.viewmodel.VideoPlayerViewModel
import com.vidoo.tv.util.AppStrings
import com.vidoo.tv.util.LocalAppStrings
import com.vidoo.tv.util.VideoThumbnailHelper
import kotlin.math.abs

enum class NavigationTab(val icon: ImageVector) {
    VIDEOS(Icons.Rounded.VideoLibrary),
    FOLDERS(Icons.Rounded.Folder),
    PLAYLISTS(Icons.Rounded.PlaylistPlay),
    SETTINGS(Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: VideoPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        configureHighRefreshRate()

        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            val fadeOut = ObjectAnimator.ofFloat(
                splashScreenViewProvider.view,
                View.ALPHA,
                1f,
                0f
            ).apply {
                interpolator = AccelerateDecelerateInterpolator()
                duration = 280L
                doOnEnd { splashScreenViewProvider.remove() }
            }
            fadeOut.start()
        }

        val hasPermission = VideoPlayerViewModel.hasStoragePermission(this)
        viewModel.updatePermissionState(hasPermission)

        setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalAppStrings provides AppStrings.Arabic
            ) {
                MyApplicationTheme {
                    VidooApp(viewModel = viewModel)
                }
            }
        }
    }

    private fun configureHighRefreshRate() {
        try {
            val lp = window.attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val activeDisplay = display
                val bestMode = activeDisplay?.supportedModes
                    ?.filter { it.refreshRate >= 59.9f }
                    ?.maxByOrNull { it.refreshRate }
                if (bestMode != null) {
                    lp.preferredDisplayModeId = bestMode.modeId
                }
            }
            lp.preferredRefreshRate = 60f
            window.attributes = lp
        } catch (_: Throwable) {
            // Safe fallback on restricted devices
        }
    }

    override fun onResume() {
        super.onResume()
        val hasPermission = VideoPlayerViewModel.hasStoragePermission(this)
        if (hasPermission != viewModel.uiState.value.permissionGranted) {
            viewModel.updatePermissionState(hasPermission)
        }
    }
}

/**
 * SwiftUI / iOS Liquid Glass Floating Bottom Island with fluid mercury-like spring droplet indicator.
 * All motion runs purely on GPU graphicsLayer transforms for locked 60fps+ performance.
 */
@Composable
fun FloatingCapsuleBottomBar(
    tabs: List<NavigationTab>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val latestActiveTab by rememberUpdatedState(activeTab)
    val latestOnTabSelected by rememberUpdatedState(onTabSelected)

    var dragOffsetPx by remember { mutableStateOf<Float?>(null) }
    var isScrubbing by remember { mutableStateOf(false) }
    var pressedTabIndex by remember { mutableIntStateOf(-1) }
    var dragVelocityStretch by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 304.dp)
                .fillMaxWidth()
                .height(60.dp)
                .shadow(
                    elevation = 28.dp,
                    shape = CircleShape,
                    spotColor = Color.Black.copy(alpha = 0.85f),
                    ambientColor = Color.Black.copy(alpha = 0.65f)
                ),
            shape = CircleShape,
            color = Color.Transparent
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xEB222228),
                                Color(0xF2121216)
                            )
                        )
                    )
                    .padding(4.dp)
            ) {
                val tabCount = tabs.size.coerceAtLeast(1)
                val slotWidthDp = maxWidth / tabCount
                val slotWidthPx = with(density) { slotWidthDp.toPx() }
                // Box TopStart aligns with Row index 0 (left in LTR, right in RTL); translationX is raw physical pixels
                val targetOffsetPx = (if (isRtl) -activeTab else activeTab) * slotWidthPx
                val desiredOffsetPx = dragOffsetPx ?: targetOffsetPx

                // Viscous watery spring animation for gliding or scrubbing the droplet pill
                val animatedOffsetPx by animateFloatAsState(
                    targetValue = desiredOffsetPx,
                    animationSpec = if (isScrubbing) {
                        spring(dampingRatio = 0.78f, stiffness = 1400f)
                    } else {
                        spring(dampingRatio = 0.60f, stiffness = 300f)
                    },
                    label = "liquid_droplet_x"
                )

                // Dynamic organic stretch & squish while travelling or being dragged by finger
                val travelProgress = (abs(animatedOffsetPx - desiredOffsetPx) / slotWidthPx.coerceAtLeast(1f))
                    .coerceIn(0f, 1.4f)
                val targetStretchX = if (isScrubbing) {
                    1.08f + dragVelocityStretch
                } else {
                    1f + travelProgress * 0.20f
                }
                val targetSquishY = if (isScrubbing) {
                    1.06f - (dragVelocityStretch * 0.45f)
                } else {
                    1f - travelProgress * 0.11f
                }

                val stretchX by animateFloatAsState(
                    targetValue = targetStretchX,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 380f),
                    label = "droplet_stretch_x"
                )
                val squishY by animateFloatAsState(
                    targetValue = targetSquishY,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 380f),
                    label = "droplet_squish_y"
                )

                // Layer 1: Continuous sliding & finger-tracked Liquid Glass Droplet
                Box(
                    modifier = Modifier
                        .width(slotWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = animatedOffsetPx
                            scaleX = stretchX
                            scaleY = squishY
                        }
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    VidooOrange.copy(alpha = if (isScrubbing) 0.44f else 0.34f),
                                    VidooOrangeVariant.copy(alpha = if (isScrubbing) 0.30f else 0.22f)
                                )
                            )
                        )
                )

                // Layer 2: Interactive Tab Slots + Unified Tap / Long-Press / Drag Scrubbing
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(tabCount, slotWidthPx, isRtl) {
                            val touchSlop = viewConfiguration.touchSlop
                            val longPressMs = 200L

                            fun xToTabIndex(x: Float): Int {
                                val rawSlot = (x / slotWidthPx.coerceAtLeast(1f))
                                    .toInt()
                                    .coerceIn(0, tabCount - 1)
                                return if (isRtl) (tabCount - 1 - rawSlot) else rawSlot
                            }

                            fun xToDropletOffsetPx(x: Float): Float {
                                val slotW = slotWidthPx.coerceAtLeast(1f)
                                val maxVisualOffset = (tabCount - 1) * slotW
                                val clampedLeft = (x - slotW / 2f).coerceIn(0f, maxVisualOffset)
                                return if (isRtl) clampedLeft - maxVisualOffset else clampedLeft
                            }

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val downX = down.position.x
                                var lastX = downX
                                pressedTabIndex = xToTabIndex(downX)
                                var scrubbing = false
                                var lastTab = latestActiveTab
                                val startTime = System.currentTimeMillis()

                                while (true) {
                                    val elapsed = System.currentTimeMillis() - startTime
                                    val remaining = (longPressMs - elapsed).coerceAtLeast(1L)
                                    val event = if (!scrubbing) {
                                        withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                    } else {
                                        awaitPointerEvent()
                                    }

                                    if (event == null) {
                                        // Long-press held -> engage liquid finger tracking
                                        scrubbing = true
                                        isScrubbing = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        dragOffsetPx = xToDropletOffsetPx(lastX)
                                        val hovered = xToTabIndex(lastX)
                                        lastTab = hovered
                                        pressedTabIndex = hovered
                                        if (hovered != latestActiveTab) {
                                            latestOnTabSelected(hovered)
                                        }
                                        continue
                                    }

                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                    if (change == null || !change.pressed) {
                                        val finalX = change?.position?.x ?: lastX
                                        val finalTab = xToTabIndex(finalX)
                                        latestOnTabSelected(finalTab)
                                        scrubbing = false
                                        isScrubbing = false
                                        dragOffsetPx = null
                                        dragVelocityStretch = 0f
                                        pressedTabIndex = -1
                                        break
                                    }

                                    val currentX = change.position.x
                                    val dxFromLast = currentX - lastX
                                    lastX = currentX

                                    if (!scrubbing && abs(currentX - downX) > touchSlop) {
                                        scrubbing = true
                                        isScrubbing = true
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }

                                    if (scrubbing) {
                                        change.consume()
                                        dragOffsetPx = xToDropletOffsetPx(currentX)
                                        dragVelocityStretch = (abs(dxFromLast) / 26f).coerceIn(0f, 0.16f)
                                        val hovered = xToTabIndex(currentX)
                                        pressedTabIndex = hovered
                                        if (hovered != lastTab) {
                                            lastTab = hovered
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            latestOnTabSelected(hovered)
                                        }
                                    }
                                }
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = activeTab == index
                        val isPressed = pressedTabIndex == index
                        val localizedTitle = when (tab) {
                            NavigationTab.VIDEOS -> strings.navVideos
                            NavigationTab.FOLDERS -> strings.navFolders
                            NavigationTab.PLAYLISTS -> strings.navPlaylists
                            NavigationTab.SETTINGS -> strings.navSettings
                        }

                        val iconScale by animateFloatAsState(
                            targetValue = when {
                                isPressed && isScrubbing -> 1.18f
                                isPressed -> 0.88f
                                isSelected -> 1.12f
                                else -> 1.0f
                            },
                            animationSpec = spring(
                                dampingRatio = 0.56f,
                                stiffness = 380f
                            ),
                            label = "tab_icon_scale"
                        )

                        val tintColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else VidooTextTertiary,
                            animationSpec = tween(180),
                            label = "tab_tint"
                        )

                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) VidooOrangeVariant else VidooTextTertiary,
                            animationSpec = tween(180),
                            label = "tab_label_color"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                    onClick {
                                        onTabSelected(index)
                                        true
                                    }
                                }
                                .testTag("nav_tab_${tab.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = localizedTitle,
                                tint = tintColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = localizedTitle,
                                color = labelColor,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VidooApp(viewModel: VideoPlayerViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current

    var activeTab by remember { mutableIntStateOf(0) }
    var playingVideo by remember { mutableStateOf<VideoItem?>(null) }

    // Hoist scroll states so list and grid positions remain preserved across tabs and playback
    val videosListState = rememberLazyListState()
    val videosGridState = rememberLazyGridState()

    BackHandler(enabled = playingVideo == null && activeTab != 0) {
        activeTab = 0
    }

    val storagePermission = remember { VideoPlayerViewModel.getRequiredPermission() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionState(isGranted)
    }

    LaunchedEffect(Unit) {
        if (!uiState.permissionGranted) {
            permissionLauncher.launch(storagePermission)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val isGranted = VideoPlayerViewModel.hasStoragePermission(context)
                if (isGranted != uiState.permissionGranted) {
                    viewModel.updatePermissionState(isGranted)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VidooBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // رأس الصفحة الموحد بنفس الخط والارتفاع في كل التبويبات
            IosTopHeader(
                title = when (activeTab) {
                    0 -> strings.appName
                    1 -> strings.videoFoldersTitle
                    2 -> strings.playlistsTitle
                    else -> strings.settingsTitle
                },
                showRefresh = uiState.permissionGranted && activeTab == 0,
                onRefresh = { viewModel.refreshVideos() },
                refreshContentDescription = strings.refreshVideos
            )

            // Main Screen Content
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (!uiState.isPermissionChecked) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = VidooOrange,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                } else if (!uiState.permissionGranted && (activeTab == 0 || activeTab == 1)) {
                    PermissionRequestCard(
                        onRequestPermission = { permissionLauncher.launch(storagePermission) }
                    )
                } else {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(220)) +
                                scaleIn(
                                    initialScale = 0.98f,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                                ))
                                .togetherWith(
                                    fadeOut(animationSpec = tween(150)) +
                                        scaleOut(targetScale = 0.985f, animationSpec = tween(150))
                                )
                                .using(SizeTransform(clip = false))
                        },
                        label = "ios_tab_transition"
                    ) { tabIndex ->
                        when (tabIndex) {
                            0 -> VideosScreen(
                                viewModel = viewModel,
                                onPlayVideo = { playingVideo = it },
                                listState = videosListState,
                                gridState = videosGridState
                            )
                            1 -> FoldersScreen(
                                viewModel = viewModel,
                                onFolderSelected = { activeTab = 0 }
                            )
                            2 -> PlaylistsScreen(
                                viewModel = viewModel,
                                onPlayVideo = { playingVideo = it }
                            )
                            3 -> SettingsScreen(
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }

        // Floating Liquid Glass Bottom Island overlaying content smoothly
        FloatingCapsuleBottomBar(
            tabs = NavigationTab.entries,
            activeTab = activeTab,
            onTabSelected = { activeTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
        )

        // Fullscreen / Modal Video Player Layer with fluid iOS presentation motion
        val playbackQueue by viewModel.playbackQueue.collectAsState()
        val effectiveQueue = remember(playbackQueue, uiState.filteredVideos) {
            if (playbackQueue.isNotEmpty()) playbackQueue else uiState.filteredVideos
        }

        val currentVideoIndex = remember(playingVideo, effectiveQueue) {
            if (playingVideo == null) -1
            else effectiveQueue.indexOfFirst { it.id == playingVideo?.id || it.contentUri == playingVideo?.contentUri }
        }

        val hasPrevious = effectiveQueue.size > 1 || currentVideoIndex > 0
        val hasNext = effectiveQueue.size > 1 || (currentVideoIndex in 0 until (effectiveQueue.size - 1))

        LaunchedEffect(playingVideo) {
            VideoThumbnailHelper.isPlaybackActive = (playingVideo != null)
        }

        AnimatedVisibility(
            visible = playingVideo != null,
            enter = slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 340f)
            ) + fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(
                targetOffsetY = { it / 5 },
                animationSpec = tween(200)
            ) + fadeOut(animationSpec = tween(180))
        ) {
            playingVideo?.let { video ->
                PlayerScreen(
                    video = video,
                    viewModel = viewModel,
                    queue = effectiveQueue,
                    hasPrevious = hasPrevious,
                    hasNext = hasNext,
                    onPlayPrevious = {
                        if (effectiveQueue.isNotEmpty()) {
                            val prevIndex = if (currentVideoIndex > 0) currentVideoIndex - 1 else effectiveQueue.size - 1
                            val prevVideo = effectiveQueue[prevIndex]
                            viewModel.recordVideoPlayed(prevVideo.id)
                            playingVideo = prevVideo
                        }
                    },
                    onPlayNext = {
                        if (effectiveQueue.isNotEmpty()) {
                            val nextIndex = if (currentVideoIndex in 0 until (effectiveQueue.size - 1)) currentVideoIndex + 1 else 0
                            val nextVideo = effectiveQueue[nextIndex]
                            viewModel.recordVideoPlayed(nextVideo.id)
                            playingVideo = nextVideo
                        }
                    },
                    onSelectVideo = { nextVideo ->
                        viewModel.recordVideoPlayed(nextVideo.id)
                        playingVideo = nextVideo
                    },
                    onBack = { playingVideo = null }
                )
            }
        }
    }
}

@Composable
private fun IosTopHeader(
    title: String,
    showRefresh: Boolean,
    onRefresh: () -> Unit,
    refreshContentDescription: String
) {
    val refreshInteraction = remember { MutableInteractionSource() }
    val isRefreshPressed by refreshInteraction.collectIsPressedAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        VidooBlack,
                        VidooBlack.copy(alpha = 0.94f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .height(42.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = VidooTextPrimary,
                fontFamily = NotoSansArabic,
                fontSize = 26.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            if (showRefresh) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .iosPressScale(isRefreshPressed, pressedScale = 0.9f)
                        .clip(CircleShape)
                        .background(VidooSurfaceVariant.copy(alpha = 0.85f))
                        .clickable(
                            interactionSource = refreshInteraction,
                            indication = null,
                            onClick = onRefresh
                        )
                        .testTag("refresh_videos_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = refreshContentDescription,
                        tint = VidooOrangeVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
