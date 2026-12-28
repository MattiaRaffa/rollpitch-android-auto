package it.clinometro.auto

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout

/** Schermata sul telefono: avvia/ferma i sensori e mostra lo stesso clinometro. */
class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        val gauge = object : View(this) {
            override fun onDraw(c: Canvas) {
                Renderer.draw(c, width, height, null)
                postInvalidateOnAnimation()
            }
        }
        fun btn(t: String, a: () -> Unit) = Button(this).apply {
            text = t; setOnClickListener { a() }
        }
        val svc = Intent(this, SensorService::class.java)
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            addView(btn("Avvia") { startForegroundService(svc) })
            addView(btn("Ferma") { stopService(svc) })
            addView(btn("Azzera") { SensorEngine.calibrate() })
            addView(btn("Montaggio") { SensorEngine.nextMount() })
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF0B0F0B.toInt())
            fitsSystemWindows = true
            addView(gauge, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(bar)
        })
    }
}
