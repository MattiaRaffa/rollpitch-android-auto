package it.clinometro.auto

import android.graphics.*
import kotlin.math.*

/** Disegna quadranti Pitch/Roll e bussola. Usato sia dallo schermo dell'auto sia dal telefono. */
object Renderer {
    private val MAIN = 0xFF71976D.toInt()
    private val BG = 0xFF0B0F0B.toInt()
    private val DISC = 0xFF0F140F.toInt()
    private val OFF = 0x3371976D
    private val TXT = 0xFFE5EEE3.toInt()
    private val MUT = 0xFF8A9A88.toInt()
    private val WARN = 0xFFE2A14A.toInt()
    private val HZ = 0xB371976D.toInt()
    private val dirs = arrayOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val path = Path()

    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false, spacing: Float = 0f) {
        txt.textSize = size; txt.color = color; txt.letterSpacing = spacing
        txt.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        c.drawText(s, x, y + size * 0.35f, txt)
    }

    private fun shape(c: Canvas, p: Path) {
        fill.color = DISC; c.drawPath(p, fill)
        line.color = TXT; line.strokeWidth = 3f; c.drawPath(p, line)
    }

    private fun wheel(c: Canvas, cx: Float, cy: Float) {
        fill.color = MAIN; c.drawCircle(cx, cy, 11f, fill)
        line.color = TXT; line.strokeWidth = 3f; c.drawCircle(cx, cy, 11f, line)
    }

    private fun sideCar(c: Canvas) {
        path.reset()
        path.moveTo(-56f, 10f); path.lineTo(-56f, -6f); path.quadTo(-56f, -10f, -52f, -10f)
        path.lineTo(-46f, -10f); path.lineTo(-42f, -30f); path.lineTo(14f, -30f); path.lineTo(22f, -12f)
        path.lineTo(50f, -12f); path.quadTo(56f, -12f, 56f, -6f); path.lineTo(56f, 10f); path.close()
        shape(c, path)
        path.reset()
        path.moveTo(-36f, -26f); path.lineTo(-10f, -26f); path.lineTo(-10f, -12f); path.lineTo(-40f, -12f); path.close()
        shape(c, path)
        wheel(c, -34f, 12f); wheel(c, 34f, 12f)
    }

    private fun rearCar(c: Canvas) {
        for (x in floatArrayOf(-46f, 35f)) {
            val r = RectF(x, -4f, x + 11f, 24f)
            fill.color = MAIN; c.drawRoundRect(r, 3f, 3f, fill)
            line.color = TXT; line.strokeWidth = 3f; c.drawRoundRect(r, 3f, 3f, line)
        }
        path.reset()
        path.moveTo(-36f, 10f); path.lineTo(-36f, -14f); path.quadTo(-36f, -18f, -32f, -18f)
        path.lineTo(-28f, -18f); path.lineTo(-24f, -34f); path.lineTo(24f, -34f); path.lineTo(28f, -18f)
        path.lineTo(32f, -18f); path.quadTo(36f, -18f, 36f, -14f); path.lineTo(36f, 10f); path.close()
        shape(c, path)
        path.reset()
        path.moveTo(-22f, -30f); path.lineTo(22f, -30f); path.lineTo(25f, -18f); path.lineTo(-25f, -18f); path.close()
        shape(c, path)
    }

    private fun gauge(c: Canvas, cx: Float, cy: Float, d: Float, rot0: Float, v: Float, label: String, side: Boolean) {
        val rot = rot0.coerceIn(-90f, 90f)
        val lo = min(0f, rot); val hi = max(0f, rot); val warn = abs(v) >= 30f
        c.save(); c.translate(cx, cy); val s = d / 250f; c.scale(s, s)
        fill.color = DISC; c.drawCircle(0f, 0f, 80f, fill)
        line.strokeWidth = 2.4f
        for (sd in 0..1) for (i in 0..36) {
            val a = -45f + i * 2.5f
            val major = a % 10f == 0f
            line.color = when {
                a == 0f -> MUT
                a in lo..hi -> if (warn) WARN else MAIN
                else -> OFF
            }
            c.save(); c.rotate(a + sd * 180f)
            c.drawLine(if (major) 84f else 88f, 0f, 98f, 0f, line); c.restore()
        }
        for (sd in 0..1) for (k in -4..4) {
            val q = Math.toRadians((k * 10f + sd * 180f).toDouble())
            text(c, abs(k * 10).toString(), (110 * cos(q)).toFloat(), (110 * sin(q)).toFloat(), 8f, MUT)
        }
        line.color = HZ; line.strokeWidth = 1f; line.pathEffect = DashPathEffect(floatArrayOf(3f, 4f), 0f)
        c.drawLine(-80f, 0f, 80f, 0f, line); line.pathEffect = null
        c.save(); c.rotate(rot); c.scale(.8f, .8f)
        if (side) sideCar(c) else rearCar(c)
        c.restore()
        text(c, label, 0f, -52f, 9f, MUT, false, 0.14f)
        text(c, "${abs(v).roundToInt()}°", 0f, 64f, 24f, TXT, true)
        c.restore()
    }

    private fun compass(c: Canvas, cx: Float, cy: Float, d: Float, h: Float) {
        c.save(); c.translate(cx, cy); val s = d / 280f; c.scale(s, s)
        fill.color = DISC; c.drawCircle(0f, 0f, 124f, fill)
        line.color = OFF; line.strokeWidth = 1.5f; c.drawCircle(0f, 0f, 124f, line)
        val live = h >= 0f
        c.save(); if (live) c.rotate(-h)
        for (i in 0 until 72) {
            val m = i % 6 == 0
            line.color = if (m) TXT else MUT; line.strokeWidth = if (m) 2f else 1.2f
            c.save(); c.rotate(i * 5f - 90f)
            c.drawLine(if (m) 98f else 104f, 0f, 114f, 0f, line); c.restore()
        }
        for (i in 0 until 12) {
            val a = i * 30
            c.save(); c.rotate(a.toFloat())
            when (a) {
                0 -> text(c, "N", 0f, -82f, 19f, MAIN, true)
                90 -> text(c, "E", 0f, -82f, 19f, TXT, true)
                180 -> text(c, "S", 0f, -82f, 19f, TXT, true)
                270 -> text(c, "O", 0f, -82f, 19f, TXT, true)
                else -> text(c, a.toString(), 0f, -82f, 10f, MUT)
            }
            c.restore()
        }
        c.restore()
        path.reset(); path.moveTo(0f, -126f); path.lineTo(-7f, -138f); path.lineTo(7f, -138f); path.close()
        fill.color = MAIN; c.drawPath(path, fill)
        text(c, if (live) "${h.roundToInt() % 360}°" else "---", 0f, 8f, 38f, TXT, true)
        if (live) text(c, dirs[(h / 45f).roundToInt() % 8], 0f, 32f, 18f, MAIN, true)
        c.restore()
    }

    fun draw(c: Canvas, w: Int, h: Int, area: Rect?) {
        c.drawColor(BG)
        val a = RectF(area ?: Rect(0, 0, w, h))
        val aw = a.width(); val ah = a.height(); val e = SensorEngine
        if (aw >= ah * 1.3f) {
            val g = min(ah * 0.88f, aw / 3.3f); val cd = g * 1.15f
            val x0 = a.left + (aw - (2 * g + cd)) / 2f; val cy = a.centerY()
            gauge(c, x0 + g / 2, cy, g, -e.p, e.p, "PITCH", true)
            compass(c, x0 + g + cd / 2, cy, cd, e.h)
            gauge(c, x0 + g + cd + g / 2, cy, g, e.r, e.r, "ROLL", false)
        } else {
            val cd = min(aw * 0.85f, ah * 0.5f); val g = min(aw / 2f, ah - cd)
            val top = a.top + (ah - cd - g) / 2f
            compass(c, a.centerX(), top + cd / 2, cd, e.h)
            gauge(c, a.centerX() - g / 2, top + cd + g / 2, g, -e.p, e.p, "PITCH", true)
            gauge(c, a.centerX() + g / 2, top + cd + g / 2, g, e.r, e.r, "ROLL", false)
        }
        val fs = min(aw, ah) * 0.04f
        text(c, if (e.live) "Montaggio: ${e.mountName}" else "Apri l’app sul telefono e tocca Avvia",
            a.centerX(), a.bottom - fs, fs, if (e.live) MUT else WARN)
    }
}
