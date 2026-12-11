package com.zionhuang.music.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zionhuang.innertube.YouTube
import com.zionhuang.innertube.models.SongItem
import com.zionhuang.music.LocalPlayerConnection
import com.zionhuang.music.R
import com.zionhuang.music.ui.component.Mauri3DButton
import com.zionhuang.music.ui.component.Mauri3DCard
import com.zionhuang.music.ui.component.mauriBackgroundBrush
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

@Composable
fun VideosScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val musicConnection = LocalPlayerConnection.current
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<SongItem>>(emptyList()) }
    var selected by remember { mutableStateOf<SongItem?>(null) }
    var searched by remember { mutableStateOf(false) }

    fun search() {
        val q = query.trim()
        if (q.isEmpty() || loading) return
        loading = true
        error = null
        searched = true
        scope.launch {
            withContext(Dispatchers.IO) {
                YouTube.search(q, YouTube.SearchFilter.FILTER_VIDEO)
            }.onSuccess { result ->
                results = result.items.filterIsInstance<SongItem>()
                if (results.isEmpty()) error = "Sin resultados de vídeo para «$q»."
            }.onFailure {
                error = "No se pudo buscar vídeos: ${it.message ?: it.javaClass.simpleName}"
            }
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(mauriBackgroundBrush())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(76.dp))
        Text(
            "Vídeos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            "Busca y reproduce vídeos dentro de MauriMusic",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFBFE9FF)
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Buscar vídeos…", color = Color(0xFF9FC7E8)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF19D3FF),
                    unfocusedBorderColor = Color(0xFF2A5FA8),
                    focusedContainerColor = Color(0xFF0A2350),
                    unfocusedContainerColor = Color(0xFF071A3D),
                    cursorColor = Color(0xFFFFC44D)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.size(10.dp))
            Mauri3DButton(text = "Buscar", enabled = !loading) { search() }
        }
        Spacer(Modifier.height(14.dp))

        selected?.let { video ->
            VideoPlayerBox(
                video = video,
                onClose = { selected = null },
                onPlayStarted = { musicConnection?.player?.pause() }
            )
            Spacer(Modifier.height(14.dp))
        }

        when {
            loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF19D3FF))
            }
            error != null -> Mauri3DCard(Modifier.fillMaxWidth()) {
                Column {
                    Text(error!!, color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    Mauri3DButton(text = "Reintentar") { search() }
                }
            }
            !searched -> Mauri3DCard(Modifier.fillMaxWidth()) {
                Text(
                    "Escribe un artista o una canción y pulsa Buscar. Ejemplo: tego",
                    color = Color(0xFFD9EFFF)
                )
            }
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(bottom = 150.dp)
            ) {
                items(results, key = { it.id }) { video ->
                    Mauri3DCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { selected = video }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                AsyncImage(
                                    model = video.thumbnail,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 128.dp, height = 72.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF020A1C))
                                )
                                Icon(
                                    painter = painterResource(R.drawable.play),
                                    contentDescription = "Reproducir vídeo",
                                    tint = Color(0xFFFFC44D),
                                    modifier = Modifier.align(Alignment.Center).size(36.dp)
                                )
                            }
                            Spacer(Modifier.size(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    video.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    video.artists.joinToString { it.name },
                                    color = Color(0xFFBFE9FF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                video.duration?.let {
                                    Text(
                                        formatTime(it * 1000L),
                                        color = Color(0xFFFFC44D),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoPlayerBox(
    video: SongItem,
    onClose: () -> Unit,
    onPlayStarted: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var error by remember(video.id) { mutableStateOf<String?>(null) }
    var loading by remember(video.id) { mutableStateOf(true) }
    var playing by remember(video.id) { mutableStateOf(false) }
    var position by remember(video.id) { mutableLongStateOf(0L) }
    var duration by remember(video.id) { mutableLongStateOf(0L) }
    var fullscreen by remember { mutableStateOf(false) }

    val player = remember(video.id) { ExoPlayer.Builder(context).build() }

    DisposableEffect(video.id) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onPlayerError(e: PlaybackException) {
                error = "No se pudo reproducir el vídeo: ${e.message ?: e.errorCodeName}"
                loading = false
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    loading = false
                    duration = player.duration.coerceAtLeast(0L)
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(video.id) {
        loading = true
        error = null
        withContext(Dispatchers.IO) { YouTube.videoPlayer(video.id) }
            .onSuccess { response ->
                val data = response.streamingData
                val muxed = data?.formats.orEmpty()
                    .filter { !it.url.isNullOrBlank() }
                    .sortedBy { it.height ?: 0 }
                    .lastOrNull { (it.height ?: 0) <= 720 }
                    ?: data?.formats.orEmpty().firstOrNull { !it.url.isNullOrBlank() }
                val factory = DefaultHttpDataSource.Factory()
                    .setUserAgent("Mozilla/5.0")
                when {
                    muxed?.url != null -> {
                        player.setMediaItem(MediaItem.fromUri(muxed.url!!))
                    }
                    data != null -> {
                        val videoFormat = data.adaptiveFormats
                            .filter { !it.isAudio && !it.url.isNullOrBlank() }
                            .sortedBy { it.height ?: 0 }
                            .lastOrNull { (it.height ?: 0) <= 720 }
                            ?: data.adaptiveFormats.firstOrNull { !it.isAudio && !it.url.isNullOrBlank() }
                        val audioFormat = data.adaptiveFormats
                            .filter { it.isAudio && !it.url.isNullOrBlank() }
                            .maxByOrNull { it.bitrate }
                        if (videoFormat?.url != null && audioFormat?.url != null) {
                            val videoSource = ProgressiveMediaSource.Factory(factory)
                                .createMediaSource(MediaItem.fromUri(videoFormat.url!!))
                            val audioSource = ProgressiveMediaSource.Factory(factory)
                                .createMediaSource(MediaItem.fromUri(audioFormat.url!!))
                            player.setMediaSource(MergingMediaSource(videoSource, audioSource))
                        } else {
                            error = "Este vídeo no dio una fuente reproducible."
                            loading = false
                            return@onSuccess
                        }
                    }
                    else -> {
                        error = response.playabilityStatus.reason
                            ?: "Este vídeo no se puede reproducir."
                        loading = false
                        return@onSuccess
                    }
                }
                onPlayStarted()
                player.prepare()
                player.playWhenReady = true
            }
            .onFailure {
                error = "No se pudo cargar el vídeo: ${it.message ?: it.javaClass.simpleName}"
                loading = false
            }
    }

    LaunchedEffect(video.id) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L)
            if (player.duration > 0) duration = player.duration
            delay(500)
        }
    }

    val containerModifier = if (fullscreen) {
        Modifier.fillMaxSize().background(Color.Black)
    } else {
        Modifier.fillMaxWidth()
    }
    Mauri3DCard(modifier = containerModifier) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fullscreen) Modifier.weight(1f) else Modifier.aspectRatio(16f / 9f))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        SurfaceView(ctx).also { player.setVideoSurfaceView(it) }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                if (loading) CircularProgressIndicator(color = Color(0xFF19D3FF))
                error?.let {
                    Text(it, color = Color.White, modifier = Modifier.padding(16.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                video.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (player.isPlaying) player.pause() else {
                        onPlayStarted()
                        player.play()
                    }
                }) {
                    Icon(
                        painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                        contentDescription = if (playing) "Pausar" else "Reproducir",
                        tint = Color(0xFFFFC44D)
                    )
                }
                Text(formatTime(position), color = Color(0xFFBFE9FF))
                Slider(
                    value = if (duration > 0) position.toFloat() / duration else 0f,
                    onValueChange = { fraction ->
                        if (duration > 0) player.seekTo((fraction * duration).toLong())
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFFC44D),
                        activeTrackColor = Color(0xFF19D3FF),
                        inactiveTrackColor = Color(0xFF2A5FA8)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(formatTime(duration), color = Color(0xFFBFE9FF))
                IconButton(onClick = {
                    fullscreen = !fullscreen
                    activity?.requestedOrientation = if (fullscreen) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }) {
                    Icon(
                        painter = painterResource(R.drawable.slow_motion_video),
                        contentDescription = "Pantalla completa",
                        tint = Color(0xFF19D3FF)
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(R.drawable.close),
                        contentDescription = "Cerrar vídeo",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
