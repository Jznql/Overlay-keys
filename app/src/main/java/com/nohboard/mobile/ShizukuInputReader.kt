package com.nohboard.mobile

import rikka.shizuku.Shizuku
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
                process = ProcessBuilder("sh", "-c", "getevent -lt")
                    .redirectErrorStream(true)
                    .start()
                reader = BufferedReader(InputStreamReader(process!!.inputStream))
                val br = reader ?: return@Thread
                while (running) {
                    val line = br.readLine() ?: break
                    parseLine(line)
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
                Shizuku.pingBinder() && Shizuku.getVersion() > 0
            } catch (_: Throwable) {
                false
            }
        }
    }
}
