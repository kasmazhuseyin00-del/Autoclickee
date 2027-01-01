package com.example.fastautoclicker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val btnOverlay = Button(this).apply {
            text = "1. Overlay İzni Ver"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "2. Erişilebilirlik İzni Aç"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnOpenOverlay = Button(this).apply {
            text = "3. Paneli Aç"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                    finish()
                }
            }
        }

        val btnExit = Button(this).apply {
            text = "EXIT (Uygulamayı Kapat)"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                finishAffinity()
            }
        }

        root.addView(btnOverlay)
        root.addView(btnAccessibility)
        root.addView(btnOpenOverlay)
        root.addView(btnExit)
        setContentView(root)
    }
}
