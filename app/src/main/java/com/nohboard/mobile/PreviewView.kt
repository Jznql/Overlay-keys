package com.nohboard.mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View

class PreviewView(context: Context) : View(context) {

    private var cfg = OverlayConfig.load(context)
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 18f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    data class K(val label: String, val x: Float, val y: Float, val w: Float, val h: Float)

    private val fnaf: List<K> = listOf(
        K("1", 130f, 10f, 40f, 40f), K("2", 175f, 10f, 40f, 40f), K("3", 220f, 10f, 40f, 40f),
        K("4", 265f, 10f, 40f, 40f), K("5", 310f, 10f, 40f, 40f), K("6", 355f, 10f, 40f, 40f),
        K("W", 130f, 55f, 40f, 40f), K("0", 355f, 55f, 40f, 40f),
        K("A", 130f, 100f, 40f, 40f), K("S", 175f, 100f, 40f, 40f), K("D", 220f, 100f, 40f, 40f),
        K("F", 265f, 100f, 40f, 40f), K("L", 355f, 100f, 40f, 40f), K("Ent", 400f, 100f, 60f, 40f),
        K("Z", 130f, 145f, 40f, 40f), K("X", 175f, 145f, 40f, 40f), K("C", 220f, 145f, 40f, 40f),
        K("SP", 130f, 190f, 125f, 35f)
    )

    private val compact: List<K> = listOf(
        K("W", 40f, 20f, 55f, 55f),
        K("A", 10f, 80f, 55f, 55f), K("S", 70f, 80f, 55f, 55f), K("D", 130f, 80f, 55f, 55f),
        K("SH", 10f, 140f, 65f, 45f), K("CT", 80f, 140f, 60f, 45f), K("AL", 145f, 140f, 55f, 45f),
        K("SP", 40f, 190f, 155f, 40f)
    )

    fun update(newCfg: OverlayConfig) {
        cfg = newCfg
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val active = cfg.activeColor
        val idle = cfg.idleColor
        val border = cfg.borderColor

        borderPaint.color = border
        val keys = if (cfg.profile == "compact") compact else fnaf

        for (k in keys) {
            val r = RectF(k.x, k.y, k.x + k.w, k.y + k.h)
            keyPaint.color = idle
            canvas.drawRoundRect(r, 5f, 5f, keyPaint)
            canvas.drawRoundRect(r, 5f, 5f, borderPaint)
            val ty = r.centerY() + textPaint.textSize / 3
            canvas.drawText(k.label, r.centerX(), ty, textPaint)
        }

        if (cfg.profile == "fnaf") {
            val mx = 10f; val my = 20f; val mw = 80f; val mh = 120f
            val body = Path().apply {
                moveTo(mx + 12f, my); lineTo(mx + mw - 12f, my)
                quadTo(mx + mw, my, mx + mw, my + 15f)
                lineTo(mx + mw, my + mh - 20f)
                quadTo(mx + mw, my + mh, mx + mw - 15f, my + mh)
                lineTo(mx + 15f, my + mh)
                quadTo(mx, my + mh, mx, my + mh - 20f)
                lineTo(mx, my + 15f)
                quadTo(mx, my, mx + 12f, my)
                close()
            }
            keyPaint.color = idle
            canvas.drawPath(body, keyPaint)
            canvas.drawPath(body, borderPaint)

            val left = RectF(mx + 3f, my + 20f, mx + mw / 2 - 4f, my + 65f)
            val right = RectF(mx + mw / 2 + 4f, my + 20f, mx + mw - 3f, my + 65f)
            val scroll = RectF(mx + mw / 2 - 7f, my + 35f, mx + mw / 2 + 7f, my + 65f)
            keyPaint.color = idle
            canvas.drawRoundRect(left, 8f, 8f, keyPaint); canvas.drawRoundRect(left, 8f, 8f, borderPaint)
            canvas.drawRoundRect(right, 8f, 8f, keyPaint); canvas.drawRoundRect(right, 8f, 8f, borderPaint)
            keyPaint.color = active.copyAlpha(80)
            canvas.drawRoundRect(scroll, 5f, 5f, keyPaint); canvas.drawRoundRect(scroll, 5f, 5f, borderPaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.textSize = 16f
            canvas.drawText("86%", mx, my + mh + 30f, textPaint)
            textPaint.textSize = 12f
            canvas.drawText("usage", mx, my + mh + 48f, textPaint)
            canvas.drawText("noise", mx, my + mh + 68f, textPaint)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = 18f
        } else {
            val mx = 215f; val my = 20f; val mw = 90f; val mh = 180f
            val body = RectF(mx, my, mx + mw, my + mh)
            keyPaint.color = idle; canvas.drawRoundRect(body, 20f, 20f, keyPaint)
            canvas.drawRoundRect(body, 20f, 20f, borderPaint)
            val left = RectF(mx + 8f, my + 8f, mx + mw / 2 - 4f, my + 70f)
            val right = RectF(mx + mw / 2 + 4f, my + 8f, mx + mw - 8f, my + 70f)
            keyPaint.color = idle
            canvas.drawRoundRect(left, 10f, 10f, keyPaint); canvas.drawRoundRect(left, 10f, 10f, borderPaint)
            canvas.drawRoundRect(right, 10f, 10f, keyPaint); canvas.drawRoundRect(right, 10f, 10f, borderPaint)
            val scroll = RectF(mx + mw / 2 - 10f, my + 25f, mx + mw / 2 + 10f, my + 60f)
            keyPaint.color = active.copyAlpha(80)
            canvas.drawRoundRect(scroll, 5f, 5f, keyPaint); canvas.drawRoundRect(scroll, 5f, 5f, borderPaint)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(480, 300)
    }

    private fun Int.copyAlpha(a: Int): Int = (this and 0x00FFFFFF) or (a shl 24)
}
