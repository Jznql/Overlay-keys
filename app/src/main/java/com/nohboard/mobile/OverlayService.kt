package com.nohboard.mobile

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.hardware.input.InputManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: NohBoardView? = null
    private var reader: ShizukuInputReader? = null
    private var params: WindowManager.LayoutParams? = null
    private val handler = Handler(Looper.getMainLooper())
    private val invalidator = object : Runnable {
        override fun run() {
            overlayView?.invalidate()
            handler.postDelayed(this, 16)
        }
    }

    private val inputManagerListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshDevices()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshDevices()
        override fun onInputDeviceChanged(deviceId: Int) = refreshDevices()
    }

    private val configReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            applyConfigLive()
        }
    }

    override fun onCreate() {
        super.onCreate()
        try {
            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            createNotificationChannel()
            startForeground(1, buildNotification())

            val im = getSystemService(Context.INPUT_SERVICE) as InputManager
            im.registerInputDeviceListener(inputManagerListener, null)
            refreshDevices()

            registerReceiver(configReceiver, IntentFilter("com.nohboard.mobile.CONFIG_CHANGED"))

            addOverlay()
            startShizukuReader()
            handler.post(invalidator)
        } catch (t: Throwable) {
            stopSelf()
        }
    }

    private fun applyConfigLive() {
        val cfg = OverlayConfig.load(this)
        InputState.liveConfig = cfg
        params?.let { p ->
            p.x = cfg.posX
            p.y = cfg.posY
            overlayView?.let { windowManager.updateViewLayout(it, p) }
        }
        overlayView?.alpha = cfg.alpha
        overlayView?.reloadConfig()
        overlayView?.invalidate()
    }

    private fun refreshDevices() {
        try {
            val im = getSystemService(Context.INPUT_SERVICE) as InputManager
            var kb: String? = null
            var ms: String? = null
            for (id in im.inputDeviceIds) {
                val dev = im.getInputDevice(id) ?: continue
                if (dev.isVirtual) continue
                if (dev.sources and InputDevice.SOURCE_KEYBOARD == InputDevice.SOURCE_KEYBOARD) kb = dev.name
                if (dev.sources and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE ||
                    dev.sources and InputDevice.SOURCE_TOUCHPAD == InputDevice.SOURCE_TOUCHPAD
                ) ms = dev.name
            }
            InputState.connectedKeyboard = kb
            InputState.connectedMouse = ms
            overlayView?.invalidate()
        } catch (_: Throwable) { }
    }

    private fun startShizukuReader() {
        try {
            if (!ShizukuInputReader.isShizukuAvailable()) return
            reader = ShizukuInputReader(
                onKeyEvent = { kc, pressed -> InputState.setKey(kc, pressed) },
                onMouseLeft = { pressed -> InputState.mouseLeft.set(pressed) },
                onMouseRight = { pressed -> InputState.mouseRight.set(pressed) },
                onMouseMiddle = { pressed -> InputState.mouseMiddle.set(pressed) },
                onMouseSide1 = { pressed -> InputState.mouseSide1.set(pressed) },
                onMouseSide2 = { pressed -> InputState.mouseSide2.set(pressed) },
                onScroll = { up -> InputState.scrollUp.set(up) }
            ).also { it.start() }
        } catch (_: Throwable) { }
    }

    private fun addOverlay() {
        val cfg = OverlayConfig.load(this)
        InputState.liveConfig = cfg
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = cfg.posX
            y = cfg.posY
        }
        params = p

        overlayView = NohBoardView(this).apply {
            alpha = cfg.alpha
            setOnTouchListener(object : View.OnTouchListener {
                private var downX = 0f
                private var downY = 0f
                private var startX = 0
                private var startY = 0
                private var moved = false

                override fun onTouch(v: View, event: MotionEvent): Boolean {
                    val lp = params ?: return false
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            downX = event.rawX
                            downY = event.rawY
                            startX = lp.x
                            startY = lp.y
                            moved = false
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = event.rawX - downX
                            val dy = event.rawY - downY
                            if (dx * dx + dy * dy > 16f * 16f) {
                                moved = true
                                lp.x = startX + dx.toInt()
                                lp.y = startY + dy.toInt()
                                windowManager.updateViewLayout(v, lp)
                            }
                        }
                        MotionEvent.ACTION_UP -> {
                            if (moved) {
                                val c = OverlayConfig.load(this@OverlayService)
                                c.posX = lp.x
                                c.posY = lp.y
                                c.save(this@OverlayService)
                            }
                        }
                    }
                    return true
                }
            })
        }
        windowManager.addView(overlayView, p)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(invalidator)
        try { unregisterReceiver(configReceiver) } catch (_: Throwable) { }
        try { reader?.stop() } catch (_: Throwable) { }
        try {
            (getSystemService(Context.INPUT_SERVICE) as InputManager)
                .unregisterInputDeviceListener(inputManagerListener)
        } catch (_: Throwable) { }
        try { overlayView?.let { windowManager.removeView(it) } } catch (_: Throwable) { }
        overlayView = null
        InputState.clearAll()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                "overlay_keys",
                "Overlay Keys",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, "overlay_keys")
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Overlay Keys")
            .setContentText("Monitor de inputs ativo")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }
}
