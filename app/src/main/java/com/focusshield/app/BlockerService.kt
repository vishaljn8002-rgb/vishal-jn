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

        val text = findAddressText(root, urlBarId)
        Stats.setDebug(this, pkg, text)
        if (text.isNotEmpty() && Blocklist.isBlocked(text)) {
            blockNow()
        }
    }

    private fun findAddressText(root: AccessibilityNodeInfo, urlBarId: String): String {
        val byId = root.findAccessibilityNodeInfosByViewId(urlBarId)
            ?.firstOrNull()?.text?.toString().orEmpty()
        if (byId.isNotEmpty()) return byId

        // Fallback: ID na mile to editable / url jaisa text box dhundo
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
        startActivity(Intent(this, BlockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Stats.increment(this)
    }

    override fun onInterrupt() {}
}
