package com.niooshablue.rostam

import android.content.Context

class SaveSystem(context: Context) {
    private val prefs = context.getSharedPreferences("rostam_save", Context.MODE_PRIVATE)

    var highScore: Int
        get() = prefs.getInt("high_score", 0)
        set(value) {
            prefs.edit().putInt("high_score", value).apply()
        }
}
