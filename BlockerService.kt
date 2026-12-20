package com.focusshield.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class BlockerService : AccessibilityService() {

    private var lastBlockAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        val urlBarId = Blocklist.browserUrlBars[pkg] ?: return
        val root = rootInActiveWindow ?: return

        val nodes = root.findAccessibilityNodeInfosByViewId(urlBarId)
        val text = nodes?.firstOrNull()?.text?.toString().orEmpty()
        if (text.isNotEmpty() && Blocklist.isBlocked(text)) {
            blockNow()
        }
    }

    private fun blockNow() {
        val now = System.currentTimeMillis()
        if (now - lastBlockAt < 1500) return
        lastBlockAt = now
        performGlobalAction(GLOBAL_ACTION_HOME)
        startActivity(Intent(this, BlockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Stats.increment(this)
    }

    override fun onInterrupt() {}
}
