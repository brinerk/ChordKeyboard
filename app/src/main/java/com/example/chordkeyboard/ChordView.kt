package com.example.chordkeyboard

import android.content.Context
import android.graphics.*
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

class ChordView(ctx: Context) : View(ctx) {
    var onAction: (String) -> Unit = {}
    var symbols = false
    var layoutId = 0
    var shift = false

    private class Side(val left: Boolean) {
        var id = -1
        var sx = 0f; var sy = 0f; var cx = 0f; var cy = 0f
        var pending: G? = null   // released first, waiting for partner thumb
        var used = false         // acted as a held modifier
        val active get() = id != -1
        fun disp() = hypot(cx - sx, cy - sy)
    }

    private val L = Side(true)
    private val R = Side(false)
    private val d = resources.displayMetrics.density
    private val thresh = 24 * d

    private val padPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2C2C34.toInt() }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2 * d; color = 0xFF4A4A57.toInt() }
    private val hiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF4F8CFF.toInt() }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88FFFFFF.toInt() }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textAlign = Paint.Align.CENTER }

    private fun side(x: Float) = if (x < width / 2f) L else R
    private fun other(s: Side) = if (s === L) R else L
    private fun sideById(id: Int) = if (L.id == id) L else if (R.id == id) R else null

    private fun classify(s: Side): G {
        val dx = s.cx - s.sx; val dy = s.cy - s.sy
        if (hypot(dx, dy) < thresh) return G.TAP
        return if (abs(dx) > abs(dy)) {
            if ((dx > 0) == s.left) G.INNER else G.OUTER
        } else if (dy < 0) G.UP else G.DOWN
    }

    private fun live(s: Side): G? = if (s.active) classify(s) else null

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex
                val s = side(e.getX(i))
                if (!s.active) {
                    s.id = e.getPointerId(i)
                    s.sx = e.getX(i); s.sy = e.getY(i); s.cx = s.sx; s.cy = s.sy
                    s.pending = null; s.used = false
                }
            }
            MotionEvent.ACTION_MOVE -> for (i in 0 until e.pointerCount) {
                sideById(e.getPointerId(i))?.let { it.cx = e.getX(i); it.cy = e.getY(i) }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val i = e.actionIndex
                sideById(e.getPointerId(i))?.let { it.cx = e.getX(i); it.cy = e.getY(i); release(it) }
            }
            MotionEvent.ACTION_CANCEL -> { for (s in listOf(L, R)) { s.id = -1; s.pending = null; s.used = false } }
        }
        invalidate()
        return true
    }

    private fun release(s: Side) {
        val g = classify(s)
        s.id = -1
        val o = other(s)
        if (o.active) {
            if (g == G.TAP) {
                if (o.used) { o.used = true; emitPair(s, g, o, G.TAP) } else s.pending = G.TAP
            } else if (o.disp() >= thresh) {
                s.pending = g                       // other thumb is mid-flick: simultaneous flick
            } else {
                emitPair(s, g, o, G.TAP); o.used = true   // other thumb is a held tap modifier
            }
        } else {
            val p = o.pending
            when {
                p != null -> { o.pending = null; emitPair(s, g, o, p) }
                s.used -> s.used = false
                else -> if (s.left) emit(g, null) else emit(null, g)
            }
        }
    }

    private fun emitPair(a: Side, ga: G, b: Side, gb: G) =
        if (a.left) emit(ga, gb) else emit(gb, ga)

    private fun emit(l: G?, r: G?) {
        val a = Layouts.lookup(layoutId, l, r, symbols) ?: return
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onAction(a)
    }

    // ---------- drawing ----------
    private fun label(a: String): String = when {
        a == " " -> "␣"
        shift && a.length == 1 && a[0].isLetter() -> a.uppercase()
        a == "⇧" && shift -> "⇪"
        else -> a
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(0xFF1B1B1F.toInt())
        drawPad(c, L, width * 0.22f)
        drawPad(c, R, width * 0.78f)
    }

    private fun drawPad(c: Canvas, s: Side, cx: Float) {
        val cy = height / 2f
        val r = min(height * 0.46f, width * 0.21f)
        c.drawCircle(cx, cy, r, padPaint); c.drawCircle(cx, cy, r, ringPaint)
        val o = other(s)
        val oState: G? = if (o.active) live(o) else null
        val now = live(s)
        val off = r * 0.62f
        textPaint.textSize = r * 0.3f
        val fm = textPaint.fontMetrics
        for (g in G.values()) {
            val (dx, dy) = when (g) {
                G.TAP -> 0f to 0f
                G.UP -> 0f to -off
                G.DOWN -> 0f to off
                G.INNER -> (if (s.left) off else -off) to 0f
                G.OUTER -> (if (s.left) -off else off) to 0f
            }
            val key = if (s.left) Pair<G?, G?>(g, oState) else Pair<G?, G?>(oState, g)
            val a = Layouts.lookup(layoutId, key.first, key.second, symbols) ?: continue
            if (now == g) c.drawCircle(cx + dx, cy + dy, r * 0.24f, hiPaint)
            c.drawText(label(a), cx + dx, cy + dy - (fm.ascent + fm.descent) / 2, textPaint)
        }
        if (s.active) c.drawCircle(s.cx.coerceIn(0f, width.toFloat()), s.cy.coerceIn(0f, height.toFloat()), 10 * d, dotPaint)
    }
}
