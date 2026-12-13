package com.vidoo.tv.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.vidoo.tv.R
import com.vidoo.tv.data.model.VideoItem
import com.vidoo.tv.ui.theme.PlusJakartaSans
import com.vidoo.tv.ui.theme.VidooCardBg
import com.vidoo.tv.ui.theme.VidooMotion
import com.vidoo.tv.ui.theme.VidooOrange
import com.vidoo.tv.ui.theme.VidooOrangeVariant
import com.vidoo.tv.ui.theme.VidooRed
import com.vidoo.tv.ui.theme.VidooSurfaceVariant
import com.vidoo.tv.ui.theme.VidooTextPrimary
import com.vidoo.tv.ui.theme.VidooTextSecondary
import com.vidoo.tv.ui.theme.iosPressScale
import com.vidoo.tv.ui.viewmodel.VideoPlayerViewModel
import com.vidoo.tv.util.LocalAppStrings
import com.vidoo.tv.util.VideoThumbnailHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class DragGestureType {
    NONE,
    VERTICAL_VOLUME,
    VERTICAL_BRIGHTNESS
}

enum class SpeedGestureMode {
    FORWARD_2X,
    REWIND_2X
}

@OptIn(UnstableApi::class)
enum class AspectRatioMode(val mode: Int) {
    AUTO(AspectRatioFrameLayout.RESIZE_MODE_FIT),
    FIT(AspectRatioFrameLayout.RESIZE_MODE_FIT),
    FILL(AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    STRETCH(AspectRatioFrameLayout.RESIZE_MODE_FILL)
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    video: VideoItem,
    viewModel: VideoPlayerViewModel,
    hasPrevious: Boolean = false,
    hasNext: Boolean = false,
    onPlayPrevious: () -> Unit = {},
    onPlayNext: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val settings by viewModel.settings.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var isLandscapeRotated by remember { mutableStateOf(false) }
    val effectiveLandscape = isLandscape || isLandscapeRotated

    // Real-time detected video dimensions (seeded from MediaStore metadata, updated via ExoPlayer onVideoSizeChanged)
    var detectedVideoWidth by remember(video.contentUri) { mutableIntStateOf(video.width) }
    var detectedVideoHeight by remember(video.contentUri) { mutableIntStateOf(video.height) }
    var detectedPixelRatio by remember(video.contentUri) { mutableFloatStateOf(1f) }

    val exoPlayer = remember {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8000)
            .setReadTimeoutMs(12000)

        val dataSourceFactory = DefaultDataSource.Factory(context.applicationContext, httpDataSourceFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)

        val renderersFactory = DefaultRenderersFactory(context.applicationContext)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(2_500, 15_000, 500, 1_000)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .setUsage(C.USAGE_MEDIA)
            .build()

        ExoPlayer.Builder(context.applicationContext, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setSeekParameters(SeekParameters.CLOSEST_SYNC)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build().apply {
                playWhenReady = true
            }
    }

    val coroutineScope = rememberCoroutineScope()
    var autoRetryCount by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(video.durationMs) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }
    val effectivePosition = if (isSeeking) seekPosition.toLong() else currentPosition
    var playerErrorMessage by remember { mutableStateOf<String?>(null) }

    var showControls by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Transient HUD pill for aspect ratio feedback
    var showHud by remember { mutableStateOf(false) }
    var hudIcon by remember { mutableStateOf<ImageVector>(Icons.Rounded.AspectRatio) }
    var hudText by remember { mutableStateOf("") }

    // Double-tap seek feedback
    var doubleTapSeekText by remember { mutableStateOf<String?>(null) }
    var doubleTapSeekForward by remember { mutableStateOf(true) }

    // Aspect ratio (defaults to AUTO smart adaptation) & Playback speed
    var currentAspectRatio by remember { mutableStateOf(AspectRatioMode.AUTO) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(settings.defaultPlaybackSpeed) }

    val density = LocalDensity.current
    var speedGestureActive by remember { mutableStateOf<SpeedGestureMode?>(null) }
    var wasPlayingBeforeSpeedGesture by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current

    val audioManager = remember {
        try {
            context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        } catch (_: Exception) {
            null
        }
    }
    val maxVolume = remember(audioManager) {
        try {
            audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        } catch (_: Exception) {
            15
        }
    }

    var showVolumeOverlay by remember { mutableStateOf(false) }
    var volumePercentage by remember {
        mutableFloatStateOf(
            try {
                ((audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC)?.toFloat() ?: 7f) / maxVolume).coerceIn(0f, 1f)
            } catch (_: Exception) {
                0.5f
            }
        )
    }
    var volumeFractionAccumulator by remember { mutableFloatStateOf(volumePercentage) }
    var volumeOverlayDismissJob by remember { mutableStateOf<Job?>(null) }

    var showBrightnessOverlay by remember { mutableStateOf(false) }
    var brightnessPercentage by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness.let { b ->
                if (b == null || b < 0f) 0.5f else b.coerceIn(0.01f, 1.0f)
            }
        )
    }
    var brightnessFractionAccumulator by remember { mutableFloatStateOf(brightnessPercentage) }
    var brightnessOverlayDismissJob by remember { mutableStateOf<Job?>(null) }

    var activeGestureType by remember { mutableStateOf(DragGestureType.NONE) }
    var accumulatedDragX by remember { mutableFloatStateOf(0f) }
    var accumulatedDragY by remember { mutableFloatStateOf(0f) }
    var dragStartOffset by remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        VideoThumbnailHelper.isPlaybackActive = true
        onDispose {
            VideoThumbnailHelper.isPlaybackActive = false
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            exoPlayer.release()
        }
    }

    BackHandler {
        if (isLocked) {
            isLocked = false
            activity?.requestedOrientation = if (isLandscapeRotated) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            showControls = true
        } else {
            viewModel.saveProgress(video.contentUri, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            onBack()
        }
    }

    LaunchedEffect(video.contentUri) {
        currentAspectRatio = AspectRatioMode.AUTO
        currentPosition = 0L
        duration = video.durationMs
        playerErrorMessage = null
        autoRetryCount = 0

        var startPosition = 0L
        if (settings.resumePlayback) {
            val savedPos = viewModel.getSavedPosition(video.contentUri)
            if (savedPos > 3000L && (video.durationMs <= 0L || savedPos < video.durationMs - 2000L)) {
                startPosition = savedPos
                currentPosition = savedPos
            }
        }

        exoPlayer.stop()
        exoPlayer.clearMediaItems()

        val mediaItem = MediaItem.fromUri(Uri.parse(video.contentUri))
        exoPlayer.setMediaItem(mediaItem, startPosition)
        exoPlayer.prepare()
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
        exoPlayer.play()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    val pixelRatio = if (videoSize.pixelWidthHeightRatio > 0f) {
                        videoSize.pixelWidthHeightRatio
                    } else {
                        1f
                    }
                    detectedVideoWidth = videoSize.width
                    detectedVideoHeight = videoSize.height
                    detectedPixelRatio = pixelRatio
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    duration = exoPlayer.duration.coerceAtLeast(0L)
                    playerErrorMessage = null
                    autoRetryCount = 0
                } else if (state == Player.STATE_ENDED) {
                    isPlaying = false
                    showControls = true
                    viewModel.saveProgress(video.contentUri, 0L, duration)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val cause = error.cause
                val errorMsg = (error.localizedMessage ?: cause?.localizedMessage ?: "").lowercase()
                val isDecoderIssue = error.errorCode == PlaybackException.ERROR_CODE_DECODING_RESOURCES_RECLAIMED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                    errorMsg.contains("decoder") ||
                    errorMsg.contains("codec") ||
                    errorMsg.contains("resource") ||
                    errorMsg.contains("component interface")

                if (isDecoderIssue && autoRetryCount < 4) {
                    autoRetryCount++
                    val savedPos = exoPlayer.currentPosition
                    coroutineScope.launch {
                        delay(400L)
                        try {
                            exoPlayer.stop()
                            exoPlayer.clearMediaItems()
                            val mediaItem = MediaItem.fromUri(Uri.parse(video.contentUri))
                            exoPlayer.setMediaItem(mediaItem)
                            exoPlayer.prepare()
                            if (savedPos > 0L) {
                                exoPlayer.seekTo(savedPos)
                            }
                            exoPlayer.play()
                            playerErrorMessage = null
                        } catch (_: Exception) {
                            playerErrorMessage = strings.playerErrorDecoderReclaimed
                        }
                    }
                    return
                }

                playerErrorMessage = when {
                    isDecoderIssue -> strings.playerErrorDecoderReclaimed
                    cause is HttpDataSource.InvalidResponseCodeException ->
                        "تعذر الاتصال بالخادم (رمز ${cause.responseCode})"
                    cause is java.net.UnknownHostException ->
                        "الشبكة غير متاحة. يرجى التحقق من اتصال الإنترنت."
                    cause is java.lang.SecurityException ->
                        "تعذر الوصول إلى ملف الفيديو."
                    error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ->
                        "فشل الاتصال بالشبكة"
                    else -> strings.playerErrorGeneral
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    LaunchedEffect(isPlaying) {
        while (true) {
            if (exoPlayer.playbackState == Player.STATE_READY && !isSeeking) {
                currentPosition = exoPlayer.currentPosition
                if (exoPlayer.duration > 0) {
                    duration = exoPlayer.duration
                }
                if (currentPosition > 2000L && duration > 0L) {
                    viewModel.saveProgress(video.contentUri, currentPosition, duration)
                }
            }
            delay(200)
        }
    }

    LaunchedEffect(speedGestureActive) {
        if (speedGestureActive == SpeedGestureMode.REWIND_2X) {
            while (isActive && speedGestureActive == SpeedGestureMode.REWIND_2X) {
                val stepMs = 300L
                val target = (exoPlayer.currentPosition - stepMs).coerceAtLeast(0L)
                exoPlayer.seekTo(target)
                currentPosition = target
                if (target <= 0L) break
                delay(150L)
            }
        }
    }

    LaunchedEffect(showControls, lastInteractionTime, isSeeking) {
        if (showControls && isPlaying && !isLocked && !isSeeking) {
            delay(3600)
            showControls = false
        }
    }

    LaunchedEffect(isPlaying, isLocked, lastInteractionTime, settings.autoLock, settings.autoLockTimeoutSec) {
        if (settings.autoLock && isPlaying && !isLocked) {
            delay(settings.autoLockTimeoutSec * 1000L)
            isLocked = true
            showControls = false
        }
    }

    LaunchedEffect(showHud, hudText) {
        if (showHud) {
            delay(1300)
            showHud = false
        }
    }

    LaunchedEffect(doubleTapSeekText) {
        if (doubleTapSeekText != null) {
            delay(560)
            doubleTapSeekText = null
        }
    }

    LaunchedEffect(showVolumeOverlay, volumePercentage, activeGestureType) {
        if (showVolumeOverlay && activeGestureType != DragGestureType.VERTICAL_VOLUME) {
            delay(950L)
            showVolumeOverlay = false
        }
    }

    LaunchedEffect(showBrightnessOverlay, brightnessPercentage, activeGestureType) {
        if (showBrightnessOverlay && activeGestureType != DragGestureType.VERTICAL_BRIGHTNESS) {
            delay(950L)
            showBrightnessOverlay = false
        }
    }

    LaunchedEffect(showControls) {
        if (showControls) {
            showVolumeOverlay = false
            showBrightnessOverlay = false
            volumeOverlayDismissJob?.cancel()
            brightnessOverlayDismissJob?.cancel()
        }
    }

    // Full-Page Adaptive Cinema Canvas
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val containerW = constraints.maxWidth.coerceAtLeast(1).toFloat()
        val containerH = constraints.maxHeight.coerceAtLeast(1).toFloat()
        val screenRatio = containerW / containerH

        val videoRatio = if (detectedVideoWidth > 0 && detectedVideoHeight > 0) {
            ((detectedVideoWidth.toFloat() * detectedPixelRatio) / detectedVideoHeight.toFloat()).coerceIn(0.2f, 5.0f)
        } else {
            16f / 9f
        }

        // Automatically adapt video resize mode to detected video dimensions & current viewport proportions
        val effectiveResizeMode = when (currentAspectRatio) {
            AspectRatioMode.AUTO -> {
                val ratioDiff = abs(videoRatio - screenRatio) / maxOf(videoRatio, screenRatio)
                val sameOrientation = (videoRatio >= 1f && screenRatio >= 1f) || (videoRatio < 1f && screenRatio < 1f)
                if (sameOrientation && ratioDiff <= 0.14f) {
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } else {
                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            }
            AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            AspectRatioMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        }

        val resolvedResolutionLabel = remember(detectedVideoWidth, detectedVideoHeight) {
            formatResolutionLabel(detectedVideoWidth, detectedVideoHeight) ?: video.resolutionText()
        }

        val viewportSignature = "${detectedVideoWidth}x${detectedVideoHeight}@${effectiveResizeMode}_${constraints.maxWidth}x${constraints.maxHeight}"

        // Player Surface (texture_view for hardware/emulator resource compatibility)
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.view_video_player, null, false) as PlayerView).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = effectiveResizeMode
                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { playerView ->
                if (playerView.player != exoPlayer) {
                    playerView.player = exoPlayer
                }
                var needsLayout = false
                if (playerView.resizeMode != effectiveResizeMode) {
                    playerView.resizeMode = effectiveResizeMode
                    needsLayout = true
                }
                if (playerView.tag != viewportSignature) {
                    playerView.tag = viewportSignature
                    needsLayout = true
                }
                if (needsLayout) {
                    playerView.requestLayout()
                }
            },
            onRelease = { playerView ->
                playerView.player = null
            },
            modifier = Modifier.fillMaxSize()
        )

        // Gesture Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isLocked) {
                    if (isLocked) {
                        detectTapGestures(onTap = { showControls = !showControls })
                    } else {
                        detectTapGestures(
                            onPress = {
                                if (showVolumeOverlay || showBrightnessOverlay) {
                                    showVolumeOverlay = false
                                    showBrightnessOverlay = false
                                    volumeOverlayDismissJob?.cancel()
                                    brightnessOverlayDismissJob?.cancel()
                                }
                                try {
                                    tryAwaitRelease()
                                } finally {
                                    if (speedGestureActive != null) {
                                        val wasActive = speedGestureActive
                                        val wasPlaying = wasPlayingBeforeSpeedGesture
                                        speedGestureActive = null
                                        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                                        if (wasActive == SpeedGestureMode.REWIND_2X && wasPlaying) {
                                            exoPlayer.play()
                                        } else if (wasActive == SpeedGestureMode.FORWARD_2X && !wasPlaying) {
                                            exoPlayer.pause()
                                        }
                                    }
                                }
                            },
                            onDoubleTap = { offset ->
                                val screenWidth = size.width
                                if (offset.x < screenWidth * 0.4f) {
                                    val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(newPos)
                                    currentPosition = newPos
                                    doubleTapSeekForward = false
                                    doubleTapSeekText = "10 ث"
                                } else if (offset.x > screenWidth * 0.6f) {
                                    val newPos = (exoPlayer.currentPosition + 10000L).coerceAtMost(duration)
                                    exoPlayer.seekTo(newPos)
                                    currentPosition = newPos
                                    doubleTapSeekForward = true
                                    doubleTapSeekText = "10 ث"
                                } else {
                                    val isAtEnd = exoPlayer.playbackState == Player.STATE_ENDED ||
                                        (duration > 0 && exoPlayer.currentPosition >= duration - 300L)
                                    if (isAtEnd) {
                                        exoPlayer.seekTo(0L)
                                        currentPosition = 0L
                                        exoPlayer.prepare()
                                        exoPlayer.play()
                                    } else if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                }
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            onLongPress = { offset ->
                                val screenWidth = size.width
                                val isRightSide = offset.x >= screenWidth / 2f
                                wasPlayingBeforeSpeedGesture = exoPlayer.isPlaying
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (isRightSide) {
                                    speedGestureActive = SpeedGestureMode.FORWARD_2X
                                    exoPlayer.playbackParameters = PlaybackParameters(2.0f)
                                    if (!exoPlayer.isPlaying) exoPlayer.play()
                                } else {
                                    speedGestureActive = SpeedGestureMode.REWIND_2X
                                    if (exoPlayer.isPlaying) exoPlayer.pause()
                                }
                                showControls = false
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            onTap = {
                                if (showVolumeOverlay || showBrightnessOverlay) {
                                    showVolumeOverlay = false
                                    showBrightnessOverlay = false
                                    volumeOverlayDismissJob?.cancel()
                                    brightnessOverlayDismissJob?.cancel()
                                } else {
                                    showControls = !showControls
                                }
                                lastInteractionTime = System.currentTimeMillis()
                            }
                        )
                    }
                }
                .pointerInput(isLocked, speedGestureActive != null) {
                    if (!isLocked && speedGestureActive == null) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragStartOffset = offset
                                accumulatedDragX = 0f
                                accumulatedDragY = 0f
                                activeGestureType = DragGestureType.NONE
                                showVolumeOverlay = false
                                showBrightnessOverlay = false
                                volumeOverlayDismissJob?.cancel()
                                brightnessOverlayDismissJob?.cancel()
                                val currentVol = try {
                                    audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
                                } catch (_: Exception) { 0 }
                                volumePercentage = (currentVol.toFloat() / maxVolume).coerceIn(0f, 1f)
                                volumeFractionAccumulator = volumePercentage
                                val curBrightness = activity?.window?.attributes?.screenBrightness ?: 0.5f
                                brightnessPercentage = if (curBrightness < 0f) 0.5f else curBrightness.coerceIn(0.01f, 1.0f)
                                brightnessFractionAccumulator = brightnessPercentage
                            },
                            onDragEnd = {
                                if (activeGestureType == DragGestureType.VERTICAL_VOLUME) {
                                    volumeOverlayDismissJob?.cancel()
                                    volumeOverlayDismissJob = coroutineScope.launch {
                                        delay(950L)
                                        showVolumeOverlay = false
                                    }
                                } else if (activeGestureType == DragGestureType.VERTICAL_BRIGHTNESS) {
                                    brightnessOverlayDismissJob?.cancel()
                                    brightnessOverlayDismissJob = coroutineScope.launch {
                                        delay(950L)
                                        showBrightnessOverlay = false
                                    }
                                }
                                activeGestureType = DragGestureType.NONE
                                lastInteractionTime = System.currentTimeMillis()
                            },
                            onDragCancel = {
                                showVolumeOverlay = false
                                showBrightnessOverlay = false
                                activeGestureType = DragGestureType.NONE
                                volumeOverlayDismissJob?.cancel()
                                brightnessOverlayDismissJob?.cancel()
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                accumulatedDragX += dragAmount.x
                                accumulatedDragY += dragAmount.y
                                val movementSlop = with(density) { 16.dp.toPx() }

                                if (activeGestureType == DragGestureType.NONE) {
                                    if (hypot(accumulatedDragX, accumulatedDragY) >= movementSlop) {
                                        val isRightSide = dragStartOffset.x >= size.width * 0.5f
                                        activeGestureType = if (isRightSide) {
                                            showBrightnessOverlay = true
                                            DragGestureType.VERTICAL_BRIGHTNESS
                                        } else {
                                            showVolumeOverlay = true
                                            DragGestureType.VERTICAL_VOLUME
                                        }
                                    }
                                }

                                when (activeGestureType) {
                                    DragGestureType.VERTICAL_VOLUME -> {
                                        val deltaY = -dragAmount.y
                                        val volumeDelta = (deltaY / (size.height * 0.70f))
                                        volumeFractionAccumulator = (volumeFractionAccumulator + volumeDelta).coerceIn(0f, 1f)
                                        val newVol = (volumeFractionAccumulator * maxVolume).roundToInt().coerceIn(0, maxVolume)
                                        try {
                                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, newVol, 0)
                                        } catch (_: Exception) {}
                                        volumePercentage = (newVol.toFloat() / maxVolume).coerceIn(0f, 1f)
                                        showVolumeOverlay = true
                                        lastInteractionTime = System.currentTimeMillis()
                                    }
                                    DragGestureType.VERTICAL_BRIGHTNESS -> {
                                        val deltaY = -dragAmount.y
                                        val deltaBrightness = deltaY / (size.height * 0.70f)
                                        brightnessFractionAccumulator = (brightnessFractionAccumulator + deltaBrightness).coerceIn(0.01f, 1.0f)
                                        activity?.let { act ->
                                            val lp = act.window.attributes
                                            lp.screenBrightness = brightnessFractionAccumulator
                                            act.window.attributes = lp
                                        }
                                        brightnessPercentage = brightnessFractionAccumulator
                                        showBrightnessOverlay = true
                                        lastInteractionTime = System.currentTimeMillis()
                                    }
                                    DragGestureType.NONE -> {}
                                }
                            }
                        )
                    }
                }
        )

        // Frosted Apple-style HUD Pill (Aspect Ratio feedback)
        AnimatedVisibility(
            visible = showHud,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.90f, animationSpec = VidooMotion.liquidSpring()),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.90f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        ) {
            Surface(
                color = Color(0xD616161C),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = hudIcon,
                        contentDescription = null,
                        tint = VidooOrangeVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = hudText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Physical Left (Volume) & Physical Right (Brightness) Floating Vertical Indicators
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = showVolumeOverlay,
                    enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.88f, animationSpec = VidooMotion.liquidSpring()),
                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.88f),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 22.dp)
                        .testTag("player_vertical_volume_overlay")
                ) {
                    IosVerticalHudCapsule(
                        icon = when {
                            volumePercentage <= 0.01f -> Icons.Rounded.VolumeMute
                            volumePercentage < 0.5f -> Icons.Rounded.VolumeDown
                            else -> Icons.Rounded.VolumeUp
                        },
                        contentDescription = strings.volumeLabel,
                        fraction = volumePercentage
                    )
                }

                AnimatedVisibility(
                    visible = showBrightnessOverlay,
                    enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.88f, animationSpec = VidooMotion.liquidSpring()),
                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.88f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 22.dp)
                        .testTag("player_vertical_brightness_overlay")
                ) {
                    IosVerticalHudCapsule(
                        icon = Icons.Rounded.BrightnessMedium,
                        contentDescription = strings.brightnessLabel,
                        fraction = brightnessPercentage
                    )
                }
            }
        }

        // Double-Tap Seek Frosted Pill
        AnimatedVisibility(
            visible = doubleTapSeekText != null,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.84f, animationSpec = VidooMotion.liquidSpring()),
            exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.84f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                color = Color(0xD616161C),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (doubleTapSeekForward) Icons.Rounded.Forward10 else Icons.Rounded.Replay10,
                        contentDescription = null,
                        tint = VidooOrangeVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = doubleTapSeekText ?: "",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Long-Press 2x Dynamic Island Indicator Pill
        AnimatedVisibility(
            visible = speedGestureActive != null,
            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.86f, animationSpec = VidooMotion.liquidSpring()),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.86f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 18.dp)
                .testTag("speed_gesture_indicator")
        ) {
            Surface(
                color = Color(0xE0141418),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (speedGestureActive == SpeedGestureMode.REWIND_2X) {
                        Icon(
                            imageVector = Icons.Rounded.FastRewind,
                            contentDescription = "ترجيع 2x",
                            tint = VidooOrangeVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "2x",
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("speed_gesture_text")
                        )
                    } else if (speedGestureActive == SpeedGestureMode.FORWARD_2X) {
                        Text(
                            text = "2x",
                            color = Color.White,
                            fontFamily = PlusJakartaSans,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("speed_gesture_text")
                        )
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "تقديم 2x",
                            tint = VidooOrangeVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Playback Error Overlay
        if (playerErrorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.90f))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(VidooRed.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.playerErrorGeneral,
                            tint = VidooRed,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = strings.playerErrorGeneral,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = playerErrorMessage ?: strings.playerErrorGeneral,
                        color = VidooTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            onClick = onBack,
                            color = VidooSurfaceVariant,
                            shape = CircleShape
                        ) {
                            Text(
                                text = strings.goBack,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                        Surface(
                            onClick = {
                                playerErrorMessage = null
                                autoRetryCount = 0
                                val savedPos = exoPlayer.currentPosition
                                exoPlayer.prepare()
                                if (savedPos > 0L) exoPlayer.seekTo(savedPos)
                                exoPlayer.play()
                            },
                            color = VidooOrange,
                            shape = CircleShape
                        ) {
                            Text(
                                text = strings.retry,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating Apple-style Screen Lock Capsule
        AnimatedVisibility(
            visible = isLocked,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.88f, animationSpec = VidooMotion.liquidSpring()),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.88f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            val unlockInteraction = remember { MutableInteractionSource() }
            val unlockPressed by unlockInteraction.collectIsPressedAsState()
            Surface(
                onClick = {
                    isLocked = false
                    activity?.requestedOrientation = if (isLandscapeRotated) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                    showControls = true
                    lastInteractionTime = System.currentTimeMillis()
                },
                interactionSource = unlockInteraction,
                shape = CircleShape,
                color = Color(0xD416161C),
                modifier = Modifier
                    .iosPressScale(unlockPressed, pressedScale = 0.92f)
                    .testTag("player_unlock_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = strings.unlockScreen,
                        tint = VidooOrangeVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.unlockScreen,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Full-Page Frosted Cinema Controls Overlay
        AnimatedVisibility(
            visible = showControls && !isLocked,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val topBtnSize = if (effectiveLandscape) 42.dp else 40.dp
                val topIconSize = 20.dp

                // Subtle Cinema Scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f))
                )

                // Top Header Vignette + Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.78f),
                                    Color.Black.copy(alpha = 0.26f),
                                    Color.Transparent
                                )
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CinemaGlassCircleButton(
                        onClick = {
                            viewModel.saveProgress(video.contentUri, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            onBack()
                        },
                        size = topBtnSize,
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.goBack,
                            tint = Color.White,
                            modifier = Modifier.size(topIconSize)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        resolvedResolutionLabel?.let { resLabel ->
                            Text(
                                text = resLabel,
                                color = VidooOrangeVariant,
                                fontFamily = PlusJakartaSans,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Unified Inside-Video Frosted Utility Capsule: Speed + Aspect Ratio + Lock (icons only)
                    Surface(
                        color = Color(0xAE15151B),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CinemaGlassIconAction(
                                icon = Icons.Rounded.Speed,
                                contentDescription = strings.playbackSpeed,
                                size = topBtnSize - 4.dp,
                                iconSize = 19.dp,
                                tint = if (playbackSpeed != 1.0f) VidooOrangeVariant else Color.White,
                                modifier = Modifier.testTag("player_speed_button"),
                                onClick = {
                                    showSpeedDialog = true
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                            )

                            CinemaGlassIconAction(
                                icon = Icons.Rounded.AspectRatio,
                                contentDescription = strings.aspectRatio,
                                size = topBtnSize - 4.dp,
                                iconSize = 19.dp,
                                tint = if (currentAspectRatio != AspectRatioMode.AUTO) VidooOrangeVariant else Color.White,
                                modifier = Modifier.testTag("player_aspect_ratio_button"),
                                onClick = {
                                    currentAspectRatio = when (currentAspectRatio) {
                                        AspectRatioMode.AUTO -> AspectRatioMode.FIT
                                        AspectRatioMode.FIT -> AspectRatioMode.FILL
                                        AspectRatioMode.FILL -> AspectRatioMode.STRETCH
                                        AspectRatioMode.STRETCH -> AspectRatioMode.AUTO
                                    }
                                    val aspectLabel = when (currentAspectRatio) {
                                        AspectRatioMode.AUTO -> "تلقائي"
                                        AspectRatioMode.FIT -> strings.aspectRatioFit
                                        AspectRatioMode.FILL -> strings.aspectRatioFill
                                        AspectRatioMode.STRETCH -> strings.aspectRatio16_9
                                    }
                                    hudText = "${strings.aspectRatio}: $aspectLabel"
                                    hudIcon = Icons.Rounded.AspectRatio
                                    showHud = true
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                            )

                            CinemaGlassIconAction(
                                icon = Icons.Rounded.LockOpen,
                                contentDescription = strings.lockScreen,
                                size = topBtnSize - 4.dp,
                                iconSize = 19.dp,
                                modifier = Modifier.testTag("player_lock_button"),
                                onClick = {
                                    isLocked = true
                                    showControls = false
                                    activity?.let { act ->
                                        val currentOrientation = act.resources.configuration.orientation
                                        act.requestedOrientation = if (currentOrientation == Configuration.ORIENTATION_LANDSCAPE) {
                                            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                        } else {
                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                // Center Transport Cluster (Always LTR for intuitive media direction)
                val sideBtnSize = if (effectiveLandscape) 48.dp else 44.dp
                val sideIconSize = if (effectiveLandscape) 25.dp else 23.dp
                val navIconSize = if (effectiveLandscape) 27.dp else 25.dp
                val playOrbSize = if (effectiveLandscape) 68.dp else 62.dp
                val playOrbIconSize = if (effectiveLandscape) 36.dp else 34.dp

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (effectiveLandscape) 22.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CinemaGlassIconAction(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = "الفيديو السابق",
                            size = sideBtnSize,
                            iconSize = navIconSize,
                            containerColor = Color(0x8814141A),
                            tint = if (hasPrevious) Color.White else Color.White.copy(alpha = 0.34f),
                            enabled = hasPrevious,
                            modifier = Modifier.testTag("player_previous_button"),
                            onClick = {
                                if (hasPrevious) {
                                    viewModel.saveProgress(video.contentUri, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
                                    onPlayPrevious()
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                            }
                        )

                        CinemaGlassIconAction(
                            icon = Icons.Rounded.Replay10,
                            contentDescription = "ترجيع 10 ثوانٍ",
                            size = sideBtnSize,
                            iconSize = sideIconSize,
                            containerColor = Color(0x9E16161C),
                            modifier = Modifier.testTag("player_rewind_button"),
                            onClick = {
                                val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(newPos)
                                currentPosition = newPos
                                lastInteractionTime = System.currentTimeMillis()
                            }
                        )

                        // Hero Play / Pause / Replay Orb
                        val isAtEnd = exoPlayer.playbackState == Player.STATE_ENDED ||
                            (duration > 0 && exoPlayer.currentPosition >= duration - 300L && !isPlaying)
                        val playInteraction = remember { MutableInteractionSource() }
                        val playPressed by playInteraction.collectIsPressedAsState()
                        Box(
                            modifier = Modifier
                                .size(playOrbSize)
                                .iosPressScale(playPressed, pressedScale = 0.88f)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(VidooOrangeVariant, VidooOrange)
                                    )
                                )
                                .clickable(
                                    interactionSource = playInteraction,
                                    indication = null
                                ) {
                                    if (isAtEnd) {
                                        exoPlayer.seekTo(0L)
                                        currentPosition = 0L
                                        exoPlayer.prepare()
                                        exoPlayer.play()
                                    } else if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                                .testTag("player_play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    isPlaying -> Icons.Rounded.Pause
                                    isAtEnd -> Icons.Rounded.Replay
                                    else -> Icons.Rounded.PlayArrow
                                },
                                contentDescription = when {
                                    isPlaying -> "إيقاف مؤقت"
                                    isAtEnd -> "إعادة التشغيل"
                                    else -> "تشغيل"
                                },
                                tint = Color.White,
                                modifier = Modifier.size(playOrbIconSize)
                            )
                        }

                        CinemaGlassIconAction(
                            icon = Icons.Rounded.Forward10,
                            contentDescription = "تقديم 10 ثوانٍ",
                            size = sideBtnSize,
                            iconSize = sideIconSize,
                            containerColor = Color(0x9E16161C),
                            modifier = Modifier.testTag("player_forward_button"),
                            onClick = {
                                val newPos = (exoPlayer.currentPosition + 10000L).coerceAtMost(duration)
                                exoPlayer.seekTo(newPos)
                                currentPosition = newPos
                                lastInteractionTime = System.currentTimeMillis()
                            }
                        )

                        CinemaGlassIconAction(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = "الفيديو التالي",
                            size = sideBtnSize,
                            iconSize = navIconSize,
                            containerColor = Color(0x8814141A),
                            tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.34f),
                            enabled = hasNext,
                            modifier = Modifier.testTag("player_next_button"),
                            onClick = {
                                if (hasNext) {
                                    viewModel.saveProgress(video.contentUri, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
                                    onPlayNext()
                                    lastInteractionTime = System.currentTimeMillis()
                                }
                            }
                        )
                    }
                }

                // Bottom Scrubber & Orientation Toggle Dock
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.56f),
                                    Color.Black.copy(alpha = 0.88f)
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val safeDuration = duration.coerceAtLeast(1L)

                    AnimatedVisibility(
                        visible = isSeeking,
                        enter = fadeIn(tween(100)) + scaleIn(initialScale = 0.9f),
                        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.9f)
                    ) {
                        Surface(
                            color = Color(0xE016161C),
                            shape = CircleShape,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = "${formatTime(effectivePosition)} / ${formatTime(duration)}",
                                color = VidooOrangeVariant,
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatTime(effectivePosition),
                                color = Color.White,
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("player_current_time")
                            )

                            Slider(
                                value = (effectivePosition.toFloat() / safeDuration).coerceIn(0f, 1f),
                                onValueChange = { fraction ->
                                    isSeeking = true
                                    seekPosition = fraction * safeDuration
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                onValueChangeFinished = {
                                    exoPlayer.seekTo(seekPosition.toLong())
                                    currentPosition = seekPosition.toLong()
                                    isSeeking = false
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = VidooOrangeVariant,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .height(22.dp)
                                    .testTag("player_seek_bar")
                            )

                            Text(
                                text = formatTime(duration),
                                color = Color.White.copy(alpha = 0.76f),
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.testTag("player_total_duration")
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            CinemaGlassCircleButton(
                                onClick = {
                                    val willBeLandscape = !effectiveLandscape
                                    isLandscapeRotated = willBeLandscape
                                    activity?.requestedOrientation = if (willBeLandscape) {
                                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    } else {
                                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    }
                                    lastInteractionTime = System.currentTimeMillis()
                                },
                                size = 38.dp,
                                modifier = Modifier.testTag("player_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = if (effectiveLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = if (effectiveLandscape) strings.exitFullscreen else strings.fullscreen,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modern Borderless Speed Picker Dialog (numeric values only)
    if (showSpeedDialog) {
        val speeds = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = VidooCardBg,
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    text = strings.playbackSpeed,
                    color = VidooTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    speeds.chunked(2).forEach { rowSpeeds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSpeeds.forEach { speed ->
                                val isSelected = speed == playbackSpeed
                                val speedInteraction = remember { MutableInteractionSource() }
                                val speedPressed by speedInteraction.collectIsPressedAsState()
                                Surface(
                                    onClick = {
                                        playbackSpeed = speed
                                        exoPlayer.playbackParameters = PlaybackParameters(speed)
                                        showSpeedDialog = false
                                    },
                                    interactionSource = speedInteraction,
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) VidooOrange.copy(alpha = 0.20f) else VidooSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .iosPressScale(speedPressed, pressedScale = 0.94f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${speed}x",
                                            color = if (isSelected) VidooOrangeVariant else VidooTextPrimary,
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = VidooOrangeVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text(strings.close, color = VidooOrangeVariant, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private fun formatResolutionLabel(width: Int, height: Int): String? {
    if (width <= 0 || height <= 0) return null
    val minSide = minOf(width, height)
    val maxSide = maxOf(width, height)
    return when {
        minSide >= 2160 || maxSide >= 3840 -> "4K"
        minSide >= 1440 || maxSide >= 2560 -> "2K"
        minSide >= 1080 || maxSide >= 1920 -> "1080p"
        minSide >= 720 || maxSide >= 1280 -> "720p"
        minSide >= 480 -> "480p"
        else -> "${width}×${height}"
    }
}

@Composable
private fun CinemaGlassCircleButton(
    onClick: () -> Unit,
    size: Dp,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xAE15151B),
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .size(size)
            .iosPressScale(isPressed, pressedScale = 0.88f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun CinemaGlassIconAction(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    tint: Color = Color.White,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .size(size)
            .iosPressScale(isPressed && enabled, pressedScale = 0.88f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun IosVerticalHudCapsule(
    icon: ImageVector,
    contentDescription: String,
    fraction: Float
) {
    Column(
        modifier = Modifier
            .width(40.dp)
            .height(144.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = VidooOrangeVariant,
            modifier = Modifier.size(22.dp)
        )

        Box(
            modifier = Modifier
                .width(6.dp)
                .height(86.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.30f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(VidooOrangeVariant, VidooOrange)
                        )
                    )
            )
        }

        Text(
            text = "${(fraction * 100).roundToInt()}%",
            color = Color.White,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.8f),
                    blurRadius = 6f
                )
            )
        )
    }
}

private fun formatTime(millis: Long): String {
    val safeMs = millis.coerceAtLeast(0L)
    val hours = TimeUnit.MILLISECONDS.toHours(safeMs)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(safeMs) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(safeMs) % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
