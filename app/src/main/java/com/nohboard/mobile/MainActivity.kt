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
import rikka.shizuku.Shizuku

class MainActivity : Activity() {

    private lateinit var status: TextView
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

        val btnOverlay = Button(this).apply {
            text = "1. PERMISSÃO DE SOBREPOSIÇÃO"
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
            text = "2. CONCEDER SHIZUKU (CAPTURA GLOBAL USB/BT)"
            setOnClickListener { requestShizuku() }
        }

        val btnNotif = Button(this).apply {
            text = "3. PERMISSÃO DE NOTIFICAÇÃO (ANDROID 13+)"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 2002)
                }
            }
        }

        val btnStart = Button(this).apply {
            text = "4. INICIAR OVERLAY"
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
                status.text = "Overlay iniciado. Abra o jogo e teste."
            }
        }

        val btnStop = Button(this).apply {
            text = "5. PARAR OVERLAY"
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
