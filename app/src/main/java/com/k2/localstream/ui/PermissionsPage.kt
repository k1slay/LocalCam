package com.k2.localstream.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.k2.localstream.utils.toReadablePermission

@Composable
fun PermissionsPage(permissionState: PermissionState, onPermissionCheck: () -> Unit) {

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onPermissionCheck()
    }

    when (permissionState) {
        PermissionState.Checking -> CircularProgressIndicator()
        PermissionState.Granted -> {
            Text(
                text = "Permissions granted",
            )
        }
        is PermissionState.Missing -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {

                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = "Home",
                    tint = Color.Yellow,
                    modifier = Modifier.size(54.dp),
                )
                Spacer(Modifier.size(24.dp))
                val missingPermissions = permissionState.missing
                val perms = missingPermissions.joinToString("\n") { it.toReadablePermission() }
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 24.sp
                            )
                        ) {
                            append("Missing Permissions\n")
                        }
                        append("\n")
                        append(perms)
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier,
                )

                Spacer(Modifier.size(32.dp))

                Button(
                    onClick = {
                        permissionLauncher.launch(missingPermissions.toTypedArray())
                    },
                ) {
                    Text(
                        text = "Grant missing permissions",
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
