package it.clinometro.auto

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.Surface
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Template
import androidx.car.app.navigation.NavigationManager
import androidx.car.app.navigation.NavigationManagerCallback
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class ClinometroScreen(ctx: CarContext) : Screen(ctx) {
    private val handler = Handler(Looper.getMainLooper())
    private var surface: Surface? = null
    private var w = 0
    private var h = 0
    private var area: Rect? = null

    private val tick = object : Runnable {
        override fun run() {
            draw()
            if (surface != null) handler.postDelayed(this, 33)
        }
    }

    private val callback = object : SurfaceCallback {
        override fun onSurfaceAvailable(c: SurfaceContainer) {
            surface = c.surface; w = c.width; h = c.height
            handler.removeCallbacks(tick); tick.run()
        }
        override fun onVisibleAreaChanged(r: Rect) { area = r }
        override fun onSurfaceDestroyed(c: SurfaceContainer) {
            surface = null; handler.removeCallbacks(tick)
        }
    }

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                carContext.getCarService(AppManager::class.java).setSurfaceCallback(callback)
                try {
                    val nav = carContext.getCarService(NavigationManager::class.java)
                    nav.setNavigationManagerCallback(object : NavigationManagerCallback {
                        override fun onStopNavigation() {}
                        override fun onAutoDriveEnabled() {}
                    })
                    nav.navigationStarted()
                } catch (_: Exception) {}
            }
            override fun onDestroy(owner: LifecycleOwner) {
                handler.removeCallbacks(tick); surface = null
                try { carContext.getCarService(NavigationManager::class.java).navigationEnded() } catch (_: Exception) {}
            }
        })
    }

    private fun draw() {
        val s = surface ?: return
        if (!s.isValid) return
        val c = try { s.lockCanvas(null) } catch (_: Exception) { return }
        try { Renderer.draw(c, w, h, area) } finally { s.unlockCanvasAndPost(c) }
    }

    override fun onGetTemplate(): Template {
        val strip = ActionStrip.Builder()
            .addAction(Action.Builder().setTitle("Azzera").setOnClickListener { SensorEngine.calibrate() }.build())
            .addAction(Action.Builder().setTitle("Montaggio").setOnClickListener { SensorEngine.nextMount() }.build())
            .build()
        return NavigationTemplate.Builder().setActionStrip(strip).build()
    }
}
