package com.junkfood.seal

import com.junkfood.seal.util.isLoggedIn
import com.junkfood.seal.util.loginDomain
import com.junkfood.seal.util.needsLogin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginTest {
    @Test
    fun loginErrorsAreRecognized() {
        assertTrue(needsLogin("ERROR: [Instagram] a: Instagram sent an empty media response. use --cookies-from-browser or --cookies for the authentication"))
        assertFalse(needsLogin("ERROR: [Instagram] a: There is no video in this post"))
    }

    @Test
    fun linksLeadToTheSiteWithTheAccount() {
        assertEquals("instagram.com", loginDomain("https://www.instagram.com/reel/abc/?igsh=1"))
        assertEquals("facebook.com", loginDomain("https://fb.watch/abc/"))
        assertEquals("facebook.com", loginDomain("https://m.facebook.com/story.php?id=1"))
        assertEquals("youtube.com", loginDomain("https://youtu.be/abc"))
        assertEquals("vimeo.com", loginDomain("https://vimeo.com/1"))
    }

    @Test
    fun visitingWithoutAnAccountIsNotALogin() {
        assertFalse(isLoggedIn("instagram.com", listOf(".instagram.com" to "csrftoken")))
        assertTrue(isLoggedIn("instagram.com", listOf(".instagram.com" to "sessionid")))
        assertFalse(isLoggedIn("instagram.com", listOf(".facebook.com" to "sessionid")))
        assertFalse(isLoggedIn("x.com", listOf(".netflix.com" to "auth_token")))
    }
}
