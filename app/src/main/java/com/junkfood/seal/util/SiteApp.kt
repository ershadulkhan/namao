package com.junkfood.seal.util

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** Start of yt-dlp's name for a site, to the site's app. Each app is also in the manifest's queries. */
private val siteApps = listOf(
    "Instagram" to "com.instagram.android",
    "Youtube" to "com.google.android.youtube",
    "Facebook" to "com.facebook.katana",
    "LinkedIn" to "com.linkedin.android",
    "Twitter" to "com.twitter.android",
    "TikTok" to "com.zhiliaoapp.musically",
    "TikTok" to "com.ss.android.ugc.trill",
    "Pinterest" to "com.pinterest",
    "Snapchat" to "com.snapchat.android",
    "Reddit" to "com.reddit.frontpage",
    "Vimeo" to "com.vimeo.android.videoapp",
)

/** The icon of the site's own app, or null if that app is not on this phone */
fun siteAppIcon(context: Context, extractor: String): ImageBitmap? =
    siteApps.filter { extractor.startsWith(it.first, ignoreCase = true) }.firstNotNullOfOrNull {
        runCatching {
            context.packageManager.getApplicationIcon(it.second).toBitmap(96, 96).asImageBitmap()
        }.getOrNull()
    }
