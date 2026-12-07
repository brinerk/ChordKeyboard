package com.example.chordkeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = (16 * resources.displayMetrics.density).toInt()
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(p, p, p, p) }
        fun btn(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() } }.also { col.addView(it) }
        col.addView(TextView(this).apply { text = "Chord Keyboard"; textSize = 24f })
        btn("1. Enable keyboard") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        btn("2. Switch to Chord Keyboard") { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        col.addView(TextView(this).apply { text = "Layout"; textSize = 18f; setPadding(0, p, 0, 0) })
        col.addView(RadioGroup(this).apply {
            Layouts.names.forEachIndexed { i, t -> addView(RadioButton(context).apply { text = t; id = 100 + i }) }
            check(100 + prefs.getInt("layout", 0))
            setOnCheckedChangeListener { _, id -> prefs.edit().putInt("layout", id - 100).apply() }
        })
        col.addView(EditText(this).apply { hint = "Try typing here" })
        col.addView(TextView(this).apply {
            text = """
Left thumb alone: tap ␣ | up A | down O | inner I | outer ⌫
Right thumb alone: tap E | up T | down N | inner S | outer H
(inner = toward screen centre)

Hold LEFT thumb, flick RIGHT: up R | down D | inner L | outer W
Hold RIGHT thumb, flick LEFT: up C | down U | inner M | outer F
Both thumbs tap: Enter

Both flick together (left, right):
up,up G | down,down Y | outer,inner P | inner,outer B
inner,inner V | outer,outer K | up,down J | down,up X
up,inner Q | down,inner Z | inner,up . | inner,down ,
outer,up ' | outer,down ? | up,outer Shift | down,outer 123/ABC

EASY MOTIONS layout (same-axis two-thumb flicks = top letters):
taps: Left ␣ | Right E | both ⌫
both flick (left,right): converge T | up,up A | down,down O
both left I | both right N | up,down S | down,up H | diverge R
Single flicks - left: up D | down L | inner U | outer .
right: up C | down M | inner W | outer ,
Hold left + flick right: F G Y P (up/down/inner/outer)
Hold right + flick left: B V K Enter
Perpendicular (left,right): up,inner J | down,inner X | up,outer Q | down,outer Z
inner,up Shift | inner,down ' | outer,up 123 | outer,down ?

Touch down with one thumb and the other pad's labels change live to show the chord.""".trimIndent()
            setPadding(0, p, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(col) })
    }
}
