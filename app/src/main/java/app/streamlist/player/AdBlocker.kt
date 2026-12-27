package app.streamlist.player

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

/**
 * Pure network-layer ad, pop-under, scam-popup, and tracker blocker.
 * Runs inside WebViewClient.shouldInterceptRequest() so it filters requests
 * from ALL frames — including cross-origin iframes like playsza.st.
 */
object AdBlocker {

    // Exact domains and subdomains observed in playsza.st + common ad/scam networks.
    val BLOCKED_HOST_SUFFIXES: Set<String> = setOf(
        // Observed directly in playsza.st / crichd player pages
        "musikazblai.org",
        "procdncache.com",
        "chatango.com",
        "histats.com",
        "aclib.net",
        "adcash.com",
        // Common pop-under / banner / scam-ad networks
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "exoclick.com",
        "juicyads.com",
        "monetag.com",
        "hilltopads.net",
        "trafficjunky.net",
        "taboola.com",
        "outbrain.com",
        "adsterra.com",
        "highperformanceformat.com",
        "profitabledisplaynetwork.com",
        "al5sm.com",
        "onclickalgo.com",
        "realsrv.com",
        "syndication.realsrv.com",
        "a.magsrv.com",
        "cdn.engine.4dsply.com",
        "betterbanners.net",
        "adnxs.com",
        "criteo.com",
        "pubmatic.com",
        "rubiconproject.com",
        "scorecardresearch.com"
    )

    // Path rules on specific hosts that inject pop-under scripts (aclib.runPop)
    private val BLOCKED_HOST_PATHS: List<Pair<String, String>> = listOf(
        "playsza.st" to "/js/bootstrap.min.js"
    )

    // Never block these hosts or essential stream paths
    private val ALLOWED_HOST_SUFFIXES: Set<String> = setOf(
        "yards-c0c3e.web.app",
        "docs.google.com",
        "googleusercontent.com",
        "cdn.jsdelivr.net",
        "fonts.googleapis.com",
        "fonts.gstatic.com"
    )

    // Top-level navigation allowlist: prevents pop-unders/redirects from hijacking the app
    private val ALLOWED_NAVIGATION_SUFFIXES: Set<String> = setOf(
        "yards-c0c3e.web.app",
        "docs.google.com",
        "googleusercontent.com",
        "playsza.st",
        "crichd.mobile"
    )

    fun isBlockedUrl(rawUrl: String): Boolean {
        val uri = try {
            Uri.parse(rawUrl)
        } catch (_: Exception) {
            return false
        }
        return isBlocked(uri.host, uri.path, rawUrl)
    }

    /**
     * Pure Kotlin matcher (also testable on JVM without Android framework classes).
     */
    fun isBlocked(rawHost: String?, rawPath: String?, rawUrl: String = ""): Boolean {
        val host = rawHost?.lowercase()?.trim() ?: return false
        val path = rawPath?.lowercase()?.trim() ?: ""
        val urlLower = rawUrl.lowercase()

        // Always allow core app, Google Sheets live CSV, and player CDNs
        if (matchesSuffix(host, ALLOWED_HOST_SUFFIXES)) {
            return false
        }

        // Always allow actual video segments and playlists
        if (path.endsWith(".m3u8") || path.endsWith(".ts") || path.endsWith(".mp4") || path.endsWith(".m4s") || path.endsWith(".webm")) {
            return false
        }

        // Block known ad/scam/tracker host suffixes
        if (matchesSuffix(host, BLOCKED_HOST_SUFFIXES)) {
            return true
        }

        // Block specific pop-under script paths (e.g. playsza.st/js/bootstrap.min.js which runs aclib.runPop)
        for ((blockedHost, blockedPath) in BLOCKED_HOST_PATHS) {
            if ((host == blockedHost || host.endsWith(".$blockedHost")) && path.startsWith(blockedPath)) {
                return true
            }
        }

        // Block obvious popunder/ad script URL signatures
        if (urlLower.contains("aclib") || urlLower.contains("runpop") || urlLower.contains("popunder")) {
            return true
        }

        return false
    }

    /**
     * Returns true if a top-level navigation should be blocked (redirect hijack / scam tab).
     */
    fun shouldBlockNavigation(rawHost: String?): Boolean {
        val host = rawHost?.lowercase()?.trim() ?: return false
        if (matchesSuffix(host, BLOCKED_HOST_SUFFIXES)) return true
        return !matchesSuffix(host, ALLOWED_NAVIGATION_SUFFIXES)
    }

    private fun matchesSuffix(host: String, suffixes: Set<String>): Boolean {
        for (suffix in suffixes) {
            if (host == suffix || host.endsWith(".$suffix")) {
                return true
            }
        }
        return false
    }

    /**
     * Returns an empty HTTP 200 response so blocked scripts/iframes fail silently
     * without breaking video playback or showing browser error boxes.
     */
    fun emptyResponse(url: String): WebResourceResponse {
        val lower = url.lowercase()
        val mime = when {
            lower.contains(".js") -> "application/javascript"
            lower.contains(".css") -> "text/css"
            lower.contains(".gif") || lower.contains(".png") || lower.contains(".jpg") || lower.contains(".webp") -> "image/gif"
            else -> "text/plain"
        }
        return WebResourceResponse(
            mime,
            "utf-8",
            200,
            "OK",
            mapOf("Cache-Control" to "no-store"),
            ByteArrayInputStream(ByteArray(0))
        )
    }
}
