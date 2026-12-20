package com.focusshield.app

import android.content.Context

object Stats {
    private const val PREF = "stats"
    fun increment(c: Context) {
        val p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        p.edit().putInt("blocked", p.getInt("blocked", 0) + 1).apply()
    }
    fun count(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt("blocked", 0)
}
