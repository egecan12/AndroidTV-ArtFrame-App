package com.frametv.app.engine.burnin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class BurnInOffset(val x: Float = 0f, val y: Float = 0f)

class BurnInProtectionController(
    private val scope: CoroutineScope
) {
    private var job: Job? = null

    private val _offset = MutableStateFlow(BurnInOffset())
    val offset: StateFlow<BurnInOffset> = _offset.asStateFlow()

    fun start(maxShiftPixels: Int, intervalSeconds: Int) {
        stop()
        job = scope.launch {
            while (true) {
                delay(intervalSeconds * 1000L)
                val newX = Random.nextFloat() * maxShiftPixels * 2 - maxShiftPixels
                val newY = Random.nextFloat() * maxShiftPixels * 2 - maxShiftPixels
                _offset.value = BurnInOffset(newX, newY)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _offset.value = BurnInOffset()
    }

    fun updateConfig(maxShiftPixels: Int, intervalSeconds: Int) {
        if (job != null) {
            start(maxShiftPixels, intervalSeconds)
        }
    }
}
