package com.k2.localstream.ui

import android.Manifest
import android.os.Build
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import com.k2.localstream.utils.NavGraph
import com.k2.localstream.utils.webRtcWatchUrl

@Composable
fun StreamViewer(viewModel: StreamViewModel) {
    val context = LocalContext.current
    val navController = LocalNavController.current
    viewModel.checkPermissions(context)
    val pref by viewModel.watchPreferences.collectAsState()
    val url = "${webRtcWatchUrl(pref)}?muted=false&autoplay=true&controls=true"
    val permissionState by viewModel.permissionState.collectAsState()
    var haveLocalNwPermission = true
    if (permissionState is PermissionState.Missing) {
        if ((permissionState as PermissionState.Missing).missing.contains(Manifest.permission.ACCESS_LOCAL_NETWORK)) {
            haveLocalNwPermission = false
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        if (!haveLocalNwPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            PermissionsPage(PermissionState.Missing(listOf(Manifest.permission.ACCESS_LOCAL_NETWORK))) {
                viewModel.checkPermissions(context)
            }
        } else {
            WebViewScreen(url)
        }
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            modifier = Modifier
                .size(80.dp)
                .padding(24.dp)
                .align(Alignment.TopEnd)
                .clickable {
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
                webViewClient = WebViewClient()
                settings.apply {
                    javaScriptEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                }

                loadUrl(url)
            }
        },
        onRelease = { webView ->
            webView.apply {
                stopLoading()
                // Unloads the WebRTC page so audio/video streams stop immediately
                loadUrl("about:blank")
                clearHistory()
                removeAllViews()
                destroy()
            }
        }
    )
}
