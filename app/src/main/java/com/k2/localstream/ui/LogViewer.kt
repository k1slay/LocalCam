package com.k2.localstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.k2.localstream.utils.Log
import com.k2.localstream.utils.LogLevel

@Composable
fun LogViewer(logs: SnapshotStateList<Log>) {
    val logsVisible = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05F))
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable {
                logsVisible.value = logsVisible.value.not()
            },
    ) {

        if (logsVisible.value.not()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = Icons.Default.FileOpen,
                    contentDescription = "Logs",
                    modifier = Modifier.size(14.dp),
                )
                Icon(
                    imageVector = if (logsVisible.value) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "View logs",
                    modifier = Modifier
                        .size(20.dp),
                )
            }
        }

        val scrollState = rememberLazyListState()
        if (logsVisible.value) {

            LaunchedEffect(logs.lastOrNull()?.key) {
                if (logs.isNotEmpty()) {
                    scrollState.animateScrollToItem(logs.lastIndex)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                state = scrollState
            ) {
                items(items = logs, key = { item -> item.key }) { log ->
                    Text(
                        text = log.message,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        color = when (log.level) {
                            LogLevel.Error -> Color.Red
                            LogLevel.Info -> MaterialTheme.colorScheme.onBackground
                            LogLevel.Success -> Color.Green
                        }
                    )
                }
            }
        }
    }
}