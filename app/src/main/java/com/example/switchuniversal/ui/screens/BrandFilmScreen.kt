package com.example.switchuniversal.ui.screens

import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.repository.BrandFilmRepository
import com.example.switchuniversal.data.repository.BrandFilmScene
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

private enum class BrandFilmMode {
    HD_MP4,
    STORYBOARD
}

/**
 * Whole-Group Cinematic Brand Film Player (105s, 10 scenes, all 8 entities).
 * Defaults to the real bundled 16:9 HD MP4 video (R.raw.switch_universal_group_film)
 * and offers an interactive Storyboard + Voice mode with on-device UK English narration.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun BrandFilmScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val scenes = BrandFilmRepository.scenes
    val totalDurationSec = BrandFilmRepository.totalDurationSec

    var mode by remember { mutableStateOf(BrandFilmMode.HD_MP4) }
    var mp4Muted by remember { mutableStateOf(false) }

    var currentSceneIdx by remember { mutableIntStateOf(0) }
    var elapsedInSceneMs by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(true) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var ttsReady by remember { mutableStateOf(false) }
    var ttsUnavailable by remember { mutableStateOf(false) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = runCatching {
            TextToSpeech(context) { status ->
                mainHandler.post {
                    val engine = instance
                    if (status == TextToSpeech.SUCCESS && engine != null) {
                        engine.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        val candidateLocales = listOf(
                            Locale.UK,
                            Locale.US,
                            Locale.ENGLISH,
                            Locale.getDefault()
                        )
                        val chosen = candidateLocales.firstOrNull { locale ->
                            val r = runCatching { engine.setLanguage(locale) }
                                .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                            r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                        }
                        engine.setSpeechRate(0.95f)
                        if (chosen != null) {
                            ttsReady = true
                            ttsUnavailable = false
                        } else {
                            ttsReady = false
                            ttsUnavailable = true
                        }
                    } else {
                        ttsReady = false
                        ttsUnavailable = true
                    }
                }
            }
        }.getOrNull()
        if (instance == null) {
            ttsUnavailable = true
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { tts?.stop() }
            runCatching { tts?.shutdown() }
        }
    }

    val activeScene = scenes[currentSceneIdx]
    val sceneDurationMs = activeScene.durationSec * 1000L
    val sceneProgress = (elapsedInSceneMs.toFloat() / sceneDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

    // Speak voiceover only in Storyboard + Voice mode
    LaunchedEffect(mode, currentSceneIdx, isPlaying, voiceEnabled, ttsReady) {
        val engine = tts ?: return@LaunchedEffect
        if (!ttsReady) return@LaunchedEffect
        if (mode == BrandFilmMode.STORYBOARD && isPlaying && voiceEnabled) {
            runCatching {
                engine.speak(activeScene.voiceover, TextToSpeech.QUEUE_FLUSH, null, "scene_${activeScene.index}")
            }
        } else {
            runCatching { engine.stop() }
        }
    }

    // Playback frame ticker (50ms smooth Ken Burns motion) only in Storyboard mode
    LaunchedEffect(mode, isPlaying, currentSceneIdx) {
        if (mode != BrandFilmMode.STORYBOARD || !isPlaying) return@LaunchedEffect
        val tickMs = 50L
        while (mode == BrandFilmMode.STORYBOARD && isPlaying) {
            delay(tickMs)
            val next = elapsedInSceneMs + tickMs
            if (next >= sceneDurationMs) {
                if (currentSceneIdx < scenes.lastIndex) {
                    currentSceneIdx += 1
                    elapsedInSceneMs = 0L
                } else {
                    elapsedInSceneMs = sceneDurationMs
                    isPlaying = false
                }
            } else {
                elapsedInSceneMs = next
            }
        }
    }

    val elapsedTotalSec = remember(currentSceneIdx, elapsedInSceneMs) {
        scenes.take(currentSceneIdx).sumOf { it.durationSec } + (elapsedInSceneMs / 1000L).toInt()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF02060F))
            .testTag("brand_film_screen")
    ) {
        // Top Control Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = {
                        runCatching { tts?.stop() }
                        onClose()
                    },
                    modifier = Modifier.testTag("film_close_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close brand presentation", tint = NeutralTextWhite)
                }
                Column {
                    Text("SWITCH UNIVERSAL GROUP", color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                    Text(
                        text = if (mode == BrandFilmMode.HD_MP4) "Whole-Group Film • 10 Scenes • 8 Entities" else activeScene.chapterLabel,
                        color = ElectricCyan,
                        fontSize = 10.sp
                    )
                }
            }

            Surface(
                color = QuantumGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    "CONCEPTUAL PREVIEW",
                    color = QuantumGold,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }

            IconButton(
                onClick = {
                    if (mode == BrandFilmMode.HD_MP4) {
                        mp4Muted = !mp4Muted
                    } else {
                        voiceEnabled = !voiceEnabled
                    }
                },
                modifier = Modifier.testTag("film_voice_toggle")
            ) {
                val activeSoundOn = if (mode == BrandFilmMode.HD_MP4) !mp4Muted else voiceEnabled
                Icon(
                    imageVector = if (activeSoundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = if (activeSoundOn) "Mute audio" else "Unmute audio",
                    tint = if (activeSoundOn) ElectricCyan else NeutralTextMuted
                )
            }
        }

        // Mode Switcher: HD Film (MP4) vs Storyboard + Voice
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilmModeToggleChip(
                label = "HD Film (MP4)",
                selected = mode == BrandFilmMode.HD_MP4,
                onClick = {
                    runCatching { tts?.stop() }
                    mode = BrandFilmMode.HD_MP4
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("film_mode_mp4")
            )
            FilmModeToggleChip(
                label = "Storyboard + Voice",
                selected = mode == BrandFilmMode.STORYBOARD,
                onClick = {
                    mode = BrandFilmMode.STORYBOARD
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("film_mode_storyboard")
            )
        }

        if (mode == BrandFilmMode.HD_MP4) {
            GroupFilmMp4Player(
                isMuted = mp4Muted,
                onToggleMute = { mp4Muted = !mp4Muted },
                onSwitchToStoryboard = { mode = BrandFilmMode.STORYBOARD },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            return@Column
        }

        // Main Widescreen Cinematic Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = activeScene,
                transitionSpec = {
                    fadeIn(tween(750, easing = LinearEasing)) togetherWith fadeOut(tween(600, easing = LinearEasing))
                },
                label = "scene_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { scene ->
                CinematicSceneViewport(
                    scene = scene,
                    progress = if (scene.index == activeScene.index) sceneProgress else 1f
                )
            }
        }

        // Bottom Controls & Narration Subtitle Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF040914))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Voiceover Caption Ribbon
            Surface(
                color = QuantumNavyCard.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "\"${activeScene.voiceover}\"",
                    color = NeutralTextWhite.copy(alpha = 0.92f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            // 10-Segment Clickable Chapter Timeline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                scenes.forEachIndexed { idx, sc ->
                    val segFill = when {
                        idx < currentSceneIdx -> 1f
                        idx == currentSceneIdx -> sceneProgress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(sc.durationSec.toFloat())
                            .height(24.dp)
                            .clickable {
                                currentSceneIdx = idx
                                elapsedInSceneMs = 0L
                            }
                            .testTag("film_chapter_${idx + 1}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(QuantumNavySurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(segFill)
                                    .fillMaxHeight()
                                    .background(if (idx == currentSceneIdx) QuantumGold else ElectricCyan)
                            )
                        }
                    }
                }
            }

            // Transport Controls + Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${BrandFilmRepository.formatTime(elapsedTotalSec)} / ${BrandFilmRepository.formatTime(totalDurationSec)}",
                    color = NeutralTextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (currentSceneIdx > 0) {
                                currentSceneIdx -= 1
                                elapsedInSceneMs = 0L
                            } else {
                                elapsedInSceneMs = 0L
                            }
                        },
                        modifier = Modifier.testTag("film_prev_btn")
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous scene", tint = NeutralTextWhite)
                    }

                    FilledIconButton(
                        onClick = {
                            if (!isPlaying && currentSceneIdx == scenes.lastIndex && elapsedInSceneMs >= sceneDurationMs) {
                                currentSceneIdx = 0
                                elapsedInSceneMs = 0L
                                isPlaying = true
                            } else {
                                isPlaying = !isPlaying
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("film_play_pause_btn")
                    ) {
                        Icon(
                            imageVector = when {
                                !isPlaying && currentSceneIdx == scenes.lastIndex && elapsedInSceneMs >= sceneDurationMs -> Icons.Default.Replay
                                isPlaying -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = if (isPlaying) "Pause presentation" else "Play presentation"
                        )
                    }

                    IconButton(
                        onClick = {
                            if (currentSceneIdx < scenes.lastIndex) {
                                currentSceneIdx += 1
                                elapsedInSceneMs = 0L
                            }
                        },
                        modifier = Modifier.testTag("film_next_btn")
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next scene", tint = NeutralTextWhite)
                    }
                }

                Text(
                    text = "${currentSceneIdx + 1}/${scenes.size}",
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = when {
                    ttsUnavailable -> "Voice engine unavailable on this device — live captions active • ${BrandFilmRepository.COPYRIGHT_LINE}"
                    !voiceEnabled -> "Narration muted — tap volume icon above for voiceover • ${BrandFilmRepository.COPYRIGHT_LINE}"
                    else -> "Interactive animated storyboard with on-device voiceover narration • ${BrandFilmRepository.COPYRIGHT_LINE}"
                },
                color = if (ttsUnavailable) QuantumGold else NeutralTextMuted,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CinematicSceneViewport(
    scene: BrandFilmScene,
    progress: Float
) {
    val scale = scene.zoomStart + (scene.zoomEnd - scene.zoomStart) * progress
    val panBias = (progress - 0.5f) * scene.panXFraction

    Box(modifier = Modifier.fillMaxSize()) {
        // Ken Burns animated background keyframe
        Image(
            painter = painterResource(id = scene.imageRes),
            contentDescription = scene.headline,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = size.width * panBias
                }
        )

        // Cinematic Navy Vignette & Letterbox Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB8020712),
                            Color(0x55040C1E),
                            Color(0xD802060F)
                        )
                    )
                )
        )

        // Subtle Animated Signal Pulse Rings (Finale & Brand Reveal)
        if (scene.index == 2 || scene.isFinale) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.45f
                val r = maxR * (0.4f + progress * 0.6f)
                drawCircle(
                    color = ElectricCyan.copy(alpha = (1f - progress) * 0.35f),
                    radius = r,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = QuantumGold.copy(alpha = (1f - progress) * 0.25f),
                    radius = r * 0.72f,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // Foreground Typography & Kinetic Highlights
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (scene.isFinale || scene.index == 2) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(ElectricCyan, QuantumGold))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = Color.Black, modifier = Modifier.size(30.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = scene.subheadline,
                color = QuantumGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = scene.headline,
                color = NeutralTextWhite,
                fontSize = if (scene.isFinale) 24.sp else 21.sp,
                lineHeight = if (scene.isFinale) 29.sp else 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center
            )

            if (scene.highlights.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                val isFiveOs = scene.index == 8
                val visibleCount = ((progress * (scene.highlights.size + 1)).toInt() + 1)
                    .coerceIn(1, scene.highlights.size)

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scene.highlights.forEachIndexed { idx, item ->
                        AnimatedVisibility(visible = idx < visibleCount) {
                            Surface(
                                color = Color(0xCC061224),
                                border = BorderStroke(
                                    1.dp,
                                    if (isFiveOs) QuantumGold.copy(alpha = 0.7f) else ElectricCyan.copy(alpha = 0.55f)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(0.92f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        color = if (isFiveOs) QuantumGold else NeutralTextWhite,
                                        fontSize = if (isFiveOs) 11.sp else 10.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = if (isFiveOs) 0.5.sp else 0.sp
                                    )
                                    if (item.detail.isNotEmpty()) {
                                        Text(
                                            text = item.detail,
                                            color = ElectricCyan,
                                            fontSize = 9.sp,
                                            textAlign = TextAlign.End
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (scene.isFinale) {
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = QuantumGold.copy(alpha = 0.5f), modifier = Modifier.width(120.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = BrandFilmRepository.COPYRIGHT_LINE,
                    color = NeutralTextWhite.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FilmModeToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (selected) ElectricCyan.copy(alpha = 0.18f) else QuantumNavyCard.copy(alpha = 0.7f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) ElectricCyan else QuantumNavyBorder
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                color = if (selected) ElectricCyan else NeutralTextMuted,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}
