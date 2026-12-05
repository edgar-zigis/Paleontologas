package com.zigis.paleontologas.features.library.stories.geologicalperiod

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.zigis.paleontologas.features.library.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun GeologicalPeriodVideoPreview(
    videoUri: Uri?,
    artworkResourceId: Int,
    title: String,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var thumbnail by remember(videoUri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(videoUri) {
        thumbnail = videoUri?.let { localVideoUri ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, localVideoUri)
                        retriever.getFrameAtTime(100_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    } finally {
                        retriever.release()
                    }
                }.getOrNull()
            }
        }
    }
    val tapText = androidx.compose.ui.res.stringResource(R.string.video_preview_tap_to_play)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black)
            .clickable(role = Role.Button, onClick = onPlay)
            .semantics {
                role = Role.Button
                contentDescription = "$tapText: $title"
            }
    ) {
        thumbnail?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } ?: Image(
            painter = painterResource(artworkResourceId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)), startY = 100f))
        )
        PlayCircle(Modifier.align(Alignment.Center).size(82.dp))
        Text(
            text = tapText,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        )
    }
}

@Composable
private fun PlayCircle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0x70000000))
            .semantics { contentDescription = "Play" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(30.dp)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * .25f, size.height * .12f)
                lineTo(size.width * .88f, size.height * .5f)
                lineTo(size.width * .25f, size.height * .88f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun GeologicalPeriodVideoPlayer(
    videoUri: Uri,
    title: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val context = LocalContext.current
        val player = remember(videoUri) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(videoUri))
                prepare()
                playWhenReady = true
            }
        }
        var isPlaying by remember { mutableStateOf(true) }
        var isMuted by remember { mutableStateOf(false) }
        var position by remember { mutableLongStateOf(0L) }
        var duration by remember { mutableLongStateOf(0L) }
        var sliderPosition by remember { mutableFloatStateOf(0f) }
        var isSeeking by remember { mutableStateOf(false) }

        DisposableEffect(player) {
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(value: Boolean) { isPlaying = value }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) isPlaying = false
                }
            }
            player.addListener(listener)
            onDispose {
                player.removeListener(listener)
                player.release()
            }
        }
        LaunchedEffect(player, isSeeking) {
            while (true) {
                position = player.currentPosition.coerceAtLeast(0)
                duration = player.duration.coerceAtLeast(0)
                if (!isSeeking) sliderPosition = position.toFloat()
                delay(250)
            }
        }
        BackHandler(onBack = onDismiss)

        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(onDismiss) {
                    val dismissThreshold = 100.dp.toPx()
                    var downwardDrag = 0f
                    var dismissed = false

                    detectVerticalDragGestures(
                        onDragStart = {
                            downwardDrag = 0f
                            dismissed = false
                        },
                        onVerticalDrag = { change, dragAmount ->
                            downwardDrag = (downwardDrag + dragAmount).coerceAtLeast(0f)
                            if (!dismissed && downwardDrag > dismissThreshold) {
                                dismissed = true
                                change.consume()
                                onDismiss()
                            }
                        },
                    )
                },
        ) {
            AndroidView(
                factory = { viewContext ->
                    PlayerView(viewContext).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                        this.player = player
                    }
                },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xB3000000), Color.Transparent, Color(0xC0000000))))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (isPlaying) "Pause video" else "Play video"
                    ) {
                        if (isPlaying) player.pause() else {
                            if (player.playbackState == Player.STATE_ENDED || (duration > 0 && position >= duration - 250)) player.seekTo(0)
                            player.play()
                        }
                    }
            )

            if (!isPlaying) {
                PlayCircle(Modifier.align(Alignment.Center).size(108.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 24.dp, vertical = 60.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerCircleButton("×", "Close video", onDismiss)
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(context.getString(R.string.video_preview), color = Color.White.copy(alpha = .75f), fontSize = 14.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    PlayerCircleButton(if (isMuted) "🔇" else "🔊", if (isMuted) "Unmute video" else "Mute video") {
                        isMuted = !isMuted
                        player.volume = if (isMuted) 0f else 1f
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Slider(
                        value = sliderPosition.coerceIn(0f, duration.coerceAtLeast(1).toFloat()),
                        onValueChange = { isSeeking = true; sliderPosition = it },
                        onValueChangeFinished = {
                            player.seekTo(sliderPosition.toLong())
                            position = sliderPosition.toLong()
                            isSeeking = false
                        },
                        valueRange = 0f..duration.coerceAtLeast(1).toFloat()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatVideoTime(position), color = Color.White.copy(alpha = .8f))
                        Text("-${formatVideoTime((duration - position).coerceAtLeast(0))}", color = Color.White.copy(alpha = .8f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerCircleButton(text: String, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(Color(0x7A000000))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 28.sp)
    }
}

private fun formatVideoTime(milliseconds: Long): String {
    val seconds = (milliseconds / 1000).coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
