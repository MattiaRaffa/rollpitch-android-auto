package it.clinometro.auto

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.atan2
import kotlin.math.hypot

/** Legge il vettore di rotazione e ricava pitch, roll e direzione in base al montaggio. */
object SensorEngine : SensorEventListener {
    val names = arrayOf("Verticale", "Orizzontale ◀", "Orizzontale ▶", "Piatto")
    // Vettori (nel sistema del telefono): avanti, destra, alto del veicolo per ogni montaggio
    private val fwd = arrayOf(f(0, 0, -1), f(0, 0, -1), f(0, 0, -1), f(0, 1, 0))
    private val rgt = arrayOf(f(1, 0, 0), f(0, -1, 0), f(0, 1, 0), f(1, 0, 0))
    private val up = arrayOf(f(0, 1, 0), f(1, 0, 0), f(-1, 0, 0), f(0, 0, 1))
    private fun f(x: Int, y: Int, z: Int) = floatArrayOf(x.toFloat(), y.toFloat(), z.toFloat())

    @Volatile var mount = 0
    @Volatile var live = false
    @Volatile var p = 0f
    @Volatile var r = 0f
    @Volatile var h = -1f
    private var rawP = 0f
    private var rawR = 0f
    private val off = Array(4) { FloatArray(2) }
    private val m = FloatArray(9)
    private var snap = true
    private var sm: SensorManager? = null

    val mountName get() = names[mount]

    fun nextMount() { mount = (mount + 1) % 4; snap = true }
    fun calibrate() { off[mount][0] = rawP; off[mount][1] = rawR }

    fun start(ctx: Context) {
        if (sm != null) return
        val s = ctx.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sm = s
        s.registerListener(this, s.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR), SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        sm?.unregisterListener(this); sm = null; live = false; h = -1f; snap = true
    }

    override fun onSensorChanged(e: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(m, e.values)
        // gravità (verso il basso) nel sistema del telefono = -(terza riga della matrice)
        val d0 = -m[6]; val d1 = -m[7]; val d2 = -m[8]
        val fw = fwd[mount]; val rg = rgt[mount]; val u = up[mount]
        val df = d0 * fw[0] + d1 * fw[1] + d2 * fw[2]
        val dr = d0 * rg[0] + d1 * rg[1] + d2 * rg[2]
        val du = d0 * u[0] + d1 * u[1] + d2 * u[2]
        rawP = Math.toDegrees(atan2(-df, -du).toDouble()).toFloat()
        rawR = Math.toDegrees(atan2(dr, hypot(du, df)).toDouble()).toFloat()
        val east = m[0] * fw[0] + m[1] * fw[1] + m[2] * fw[2]
        val north = m[3] * fw[0] + m[4] * fw[1] + m[5] * fw[2]
        val hh = ((Math.toDegrees(atan2(east, north).toDouble()).toFloat()) + 360f) % 360f
        val tp = rawP - off[mount][0]
        val tr = rawR - off[mount][1]
        if (snap || !live) { p = tp; r = tr; h = hh; snap = false } else {
            p += (tp - p) * 0.15f
            r += (tr - r) * 0.15f
            h = (h + (((hh - h + 540f) % 360f) - 180f) * 0.15f + 360f) % 360f
        }
        live = true
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}
}
