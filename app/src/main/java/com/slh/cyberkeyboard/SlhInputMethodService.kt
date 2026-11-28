package com.slh.cyberkeyboard

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class SlhInputMethodService : InputMethodService() {

    private var lang = "ar"
    private var layer = "letters" // letters, sym1, emoji
    private var shift = false
    private lateinit var rootLayout: LinearLayout
    private lateinit var keysContainer: LinearLayout
    private lateinit var langLabel: TextView

    private val numRow = listOf("1","2","3","4","5","6","7","8","9","0")
    private val arRows = listOf(
        listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
        listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"),
        listOf("SHIFT","ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ","BACK"),
        listOf("SYM1","LANG","SPACE","EMOJI","ENTER")
    )
    private val enRows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("SHIFT","z","x","c","v","b","n","m","BACK"),
        listOf("SYM1","LANG","SPACE","EMOJI","ENTER")
    )
    private val symRows = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("@","#","$","%","&","-","+","(",")","/"),
        listOf("*","\"","'",":",";","!","?","BACK"),
        listOf("ABC","LANG","SPACE","EMOJI","ENTER")
    )
    private val emojiRows = listOf(
        listOf("😀","😂","🥰","😍","😎","🤔","😭","😡","🔥","❤️"),
        listOf("👍","👏","🙏","💪","✨","🎉","💯","🌹","🚀","👑"),
        listOf("😊","😉","🥳","😴","🤯","💔","💙","🤍","⚡","BACK"),
        listOf("ABC","LANG","SPACE","SYM1","ENTER")
    )

    override fun onCreateInputView(): View {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#171C2B"))
            setPadding(8, 12, 8, 14)
        }

        // الشريط العلوي بهوية SLH
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 4, 12, 10)
        }

        val brand = TextView(this).apply {
            text = "SLH • CYBER KEYBOARD"
            textSize = 11f
            setTextColor(Color.parseColor("#D4AF37"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        langLabel = TextView(this).apply {
            text = "العربية"
            textSize = 11f
            setTextColor(Color.parseColor("#38BDF8"))
        }

        header.addView(brand)
        header.addView(langLabel)
        rootLayout.addView(header)

        keysContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        rootLayout.addView(keysContainer)

        renderKeyboard()
        return rootLayout
    }

    private fun renderKeyboard() {
        keysContainer.removeAllViews()
        langLabel.text = if (lang == "ar") "العربية" else "English"

        if (layer == "letters") {
            keysContainer.addView(buildRow(numRow, isNumRow = true))
        }

        val rows = when (layer) {
            "sym1" -> symRows
            "emoji" -> emojiRows
            else -> if (lang == "ar") arRows else enRows
        }

        for (row in rows) {
            keysContainer.addView(buildRow(row, isNumRow = false))
        }
    }

    private fun buildRow(keys: List<String>, isNumRow: Boolean): LinearLayout {
        val rowLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 4, 0, 4) }
        }

        for (raw in keys) {
            val weight = when (raw) {
                "SPACE" -> 3.6f
                "ENTER", "BACK", "SHIFT", "SYM1", "ABC" -> 1.45f
                "LANG", "EMOJI" -> 1.15f
                else -> 1f
            }

            val label = when (raw) {
                "BACK" -> "⌫"
                "SHIFT" -> "⇧"
                "SYM1" -> "!?#"
                "ABC" -> if (lang == "ar") "أ ب ج" else "ABC"
                "LANG" -> "🌐"
                "SPACE" -> if (lang == "ar") "العربية" else "English"
                "ENTER" -> "↵"
                "EMOJI" -> "☺"
                else -> if (lang == "en" && layer == "letters" && shift) raw.uppercase() else raw
            }

            val bgHex = when (raw) {
                "ENTER" -> "#2563EB"
                "SPACE" -> "#303B52"
                "SHIFT", "SYM1", "ABC", "LANG", "EMOJI", "BACK" -> "#202A3D"
                else -> "#252D40"
            }

            val textHex = if (isNumRow) "#38BDF8" else "#F1F5F9"

            val btn = Button(this).apply {
                text = label
                isAllCaps = false
                setTextColor(Color.parseColor(textHex))
                textSize = when {
                    raw == "SPACE" -> 13f
                    raw in listOf("SYM1", "ABC") -> 12f
                    layer == "emoji" && raw !in listOf("BACK","ABC","LANG","SPACE","SYM1","ENTER") -> 20f
                    else -> 17f
                }
                setPadding(0, 0, 0, 0)
                minWidth = 0
                minimumWidth = 0
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(bgHex))
                    cornerRadius = 18f
                    setStroke(1, Color.parseColor("#3338BDF8"))
                }
                layoutParams = LinearLayout.LayoutParams(0, 125, weight).apply {
                    setMargins(3, 0, 3, 0)
                }
                setOnClickListener { handleKey(raw, label) }
            }
            rowLayout.addView(btn)
        }
        return rowLayout
    }

    private fun handleKey(raw: String, label: String) {
        val ic = currentInputConnection ?: return
        when (raw) {
            "BACK" -> ic.deleteSurroundingText(1, 0)
            "SHIFT" -> {
                shift = !shift
                renderKeyboard()
            }
            "SYM1" -> {
                layer = "sym1"
                renderKeyboard()
            }
            "EMOJI" -> {
                layer = "emoji"
                renderKeyboard()
            }
            "ABC" -> {
                layer = "letters"
                renderKeyboard()
            }
            "LANG" -> {
                lang = if (lang == "ar") "en" else "ar"
                layer = "letters"
                shift = false
                renderKeyboard()
            }
            "SPACE" -> ic.commitText(" ", 1)
            "ENTER" -> ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            else -> {
                ic.commitText(label, 1)
                if (shift && lang == "en") {
                    shift = false
                    renderKeyboard()
                }
            }
        }
    }
}
