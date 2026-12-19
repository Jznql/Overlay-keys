package com.nohboard.mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View

class NohBoardView(context: Context, private val previewMode: Boolean = false) : View(context) {

    data class KeyDef(val label: String, val keyCode: Int, val x: Float, val y: Float, val w: Float, val h: Float)

    private var localConfig = OverlayConfig.load(context)

    private fun currentConfig(): OverlayConfig {
        if (previewMode) return localConfig
        return InputState.liveConfig ?: localConfig
    }

    fun reloadConfig() {
        localConfig = OverlayConfig.load(context)
        requestLayout()
        invalidate()
    }

    fun applyPreviewConfig(c: OverlayConfig) {
        localConfig = c
        requestLayout()
        invalidate()
    }

    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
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

    private val fnafKeys: List<KeyDef> = listOf(
        KeyDef("1", KeyEvent.KEYCODE_1, 230f, 20f, 70f, 65f),
        KeyDef("2", KeyEvent.KEYCODE_2, 305f, 20f, 70f, 65f),
        KeyDef("3", KeyEvent.KEYCODE_3, 380f, 20f, 70f, 65f),
        KeyDef("4", KeyEvent.KEYCODE_4, 455f, 20f, 70f, 65f),
        KeyDef("5", KeyEvent.KEYCODE_5, 530f, 20f, 70f, 65f),
        KeyDef("6", KeyEvent.KEYCODE_6, 605f, 20f, 70f, 65f),
        KeyDef("W", KeyEvent.KEYCODE_W, 230f, 90f, 70f, 65f),
        KeyDef("0", KeyEvent.KEYCODE_0, 605f, 90f, 70f, 65f),
        KeyDef("A", KeyEvent.KEYCODE_A, 230f, 160f, 70f, 65f),
        KeyDef("S", KeyEvent.KEYCODE_S, 305f, 160f, 70f, 65f),
        KeyDef("D", KeyEvent.KEYCODE_D, 380f, 160f, 70f, 65f),
        KeyDef("F", KeyEvent.KEYCODE_F, 455f, 160f, 70f, 65f),
        KeyDef("L", KeyEvent.KEYCODE_L, 605f, 160f, 70f, 65f),
        KeyDef("Enter", KeyEvent.KEYCODE_ENTER, 680f, 160f, 110f, 65f),
        KeyDef("Z", KeyEvent.KEYCODE_Z, 230f, 230f, 70f, 65f),
        KeyDef("X", KeyEvent.KEYCODE_X, 305f, 230f, 70f, 65f),
        KeyDef("C", KeyEvent.KEYCODE_C, 380f, 230f, 70f, 65f),
        KeyDef("SPACE", KeyEvent.KEYCODE_SPACE, 230f, 300f, 215f, 60f)
    )

    private val compactKeys: List<KeyDef> = listOf(
        KeyDef("W", KeyEvent.KEYCODE_W, 60f, 60f, 90f, 90f),
        KeyDef("A", KeyEvent.KEYCODE_A, 0f, 160f, 90f, 90f),
        KeyDef("S", KeyEvent.KEYCODE_S, 60f, 160f, 90f, 90f),
        KeyDef("D", KeyEvent.KEYCODE_D, 120f, 160f, 90f, 90f),
        KeyDef("SHIFT", KeyEvent.KEYCODE_SHIFT_LEFT, 0f, 260f, 110f, 70f),
        KeyDef("CTRL", KeyEvent.KEYCODE_CTRL_LEFT, 120f, 260f, 100f, 70f),
        KeyDef("ALT", KeyEvent.KEYCODE_ALT_LEFT, 230f, 260f, 90f, 70f),
        KeyDef("SPACE", KeyEvent.KEYCODE_SPACE, 60f, 340f, 260f, 60f)
    )

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cfg = currentConfig()
        val sc = cfg.scale

        canvas.save()
        canvas.scale(sc, sc)

        val keys = if (cfg.profile == "compact") compactKeys else fnafKeys
        val active = cfg.activeColor
        val idle = cfg.idleColor
        val border = cfg.borderColor

        borderPaint.color = border
        borderPaint.strokeWidth = cfg.borderWidth / sc

        for (k in keys) {
            val rect = RectF(k.x, k.y, k.x + k.w, k.y + k.h)
            keyPaint.color = if (InputState.isKeyPressed(k.keyCode)) active else idle
            canvas.drawRoundRect(rect, 6f, 6f, keyPaint)
            canvas.drawRoundRect(rect, 6f, 6f, borderPaint)
            textPaint.color = Color.WHITE
            textPaint.textSize = if (k.label.length > 2) 20f else 26f
            val ty = rect.centerY() + textPaint.textSize / 3
            canvas.drawText(k.label, rect.centerX(), ty, textPaint)
        }

        if (cfg.profile == "fnaf") {
            drawFnafMouse(canvas, active, idle, border)
            drawFnafBars(canvas, active, border)
        } else {
            drawCompactMouse(canvas, active, idle, border, cfg)
        }

        if (cfg.showStatus && !previewMode) {
            smallPaint.color = Color.WHITE
            val status = buildString {
                append("KB: ")
                append(InputState.connectedKeyboard ?: "off")
                append(" | Mouse: ")
                append(InputState.connectedMouse ?: "off")
                append(" | Perfil: ")
                append(cfg.profile)
            }
            canvas.drawText(status, 20f, (if (cfg.profile == "fnaf") 470f else 520f), smallPaint)
        }

        canvas.restore()
    }

    private fun drawFnafMouse(canvas: Canvas, active: Int, idle: Int, border: Int) {
        val mx = 40f
        val my = 60f
        val mw = 130f
        val mh = 190f

        val body = Path().apply {
            moveTo(mx + 20f, my)
            lineTo(mx + mw - 20f, my)
            quadTo(mx + mw, my, mx + mw, my + 25f)
            lineTo(mx + mw, my + mh - 30f)
            quadTo(mx + mw, my + mh, mx + mw - 25f, my + mh)
            lineTo(mx + 25f, my + mh)
            quadTo(mx, my + mh, mx, my + mh - 30f)
            lineTo(mx, my + 25f)
            quadTo(mx, my, mx + 20f, my)
            close()
        }

        keyPaint.color = idle
        canvas.drawPath(body, keyPaint)
        borderPaint.color = border
        canvas.drawPath(body, borderPaint)

        val leftBtn = Path().apply {
            moveTo(mx + 2f, my + 28f)
            lineTo(mx + mw / 2 - 6f, my + 28f)
            lineTo(mx + mw / 2 - 6f, my + 95f)
            quadTo(mx + mw / 2 - 6f, my + 110f, mx + mw / 2 - 20f, my + 110f)
            lineTo(mx + 20f, my + 110f)
            quadTo(mx + 2f, my + 110f, mx + 2f, my + 90f)
            close()
        }
        keyPaint.color = if (InputState.mouseLeft.get()) active else idle
        canvas.drawPath(leftBtn, keyPaint)
        canvas.drawPath(leftBtn, borderPaint)

        val rightBtn = Path().apply {
            moveTo(mx + mw / 2 + 6f, my + 28f)
            lineTo(mx + mw - 2f, my + 28f)
            lineTo(mx + mw - 2f, my + 90f)
            quadTo(mx + mw - 2f, my + 110f, mx + mw - 20f, my + 110f)
            lineTo(mx + mw / 2 + 20f, my + 110f)
            quadTo(mx + mw / 2 + 6f, my + 110f, mx + mw / 2 + 6f, my + 95f)
            close()
        }
        keyPaint.color = if (InputState.mouseRight.get()) active else idle
        canvas.drawPath(rightBtn, keyPaint)
        canvas.drawPath(rightBtn, borderPaint)

        val scroll = RectF(mx + mw / 2 - 10f, my + 50f, mx + mw / 2 + 10f, my + 105f)
        keyPaint.color = if (InputState.mouseMiddle.get() || InputState.scrollUp.get() || InputState.scrollDown.get()) active else idle
        canvas.drawRoundRect(scroll, 8f, 8f, keyPaint)
        canvas.drawRoundRect(scroll, 8f, 8f, borderPaint)
    }

    private fun drawCompactMouse(canvas: Canvas, active: Int, idle: Int, border: Int, cfg: OverlayConfig) {
        val mouseX = 380f
        val mouseY = 80f
        val mouseW = 150f
        val mouseH = 260f

        val body = RectF(mouseX, mouseY, mouseX + mouseW, mouseY + mouseH)
        keyPaint.color = idle
        canvas.drawRoundRect(body, 28f, 28f, keyPaint)
        borderPaint.color = border
        canvas.drawRoundRect(body, 28f, 28f, borderPaint)

        val left = RectF(mouseX + 10f, mouseY + 10f, mouseX + mouseW / 2 - 5f, mouseY + 100f)
        keyPaint.color = if (InputState.mouseLeft.get()) active else idle
        canvas.drawRoundRect(left, 16f, 16f, keyPaint)
        canvas.drawRoundRect(left, 16f, 16f, borderPaint)

        val right = RectF(mouseX + mouseW / 2 + 5f, mouseY + 10f, mouseX + mouseW - 10f, mouseY + 100f)
        keyPaint.color = if (InputState.mouseRight.get()) active else idle
        canvas.drawRoundRect(right, 16f, 16f, keyPaint)
        canvas.drawRoundRect(right, 16f, 16f, borderPaint)

        val scroll = RectF(mouseX + mouseW / 2 - 14f, mouseY + 40f, mouseX + mouseW / 2 + 14f, mouseY + 80f)
        keyPaint.color = if (InputState.mouseMiddle.get() || InputState.scrollUp.get() || InputState.scrollDown.get()) active else idle
        canvas.drawRoundRect(scroll, 7f, 7f, keyPaint)
        canvas.drawRoundRect(scroll, 7f, 7f, borderPaint)

        if (cfg.showExtraButtons) {
            val side1 = RectF(mouseX - 30f, mouseY + 80f, mouseX + 5f, mouseY + 130f)
            val side2 = RectF(mouseX - 30f, mouseY + 140f, mouseX + 5f, mouseY + 190f)
            keyPaint.color = if (InputState.mouseSide1.get()) active else idle
            canvas.drawRoundRect(side1, 8f, 8f, keyPaint)
            canvas.drawRoundRect(side1, 8f, 8f, borderPaint)
            keyPaint.color = if (InputState.mouseSide2.get()) active else idle
            canvas.drawRoundRect(side2, 8f, 8f, keyPaint)
            canvas.drawRoundRect(side2, 8f, 8f, borderPaint)
        }
    }

    private fun drawFnafBars(canvas: Canvas, active: Int, border: Int) {
        val bars = listOf(
            Triple("usage", RectF(30f, 330f, 210f, 344f), InputState.mouseLeft.get()),
            Triple("noise", RectF(30f, 385f, 210f, 399f), InputState.mouseRight.get())
        )
        for ((label, rect, on) in bars) {
            keyPaint.color = Color.parseColor("#2A2A2A")
            canvas.drawRoundRect(rect, 3f, 3f, keyPaint)
            borderPaint.color = border
            canvas.drawRoundRect(rect, 3f, 3f, borderPaint)
            if (on) {
                val fillRect = RectF(rect.left, rect.top, rect.left + rect.width() * 0.86f, rect.bottom)
                keyPaint.color = active
                canvas.drawRoundRect(fillRect, 3f, 3f, keyPaint)
            }
            smallPaint.color = Color.WHITE
            canvas.drawText(label, rect.left, rect.top - 6f, smallPaint)
        }
        textPaint.color = Color.WHITE
        textPaint.textSize = 34f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("86%", 30f, 315f, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 26f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val cfg = currentConfig()
        val baseW = if (cfg.profile == "fnaf") 800 else 580
        val baseH = if (cfg.profile == "fnaf") 500 else 560
        val w = (baseW * cfg.scale).toInt().coerceAtLeast(1)
        val h = (baseH * cfg.scale).toInt().coerceAtLeast(1)
        setMeasuredDimension(w, h)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (previewMode) return false
        InputState.setKey(keyCode, true)
        invalidate()
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (previewMode) return false
        InputState.setKey(keyCode, false)
        invalidate()
        return true
    }

    override fun onGenericMotionEvent(event: MotionEvent?): Boolean {
        if (previewMode) return super.onGenericMotionEvent(event)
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
