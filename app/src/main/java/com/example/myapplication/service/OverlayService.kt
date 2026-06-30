package com.example.myapplication.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.macro.MacroRecorder
import com.example.myapplication.macro.MacroRepository
import com.example.myapplication.macro.RecorderState
import com.example.myapplication.macro.deduplicateTouchSteps
import com.example.myapplication.util.MacroLogger

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var controlPanel: View? = null
    private var statusText: TextView? = null

    private lateinit var repository: MacroRepository

    private val recorderListener: (RecorderState, List<com.example.myapplication.macro.TouchStep>) -> Unit =
        { _, _ -> updateStatus() }

    override fun onCreate() {
        super.onCreate()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        repository = MacroRepository(this)
        MacroRecorder.replaceSteps(repository.loadSteps())
        MacroRecorder.addListener(recorderListener)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        showControlPanel()
        MacroLogger.d("OverlayService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopSelf()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        MacroRecorder.removeListener(recorderListener)
        removeControlPanel()
        instance = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun showControlPanel() {
        if (controlPanel != null) return

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val panelBackground = GradientDrawable().apply {
                setColor(Color.parseColor("#E6212121"))
                cornerRadius = 24f
            }
            background = panelBackground
            setPadding(16, 12, 16, 12)
        }

        statusText = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
        }
        container.addView(statusText)

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val recordButton = createControlButton(getString(R.string.record)) { onRecordClicked() }
        val pauseButton = createControlButton(getString(R.string.pause)) { onPauseClicked() }
        val stopButton = createControlButton(getString(R.string.stop)) { onStopClicked() }
        val replayButton = createControlButton(getString(R.string.replay)) { onReplayClicked() }

        buttonRow.addView(recordButton)
        buttonRow.addView(pauseButton)
        buttonRow.addView(stopButton)
        buttonRow.addView(replayButton)
        container.addView(buttonRow)

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 48
        }

        windowManager.addView(container, params)
        controlPanel = container
        updateStatus()
    }

    private fun createControlButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 11f
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                marginEnd = 8
            }
        }
    }

    private fun removeControlPanel() {
        controlPanel?.let { windowManager.removeView(it) }
        controlPanel = null
        statusText = null
    }

    private fun onRecordClicked() {
        MacroLogger.d("Record clicked state=${MacroRecorder.state} a11y=${TouchMacroAccessibilityService.isConnected}")
        if (MacroRecorder.state == RecorderState.REPLAYING) return
        if (!TouchMacroAccessibilityService.isConnected) {
            MacroLogger.w("Record blocked — accessibility service not connected")
            MacroLogger.toast(this, getString(R.string.toast_accessibility_required))
            return
        }

        if (MacroRecorder.state == RecorderState.IDLE) {
            MacroRecorder.startRecording()
            MacroLogger.toast(this, getString(R.string.toast_recording_started))
        } else if (MacroRecorder.state == RecorderState.PAUSED) {
            MacroRecorder.startRecording()
            MacroLogger.toast(this, getString(R.string.toast_recording_started))
        }
        updateStatus()
    }

    private fun onPauseClicked() {
        if (MacroRecorder.state == RecorderState.RECORDING) {
            MacroRecorder.pauseRecording()
            updateStatus()
        }
    }

    private fun onStopClicked() {
        if (MacroRecorder.state == RecorderState.IDLE) return
        MacroRecorder.stopRecording()
        val saved = deduplicateTouchSteps(MacroRecorder.steps.toList())
        MacroRecorder.replaceSteps(saved)
        repository.saveSteps(saved)
        MacroLogger.d("Stop clicked saved=${saved.size} steps (deduplicated)")
        MacroLogger.toast(this, getString(R.string.toast_saved_steps, saved.size))
        updateStatus()
    }

    private fun onReplayClicked() {
        MacroLogger.d("Replay clicked state=${MacroRecorder.state} steps=${MacroRecorder.steps.size}")
        if (MacroRecorder.state != RecorderState.IDLE) return
        val steps = deduplicateTouchSteps(repository.loadSteps())
        if (steps.isEmpty()) {
            MacroLogger.w("Replay blocked — no saved steps")
            MacroLogger.toast(this, getString(R.string.toast_no_steps))
            return
        }

        val service = TouchMacroAccessibilityService.instance
        if (service == null) {
            MacroLogger.w("Replay blocked — accessibility service not connected")
            MacroLogger.toast(this, getString(R.string.toast_accessibility_required))
            return
        }

        MacroLogger.toast(this, getString(R.string.toast_replay_started, steps.size))
        service.replaySteps(steps) {
            MacroLogger.d("Replay finished")
            MacroLogger.toast(this, getString(R.string.toast_replay_done))
            updateStatus()
        }
        updateStatus()
    }

    private fun updateStatus() {
        val stateLabel = when (MacroRecorder.state) {
            RecorderState.IDLE -> getString(R.string.state_idle)
            RecorderState.RECORDING -> getString(R.string.state_recording)
            RecorderState.PAUSED -> getString(R.string.state_paused)
            RecorderState.REPLAYING -> getString(R.string.state_replaying)
        }
        val stepCount = getString(R.string.steps_recorded, MacroRecorder.steps.size)
        statusText?.text = "$stateLabel • $stepCount"
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.app_name),
            NotificationManager.IMPORTANCE_LOW,
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.btn_stop_overlay), stopIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val ACTION_STOP = "com.example.myapplication.STOP_OVERLAY"

        private const val CHANNEL_ID = "touch_macro_overlay"
        private const val NOTIFICATION_ID = 1001

        @Volatile
        var instance: OverlayService? = null

        val isRunning: Boolean
            get() = instance != null

        fun start(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, OverlayService::class.java).setAction(ACTION_STOP),
            )
        }
    }
}
