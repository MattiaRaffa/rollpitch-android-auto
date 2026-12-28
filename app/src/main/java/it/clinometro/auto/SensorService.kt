package it.clinometro.auto

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/** Servizio in primo piano: tiene attivi i sensori anche quando il telefono è in tasca o bloccato. */
class SensorService : Service() {
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, flags: Int, id: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("clin", "Clinometro", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "clin")
            .setContentTitle("Clinometro attivo")
            .setSmallIcon(R.drawable.ic_launcher)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
        SensorEngine.start(this)
        return START_STICKY
    }

    override fun onDestroy() {
        SensorEngine.stop()
        super.onDestroy()
    }
}
