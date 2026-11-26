package com.k2.localstream.ui

sealed class PermissionState {
    object Granted: PermissionState()
    object Checking: PermissionState()
    data class Missing(val missing: List<String>): PermissionState()
}
