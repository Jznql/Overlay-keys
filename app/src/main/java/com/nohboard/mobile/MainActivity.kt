package com.nohboard.mobile

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import rikka.shizuku.Shizuku

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var cfg: OverlayConfig
    private val SHIZUKU_REQ = 1001

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_REQ) {
                status.text = if (grantResult == PackageManager.PERMISSION_GRANTED)
                    "Shizuku concedido. Inicie o overlay."
                else
                    "Shizuku negado."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cfg = OverlayConfig.load(this)

        try {
            Shizuku.addRequestPermissionResultListener(permissionListener)
        } catch (_: Throwable) { }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        status = TextView(this).apply {
            textSize = 16f
            text = "Pronto."
        }
        root.addView(status)

        root.addView(Button(this).apply {
            text = "1. PERMISSÃO DE SOBREPOSIÇÃO"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else status.text = "Sobreposição: OK"
            }
        })

        root.addView(Button(this).apply {
            text = "2. CONCEDER SHIZUKU (CAPTURA GLOBAL USB/BT)"
            setOnClickListener { requestShizuku() }
        })

        root.addView(Button(this).apply {
            text = "3. PERMISSÃO DE NOTIFICAÇÃO (ANDROID 13+)"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 2002)
                }
            }
        })

        root.addView(Button(this).apply {
            text = "4. INICIAR OVERLAY"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    status.text = "Conceda a permissão de sobreposição primeiro."
                    return@setOnClickListener
                }
                val intent = Intent(this@MainActivity, OverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
                status.text = "Overlay iniciado."
            }
        })

        root.addView(Button(this).apply {
            text = "5. PARAR OVERLAY"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                status.text = "Overlay parado."
            }
        })

        root.addView(Button(this).apply {
            text = "6. REINICIAR OVERLAY (aplicar config)"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                val intent = Intent(this@MainActivity, OverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
                status.text = "Config aplicada."
            }
        })

        root.addView(TextView(this).apply {
            text = "PERFIL"
            textSize = 14f
            setPadding(0, 32, 0, 8)
        })

        val profiles = arrayOf("fnaf", "compact")
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, profiles)
            setSelection(if (cfg.profile == "compact") 1 else 0)
        }
        root.addView(spinner)

        root.addView(TextView(this).apply { text = "ESCALA (tamanho)" })
        root.addView(SeekBar(this).apply {
            max = 200
            progress = ((cfg.scale - 0.5f) * 100).toInt().coerceIn(0, 200)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    cfg.scale = 0.5f + value / 100f
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        root.addView(TextView(this).apply { text = "OPACIDADE" })
        root.addView(SeekBar(this).apply {
            max = 100
            progress = (cfg.alpha * 100).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    cfg.alpha = value / 100f
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        root.addView(TextView(this).apply { text = "COR ATIVA (hex)" })
        val activeHex = TextView(this).apply { text = "#C8B400"; textSize = 18f }
        root.addView(activeHex)
        root.addView(Button(this).apply {
            text = "AMARELO NOHBORD"
            setOnClickListener {
                cfg.activeColor = Color.parseColor("#C8B400")
                activeHex.text = "#C8B400"
            }
        })
        root.addView(Button(this).apply {
            text = "VERMELHO"
            setOnClickListener {
                cfg.activeColor = Color.parseColor("#E53935")
                activeHex.text = "#E53935"
            }
        })
        root.addView(Button(this).apply {
            text = "CIANO"
            setOnClickListener {
                cfg.activeColor = Color.parseColor("#00E5FF")
                activeHex.text = "#00E5FF"
            }
        })
        root.addView(Button(this).apply {
            text = "VERDE"
            setOnClickListener {
                cfg.activeColor = Color.parseColor("#43A047")
                activeHex.text = "#43A047"
            }
        })
        root.addView(Button(this).apply {
            text = "BRANCO"
            setOnClickListener {
                cfg.activeColor = Color.WHITE
                activeHex.text = "#FFFFFF"
            }
        })

        root.addView(TextView(this).apply { text = "ESPESSURA DA BORDA" })
        root.addView(SeekBar(this).apply {
            max = 80
            progress = (cfg.borderWidth * 10).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    cfg.borderWidth = value / 10f
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        root.addView(Button(this).apply {
            text = if (cfg.showStatus) "STATUS: LIGADO (toque para desligar)" else "STATUS: DESLIGADO (toque para ligar)"
            setOnClickListener {
                cfg.showStatus = !cfg.showStatus
                text = if (cfg.showStatus) "STATUS: LIGADO (toque para desligar)" else "STATUS: DESLIGADO (toque para ligar)"
            }
        })

        root.addView(Button(this).apply {
            text = if (cfg.showExtraButtons) "LATERAIS: LIGADO (toque para desligar)" else "LATERAIS: DESLIGADO (toque para ligar)"
            setOnClickListener {
                cfg.showExtraButtons = !cfg.showExtraButtons
                text = if (cfg.showExtraButtons) "LATERAIS: LIGADO (toque para desligar)" else "LATERAIS: DESLIGADO (toque para ligar)"
            }
        })

        root.addView(Button(this).apply {
            text = "SALVAR CONFIGURAÇÃO"
            setOnClickListener {
                cfg.profile = profiles[spinner.selectedItemPosition]
                cfg.save(this@MainActivity)
                status.text = "Config salva. Toque em 6 para aplicar."
            }
        })

        setContentView(ScrollView(this).apply { addView(root) })

        if (Settings.canDrawOverlays(this)) {
            status.text = "Sobreposição: OK"
        }
    }

    private fun requestShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                status.text = "Shizuku não está rodando. Abra o app Shizuku e inicie o serviço."
                return
            }
            if (Shizuku.isPreV11()) {
                status.text = "Shizuku anterior à v11. Atualize o app Shizuku."
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                status.text = "Shizuku já concedido."
                return
            }
            if (Shizuku.shouldShowRequestPermissionRationale()) {
                status.text = "Permissão recusada antes. Habilite no app Shizuku."
                return
            }
            Shizuku.requestPermission(SHIZUKU_REQ)
        } catch (t: Throwable) {
            status.text = "Shizuku indisponível: ${t.javaClass.simpleName}"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try { Shizuku.removeRequestPermissionResultListener(permissionListener) } catch (_: Throwable) { }
    }
}
