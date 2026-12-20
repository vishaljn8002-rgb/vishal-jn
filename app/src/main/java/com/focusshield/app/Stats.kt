package com.focusshield.app

import android.content.Context

object Stats {
    private const val PREF = "stats"
    fun increment(c: Context) {
        val p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        p.edit().putInt("blocked", p.getInt("blocked", 0) + 1).apply()
    }
    fun count(c: Context) = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt("blocked", 0)

    fun setDebug(c: Context, pkg: String, text: String) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString("dbg_pkg", pkg).putString("dbg_text", text).apply()
    }
    fun debug(c: Context): String {
        val p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val pkg = p.getString("dbg_pkg", null) ?: return "Abhi tak koi browser nahi dekha"
        return "Browser: $pkg\nAddress bar text: '${p.getString("dbg_text", "")}'"
    }
}
