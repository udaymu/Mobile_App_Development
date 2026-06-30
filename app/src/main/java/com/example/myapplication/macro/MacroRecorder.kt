package com.example.myapplication.macro

import java.util.concurrent.CopyOnWriteArrayList

object MacroRecorder {
    private val listeners = CopyOnWriteArrayList<(RecorderState, List<TouchStep>) -> Unit>()

    var state: RecorderState = RecorderState.IDLE
        private set

    val steps: MutableList<TouchStep> = mutableListOf()

    private var recordingStartedAtMs: Long = 0L
    private var lastRecordedAtMs: Long = 0L
    private var lastRecordedX: Float = 0f
    private var lastRecordedY: Float = 0f

    fun addListener(listener: (RecorderState, List<TouchStep>) -> Unit) {
        listeners.add(listener)
        listener(state, steps.toList())
    }

    fun removeListener(listener: (RecorderState, List<TouchStep>) -> Unit) {
        listeners.remove(listener)
    }

    fun startRecording() {
        when (state) {
            RecorderState.IDLE -> {
                steps.clear()
                recordingStartedAtMs = System.currentTimeMillis()
                lastRecordedAtMs = 0L
                state = RecorderState.RECORDING
            }

            RecorderState.PAUSED -> {
                state = RecorderState.RECORDING
            }

            else -> Unit
        }
        notifyListeners()
    }

    fun pauseRecording() {
        if (state == RecorderState.RECORDING) {
            state = RecorderState.PAUSED
            notifyListeners()
        }
    }

    fun stopRecording(): List<TouchStep> {
        state = RecorderState.IDLE
        notifyListeners()
        return steps.toList()
    }

    fun beginReplay() {
        if (steps.isEmpty()) return
        state = RecorderState.REPLAYING
        notifyListeners()
    }

    fun finishReplay() {
        state = RecorderState.IDLE
        notifyListeners()
    }

    fun recordTap(x: Float, y: Float): Boolean {
        if (state != RecorderState.RECORDING) return false

        val now = System.currentTimeMillis()
        val tooSoon = (now - lastRecordedAtMs) < MIN_STEP_GAP_MS
        val sameSpot = kotlin.math.hypot(
            (x - lastRecordedX).toDouble(),
            (y - lastRecordedY).toDouble(),
        ) < MIN_STEP_DISTANCE_PX
        if (tooSoon && sameSpot) return false

        val elapsed = now - recordingStartedAtMs
        steps.add(TouchStep(x = x, y = y, eventTimeMs = elapsed))
        lastRecordedAtMs = now
        lastRecordedX = x
        lastRecordedY = y
        notifyListeners()
        return true
    }

    fun replaceSteps(newSteps: List<TouchStep>) {
        steps.clear()
        steps.addAll(newSteps)
        notifyListeners()
    }

    private fun notifyListeners() {
        val snapshot = steps.toList()
        listeners.forEach { it(state, snapshot) }
    }

    private const val MIN_STEP_GAP_MS = 250L
    private const val MIN_STEP_DISTANCE_PX = 40f
}
