package com.focusshield.app

object Blocklist {
    // Browser package -> address bar view id
    val browserUrlBars = mapOf(
        "com.android.chrome" to "com.android.chrome:id/url_bar",
        "org.mozilla.firefox" to "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
        "com.brave.browser" to "com.brave.browser:id/url_bar",
        "com.microsoft.emmx" to "com.microsoft.emmx:id/url_bar",
        "com.opera.browser" to "com.opera.browser:id/url_field",
        "com.opera.mini.native" to "com.opera.mini.native:id/url_field",
        "com.sec.android.app.sbrowser" to "com.sec.android.app.sbrowser:id/location_bar_edit_text",
        "com.duckduckgo.mobile.android" to "com.duckduckgo.mobile.android:id/omnibarTextInput"
    )

    // Yahan apni list badhao. Domains aur keywords dono.
    val domains = setOf(
        "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "redtube.com", "youporn.com"
    )
    val keywords = listOf("porn", "xxx", "sex video", "nude", "nsfw", "hentai", "onlyfans")

    fun isBlocked(text: String): Boolean {
        val t = text.lowercase()
        return domains.any { t.contains(it) } || keywords.any { t.contains(it) }
    }
}
