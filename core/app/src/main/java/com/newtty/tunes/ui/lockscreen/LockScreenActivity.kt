package com.newtty.tunes.ui.lockscreen

import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil3.compose.AsyncImage
import com.google.common.util.concurrent.ListenableFuture
import com.newtty.tunes.R
import com.newtty.tunes.playback.PlaybackService
import kotlinx.coroutines.delay

class LockScreenActivity : ComponentActivity() {
    private var future: ListenableFuture<MediaController>? = null
    private var controller by mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
        setContent { Screen() }
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        val pending = MediaController.Builder(this, token).buildAsync()
        future = pending
        pending.addListener(
            { if (!pending.isCancelled) controller = runCatching { pending.get() }.getOrNull() },
            ContextCompat.getMainExecutor(this),
        )
    }

    override fun onStop() {
        controller = null
        future?.let { MediaController.releaseFuture(it) }
        future = null
        super.onStop()
    }

    @Composable
    private fun Screen() {
        var tick by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) { while (true) { delay(500); tick++ } }
        // Reading the tick redraws the clock and the player state.
        val player = tick.let { controller }
        val track = player?.mediaMetadata
        val cream = Color(0xFFF4EDE4)
        val time = tick.let { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()) }
        Column(
            Modifier.fillMaxSize().background(Color(0xFF002023))
                .pointerInput(Unit) {
                    var travelled = 0f
                    detectVerticalDragGestures(
                        onDragStart = { travelled = 0f },
                        onDragEnd = { if (travelled < -200f) finish() },
                    ) { _, amount -> travelled += amount }
                }
                .systemBarsPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(time, color = cream, fontSize = 64.sp, fontWeight = FontWeight.Light)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val art = Modifier.fillMaxWidth(0.82f).aspectRatio(1f).clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF264653))
                if (track?.artworkUri != null) {
                    AsyncImage(track.artworkUri, null, art, contentScale = ContentScale.Crop)
                } else {
                    androidx.compose.foundation.Image(painterResource(R.drawable.newtty_logo), null, art)
                }
                Text(
                    track?.title?.toString() ?: "Newtty Tunes",
                    color = cream, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 22.dp),
                )
                Text(
                    track?.artist?.toString() ?: "Every Music Has A Story",
                    color = cream.copy(alpha = 0.7f), maxLines = 1, textAlign = TextAlign.Center,
                )
                Row(
                    Modifier.padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Control(Icons.Rounded.SkipPrevious, "Previous", 56.dp, Color(0xFF264653)) { player?.seekToPrevious() }
                    val playing = tick.let { player?.isPlaying == true }
                    Control(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play or pause", 76.dp, Color(0xFFE76F51)) {
                        if (playing) player?.pause() else player?.play()
                    }
                    Control(Icons.Rounded.SkipNext, "Next", 56.dp, Color(0xFF264653)) { player?.seekToNextMediaItem() }
                }
            }
            Text("Swipe up to close", color = cream.copy(alpha = 0.6f), modifier = Modifier.clickable { finish() }.padding(12.dp))
        }
    }

    @Composable
    private fun Control(icon: ImageVector, label: String, size: Dp, color: Color, onClick: () -> Unit) {
        Box(Modifier.size(size).clip(CircleShape).background(color).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = Color.White, modifier = Modifier.size(size / 2))
        }
    }
}
