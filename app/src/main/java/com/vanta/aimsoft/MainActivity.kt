package com.vanta.aimsoft

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var ratioText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        layout.addView(TextView(this).apply {
            text = "AimSoft"
            textSize = 26f
            setTextColor(0xFF00FF88.toInt())
        })

        layout.addView(TextView(this).apply {
            text = "Can thiệp ngoài game. Không root.\nChỉ chạy khi Free Fire mở."
            textSize = 14f
            setTextColor(0xFFAAAAAA.toInt())
            setPadding(0, 16, 0, 32)
        })

        statusText = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 8, 0, 24)
        }
        layout.addView(statusText)

        layout.addView(Button(this).apply {
            text = "1. Cấp quyền Overlay"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    ))
                }
                refreshStatus()
            }
        })

        layout.addView(Button(this).apply {
            text = "2. Bật Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })

        layout.addView(Button(this).apply {
            text = "3. Mở Free Fire"
            setOnClickListener {
                val ff = packageManager.getLaunchIntentForPackage("com.dts.freefireth")
                val ffMax = packageManager.getLaunchIntentForPackage("com.dts.freefiremax")
                when {
                    ff != null -> startActivity(ff)
                    ffMax != null -> startActivity(ffMax)
                }
            }
        })

        layout.addView(TextView(this).apply {
            text = "Lực đẩy phụ khi kéo (0.2 mềm – 1.0 mạnh)"
            textSize = 13f
            setTextColor(0xFFAAAAAA.toInt())
            setPadding(0, 32, 0, 8)
        })

        ratioText = TextView(this).apply {
            text = "Đang đặt: ${Prefs.boost(this@MainActivity)}"
            textSize = 13f
            setTextColor(0xFF00FF88.toInt())
        }
        layout.addView(ratioText)

        layout.addView(SeekBar(this).apply {
            max = 80
            progress = ((Prefs.boost(this@MainActivity) - 0.2f) / 0.8f * 80).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    val v = 0.2f + (p / 80f) * 0.8f
                    Prefs.setBoost(this@MainActivity, v)
                    ratioText.text = "Đang đặt: ${"%.2f".format(v)}"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        })

        setContentView(ScrollView(this).apply { addView(layout) })

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }

        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val overlay = Settings.canDrawOverlays(this)
        val access = AimService.instance != null
        statusText.text = buildString {
            append("Overlay: ")
            append(if (overlay) "ĐÃ CẤP" else "CHƯA CẤP")
            append("  |  Accessibility: ")
            append(if (access) "ĐANG CHẠY" else "CHƯA BẬT")
        }
    }
}
