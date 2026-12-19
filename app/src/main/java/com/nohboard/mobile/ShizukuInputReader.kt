package com.nohboard.mobile

import java.io.BufferedReader
import java.io.InputStreamReader

class ShizukuInputReader(
    private val onKeyEvent: (keyCode: Int, pressed: Boolean) -> Unit,
    private val onMouseLeft: (pressed: Boolean) -> Unit,
    private val onMouseRight: (pressed: Boolean) -> Unit,
    private val onMouseMiddle: (pressed: Boolean) -> Unit,
    private val onScroll: (up: Boolean) -> Unit
) {
    private var process: Process? = null
    private var reader: BufferedReader? = null
    @Volatile
    private var running = false

    fun start() {
        if (running) return
        running = true
        Thread {
            try {
                // getevent -lt: leitura de /dev/input com timestamp, tipo e valor
                process = ProcessBuilder("sh", "-c", "getevent -lt")
                    .redirectErrorStream(true)
                    .start()
                reader = BufferedReader(InputStreamReader(process!!.inputStream))
                var line: String?
                while (running && reader!!.readLine().also { line = it } != null) {
                    parseLine(line!!)
                }
            } catch (_: Throwable) {
            }
        }.apply {
            name = "ShizukuInputReader"
            isDaemon = true
        }.start()
    }

    fun stop() {
        running = false
        try {
            reader?.close()
            process?.destroy()
        } catch (_: Throwable) { }
        reader = null
        process = null
    }

    private fun parseLine(line: String) {
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size < 6) return

        val type = parts[3]
        val code = parts[4]
        val value = parts.last()

        if (type == "EV_KEY") {
            val pressed = value == "DOWN"
            when {
                code == "BTN_LEFT" -> onMouseLeft(pressed)
                code == "BTN_RIGHT" -> onMouseRight(pressed)
                code == "BTN_MIDDLE" -> onMouseMiddle(pressed)
                code.startsWith("KEY_") -> {
                    val kc = InputState.kernelCodeToAndroidKey(code)
                    if (kc != null) onKeyEvent(kc, pressed)
                }
            }
        } else if (type == "EV_REL" && code == "REL_WHEEL") {
            val up = value == "1"
            val down = value == "-1"
            if (up) onScroll(true)
            if (down) onScroll(false)
        }
    }

    companion object {
        fun isShizukuAvailable(): Boolean {
            return try {
                val shizuku = Class.forName("rikka.shizuku.Shizuku")
                val ping = shizuku.getMethod("pingBinder").invoke(null) as Boolean
                val version = shizuku.getMethod("getVersion").invoke(null) as Int
                ping && version > 0
            } catch (_: Throwable) {
                false
            }
        }

        fun isShizukuPermissionGranted(): Boolean {
            return try {
                val shizuku = Class.forName("rikka.shizuku.Shizuku")
                val check = shizuku.getMethod("checkSelfPermission").invoke(null) as Int
                check == android.content.pm.PackageManager.PERMISSION_GRANTED
            } catch (_: Throwable) {
                false
            }
        }
    }
}
