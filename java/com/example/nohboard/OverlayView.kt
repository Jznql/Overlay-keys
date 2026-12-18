package com.example.nohboard

import android.content.Context
import android.graphics.*
import android.view.View

var pressedKeys: MutableSet<Int> = mutableSetOf()
        set(value) { field = value; invalidate() }

    var mouseButtons: MutableSet<Int> = mutableSetOf() // 0=left, 1=right, 2=middle, 3=side
        set(value) { field = value; invalidate() }

    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val fillIdle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#202020")
        style = Paint.Style.FILL
    }
    private val fillActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C9C43E")
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    
    private val keys = listOf(
        
        Key("~", 0.04f, 0.05f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_GRAVE),
        Key("1", 0.16f, 0.05f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_1),
        Key("2", 0.28f, 0.05f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_2),
        Key("3", 0.40f, 0.05f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_3),
        Key("4", 0.52f, 0.05f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_4),
        Key("5", 0.64f, 0.05f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_5),
        
        Key("TAB", 0.04f, 0.21f, 0.14f, 0.14f, android.view.KeyEvent.KEYCODE_TAB),
        Key("Q", 0.20f, 0.21f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_Q),
        Key("W", 0.32f, 0.21f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_W),
        Key("E", 0.44f, 0.21f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_E),
        Key("R", 0.56f, 0.21f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_R),
        Key("T", 0.68f, 0.21f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_T),
        
        Key("A", 0.14f, 0.37f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_A),
        Key("S", 0.26f, 0.37f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_S),
        Key("D", 0.38f, 0.37f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_D),
        Key("F", 0.50f, 0.37f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_F),
        Key("G", 0.62f, 0.37f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_G),
        
        Key("SHIFT", 0.04f, 0.53f, 0.18f, 0.14f, android.view.KeyEvent.KEYCODE_SHIFT_LEFT),
        Key("Z", 0.24f, 0.53f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_Z),
        Key("X", 0.36f, 0.53f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_X),
        Key("C", 0.48f, 0.53f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_C),
        Key("V", 0.60f, 0.53f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_V),
        Key("B", 0.72f, 0.53f, 0.10f, 0.14f, android.view.KeyEvent.KEYCODE_B),
        
        Key("CTRL", 0.04f, 0.69f, 0.14f, 0.14f, android.view.KeyEvent.KEYCODE_CTRL_LEFT),
        Key("ALT", 0.22f, 0.69f, 0.14f, 0.14f, android.view.KeyEvent.KEYCODE_ALT_LEFT)
    )

    private data class Key(
        val label: String, val x: Float, val y: Float,
        val w: Float, val h: Float, val code: Int
    )

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val W = width.toFloat(); val H = height.toFloat()

        
        for (k in keys) {
            val left = k.x * W; val top = k.y * H
            val right = left + k.w * W; val bottom = top + k.h * H
            val rect = RectF(left, top, right, bottom)
            canvas.drawRoundRect(rect, 12f, 12f,
                if (pressedKeys.contains(k.code)) fillActive else fillIdle)
            canvas.drawRoundRect(rect, 12f, 12f, stroke)
            canvas.drawText(k.label, rect.centerX(), rect.centerY() + 11f, textPaint)
        }

        val mx = 0.80f * W; val my = 0.08f * H
        val mw = 0.18f * W; val mh = 0.77f * H

        
        val body = RectF(mx, my + mh * 0.25f, mx + mw, my + mh)
        canvas.drawRoundRect(body, 40f, 40f, fillIdle)
        canvas.drawRoundRect(body, 40f, 40f, stroke)

        val leftBtn = RectF(mx, my, mx + mw * 0.45f, my + mh * 0.30f)
        canvas.drawRoundRect(leftBtn, 30f, 30f,
            if (mouseButtons.contains(0)) fillActive else fillIdle)
        canvas.drawRoundRect(leftBtn, 30f, 30f, stroke)

        val rightBtn = RectF(mx + mw * 0.55f, my, mx + mw, my + mh * 0.30f)
        canvas.drawRoundRect(rightBtn, 30f, 30f,
            if (mouseButtons.contains(1)) fillActive else fillIdle)
        canvas.drawRoundRect(rightBtn, 30f, 30f, stroke)

        val scroll = RectF(mx + mw * 0.42f, my + mh * 0.06f, mx + mw * 0.58f, my + mh * 0.22f)
        canvas.drawRoundRect(scroll, 20f, 20f,
            if (mouseButtons.contains(2)) fillActive else fillIdle)
        canvas.drawRoundRect(scroll, 20f, 20f, stroke)

        val side1 = RectF(mx - mw * 0.12f, my + mh * 0.45f, mx - mw * 0.02f, my + mh * 0.55f)
        canvas.drawRoundRect(side1, 8f, 8f,
            if (mouseButtons.contains(3)) fillActive else fillIdle)
        canvas.drawRoundRect(side1, 8f, 8f, stroke)
        val side2 = RectF(mx - mw * 0.12f, my + mh * 0.58f, mx - mw * 0.02f, my + mh * 0.68f)
        canvas.drawRoundRect(side2, 8f, 8f,
            if (mouseButtons.contains(4)) fillActive else fillIdle)
        canvas.drawRoundRect(side2, 8f, 8f, stroke)
    }
}
