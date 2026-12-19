package com.nohboard.mobile

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class ShizukuInputReader(
    private val onKeyEvent: (keyCode: Int, pressed: Boolean) -> Unit,
    private val onMouseLeft: (pressed: Boolean) -> Unit,
    private val onMouseRight: (pressed: Boolean) -> Unit,
    private val onMouseMiddle: (pressed: Boolean) -> Unit,
    private val onMouseSide1: (pressed: Boolean) -> Unit,
    private val onMouseSide2: (pressed: Boolean) -> Unit,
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
                val cmd = arrayOf("sh", "-c", "getevent -lt")
                process = if (isShizukuAvailable()) {
                    newShizukuProcess(cmd)
                } else {
                    ProcessBuilder(*cmd).redirectErrorStream(true).start()
                }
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
        val clean = line.trim()
        if (clean.isEmpty()) return
        if (clean.startsWith("add device")) return
        if (clean.startsWith("name:")) return

        val parts = clean.split(Regex("\\s+"))
        val typeIdx = parts.indexOfFirst { it == "EV_KEY" || it == "EV_REL" || it == "EV_ABS" }
        if (typeIdx < 0 || typeIdx + 2 >= parts.size) return

        val type = parts[typeIdx]
        val code = parts[typeIdx + 1]
        val value = parts[typeIdx + 2]

        if (type == "EV_KEY") {
            val pressed = value == "DOWN" || value == "00000001" || value == "1"
            when {
                code == "BTN_LEFT" -> onMouseLeft(pressed)
                code == "BTN_RIGHT" -> onMouseRight(pressed)
                code == "BTN_MIDDLE" -> onMouseMiddle(pressed)
                code == "BTN_SIDE" -> onMouseSide1(pressed)
                code == "BTN_EXTRA" -> onMouseSide2(pressed)
                code.startsWith("KEY_") -> {
                    val kc = InputState.kernelCodeToAndroidKey(code)
                    if (kc != null) onKeyEvent(kc, pressed)
                }
            }
        } else if (type == "EV_REL") {
            val scrollUp = when (code) {
                "REL_WHEEL", "REL_WHEEL_HI_RES" ->
                    value == "1" || value == "00000001" || value == "120" || value == "00000078"
                else -> false
            }
            val scrollDown = when (code) {
                "REL_WHEEL", "REL_WHEEL_HI_RES" ->
                    value == "-1" || value == "ffffffff" || value == "-120" || value == "ffffff88"
                else -> false
            }
            if (scrollUp) onScroll(true)
            if (scrollDown) onScroll(false)
        }
    }

    private fun newShizukuProcess(cmd: Array<String>): Process {
        val clazz = Class.forName("rikka.shizuku.Shizuku")
        val method = clazz.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        return method.invoke(null, cmd, null, null) as Process
    }

    companion object {
        fun isShizukuAvailable(): Boolean {
            return try {
                Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            } catch (_: Throwable) {
                false
            }
        }
    }
}
