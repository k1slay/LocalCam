package com.k2.localstream.ui

import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import com.k2.localstream.utils.NavGraph
import com.k2.localstream.utils.webRtcWatchUrl


@Composable
fun StreamViewer(viewModel: StreamViewModel) {
    val navController = LocalNavController.current
    val pref by viewModel.watchPreferences.collectAsState()
    val url = "${webRtcWatchUrl(pref)}?muted=false&autoplay=true&controls=true"
    Box(modifier = Modifier.fillMaxSize()) {
        WebViewScreen(url)
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Stream",
            modifier = Modifier.size(80.dp).padding(24.dp).align(Alignment.TopEnd).clickable {
                navController?.navigate(NavGraph.WatchPrefs)
            },
        )
    }
}

@Composable
fun WebViewScreen(url: String) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                settings.apply {
                    javaScriptEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                }

                loadUrl(url)
            }
        },
    )
}
