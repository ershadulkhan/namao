package com.junkfood.seal

import com.junkfood.seal.util.isBotCheck
import com.junkfood.seal.util.isNetworkError
import com.junkfood.seal.util.isPermanentError
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineErrorTest {
    @Test
    fun passingInstagramErrorsAreTriedAgain() {
        listOf(
            "ERROR: [Instagram] DhA: Requested content is not available, rate-limit reached or login required.",
            "ERROR: [Instagram] DhA: Instagram sent an empty media response.",
            "ERROR: [Instagram] DhA: Unable to download webpage: HTTP Error 429: Too Many Requests",
            "ERROR: unable to download video data: HTTP Error 403: Forbidden",
        ).forEach {
            assertFalse(it, isPermanentError(it))
            assertFalse(it, isNetworkError(it))
        }
    }

    @Test
    fun youtubeBotCheckIsRecognizedAndTriedAgain() {
        val error = "ERROR: [youtube] a: Sign in to confirm you\u2019re not a bot. Use --cookies"
        assertTrue(isBotCheck(error))
        assertFalse(isPermanentError(error))
    }

    @Test
    fun hopelessErrorsStopAtOnce() {
        assertTrue(isPermanentError("ERROR: Unsupported URL: https://example.com/"))
        assertTrue(isPermanentError("ERROR: [youtube] abc: Private video. Sign in if you've been granted access"))
        assertTrue(isPermanentError("OSError: [Errno 28] No space left on device"))
    }

    @Test
    fun lostConnectionIsTriedAgainWithoutBlamingYtDlp() {
        val error = "Failed to resolve 'www.instagram.com' ([Errno 7] No address associated with hostname)"
        assertTrue(isNetworkError(error))
        assertFalse(isPermanentError(error))
    }
}
