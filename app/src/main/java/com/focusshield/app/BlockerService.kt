package com.focusshield.app

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView

class BlockerService : AccessibilityService() {

    private var lastBlockAt = 0L
    private var overlay: LinearLayout? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        val urlBarId = Blocklist.browserUrlBars[pkg] ?: return
        val root = rootInActiveWindow ?: return

        val text = findAddressText(root, urlBarId)
        if (text.isNotEmpty()) Stats.setDebug(this, pkg, text)
        if (text.isNotEmpty() && Blocklist.isBlocked(text)) {
            blockNow()
        }
    }

    private fun findAddressText(root: AccessibilityNodeInfo, urlBarId: String): String {
        val byId = root.findAccessibilityNodeInfosByViewId(urlBarId)
            ?.firstOrNull()?.text?.toString().orEmpty()
        if (byId.isNotEmpty()) return byId

        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited < 500) {
            val n = queue.removeFirst()
            visited++
            val id = n.viewIdResourceName.orEmpty()
            val t = n.text?.toString().orEmpty()
            val looksLikeBar = n.isEditable ||
                id.contains("url", true) || id.contains("omnibox", true) ||
                id.contains("search", true) || id.contains("location", true)
            if (t.isNotEmpty() && looksLikeBar) return t
            for (i in 0 until n.childCount) {
                n.getChild(i)?.let { queue.add(it) }
            }
        }
        return ""
    }

    private fun blockNow() {
        val now = System.currentTimeMillis()
        if (now - lastBlockAt < 1500) return
        lastBlockAt = now
        performGlobalAction(GLOBAL_ACTION_HOME)
        Stats.increment(this)
        handler.post { showOverlay() }
    }

    private fun showOverlay() {
        if (overlay != null) return
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F2101820"))
            setPadding(64, 64, 64, 64)
            addView(TextView(context).apply {
                text = "Ruk jao.\n\nYe site block hai. 5 second saans lo, phir koi kaam shuru karo."
                textSize = 22f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            })
        }

        val params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        try {
            wm.addView(view, params)
            overlay = view
            handler.postDelayed({ removeOverlay() }, 5000)
        } catch (e: Exception) {
            overlay = null
        }
    }

    private fun removeOverlay() {
        val v = overlay ?: return
        try {
            (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(v)
        } catch (e: Exception) {
        }
        overlay = null
    }

    override fun onInterrupt() {
        removeOverlay()
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }
}
