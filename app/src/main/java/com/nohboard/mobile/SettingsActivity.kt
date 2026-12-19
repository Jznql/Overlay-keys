package com.nohboard.mobile

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class SettingsActivity : Activity() {

    private lateinit var cfg: OverlayConfig
    private lateinit var preview: PreviewView
    private lateinit var activeHex: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cfg = OverlayConfig.load(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Configuração do Overlay"
            textSize = 20f
        }
        root.addView(title)

        preview = PreviewView(this)
        root.addView(preview)

        val btnFnaf = Button(this).apply {
            text = "Perfil FNAF"
            setOnClickListener { cfg.profile = "fnaf"; applyLive() }
        }
        val btnCompact = Button(this).apply {
            text = "Perfil Compacto (WASD)"
            setOnClickListener { cfg.profile = "compact"; applyLive() }
        }
        root.addView(btnFnaf)
        root.addView(btnCompact)

        root.addView(TextView(this).apply { text = "Escala" })
        val scaleSb = SeekBar(this).apply {
            max = 150
            progress = ((cfg.scale - 0.5f) * 100).toInt().coerceIn(0, 150)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    cfg.scale = 0.5f + value / 100f
                    applyLive()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        root.addView(scaleSb)

        root.addView(TextView(this).apply { text = "Opacidade" })
        val alphaSb = SeekBar(this).apply {
            max = 100
            progress = (cfg.alpha * 100).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    cfg.alpha = value / 100f
                    applyLive()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        root.addView(alphaSb)

        activeHex = TextView(this).apply {
            text = String.format("#%06X", 0xFFFFFF and cfg.activeColor)
            textSize = 18f
        }
        root.addView(activeHex)

        val colors = listOf("#C8B400", "#E53935", "#00E5FF", "#43A047", "#FFFFFF", "#FF9800", "#9C27B0", "#F06292")
        for (c in colors) {
            root.addView(Button(this).apply {
                text = c
                setOnClickListener {
                    cfg.activeColor = Color.parseColor(c)
                    activeHex.text = c
                    applyLive()
                }
            })
        }

        root.addView(TextView(this).apply { text = "Espessura da borda" })
        val borderSb = SeekBar(this).apply {
            max = 80
            progress = (cfg.borderWidth * 10).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    cfg.borderWidth = value / 10f
                    applyLive()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        root.addView(borderSb)

        root.addView(Button(this).apply {
            text = "Alternar Status de Conexão"
            setOnClickListener {
                cfg.showStatus = !cfg.showStatus
                applyLive()
            }
        })

        root.addView(Button(this).apply {
            text = "Alternar Botões Laterais"
            setOnClickListener {
                cfg.showExtraButtons = !cfg.showExtraButtons
                applyLive()
            }
        })

        root.addView(Button(this).apply {
            text = "Centralizar Overlay"
            setOnClickListener {
                cfg.posX = 40
                cfg.posY = 120
                applyLive()
            }
        })

        root.addView(Button(this).apply {
            text = "Voltar"
            setOnClickListener { finish() }
        })

        setContentView(ScrollView(this).apply { addView(root) })
        preview.update(cfg)
    }

    private fun applyLive() {
        cfg.save(this)
        cfg.pushLive()
        preview.update(cfg)
        val intent = android.content.Intent("com.nohboard.mobile.CONFIG_CHANGED")
        sendBroadcast(intent)
    }
}
