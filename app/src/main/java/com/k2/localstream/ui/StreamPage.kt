package com.k2.localstream.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import com.k2.localstream.utils.NavGraph
import com.k2.localstream.utils.rtspWatchUrl
import com.k2.localstream.utils.webRtcWatchUrl

@Composable
fun StreamPage(
    modifier: Modifier = Modifier,
    viewModel: StreamViewModel,
) {

    val streaming by viewModel.streamWrapper.isStreaming.collectAsState()
    val navController = LocalNavController.current
    val context = LocalContext.current
    val prefs by viewModel.streamPreferences.collectAsState()

    val url = prefs.toUrl

    val wasStreaming = rememberSaveable() {
        mutableStateOf(false)
    }

    if (wasStreaming.value && !streaming) {
        viewModel.streamWrapper.start(url)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 12.dp, horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PreviewCam(viewModel.streamWrapper.streamer)
        Spacer(Modifier.size(24.dp))
        SelectionContainer {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Watch at ", modifier = Modifier)
                val watchUrl = if (prefs.internalServer) {
                    rtspWatchUrl(context, prefs)
                } else {
                    webRtcWatchUrl(prefs)
                }
                Text(watchUrl, modifier = Modifier)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            Icon(
                imageVector = Icons.Default.FlipCameraAndroid,
                contentDescription = "Flip camera",
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        viewModel.streamWrapper.flipCamera()
                    },
            )
            Icon(
                imageVector = if (streaming) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = "Home",
                modifier = Modifier
                    .size(60.dp)
                    .clickable {
                        if (streaming.not()) {
                            viewModel.streamWrapper.start(url)
                            wasStreaming.value = true
                        } else {
                            viewModel.streamWrapper.stop()
                            wasStreaming.value = false
                        }
                    },
            )
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        navController?.navigate(NavGraph.Prefs)
                    },
            )
        }

        LogViewer(viewModel.logger.data)

    }

}

