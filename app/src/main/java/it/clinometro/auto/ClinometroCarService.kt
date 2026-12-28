package it.clinometro.auto

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator
import androidx.core.content.ContextCompat

class ClinometroCarService : CarAppService() {
    // Uso personale/sideload: accetta qualsiasi host Android Auto.
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    override fun onCreateSession(): Session = ClinometroSession()
}

class ClinometroSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        try {
            ContextCompat.startForegroundService(carContext, Intent(carContext, SensorService::class.java))
        } catch (_: Exception) { /* se non consentito, basta premere Avvia sul telefono */ }
        return ClinometroScreen(carContext)
    }
}
