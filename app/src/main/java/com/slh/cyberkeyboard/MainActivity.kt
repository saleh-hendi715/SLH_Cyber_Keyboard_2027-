package com.slh.cyberkeyboard

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#171C2B"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "SLH CYBER KEYBOARD"
            textSize = 24f
            setTextColor(Color.parseColor("#38BDF8"))
            gravity = Gravity.CENTER
        }

        val sub = TextView(this).apply {
            text = "CYBER-SALEH | EDITION 2027"
            textSize = 13f
            setTextColor(Color.parseColor("#D4AF37"))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 48)
        }

        val enableBtn = makeBtn("1. تفعيل الكيبورد من الإعدادات", "#2563EB") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        val selectBtn = makeBtn("2. اختيار SLH ككيبورد أساسي", "#252D40") {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        root.addView(title)
        root.addView(sub)
        root.addView(enableBtn)
        root.addView(selectBtn)
        setContentView(root)
    }

    private fun makeBtn(label: String, bgHex: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.parseColor("#F1F5F9"))
            textSize = 16f
            background = GradientDrawable().apply {
                setColor(Color.parseColor(bgHex))
                cornerRadius = 28f
                setStroke(2, Color.parseColor("#38BDF8"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 16, 0, 16) }
            setPadding(24, 32, 24, 32)
            setOnClickListener { onClick() }
        }
    }
}
