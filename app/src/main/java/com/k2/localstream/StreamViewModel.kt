package com.k2.localstream

import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k2.localstream.ui.PermissionState
import com.k2.localstream.utils.Logger
import com.k2.localstream.utils.PERMISSIONS
import com.k2.localstream.utils.StreamPref
import com.k2.localstream.utils.StreamPrefStore
import com.k2.localstream.utils.StreamWrapper
import com.k2.localstream.utils.WatchPref
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class StreamViewModel @Inject constructor(
    val streamWrapper: StreamWrapper,
    val streamPrefStore: StreamPrefStore,
    val logger: Logger,
) : ViewModel() {

    val permissionState: StateFlow<PermissionState>
        field = MutableStateFlow<PermissionState>(PermissionState.Checking)

    val preferences: StateFlow<StreamPref> = streamPrefStore.streamPrefs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = StreamPref.DEFAULT,
    )

    val watchPreferences: StateFlow<WatchPref> = streamPrefStore.watchPrefs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = WatchPref.DEFAULT,
    )

    fun checkPermissions(context: Context) {
        val missing = PERMISSIONS.filter { permission ->
            ContextCompat.checkSelfPermission(context, permission) != PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            permissionState.update { PermissionState.Granted }
        } else {
            permissionState.update { PermissionState.Missing(missing) }
        }
    }

}
