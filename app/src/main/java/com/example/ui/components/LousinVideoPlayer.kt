package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.annotation.RawRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun LousinVideoPlayer(
    @RawRes videoRes: Int,
    autoPlay: Boolean = true,
    label: String = "فيديو حصري",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember(videoRes) { mutableStateOf(autoPlay) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    val videoUri = remember(videoRes, context.packageName) {
        Uri.parse("android.resource://${context.packageName}/$videoRes")
    }

    DisposableEffect(videoRes) {
        onDispose {
            videoViewRef?.stopPlayback()
        }
    }

    Box(
        modifier = modifier
            .background(Color(0xFF14100D))
            .clickable {
                videoViewRef?.let { vv ->
                    if (vv.isPlaying) {
                        vv.pause()
                        isPlaying = false
                    } else {
                        vv.start()
                        isPlaying = true
                    }
                }
            }
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(videoUri)
                    setOnPreparedListener { mp ->
                        mp.isLooping = true
                        mp.setVolume(0f, 0f)
                        if (autoPlay) {
                            start()
                            isPlaying = true
                        }
                    }
                    videoViewRef = this
                }
            },
            update = { vv ->
                if (vv.tag != videoRes) {
                    vv.tag = videoRes
                    vv.setVideoURI(videoUri)
                    vv.setOnPreparedListener { mp ->
                        mp.isLooping = true
                        mp.setVolume(0f, 0f)
                        if (autoPlay) {
                            vv.start()
                            isPlaying = true
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Video Badge
        Surface(
            color = Color.Black.copy(alpha = 0.62f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(
                    text = label,
                    color = Color(0xFFF5E6C8),
                    fontSize = 11.sp
                )
            }
        }

        // Play / Pause Floating Button
        Surface(
            color = Color.Black.copy(alpha = 0.55f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل الفيديو",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
