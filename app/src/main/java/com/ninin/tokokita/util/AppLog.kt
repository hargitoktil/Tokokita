package com.ninin.tokokita.util

import android.util.Log
import com.ninin.tokokita.BuildConfig

/**
 * Pembungkus Log untuk debugging.
 * - Semua log memakai prefix "TokoKita/" sehingga mudah difilter di Logcat
 *   (ketik: tag:TokoKita).
 * - Log debug/info hanya tercetak pada build DEBUG, sehingga tidak bocor ke build release.
 */
object AppLog {
    private const val PREFIX = "TokoKita/"

    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.d(PREFIX + tag, message)
    }

    fun i(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.i(PREFIX + tag, message)
    }

    fun w(tag: String, message: String) {
        Log.w(PREFIX + tag, message)
    }

    fun e(tag: String, message: String, error: Throwable? = null) {
        Log.e(PREFIX + tag, message, error)
    }
}
