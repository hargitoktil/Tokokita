package com.ninin.tokokita

import android.app.Application
import android.os.StrictMode
import com.ninin.tokokita.util.AppLog

/**
 * Kelas Application.
 * Pada build DEBUG, StrictMode diaktifkan untuk membantu debugging:
 * operasi disk/network di main thread dan kebocoran objek akan dilaporkan di Logcat.
 */
class TokoKitaApp : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build()
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectLeakedClosableObjects()
                    .detectActivityLeaks()
                    .penaltyLog()
                    .build()
            )
        }
        AppLog.d("App", "TokoKita dimulai (versi ${BuildConfig.VERSION_NAME})")
    }
}
