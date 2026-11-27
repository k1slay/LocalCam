package com.k2.localstream.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.k2.localstream.LocalNavController
import com.k2.localstream.StreamViewModel
import kotlinx.coroutines.launch

@Composable
fun PreferencePage(viewModel: StreamViewModel) {

    val navController = LocalNavController.current
    val prefs = viewModel.streamPreferences.collectAsState()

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
                viewModel.prefStore.setStreamHost(newHost)
            }
        }
        // Port (server)
        PrefText("RTSP server port")
        PrefEditor(prefs.value.port, label = "Port") { newPort ->
            viewModel.viewModelScope.launch {
                viewModel.prefStore.setStreamPort(newPort)
            }
        }
        // Name
        PrefText("RTSP Stream Name")
        PrefEditor(prefs.value.name, label = "Name") { newName ->
            viewModel.viewModelScope.launch {
                viewModel.prefStore.setStreamName(newName)
            }
        }

        // Name
        PrefText("Internal server")
        val checked = prefs.value.internalServer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.035F),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2F)
                )
                .padding(vertical = 6.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            Text(
                "Run stream server on this device",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .fillMaxWidth(0.8F)
            )
            Switch(
                checked = checked,
                onCheckedChange = { newCheck ->
                    viewModel.viewModelScope.launch {
                        viewModel.prefStore.internalServer(newCheck)
                    }
                }
            )
        }
    }

}

@Composable
fun PrefText(text: String) {
    Text(
        text,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
    )
}

@Composable
fun PrefEditor(
    text: String,
    label: String = "Preference",
    placeholder: String = "Enter value...",
    helperText: String? = null,
    onChange: (text: String) -> Unit
) {
    var draftText by remember(text) { mutableStateOf(text) }
    var isFocused by remember { mutableStateOf(false) }
    var hadKeyboardOpen by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    LaunchedEffect(isKeyboardOpen, isFocused) {
        if (isFocused && isKeyboardOpen) {
            hadKeyboardOpen = true
        } else if (!isKeyboardOpen && hadKeyboardOpen) {
            hadKeyboardOpen = false
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = draftText,
            onValueChange = { draftText = it },
            textStyle = LocalTextStyle.current.copy(
                fontFamily = FontFamily.Monospace
            ),
            label = { Text(label) },
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = isFocused && draftText.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(onClick = { draftText = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            supportingText = helperText?.let {
                {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (isFocused && !focusState.isFocused) {
                        hadKeyboardOpen = false
                        if (draftText != text) {
                            onChange(draftText)
                        }
                    }
                    isFocused = focusState.isFocused
                }
        )
    }
}
