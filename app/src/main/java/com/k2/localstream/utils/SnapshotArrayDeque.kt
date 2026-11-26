package com.k2.localstream.utils

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

class SnapshotArrayDeque<T>(
    initialCapacity: Int = 100,
    private val deque: ArrayDeque<T> = ArrayDeque(initialCapacity),
) : AbstractMutableList<T>() {

    var version by mutableIntStateOf(0)

    override val size: Int
        get() {
            version // Registers read with Compose
            return deque.size
        }

    override fun get(index: Int): T {
        version
        return deque[index]
    }

    override fun set(index: Int, element: T): T {
        val old = deque.set(index, element)
        version++
        return old
    }

    override fun add(index: Int, element: T) {
        deque.add(index, element)
        version++ // Triggers recomposition
    }

    override fun removeAt(index: Int): T {
        val removed = deque.removeAt(index)
        version++ // Triggers recomposition
        return removed
    }

    // Standard ArrayDeque methods
    fun addFirst(element: T) {
        deque.addFirst(element)
        version++
    }

    fun addLast(element: T) {
        deque.addLast(element)
        version++
    }

    fun removeFirstOrNull(): T? {
        val removed = deque.removeFirstOrNull()
        if (removed != null) version++
        return removed
    }

    fun removeLastOrNull(): T? {
        val removed = deque.removeLastOrNull()
        if (removed != null) version++
        return removed
    }
}
