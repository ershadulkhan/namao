package com.junkfood.seal.util

/** The cookie each site sets only for somebody who is logged in */
private val loginCookies = mapOf(
    "instagram.com" to "sessionid",
    "facebook.com" to "c_user",
    "youtube.com" to "LOGIN_INFO",
    "x.com" to "auth_token",
    "linkedin.com" to "li_at",
    "tiktok.com" to "sessionid",
    "reddit.com" to "reddit_session",
)

private val otherHosts =
    mapOf("fb.watch" to "facebook.com", "youtu.be" to "youtube.com", "twitter.com" to "x.com")

/** yt-dlp ends every "log in first" error with advice about its --cookies option */
internal fun needsLogin(message: String) =
    message.contains("--cookies") || message.contains("login required", ignoreCase = true)

/** The domain where one logs in to see [url] */
internal fun loginDomain(url: String): String {
    val host = url.substringAfter("://").substringBefore('/').substringBefore('?').lowercase()
        .removePrefix("www.")
    return otherHosts[host]
        ?: loginCookies.keys.firstOrNull { host == it || host.endsWith(".$it") }
        ?: host
}

/** @param cookies domain to name */
internal fun isLoggedIn(domain: String, cookies: List<Pair<String, String>>): Boolean {
    val name = loginCookies[domain]
    return cookies.any { it.first.endsWith(".$domain") && (name == null || it.second == name) }
}
