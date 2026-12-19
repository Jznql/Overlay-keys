package com.nohboard.mobile

import android.view.KeyEvent
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

object InputState {

    private val keys = ConcurrentHashMap<Int, Boolean>()
    val mouseLeft = AtomicBoolean(false)
    val mouseRight = AtomicBoolean(false)
    val mouseMiddle = AtomicBoolean(false)
    val mouseSide1 = AtomicBoolean(false)
    val mouseSide2 = AtomicBoolean(false)
    val scrollUp = AtomicBoolean(false)
    val scrollDown = AtomicBoolean(false)

    @Volatile
    var lastRawEvent: String = ""

    @Volatile
    var connectedKeyboard: String? = null

    @Volatile
    var connectedMouse: String? = null

    @Volatile
    var overlayRunning: Boolean = false

    @Volatile
    var liveConfig: OverlayConfig? = null

    fun setKey(keyCode: Int, pressed: Boolean) {
        keys[keyCode] = pressed
    }

    fun isKeyPressed(keyCode: Int): Boolean = keys[keyCode] == true

    fun clearAll() {
        keys.clear()
        mouseLeft.set(false)
        mouseRight.set(false)
        mouseMiddle.set(false)
        mouseSide1.set(false)
        mouseSide2.set(false)
        scrollUp.set(false)
        scrollDown.set(false)
    }

    fun kernelCodeToAndroidKey(name: String): Int? = when (name.uppercase()) {
        "KEY_1" -> KeyEvent.KEYCODE_1
        "KEY_2" -> KeyEvent.KEYCODE_2
        "KEY_3" -> KeyEvent.KEYCODE_3
        "KEY_4" -> KeyEvent.KEYCODE_4
        "KEY_5" -> KeyEvent.KEYCODE_5
        "KEY_6" -> KeyEvent.KEYCODE_6
        "KEY_7" -> KeyEvent.KEYCODE_7
        "KEY_8" -> KeyEvent.KEYCODE_8
        "KEY_9" -> KeyEvent.KEYCODE_9
        "KEY_0" -> KeyEvent.KEYCODE_0
        "KEY_A" -> KeyEvent.KEYCODE_A
        "KEY_B" -> KeyEvent.KEYCODE_B
        "KEY_C" -> KeyEvent.KEYCODE_C
        "KEY_D" -> KeyEvent.KEYCODE_D
        "KEY_E" -> KeyEvent.KEYCODE_E
        "KEY_F" -> KeyEvent.KEYCODE_F
        "KEY_G" -> KeyEvent.KEYCODE_G
        "KEY_H" -> KeyEvent.KEYCODE_H
        "KEY_I" -> KeyEvent.KEYCODE_I
        "KEY_J" -> KeyEvent.KEYCODE_J
        "KEY_K" -> KeyEvent.KEYCODE_K
        "KEY_L" -> KeyEvent.KEYCODE_L
        "KEY_M" -> KeyEvent.KEYCODE_M
        "KEY_N" -> KeyEvent.KEYCODE_N
        "KEY_O" -> KeyEvent.KEYCODE_O
        "KEY_P" -> KeyEvent.KEYCODE_P
        "KEY_Q" -> KeyEvent.KEYCODE_Q
        "KEY_R" -> KeyEvent.KEYCODE_R
        "KEY_S" -> KeyEvent.KEYCODE_S
        "KEY_T" -> KeyEvent.KEYCODE_T
        "KEY_U" -> KeyEvent.KEYCODE_U
        "KEY_V" -> KeyEvent.KEYCODE_V
        "KEY_W" -> KeyEvent.KEYCODE_W
        "KEY_X" -> KeyEvent.KEYCODE_X
        "KEY_Y" -> KeyEvent.KEYCODE_Y
        "KEY_Z" -> KeyEvent.KEYCODE_Z
        "KEY_TAB" -> KeyEvent.KEYCODE_TAB
        "KEY_CAPSLOCK" -> KeyEvent.KEYCODE_CAPS_LOCK
        "KEY_LEFTSHIFT" -> KeyEvent.KEYCODE_SHIFT_LEFT
        "KEY_RIGHTSHIFT" -> KeyEvent.KEYCODE_SHIFT_RIGHT
        "KEY_LEFTCTRL" -> KeyEvent.KEYCODE_CTRL_LEFT
        "KEY_RIGHTCTRL" -> KeyEvent.KEYCODE_CTRL_RIGHT
        "KEY_LEFTALT" -> KeyEvent.KEYCODE_ALT_LEFT
        "KEY_RIGHTALT" -> KeyEvent.KEYCODE_ALT_RIGHT
        "KEY_SPACE" -> KeyEvent.KEYCODE_SPACE
        "KEY_ESC" -> KeyEvent.KEYCODE_ESCAPE
        "KEY_ENTER" -> KeyEvent.KEYCODE_ENTER
        "KEY_BACKSPACE" -> KeyEvent.KEYCODE_DEL
        "KEY_MINUS" -> KeyEvent.KEYCODE_MINUS
        "KEY_EQUAL" -> KeyEvent.KEYCODE_EQUALS
        "KEY_GRAVE" -> KeyEvent.KEYCODE_GRAVE
        "KEY_LEFTBRACE" -> KeyEvent.KEYCODE_LEFT_BRACKET
        "KEY_RIGHTBRACE" -> KeyEvent.KEYCODE_RIGHT_BRACKET
        "KEY_BACKSLASH" -> KeyEvent.KEYCODE_BACKSLASH
        "KEY_SEMICOLON" -> KeyEvent.KEYCODE_SEMICOLON
        "KEY_APOSTROPHE" -> KeyEvent.KEYCODE_APOSTROPHE
        "KEY_COMMA" -> KeyEvent.KEYCODE_COMMA
        "KEY_DOT" -> KeyEvent.KEYCODE_PERIOD
        "KEY_SLASH" -> KeyEvent.KEYCODE_SLASH
        "KEY_F1" -> KeyEvent.KEYCODE_F1
        "KEY_F2" -> KeyEvent.KEYCODE_F2
        "KEY_F3" -> KeyEvent.KEYCODE_F3
        "KEY_F4" -> KeyEvent.KEYCODE_F4
        "KEY_F5" -> KeyEvent.KEYCODE_F5
        "KEY_F6" -> KeyEvent.KEYCODE_F6
        "KEY_F7" -> KeyEvent.KEYCODE_F7
        "KEY_F8" -> KeyEvent.KEYCODE_F8
        "KEY_F9" -> KeyEvent.KEYCODE_F9
        "KEY_F10" -> KeyEvent.KEYCODE_F10
        "KEY_F11" -> KeyEvent.KEYCODE_F11
        "KEY_F12" -> KeyEvent.KEYCODE_F12
        else -> null
    }
}
