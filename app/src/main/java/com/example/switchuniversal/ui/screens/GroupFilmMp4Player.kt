package com.example.switchuniversal.ui.screens

import android.media.MediaPlayer
import android.widget.VideoView
import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.switchuniversal.data.repository.BrandFilmRepository
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val GroupEntityBadges = listOf(
    "CORE",
    "Care BPO",
    "SwitchGPT",
    "SwitchList",
    "SwitchWealth",
    "SwitchVoyage & Insure",
    "Switch Research",
    "AETHER-NeT SUPER",
    "ILLUMINATED-CONNECT"
)

/**
 * Native 16:9 HD MP4 player for the Switch Universal Group promotional video
 * bundled at R.raw.switch_universal_group_film (1280x720 H.264/AAC, 105s).
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun GroupFilmMp4Player(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onSwitchToStoryboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val videoUri = remember(context) {
        "android.resource://${context.packageName}/${R.raw.switch_universal_group_film}".toUri()
    }

    var isSaving by remember { mutableStateOf(false) }
    var saveFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { destUri ->
        if (destUri == null) return@rememberLauncherForActivityResult
        isSaving = true
        saveFeedback = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.resources.openRawResource(R.raw.switch_universal_group_film).use { input ->
                        val output = context.contentResolver.openOutputStream(destUri)
                            ?: error("Unable to open destination file.")
                        output.use { out ->
                            input.copyTo(out)
                        }
                    }
                }
            }
            isSaving = false
            saveFeedback = if (result.isSuccess) {
                true to "Saved switch_universal_group_film.mp4 (6.5 MB)."
            } else {
                false to "Could not save file: ${result.exceptionOrNull()?.localizedMessage ?: "unknown error"}."
            }
        }
    }

    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var durationMs by remember { mutableIntStateOf(BrandFilmRepository.totalDurationSec * 1000) }
    var positionMs by remember { mutableIntStateOf(0) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekDraftFraction by remember { mutableFloatStateOf(0f) }

    // Apply mute state whenever player or mute flag changes
    LaunchedEffect(mediaPlayerRef, isMuted) {
        val vol = if (isMuted) 0f else 1f
        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    // Poll playback position smoothly while playing
    LaunchedEffect(isPrepared, isPlaying, isSeeking) {
        if (!isPrepared || !isPlaying || isSeeking) return@LaunchedEffect
        while (isPlaying && !isSeeking) {
            val view = videoViewRef
            if (view != null) {
                val pos = runCatching { view.currentPosition }.getOrDefault(positionMs)
                positionMs = pos.coerceIn(0, durationMs.coerceAtLeast(1))
            }
            delay(250L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                videoViewRef?.pause()
                videoViewRef?.stopPlayback()
            }
            mediaPlayerRef = null
            videoViewRef = null
        }
    }

    fun togglePlayPause() {
        val view = videoViewRef ?: return
        if (!isPrepared || hasError) return
        if (isCompleted) {
            runCatching {
                view.seekTo(0)
                view.start()
            }
            positionMs = 0
            isCompleted = false
            isPlaying = true
        } else if (isPlaying) {
            runCatching { view.pause() }
            isPlaying = false
        } else {
            runCatching { view.start() }
            isPlaying = true
        }
    }

    fun restartFilm() {
        val view = videoViewRef ?: return
        if (!isPrepared || hasError) return
        runCatching {
            view.seekTo(0)
            view.start()
        }
        positionMs = 0
        isCompleted = false
        isPlaying = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("film_mp4_player_container")
    ) {
        // Widescreen 16:9 Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasError) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = QuantumGold,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "HD video playback is unavailable on this device.",
                        color = NeutralTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Switch to Storyboard + Voice mode for the interactive 10-scene narrated presentation.",
                        color = NeutralTextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onSwitchToStoryboard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("film_mp4_error_fallback_btn")
                    ) {
                        Text("Open Storyboard + Voice", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            videoViewRef = this
                            setOnPreparedListener { mp ->
                                mediaPlayerRef = mp
                                val vol = if (isMuted) 0f else 1f
                                runCatching { mp.setVolume(vol, vol) }
                                mp.isLooping = false
                                val dur = runCatching { mp.duration }.getOrDefault(0)
                                if (dur > 0) {
                                    durationMs = dur
                                }
                                isPrepared = true
                                isCompleted = false
                                hasError = false
                                runCatching { start() }
                                isPlaying = true
                            }
                            setOnCompletionListener {
                                isPlaying = false
                                isCompleted = true
                                positionMs = durationMs
                            }
                            setOnErrorListener { _, _, _ ->
                                hasError = true
                                isPlaying = false
                                isPrepared = false
                                true
                            }
                            runCatching { setVideoURI(videoUri) }
                                .onFailure { hasError = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .testTag("film_mp4_videoview")
                )

                if (!isPrepared) {
                    CircularProgressIndicator(
                        color = ElectricCyan,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Bottom Controls Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF040914))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Whole-Group 8-Entity Coverage Ribbon
            Surface(
                color = QuantumNavyCard.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "WHOLE-GROUP FILM • ALL 8 ENTITIES FEATURED",
                        color = QuantumGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GroupEntityBadges.forEach { badge ->
                            val isAether = badge == "AETHER-NeT SUPER"
                            Surface(
                                color = if (isAether) QuantumGold.copy(alpha = 0.16f) else ElectricCyan.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isAether) QuantumGold.copy(alpha = 0.65f) else ElectricCyan.copy(alpha = 0.45f)
                                ),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = badge,
                                    color = if (isAether) QuantumGold else NeutralTextWhite,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Seekable Progress Slider
            val safeDuration = durationMs.coerceAtLeast(1)
            val sliderValue = if (isSeeking) {
                seekDraftFraction
            } else {
                (positionMs.toFloat() / safeDuration).coerceIn(0f, 1f)
            }

            Slider(
                value = sliderValue,
                onValueChange = { fraction ->
                    isSeeking = true
                    seekDraftFraction = fraction
                },
                onValueChangeFinished = {
                    val targetMs = (seekDraftFraction * safeDuration).toInt().coerceIn(0, safeDuration)
                    positionMs = targetMs
                    isCompleted = false
                    runCatching { videoViewRef?.seekTo(targetMs) }
                    isSeeking = false
                },
                enabled = isPrepared && !hasError,
                colors = SliderDefaults.colors(
                    thumbColor = QuantumGold,
                    activeTrackColor = ElectricCyan,
                    inactiveTrackColor = QuantumNavySurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("film_mp4_seek")
            )

            // Transport Controls + Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayElapsedSec = ((if (isSeeking) seekDraftFraction * safeDuration else positionMs.toFloat()) / 1000f).toInt()
                val displayTotalSec = (safeDuration / 1000).coerceAtLeast(1)

                Text(
                    text = "${BrandFilmRepository.formatTime(displayElapsedSec)} / ${BrandFilmRepository.formatTime(displayTotalSec)}",
                    color = NeutralTextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { restartFilm() },
                        enabled = isPrepared && !hasError,
                        modifier = Modifier.testTag("film_mp4_restart")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "Restart film",
                            tint = if (isPrepared && !hasError) NeutralTextWhite else NeutralTextMuted
                        )
                    }

                    FilledIconButton(
                        onClick = { togglePlayPause() },
                        enabled = isPrepared && !hasError,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("film_mp4_play_pause")
                    ) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Default.Replay
                                isPlaying -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = when {
                                isCompleted -> "Replay film"
                                isPlaying -> "Pause film"
                                else -> "Play film"
                            }
                        )
                    }

                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("film_mp4_mute")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute film soundtrack" else "Mute film soundtrack",
                            tint = if (isMuted) NeutralTextMuted else ElectricCyan
                        )
                    }
                }

                Text(
                    text = "720p HD",
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Direct Download / Save MP4 Button (Zero-permission Storage Access Framework)
            OutlinedButton(
                onClick = {
                    if (!isSaving) {
                        saveLauncher.launch("switch_universal_group_film.mp4")
                    }
                },
                enabled = !isSaving,
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = QuantumGold
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("film_mp4_download_btn")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = QuantumGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving MP4...", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                } else {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save MP4 File (6.5 MB • 720p HD)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            saveFeedback?.let { (success, message) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("film_mp4_save_feedback")
                ) {
                    Icon(
                        imageVector = if (success) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = if (success) PhotonicsGreen else QuantumGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = message,
                        color = if (success) PhotonicsGreen else QuantumGold,
                        fontSize = 10.sp
                    )
                }
            }

            Text(
                text = "1280×720 HD MP4 • Ambient stereo soundtrack • ${BrandFilmRepository.COPYRIGHT_LINE}",
                color = NeutralTextMuted,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
