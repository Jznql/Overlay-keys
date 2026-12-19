package com.nohboard.mobile

import android.content.Context
import android.graphics.Color

data class OverlayConfig(
    var profile: String = "fnaf",
    var scale: Float = 1.0f,
    var alpha: Float = 0.88f,
    var activeColor: Int = Color.parseColor("#C8B400"),
    var idleColor: Int = Color.parseColor("#1A1A1A"),
    var borderColor: Int = Color.WHITE,
    var borderWidth: Float = 3f,
    var showStatus: Boolean = true,
    var showExtraButtons: Boolean = true,
    var posX: Int = 60,
    var posY: Int = 80
) {
    fun save(ctx: Context) {
        val p = ctx.getSharedPreferences("overlay_cfg", Context.MODE_PRIVATE).edit()
        p.putString("profile", profile)
        p.putFloat("scale", scale)
        p.putFloat("alpha", alpha)
        p.putInt("activeColor", activeColor)
        p.putInt("idleColor", idleColor)
        p.putInt("borderColor", borderColor)
        p.putFloat("borderWidth", borderWidth)
        p.putBoolean("showStatus", showStatus)
        p.putBoolean("showExtraButtons", showExtraButtons)
        p.putInt("posX", posX)
        p.putInt("posY", posY)
        p.apply()
    }

    fun pushLive() {
        InputState.liveConfig = this.copy()
    }

    companion object {
        fun load(ctx: Context): OverlayConfig {
            val p = ctx.getSharedPreferences("overlay_cfg", Context.MODE_PRIVATE)
            return OverlayConfig(
                profile = p.getString("profile", "fnaf") ?: "fnaf",
                scale = p.getFloat("scale", 1.0f),
                alpha = p.getFloat("alpha", 0.88f),
                activeColor = p.getInt("activeColor", Color.parseColor("#C8B400")),
                idleColor = p.getInt("idleColor", Color.parseColor("#1A1A1A")),
                borderColor = p.getInt("borderColor", Color.WHITE),
                borderWidth = p.getFloat("borderWidth", 3f),
                showStatus = p.getBoolean("showStatus", true),
                showExtraButtons = p.getBoolean("showExtraButtons", true),
                posX = p.getInt("posX", 60),
                posY = p.getInt("posY", 80)
            )
        }
    }
}
