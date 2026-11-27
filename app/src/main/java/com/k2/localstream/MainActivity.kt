package com.k2.localstream

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.k2.localstream.ui.NavHost
import com.k2.localstream.ui.PermissionState
import com.k2.localstream.ui.theme.LocalStreamTheme
import com.k2.localstream.utils.readAssetAsString
import com.k2.localstream.utils.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import mediamtx.Mediamtx

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: StreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            this@MainActivity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.permissionState.collect { state ->
                    if (state is PermissionState.Granted) {
                        viewModel.streamWrapper.prepare(this@MainActivity).also { prepped ->
                            if (!prepped) {
                                toast("Could not prep")
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            this@MainActivity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.streamPreferences.collect { streamPrefs ->
                    if (streamPrefs.internalServer) {
                        val config = readAssetAsString("mediamtx.json")
                        Mediamtx.startServer("", config)
                    }
                }
            }
        }

        enableEdgeToEdge()
        setContent {
            LocalStreamTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(viewModel = viewModel)
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            viewModel.streamWrapper.stop()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isChangingConfigurations) {
            viewModel.streamWrapper.stop(release = true)
        }
        viewModel.streamWrapper.stop(release = true)
        runCatching {
            if (viewModel.streamPreferences.value.internalServer) {
                Mediamtx.stopServer()
            }
        }
    }

}

val LocalNavController = compositionLocalOf<NavController?> { null }
