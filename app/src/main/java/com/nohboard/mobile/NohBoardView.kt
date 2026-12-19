package com.nohboard.mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View

class NohBoardView(context: Context) : View(context) {

    data class KeyDef(val label: String, val keyCode: Int, val x: Float, val y: Float, val w: Float, val h: Float)

    private val keys: List<KeyDef> = listOf(
        KeyDef("W", KeyEvent.KEYCODE_W, 60f, 60f, 90f, 90f),
        KeyDef("A", KeyEvent.KEYCODE_A, 0f, 160f, 90f, 90f),
        KeyDef("S", KeyEvent.KEYCODE_S, 60f, 160f, 90f, 90f),
        KeyDef("D", KeyEvent.KEYCODE_D, 120f, 160f, 90f, 90f),
        KeyDef("SHIFT", KeyEvent.KEYCODE_SHIFT_LEFT, 0f, 260f, 110f, 70f),
        KeyDef("CTRL", KeyEvent.KEYCODE_CTRL_LEFT, 120f, 260f, 100f, 70f),
        KeyDef("ALT", KeyEvent.KEYCODE_ALT_LEFT, 230f, 260f, 90f, 70f),
        KeyDef("SPACE", KeyEvent.KEYCODE_SPACE, 60f, 340f, 260f, 60f)
    )

    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 26f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 14f
        textAlign = Paint.Align.LEFT
    }

    private val colorIdle = Color.parseColor("#2A2A2A")
    private val colorActive = Color.parseColor("#C8B400")
    private val colorMouseIdle = Color.parseColor("#1A1A1A")

    private val mouseX = 380f
    private val mouseY = 80f
    private val mouseW = 150f
    private val mouseH = 260f

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (k in keys) {
            val rect = RectF(k.x, k.y, k.x + k.w, k.y + k.h)
            keyPaint.color = if (InputState.isKeyPressed(k.keyCode)) colorActive else colorIdle
            canvas.drawRoundRect(rect, 10f, 10f, keyPaint)
            canvas.drawRoundRect(rect, 10f, 10f, borderPaint)
            val ty = rect.centerY() + textPaint.textSize / 3
            canvas.drawText(k.label, rect.centerX(), ty, textPaint)
        }

        val body = RectF(mouseX, mouseY, mouseX + mouseW, mouseY + mouseH)
        canvas.drawRoundRect(body, 28f, 28f, Paint().apply {
            style = Paint.Style.FILL
            color = colorMouseIdle
        })
        canvas.drawRoundRect(body, 28f, 28f, borderPaint)

        val left = RectF(mouseX + 10f, mouseY + 10f, mouseX + mouseW / 2 - 5f, mouseY + 100f)
        canvas.drawRoundRect(left, 16f, 16f, Paint().apply {
            style = Paint.Style.FILL
            color = if (InputState.mouseLeft.get()) colorActive else colorMouseIdle
        })
        canvas.drawRoundRect(left, 16f, 16f, borderPaint)

        val right = RectF(mouseX + mouseW / 2 + 5f, mouseY + 10f, mouseX + mouseW - 10f, mouseY + 100f)
        canvas.drawRoundRect(right, 16f, 16f, Paint().apply {
            style = Paint.Style.FILL
            color = if (InputState.mouseRight.get()) colorActive else colorMouseIdle
        })
        canvas.drawRoundRect(right, 16f, 16f, borderPaint)

        val scroll = RectF(mouseX + mouseW / 2 - 14f, mouseY + 40f, mouseX + mouseW / 2 + 14f, mouseY + 80f)
        canvas.drawRoundRect(scroll, 7f, 7f, Paint().apply {
            style = Paint.Style.FILL
            color = if (InputState.mouseMiddle.get() || InputState.scrollUp.get() || InputState.scrollDown.get())
                colorActive else Color.parseColor("#3A3A3A")
        })
        canvas.drawRoundRect(scroll, 7f, 7f, borderPaint)

        val side1 = RectF(mouseX - 30f, mouseY + 80f, mouseX + 5f, mouseY + 130f)
        val side2 = RectF(mouseX - 30f, mouseY + 140f, mouseX + 5f, mouseY + 190f)
        canvas.drawRoundRect(side1, 8f, 8f, Paint().apply {
            style = Paint.Style.FILL
            color = if (InputState.mouseSide1.get()) colorActive else colorMouseIdle
        })
        canvas.drawRoundRect(side1, 8f, 8f, borderPaint)
        canvas.drawRoundRect(side2, 8f, 8f, Paint().apply {
            style = Paint.Style.FILL
            color = if (InputState.mouseSide2.get()) colorActive else colorMouseIdle
        })
        canvas.drawRoundRect(side2, 8f, 8f, borderPaint)

        val status = buildString {
            append("KB: ")
            append(InputState.connectedKeyboard ?: "desconectado")
            append(" | Mouse: ")
            append(InputState.connectedMouse ?: "desconectado")
        }
        canvas.drawText(status, 20f, mouseY + mouseH + 40f, smallPaint)

        val raw = InputState.lastRawEvent
        val line1 = if (raw.length > 95) raw.substring(0, 95) else raw
        val line2 = if (raw.length > 95) raw.substring(95) else ""
        canvas.drawText("EV1: $line1", 20f, mouseY + mouseH + 64f, smallPaint)
        canvas.drawText("EV2: $line2", 20f, mouseY + mouseH + 84f, smallPaint)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(900, 580)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        InputState.setKey(keyCode, true)
        invalidate()
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        InputState.setKey(keyCode, false)
        invalidate()
        return true
    }

    override fun onGenericMotionEvent(event: MotionEvent?): Boolean {
        if (event == null) return false
        if (event.action == MotionEvent.ACTION_SCROLL) {
            val v = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
            InputState.scrollUp.set(v > 0)
            InputState.scrollDown.set(v < 0)
            invalidate()
            return true
        }
        return super.onGenericMotionEvent(event)
    }
}
