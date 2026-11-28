package com.example.edutrack.util

import android.content.Context

/** Tiny SharedPreferences wrapper that remembers the Aurora Night / Aurora Day choice. */
class ThemePrefs(context: Context) {
    private val prefs = context.getSharedPreferences("edutrack_prefs", Context.MODE_PRIVATE)
    var darkTheme: Boolean
        get() = prefs.getBoolean("dark", true)
        set(value) = prefs.edit().putBoolean("dark", value).apply()
}
