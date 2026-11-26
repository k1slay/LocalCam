package com.k2.localstream.utils

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import javax.inject.Inject
import javax.inject.Singleton

data class Log(
    val message: String,
    val level: LogLevel,
    val key: Long = System.currentTimeMillis(),
)

sealed class LogLevel {
    object Error : LogLevel()
    object Info : LogLevel()
    object Success : LogLevel()
}

interface Logger {
    val maxSize: Int
    fun append(log: Log)
    val data: SnapshotStateList<Log>
}

@Singleton
class InMemoryLogger @Inject constructor() : Logger {

    override val maxSize: Int
        get() = MAX_SIZE

    override fun append(log: Log) {
        data.add(log)
        if (data.size > maxSize) {
            data.removeFirstOrNull()
        }
    }

    private val list = mutableStateListOf<Log>()

    override val data: SnapshotStateList<Log>
        get() = list

    companion object {
        private const val MAX_SIZE = 200
    }

}
