package com.k2.localstream.ui

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.ui.PlayerView
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import com.k2.localstream.utils.NavGraph

@Composable
fun StreamViewer(viewModel: StreamViewModel) {
    val pref by viewModel.watchPreferences.collectAsState()
    VideoView(pref.toUrl)
}

@Composable
fun VideoView(url: String) {
    val navController = LocalNavController.current
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .keepScreenOn()
                .fillMaxWidth()
                .fillMaxHeight(),
            factory = { context ->
                val exoPlayer = createLowLatencyPlayer(context, url)
                PlayerView(context).apply {
                    this.player = exoPlayer
                }
            }
        )
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Stream",
            modifier = Modifier.size(80.dp).padding(24.dp).align(Alignment.TopEnd).clickable {
                navController?.navigate(NavGraph.WatchPrefs)
            },
        )
    }

}

@androidx.annotation.OptIn(UnstableApi::class)
fun createLowLatencyPlayer(
    context: Context,
    rtspUrl: String
): ExoPlayer {

    val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            1000,  // Minimum buffer
            3000,  // Maximum buffer
            500,   // Buffer before starting
            1000   // Buffer after rebuffering
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    val mediaSource = RtspMediaSource.Factory()
        .setForceUseRtpTcp(true)
        .createMediaSource(MediaItem.fromUri(rtspUrl))

    return ExoPlayer.Builder(context)
        .setLoadControl(loadControl)
        .build()
        .apply {
            // Diagnostic test: disable audio completely.
            trackSelectionParameters = trackSelectionParameters
                .buildUpon()
                //.setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()

            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Log.e(
                        "RTSP_PLAYER",
                        "Playback error: ${error.errorCodeName}",
                        error
                    )
                }

                override fun onPlaybackStateChanged(state: Int) {
                    Log.d(
                        "RTSP_PLAYER",
                        "Playback state: ${state}"
                    )
                }
            })

            setMediaSource(mediaSource)
            playWhenReady = true
            prepare()
        }
}