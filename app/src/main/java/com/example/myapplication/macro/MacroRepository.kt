package com.example.myapplication.macro

import android.content.Context

class MacroRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSteps(steps: List<TouchStep>) {
        prefs.edit().putString(KEY_STEPS, steps.toJsonString()).apply()
    }

    fun loadSteps(): List<TouchStep> {
        return parseTouchSteps(prefs.getString(KEY_STEPS, null).orEmpty())
    }

    fun clear() {
        prefs.edit().remove(KEY_STEPS).apply()
    }

    companion object {
        private const val PREFS_NAME = "touch_macro_storage"
        private const val KEY_STEPS = "last_macro_steps"
    }
}
