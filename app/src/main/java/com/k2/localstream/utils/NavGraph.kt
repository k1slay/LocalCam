package com.k2.localstream.utils

import kotlinx.serialization.Serializable

sealed class NavGraph {
    @Serializable
    object Home: NavGraph()
    @Serializable
    object Stream: NavGraph()
    @Serializable
    object Watch: NavGraph()
    @Serializable

    object Prefs: NavGraph()
    @Serializable

    object WatchPrefs: NavGraph()
}
