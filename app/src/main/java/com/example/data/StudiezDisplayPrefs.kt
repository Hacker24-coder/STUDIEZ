package com.example.data

import android.content.Context

object StudiezDisplayPrefs {
    private const val PREFS_NAME = "studiez_display_prefs"
    private const val KEY_FONT_SCALE = "app_font_scale"

    const val MIN_FONT_SCALE = 0.85f
    const val DEFAULT_FONT_SCALE = 1.00f
    const val MAX_FONT_SCALE = 1.25f

    fun readFontScale(context: Context): Float {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_FONT_SCALE, DEFAULT_FONT_SCALE)
            .coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    }

    fun writeFontScale(context: Context, scale: Float) {
        val clamped = scale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_FONT_SCALE, clamped)
            .apply()
    }
}
