package com.hordeslop.wildcards.core.internal.eval

import kotlin.random.Random

internal class BatchSamplerState(
    private val random: Random
) {
    var streamOutputIndex: Long = 0L
        private set

    private val deckPools = mutableMapOf<String, ArrayDeque<Int>>()

    fun nextSequentialIndex(nodeKey: String, itemCount: Int): Int {
        if (itemCount <= 0) return 0
        return (streamOutputIndex % itemCount.toLong()).toInt()
    }

    fun nextDeckIndex(nodeKey: String, itemCount: Int): Int {
        if (itemCount <= 0) return 0
        val queue = deckPools.getOrPut(nodeKey) { ArrayDeque() }
        if (queue.isEmpty()) {
            val shuffled = (0 until itemCount).shuffled(random)
            queue.addAll(shuffled)
        }
        return queue.removeFirst()
    }

    fun advanceOutput() {
        streamOutputIndex++
    }
}
