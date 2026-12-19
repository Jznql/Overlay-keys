package com.nohboard.mobile

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private val SHIZUKU_REQ = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        status = TextView(this).apply {
            textSize = 16f
            text = "Pronto."
        }

        val btnOverlay = Button(this).apply {
            text = "1. PERMISSÃO DE SOBREPOSIÇÃO"
            setOnClickListener {
                try {
                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                        startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                        )
                    } else status.text = "Sobreposição: OK"
                } catch (t: Throwable) {
                    status.text = "Erro: ${t.javaClass.simpleName}"
                }
            }
        }

        val btnShizuku = Button(this).apply {
            text = "2. CONCEDER SHIZUKU (CAPTURA GLOBAL USB/BT)"
            setOnClickListener { requestShizuku() }
        }

        val btnNotif = Button(this).apply {
            text = "3. PERMISSÃO DE NOTIFICAÇÃO (ANDROID 13+)"
            setOnClickListener {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 2002)
                    }
                } catch (_: Throwable) { }
            }
        }

        val btnStart = Button(this).apply {
            text = "4. INICIAR OVERLAY"
            setOnClickListener {
                try {
                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                        status.text = "Conceda a permissão de sobreposição primeiro."
                        return@setOnClickListener
                    }
                    val intent = Intent(this@MainActivity, OverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(intent)
                    } else {
                        startService(intent)
                    }
                    status.text = "Overlay iniciado. Abra o jogo e teste."
                } catch (t: Throwable) {
                    status.text = "Erro ao iniciar: ${t.javaClass.simpleName}"
                }
            }
        }

        val btnStop = Button(this).apply {
            text = "5. PARAR OVERLAY"
            setOnClickListener {
                try {
                    stopService(Intent(this@MainActivity, OverlayService::class.java))
                    status.text = "Overlay parado."
                } catch (_: Throwable) { }
            }
        }

        root.addView(status)
        root.addView(btnOverlay)
        root.addView(btnShizuku)
        root.addView(btnNotif)
        root.addView(btnStart)
        root.addView(btnStop)
        setContentView(ScrollView(this).apply { addView(root) })

        if (Settings.canDrawOverlays(this)) {
            status.text = "Sobreposição: OK"
        }
    }

    private fun requestShizuku() {
        try {
            val shizukuClass = Class.forName("rikka.shizuku.Shizuku")
            val ping = shizukuClass.getMethod("pingBinder").invoke(null) as Boolean
            if (!ping) {
                status.text = "Shizuku não está rodando. Abra o app Shizuku e inicie o serviço."
                return
            }
            val preV11 = shizukuClass.getMethod("isPreV11").invoke(null) as Boolean
            if (preV11) {
                status.text = "Shizuku anterior à v11. Atualize o app Shizuku."
                return
            }
            val checkSelf = shizukuClass.getMethod("checkSelfPermission").invoke(null) as Int
            if (checkSelf == PackageManager.PERMISSION_GRANTED) {
                status.text = "Shizuku já concedido."
                return
            }
            val rationale = shizukuClass.getMethod("shouldShowRequestPermissionRationale").invoke(null) as Boolean
            if (rationale) {
                status.text = "Permissão recusada antes. Habilite no app Shizuku."
                return
            }
            shizukuClass.getMethod("requestPermission", Int::class.javaPrimitiveType).invoke(null, SHIZUKU_REQ)
        } catch (t: Throwable) {
            status.text = "Shizuku indisponível: ${t.javaClass.simpleName}"
        }
    }
}
