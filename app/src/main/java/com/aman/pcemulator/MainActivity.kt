package com.aman.pcemulator

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#050814"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val title = TextView(this).apply {
            text = "AMAN PC EMULATOR"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#22D3EE"))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Native Game Launcher & Floating Keymap Overlay"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 48)
        }

        root.addView(title)
        root.addView(subtitle)

        root.addView(makeGameButton("PLAY BGMI / PUBG Mobile", "com.pubg.imobile", "#06B6D4"))
        root.addView(makeGameButton("PLAY Free Fire MAX", "com.dts.freefiremax", "#10B981"))
        root.addView(makeGameButton("PLAY Free Fire India", "com.garena.game.ffi", "#F59E0B"))

        val stopBtn = Button(this).apply {
            text = "STOP FLOATING KEYMAP"
            setTextColor(Color.WHITE)
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            background = roundedBg("#EF4444", 24f)
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                Toast.makeText(this@MainActivity, "Overlay Stopped", Toast.LENGTH_SHORT).show()
            }
        }
        val stopParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 48 }
        root.addView(stopBtn, stopParams)

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun makeGameButton(label: String, packageName: String, hexColor: String): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.parseColor("#021319"))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(hexColor, 28f)
            setPadding(32, 36, 32, 36)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 28 }
            setOnClickListener {
                launchWithOverlay(packageName)
            }
        }
    }

    private fun launchWithOverlay(packageName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Allow 'Display over other apps' permission first",
                Toast.LENGTH_LONG
            ).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }

        startService(Intent(this, OverlayService::class.java))

        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "Game not installed! Opening Play Store...", Toast.LENGTH_SHORT).show()
            val storeIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            )
            startActivity(storeIntent)
        }
    }

    private fun roundedBg(hex: String, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(hex))
            cornerRadius = radius
        }
    }
}
