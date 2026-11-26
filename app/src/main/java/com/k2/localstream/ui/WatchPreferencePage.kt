package com.k2.localstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import kotlinx.coroutines.launch

@Composable
fun WatchPreferencePage(viewModel: StreamViewModel) {

    val navController = LocalNavController.current
    val prefs = viewModel.preferences.collectAsState()

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
            .keepScreenOn()
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = Icons.AutoMirrored.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(32.dp)
                    .clickable {
                        navController?.popBackStack()
                    },
            )
        }

        Spacer(modifier = Modifier.size(24.dp))

        // Host (server)
        PrefText("RTSP Host (server)")
        PrefEditor(prefs.value.host, label = "Host") { newHost ->
            viewModel.viewModelScope.launch {
                viewModel.streamPrefStore.setWatchHost(newHost)
            }
        }
        // Port (server)
        PrefText("RTSP watch port")
        PrefEditor(prefs.value.port, label = "Port") { newPort ->
            viewModel.viewModelScope.launch {
                viewModel.streamPrefStore.setWatchPort(newPort)
            }
        }
        // Name
        PrefText("RTSP watch Name")
        PrefEditor(prefs.value.name, label = "Name") { newName ->
            viewModel.viewModelScope.launch {
                viewModel.streamPrefStore.setWatchName(newName)
            }
        }
    }

}
