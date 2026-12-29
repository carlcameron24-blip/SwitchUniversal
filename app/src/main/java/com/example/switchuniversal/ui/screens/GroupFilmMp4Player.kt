package com.example.switchuniversal.ui.screens

import android.content.Context
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.view.Surface
import android.view.TextureView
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
 * Native 16:9 HD MP4 player rendered on a TextureView + MediaPlayer for reliable
 * Compose & emulator compositing, explicit media AudioAttributes, and AudioFocus.
 * Plays bundled R.raw.switch_universal_showcase_film (5:45 HD Maximum v7 • 29 Ch) & R.raw.switch_universal_group_film (2:14 HD Vivid Brand Film).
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
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var isSaving by remember { mutableStateOf(false) }
    var saveFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var activeCut by remember { mutableIntStateOf(0) } // 0 = Maximum 29-Ch Showcase v7 (5:45 HD), 1 = Brand Film (2:14 HD)
    val activeRawRes = if (activeCut == 0) R.raw.switch_universal_showcase_film else R.raw.switch_universal_group_film
    val activeFileName = if (activeCut == 0) "switch_universal_showcase_film.mp4" else "switch_universal_group_film.mp4"
    val activeFileSizeLabel = if (activeCut == 0) "11.0 MB" else "6.7 MB"
    val activeCutLabel = if (activeCut == 0) "Maximum 29-Ch Showcase v7 • 3 Acts (5:45 HD)" else "Vivid Brand Film • UK Female Voice (2:14 HD)"
    val showcaseScenes = remember {
        listOf(
            "EX Launch" to 0,
            "Challenge" to 5650,
            "Solution" to 11300,
            "Opportunity" to 16950,
            "Wealth Reel" to 22600,
            "Market 195+" to 28250,
            "Global Gate" to 33900,
            "Partners" to 39550,
            "R2.5M Prop" to 45200,
            "Mission" to 50850,
            "Doc Start" to 57000,
            "SA Skyline" to 67500,
            "CORE Racks" to 92500,
            "Care BPO" to 111500,
            "SwitchGPT" to 126500,
            "SwitchList" to 144500,
            "Voyage" to 155500,
            "Wealth Doc" to 164500,
            "Research" to 174500,
            "Five O's" to 183500,
            "Doc Finale" to 197500,
            "AETHER v8" to 233000,
            "LiFi Tech" to 248000,
            "GPT Holo" to 263000,
            "Edge AI" to 278000,
            "Ecosystem" to 293000,
            "36 Streams" to 308000,
            "Security" to 323000,
            "Crest Finale" to 335000
        )
    }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { destUri ->
        if (destUri == null) return@rememberLauncherForActivityResult
        isSaving = true
        saveFeedback = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.resources.openRawResource(activeRawRes).use { input ->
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
                true to "Saved $activeFileName ($activeFileSizeLabel)."
            } else {
                false to "Could not save file: ${result.exceptionOrNull()?.localizedMessage ?: "unknown error"}."
            }
        }
    }

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var surfaceTextureRef by remember { mutableStateOf<SurfaceTexture?>(null) }
    var focusRequestRef by remember { mutableStateOf<Any?>(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var errorDetail by remember { mutableStateOf<String?>(null) }
    var durationMs by remember { mutableIntStateOf(345_236) }
    var positionMs by remember { mutableIntStateOf(0) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekDraftFraction by remember { mutableFloatStateOf(0f) }
    var deviceVolumeZero by remember {
        mutableStateOf(
            audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        )
    }

    val currentMuted by rememberUpdatedState(isMuted)

    fun requestMediaAudioFocus() {
        val am = audioManager ?: return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
            .build()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setWillPauseWhenDucked(false)
                    .build()
                focusRequestRef = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            }
        }
    }

    fun abandonMediaAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                (focusRequestRef as? AudioFocusRequest)?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
        focusRequestRef = null
    }

    fun releasePlayer() {
        runCatching {
            mediaPlayerRef?.setOnPreparedListener(null)
            mediaPlayerRef?.setOnCompletionListener(null)
            mediaPlayerRef?.setOnErrorListener(null)
            if (mediaPlayerRef?.isPlaying == true) {
                mediaPlayerRef?.stop()
            }
            mediaPlayerRef?.reset()
            mediaPlayerRef?.release()
        }
        mediaPlayerRef = null
        runCatching { surfaceRef?.release() }
        surfaceRef = null
        abandonMediaAudioFocus()
        isPrepared = false
        isPlaying = false
    }

    fun startPlaybackOnSurface(surfaceTexture: SurfaceTexture, rawResId: Int = activeRawRes) {
        surfaceTextureRef = surfaceTexture
        releasePlayer()
        hasError = false
        errorDetail = null
        isCompleted = false
        isPrepared = false
        isPlaying = false

        val surface = Surface(surfaceTexture)
        surfaceRef = surface

        val player = MediaPlayer()
        mediaPlayerRef = player

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
            .build()

        runCatching {
            player.setAudioAttributes(attrs)
            player.setSurface(surface)
            player.setScreenOnWhilePlaying(true)
            player.isLooping = false

            val afd = context.resources.openRawResourceFd(rawResId)
                ?: error("Raw video resource descriptor unavailable.")
            afd.use {
                player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }

            player.setOnPreparedListener { mp ->
                val vol = if (currentMuted) 0f else 1f
                runCatching { mp.setVolume(vol, vol) }
                val dur = runCatching { mp.duration }.getOrDefault(0)
                if (dur > 0) durationMs = dur
                isPrepared = true
                isCompleted = false
                hasError = false
                errorDetail = null
                deviceVolumeZero = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
                if (!currentMuted) requestMediaAudioFocus()
                runCatching {
                    mp.start()
                    isPlaying = true
                }.onFailure { err ->
                    hasError = true
                    errorDetail = err.localizedMessage ?: "start() failed"
                    isPlaying = false
                }
            }

            player.setOnCompletionListener {
                isPlaying = false
                isCompleted = true
                positionMs = durationMs
                abandonMediaAudioFocus()
            }

            player.setOnErrorListener { _, what, extra ->
                hasError = true
                errorDetail = "MediaPlayer error ($what, $extra)"
                isPlaying = false
                isPrepared = false
                true
            }

            player.prepareAsync()
        }.onFailure { err ->
            hasError = true
            errorDetail = err.localizedMessage ?: "Could not initialize media player."
            isPrepared = false
            isPlaying = false
            releasePlayer()
        }
    }

    // Apply mute state whenever player or mute flag changes
    LaunchedEffect(mediaPlayerRef, isMuted) {
        val vol = if (isMuted) 0f else 1f
        if (!isMuted && isPlaying) {
            requestMediaAudioFocus()
            deviceVolumeZero = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        }
        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    // Poll playback position and device media volume smoothly while playing
    LaunchedEffect(isPrepared, isPlaying, isSeeking) {
        if (!isPrepared || !isPlaying || isSeeking) return@LaunchedEffect
        while (isPlaying && !isSeeking) {
            val mp = mediaPlayerRef
            if (mp != null) {
                val pos = runCatching { mp.currentPosition }.getOrDefault(positionMs)
                positionMs = pos.coerceIn(0, durationMs.coerceAtLeast(1))
            }
            deviceVolumeZero = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
            delay(250L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            releasePlayer()
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayerRef ?: return
        if (!isPrepared || hasError) return
        if (isCompleted) {
            if (!isMuted) requestMediaAudioFocus()
            runCatching {
                mp.seekTo(0)
                mp.start()
            }
            positionMs = 0
            isCompleted = false
            isPlaying = true
        } else if (isPlaying) {
            runCatching { mp.pause() }
            isPlaying = false
        } else {
            if (!isMuted) requestMediaAudioFocus()
            runCatching { mp.start() }
            isPlaying = true
        }
    }

    fun restartFilm() {
        val mp = mediaPlayerRef ?: return
        if (!isPrepared || hasError) return
        if (!isMuted) requestMediaAudioFocus()
        runCatching {
            mp.seekTo(0)
            mp.start()
        }
        positionMs = 0
        isCompleted = false
        isPlaying = true
    }

    fun raiseDeviceVolume() {
        audioManager?.let { am ->
            runCatching {
                val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val target = (max * 0.7f).toInt().coerceAtLeast(1)
                am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
                deviceVolumeZero = am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("film_mp4_player_container")
    ) {
        // Widescreen 16:9 Viewport backed by TextureView for reliable Compose compositing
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
                    errorDetail?.let { detail ->
                        Text(
                            text = detail,
                            color = NeutralTextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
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
                        TextureView(ctx).apply {
                            isOpaque = true
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    surface: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    startPlaybackOnSurface(surface)
                                }

                                override fun onSurfaceTextureSizeChanged(
                                    surface: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    // Layout keeps strict 16:9 aspect ratio.
                                }

                                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                    releasePlayer()
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .testTag("film_mp4_videoview")
                )

                if (!isPrepared) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Loading 720p HD Film...",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }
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
            // Film Cut Switcher: Maximum 29-Ch Showcase v7 (5:45 HD) vs Vivid Brand Film (2:14 HD)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeCut == 0,
                    onClick = {
                        if (activeCut != 0) {
                            activeCut = 0
                            positionMs = 0
                            durationMs = 345_236
                            surfaceTextureRef?.let { startPlaybackOnSurface(it, R.raw.switch_universal_showcase_film) }
                        }
                    },
                    label = { Text("Global Showcase v7 (5:45 HD)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("film_cut_showcase_chip")
                )
                FilterChip(
                    selected = activeCut == 1,
                    onClick = {
                        if (activeCut != 1) {
                            activeCut = 1
                            positionMs = 0
                            durationMs = 134_026
                            surfaceTextureRef?.let { startPlaybackOnSurface(it, R.raw.switch_universal_group_film) }
                        }
                    },
                    label = { Text("Brand Film (2:14 HD)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("film_cut_full_chip")
                )
            }

            if (activeCut == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    showcaseScenes.forEach { (label, ms) ->
                        OutlinedButton(
                            onClick = {
                                if (isPrepared && !hasError) {
                                    positionMs = ms
                                    isCompleted = false
                                    runCatching {
                                        mediaPlayerRef?.seekTo(ms)
                                        if (!isPlaying) {
                                            mediaPlayerRef?.start()
                                            isPlaying = true
                                        }
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("showcase_jump_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = "$label (${BrandFilmRepository.formatTime(ms / 1000)})",
                                fontSize = 10.sp,
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }
            Text(
                text = "Playing: $activeCutLabel",
                color = QuantumGold,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            if (deviceVolumeZero && !isMuted) {
                Surface(
                    color = QuantumGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Device media volume is muted (0%).",
                            color = QuantumGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { raiseDeviceVolume() },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("film_raise_volume_btn")
                        ) {
                            Text("Turn On Sound", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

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
                        text = "WHOLE-GROUP FILM • ALL 9 ENTITIES FEATURED",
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
                    runCatching { mediaPlayerRef?.seekTo(targetMs) }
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
                        saveLauncher.launch(activeFileName)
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
                        text = "Save MP4 File ($activeFileSizeLabel • 720p HD)",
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
                text = "1280×720 HD MP4 • 44.1 kHz stereo soundtrack • ${BrandFilmRepository.COPYRIGHT_LINE}",
                color = NeutralTextMuted,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
