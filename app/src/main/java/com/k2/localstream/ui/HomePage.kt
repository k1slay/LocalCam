package com.k2.localstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import com.k2.localstream.utils.NavGraph

@Composable
fun NavHost(viewModel: StreamViewModel = viewModel()) {
    val navController = rememberNavController()
    CompositionLocalProvider(LocalNavController provides navController) {
        NavHost(
            navController = navController,
            startDestination = NavGraph.Home,
        ) {
            composable<NavGraph.Home> { ViewOrStream(viewModel = viewModel) }
            composable<NavGraph.Stream> { StreamOptions(viewModel = viewModel) }
            composable<NavGraph.Watch> { StreamViewer(viewModel = viewModel) }
            composable<NavGraph.Prefs> { PreferencePage(viewModel = viewModel) }
            composable<NavGraph.WatchPrefs> { WatchPreferencePage(viewModel = viewModel) }
        }
    }
}


@Composable
fun StreamOptions(
    modifier: Modifier = Modifier.background(MaterialTheme.colorScheme.background),
    viewModel: StreamViewModel = viewModel(),
) {

    val permissionState by viewModel.permissionState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.checkPermissions(context)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (permissionState) {
            PermissionState.Granted -> StreamPage(viewModel = viewModel)
            else -> {
                PermissionsPage(permissionState) {
                    viewModel.checkPermissions(context)
                }
            }
        }
    }

}
