package app.streamlist.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdBlockerTest {

    @Test
    fun blocksObservedPlayszaAdsAndScams() {
        assertTrue(
            AdBlocker.isBlocked(
                "playsza.st",
                "/js/bootstrap.min.js",
                "https://playsza.st/js/bootstrap.min.js?v=2026122720"
            )
        )
        assertTrue(
            AdBlocker.isBlocked(
                "musikazblai.org",
                "/22/707aaa715b1baf57eddfce4b8d07392b",
                "https://musikazblai.org/22/707aaa715b1baf57eddfce4b8d07392b"
            )
        )
        assertTrue(
            AdBlocker.isBlocked(
                "procdncache.com",
                "/link.php",
                "https://procdncache.com/link.php"
            )
        )
        assertTrue(
            AdBlocker.isBlocked(
                "st.chatango.com",
                "/js/gz/emb.js",
                "https://st.chatango.com/js/gz/emb.js"
            )
        )
        assertTrue(
            AdBlocker.isBlocked(
                "crichd-to.chatango.com",
                "/",
                "http://crichd-to.chatango.com"
            )
        )
        assertTrue(
            AdBlocker.isBlocked(
                "s10.histats.com",
                "/js15_as.js",
                "https://s10.histats.com/js15_as.js"
            )
        )
        assertTrue(
            AdBlocker.isBlocked(
                "cdn.example.com",
                "/scripts/popunder.js",
                "https://cdn.example.com/scripts/popunder.js"
            )
        )
    }

    @Test
    fun allowsAppSheetAndVideoStreams() {
        assertFalse(
            AdBlocker.isBlocked(
                "yards-c0c3e.web.app",
                "/app.js",
                "https://yards-c0c3e.web.app/app.js?v=9"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "docs.google.com",
                "/spreadsheets/d/e/2PACX-123/pub",
                "https://docs.google.com/spreadsheets/d/e/2PACX-123/pub?gid=0&single=true&output=csv"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "doc-04-9k-sheets.googleusercontent.com",
                "/pub/sheet",
                "https://doc-04-9k-sheets.googleusercontent.com/pub/sheet"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "playsza.st",
                "/player.php",
                "https://playsza.st/player.php?id=willowhd"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "playsza.st",
                "/embedz.php",
                "https://playsza.st/embedz.php?v=hdwillow3c"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "playsza.st",
                "/js/new-plays.js",
                "https://playsza.st/js/new-plays.js"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "mz02.bhalocast.com",
                "/hls/hdwillow3c.m3u8",
                "https://mz02.bhalocast.com:7061/hls/hdwillow3c.m3u8?md5=abc&expires=999"
            )
        )
        assertFalse(
            AdBlocker.isBlocked(
                "cdn.jsdelivr.net",
                "/npm/hls.js@1.5.17/dist/hls.min.js",
                "https://cdn.jsdelivr.net/npm/hls.js@1.5.17/dist/hls.min.js"
            )
        )
    }

    @Test
    fun blocksScamRedirectsButAllowsAppNavigation() {
        assertFalse(AdBlocker.shouldBlockNavigation("yards-c0c3e.web.app"))
        assertFalse(AdBlocker.shouldBlockNavigation("playsza.st"))
        assertTrue(AdBlocker.shouldBlockNavigation("procdncache.com"))
        assertTrue(AdBlocker.shouldBlockNavigation("crichd-to.chatango.com"))
        assertTrue(AdBlocker.shouldBlockNavigation("random-scam-site.xyz"))
    }
}
