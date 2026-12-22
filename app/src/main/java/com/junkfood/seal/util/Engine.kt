package com.junkfood.seal.util

import android.content.Context
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.YoutubeDLResponse
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read

/**
 * The only way to run yt-dlp: waits for the first-start setup, tries again when a failure may
 * pass by itself, and never replaces yt-dlp while it is running.
 */
object Engine {
    private const val MAX_ATTEMPTS = 4
    /** A site that turns a request away often does so for several seconds */
    private val RETRY_DELAYS = longArrayOf(2_000, 5_000, 12_000)

    private val ready = CountDownLatch(1)

    @Volatile
    private var initError: Throwable? = null
    private val lock = ReentrantReadWriteLock()
    private val canceledIds: MutableSet<String> = ConcurrentHashMap.newKeySet()

    fun init(context: Context) {
        try {
            YoutubeDL.init(context)
            FFmpeg.init(context)
            Aria2c.init(context)
        } catch (th: Throwable) {
            initError = th
            throw th
        } finally {
            ready.countDown()
        }
    }

    /**
     * Blocking, call it from [kotlinx.coroutines.Dispatchers.IO]
     * @param firstRequest a shortcut for the first attempt, [request] is the full way
     */
    fun execute(
        request: YoutubeDLRequest,
        firstRequest: YoutubeDLRequest = request,
        processId: String? = null,
        maxAttempts: Int = MAX_ATTEMPTS,
        callback: ((Float, Long, String) -> Unit)? = null
    ): YoutubeDLResponse {
        ready.await()
        initError?.let { throw YoutubeDLException("yt-dlp failed to start", it) }
        processId?.let { canceledIds.remove(it) }

        var attempt = 1
        while (true) {
            try {
                return lock.read {
                    YoutubeDL.execute(if (attempt == 1) firstRequest else request, processId, callback)
                }
            } catch (e: YoutubeDLException) {
                val message = e.message.orEmpty()
                val shortcutFailed = attempt == 1 && firstRequest !== request
                if (attempt >= maxAttempts || (isPermanentError(message) && !shortcutFailed)) throw e
                if (attempt == 1 && !isNetworkError(message)) UpdateUtil.updateYtDlpAfterFailure()
                Thread.sleep(RETRY_DELAYS[attempt - 1])
                if (processId != null && canceledIds.remove(processId)) throw YoutubeDL.CanceledException()
                attempt++
            }
        }
    }

    /** @return whether a running process was stopped; a task waiting for its next attempt stops too */
    fun cancel(processId: String): Boolean {
        canceledIds.add(processId)
        return YoutubeDL.destroyProcessById(processId)
    }

    /** Swaps in a downloaded yt-dlp. Python reads modules from this file while it runs, hence the lock. */
    fun install(context: Context, newBinary: File) {
        ready.await()
        if (!lock.writeLock().tryLock()) throw IOException("yt-dlp is in use")
        try {
            val current = File(
                context.noBackupFilesDir,
                "${YoutubeDL.baseName}/${YoutubeDL.ytdlpDirName}/${YoutubeDL.ytdlpBin}"
            )
            if (!newBinary.renameTo(current)) throw IOException("Could not replace yt-dlp")
        } finally {
            lock.writeLock().unlock()
        }
    }
}

private val permanentErrors = listOf(
    "Unsupported URL",
    "is not a valid URL",
    "Process ID already exists",
    "HTTP Error 404",
    "HTTP Error 410",
    "Private video",
    "Video unavailable",
    "video has been removed",
    "There is no video in this post",
    "DRM protected",
    "confirm your age",
    "No space left on device",
    "Permission denied",
)

private val networkErrors = listOf(
    "Failed to resolve",
    "No address associated with hostname",
    "Network is unreachable",
    "timed out",
    "Connection reset",
    "Connection refused",
    "Unable to connect",
)

/** Trying again cannot help. Login and rate-limit errors are left out, Instagram returns those at random. */
internal fun isPermanentError(message: String) =
    permanentErrors.any { message.contains(it, ignoreCase = true) }

internal fun isNetworkError(message: String) =
    networkErrors.any { message.contains(it, ignoreCase = true) }
