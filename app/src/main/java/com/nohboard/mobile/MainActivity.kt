// language: Kotlin, file: MainActivity.kt, target: Android API 26+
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
            textSize = 15f
            text = "Pronto."
        }

        val btnOverlay = Button(this).apply {
            text = "1. Permissão de sobreposição"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } else status.text = "Sobreposição: OK"
            }
        }

        val btnShizuku = Button(this).apply {
            text = "2. Conceder Shizuku (captura global USB/BT)"
            setOnClickListener { requestShizuku() }
        }

        val btnNotif = Button(this).apply {
            text = "3. Permissão de notificação (Android 13+)"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 2002)
                }
            }
        }

        val btnStart = Button(this).apply {
            text = "4. Iniciar Overlay"
            setOnClickListener {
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
                status.text = "Overlay iniciado. Conecte teclado/mouse USB ou Bluetooth."
            }
        }

        val btnStop = Button(this).apply {
            text = "5. Parar Overlay"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                status.text = "Overlay parado."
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
            val shizuku = Class.forName("rikka.shizuku.Shizuku")
            val pingBinder = shizuku.getMethod("pingBinder").invoke(null) as Boolean
            if (!pingBinder) {
                status.text = "Shizuku não está rodando. Abra o app Shizuku e inicie o serviço primeiro."
                return
            }
            val getVersion = shizuku.getMethod("getVersion").invoke(null) as Int
            if (getVersion < 11000) {
                status.text = "Shizuku versão antiga (mínimo v11)."
                return
            }
            val checkSelf = shizuku.getMethod("checkSelfPermission").invoke(null) as Int
            if (checkSelf == PackageManager.PERMISSION_GRANTED) {
                status.text = "Shizuku já concedido."
                return
            }
            val shouldRationale = shizuku.getMethod("shouldShowRequestPermissionRationale").invoke(null) as Boolean
            if (shouldRationale) {
                status.text = "Permissão Shizuku recusada antes. Vá nas configurações do Shizuku e libere."
                return
            }
            val reqPermission = shizuku.getMethod("requestPermission", Int::class.javaPrimitiveType)
            reqPermission.invoke(null, SHIZUKU_REQ)
            status.text = "Solicitação Shizuku enviada. Confirme no diálogo."
        } catch (t: Throwable) {
            status.text = "Shizuku indisponível neste aparelho (${t.javaClass.simpleName}). O overlay funciona sem ele, mas só captura com o app em foco."
        }
    }
}
