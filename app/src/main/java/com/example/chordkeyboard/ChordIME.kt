package com.example.chordkeyboard

import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class ChordIME : InputMethodService() {
    private var shift = false
    private var sym = false
    private lateinit var chord: ChordView
    private lateinit var chips: List<TextView>
    private var sugg = listOf<String>()
    private var prefixLen = 0

    override fun onCreateInputView(): View {
        val d = resources.displayMetrics.density
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFF1B1B1F.toInt()) }
        val strip = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chips = List(3) { i ->
            TextView(this).apply {
                gravity = Gravity.CENTER; setTextColor(0xFFFFFFFF.toInt()); textSize = 18f
                setOnClickListener { pick(i) }
            }
        }
        chips.forEach { strip.addView(it, LinearLayout.LayoutParams(0, (44 * d).toInt(), 1f)) }
        chord = ChordView(this).also { it.onAction = ::handle }
        root.addView(strip)
        root.addView(chord, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (230 * d).toInt()))
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        chord.layoutId = getSharedPreferences("prefs", MODE_PRIVATE).getInt("layout", 0)
        shift = false; sym = false; sync(); refresh()
    }

    private fun sync() { chord.shift = shift; chord.symbols = sym; chord.invalidate() }

    private fun handle(a: String) {
        val ic = currentInputConnection ?: return
        when (a) {
            "⇧" -> shift = !shift
            "123", "ABC" -> sym = !sym
            "⌫" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            "⏎" -> {
                val opts = currentInputEditorInfo?.imeOptions ?: 0
                val act = opts and EditorInfo.IME_MASK_ACTION
                if (opts and EditorInfo.IME_FLAG_NO_ENTER_ACTION == 0 &&
                    act != EditorInfo.IME_ACTION_NONE && act != EditorInfo.IME_ACTION_UNSPECIFIED
                ) ic.performEditorAction(act) else sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
            else -> {
                val isLetter = a.length == 1 && a[0].isLetter()
                ic.commitText(if (shift && isLetter) a.uppercase() else a, 1)
                if (isLetter) shift = false
            }
        }
        sync(); refresh()
    }

    private fun refresh() {
        val before = currentInputConnection?.getTextBeforeCursor(24, 0)?.toString() ?: ""
        val prefix = before.takeLastWhile { it.isLetter() }
        prefixLen = prefix.length
        val cap = prefix.firstOrNull()?.isUpperCase() == true
        sugg = if (prefix.isEmpty()) emptyList()
        else Words.list.filter { it.startsWith(prefix.lowercase()) }.take(3)
            .map { if (cap) it.replaceFirstChar { c -> c.uppercase() } else it }
        chips.forEachIndexed { i, t -> t.text = sugg.getOrNull(i) ?: "" }
    }

    private fun pick(i: Int) {
        val w = sugg.getOrNull(i) ?: return
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(prefixLen, 0)
        ic.commitText("$w ", 1)
        refresh()
    }
}
