package com.spacejump.app.phone

import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowInsets
import android.view.WindowManager

/** API 29 fallback: real display bounds, not the app's content rectangle.
 * The payment scanner must retain the entire screen height on both API levels. */
internal object DisplayCompat {
    data class Area(val bounds: Rect, val top: Int, val bottom: Int)

    @Suppress("DEPRECATION")
    fun area(context: Context): Area {
        val wm = context.getSystemService(WindowManager::class.java)
        if (Build.VERSION.SDK_INT >= 30) return api30(wm)
        val metrics = DisplayMetrics()
        wm.defaultDisplay.getRealMetrics(metrics)
        val insets = (context as? Activity)?.window?.decorView?.rootWindowInsets
        fun dimen(name: String): Int {
            val id = context.resources.getIdentifier(name, "dimen", "android")
            return if (id != 0) context.resources.getDimensionPixelSize(id) else 0
        }
        val top = maxOf(insets?.stableInsetTop ?: dimen("status_bar_height"),
            insets?.displayCutout?.safeInsetTop ?: 0)
        val bottom = maxOf(insets?.stableInsetBottom ?: dimen("navigation_bar_height"),
            insets?.displayCutout?.safeInsetBottom ?: 0)
        return Area(Rect(0, 0, metrics.widthPixels, metrics.heightPixels), top, bottom)
    }

    @android.annotation.TargetApi(30)
    private fun api30(wm: WindowManager): Area {
        val metrics = wm.currentWindowMetrics
        val bars = metrics.windowInsets.getInsetsIgnoringVisibility(
            WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
        return Area(Rect(metrics.bounds), bars.top, bars.bottom)
    }
}
