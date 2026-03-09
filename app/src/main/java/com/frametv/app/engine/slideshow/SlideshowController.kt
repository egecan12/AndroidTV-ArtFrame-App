package com.frametv.app.engine.slideshow

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SlideshowController(
    private val scope: CoroutineScope
) {
    private var job: Job? = null
    private var totalItems: Int = 0

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    fun start(itemCount: Int, intervalSeconds: Int) {
        if (itemCount <= 1) return
        totalItems = itemCount
        stop()
        _isRunning.value = true
        job = scope.launch {
            while (true) {
                delay(intervalSeconds * 1000L)
                if (_isRunning.value) {
                    _currentIndex.value = (_currentIndex.value + 1) % totalItems
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _isRunning.value = false
    }

    fun pause() {
        _isRunning.value = false
    }

    fun resume() {
        _isRunning.value = true
    }

    fun goToNext() {
        if (totalItems > 0) {
            _currentIndex.value = (_currentIndex.value + 1) % totalItems
        }
    }

    fun goToPrevious() {
        if (totalItems > 0) {
            _currentIndex.value = (_currentIndex.value - 1 + totalItems) % totalItems
        }
    }

    fun goToIndex(index: Int) {
        if (index in 0 until totalItems) {
            _currentIndex.value = index
        }
    }

    fun updateInterval(itemCount: Int, intervalSeconds: Int) {
        if (_isRunning.value || job != null) {
            totalItems = itemCount
            start(itemCount, intervalSeconds)
        }
    }
}
