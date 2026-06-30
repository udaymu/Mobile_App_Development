package com.example.myapplication.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.example.myapplication.macro.MacroRecorder
import com.example.myapplication.macro.RecorderState
import com.example.myapplication.macro.TouchStep
import com.example.myapplication.util.MacroLogger

class TouchMacroAccessibilityService : AccessibilityService() {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        MacroLogger.d("Accessibility service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (MacroRecorder.state != RecorderState.RECORDING) return
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_CLICKED) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName) return

        val source = event.source ?: return
        try {
            val bounds = Rect()
            source.getBoundsInScreen(bounds)
            if (bounds.isEmpty) return

            val x = bounds.exactCenterX()
            val y = bounds.exactCenterY()
            val recorded = MacroRecorder.recordTap(x, y)
            if (recorded) {
                MacroLogger.d(
                    "Recorded click in $packageName x=$x y=$y total=${MacroRecorder.steps.size}",
                )
            }
        } finally {
            source.recycle()
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    fun dispatchTap(x: Float, y: Float, onComplete: (() -> Unit)? = null) {
        MacroLogger.d("dispatchTap x=$x y=$y")
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, TAP_DURATION_MS)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val dispatched = dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    MacroLogger.d("dispatchTap completed x=$x y=$y")
                    onComplete?.let { mainHandler.post(it) }
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    MacroLogger.w("dispatchTap cancelled x=$x y=$y")
                    onComplete?.let { mainHandler.post(it) }
                }
            },
            mainHandler,
        )
        if (!dispatched) {
            MacroLogger.e("dispatchGesture returned false — accessibility may lack gesture permission")
        }
    }

    fun replaySteps(steps: List<TouchStep>, onComplete: () -> Unit) {
        MacroLogger.d("replaySteps count=${steps.size}")
        if (steps.isEmpty()) {
            onComplete()
            return
        }

        MacroRecorder.beginReplay()
        replayStepAtIndex(steps, 0) {
            MacroRecorder.finishReplay()
            onComplete()
        }
    }

    private fun replayStepAtIndex(
        steps: List<TouchStep>,
        index: Int,
        onComplete: () -> Unit,
    ) {
        if (index >= steps.size) {
            onComplete()
            return
        }

        val step = steps[index]
        val delay = if (index == 0) {
            step.eventTimeMs
        } else {
            (step.eventTimeMs - steps[index - 1].eventTimeMs).coerceAtLeast(0L)
        }

        mainHandler.postDelayed({
            dispatchTap(step.x, step.y) {
                replayStepAtIndex(steps, index + 1, onComplete)
            }
        }, delay)
    }

    companion object {
        private const val TAP_DURATION_MS = 100L

        @Volatile
        var instance: TouchMacroAccessibilityService? = null

        val isConnected: Boolean
            get() = instance != null
    }
}
