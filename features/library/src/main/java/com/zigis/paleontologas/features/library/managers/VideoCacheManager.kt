package com.zigis.paleontologas.features.library.managers

import android.content.Context
import android.net.Uri
import com.zigis.paleontologas.features.library.data.stores.PeriodDataStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VideoCacheManager(
    context: Context,
    private val periodDataStore: PeriodDataStore,
) {
    data class VideoState(
        val localUri: Uri? = null,
        val isDownloading: Boolean = false,
    )

    private val cacheDirectory = File(context.cacheDir, CACHE_DIRECTORY)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadLock = Any()
    private val downloads = mutableMapOf<String, Deferred<Uri>>()
    private val _videoStates = MutableStateFlow<Map<String, VideoState>>(emptyMap())
    private var cacheAllJob: Job? = null

    val videoStates: StateFlow<Map<String, VideoState>> = _videoStates.asStateFlow()

    fun cacheAllVideos() {
        synchronized(downloadLock) {
            if (cacheAllJob?.isActive == true) return
            cacheAllJob = scope.launch {
                periodDataStore.getPeriods().forEach { period ->
                    runCatching { ensureVideo(period.artworkId) }
                }
            }
        }
    }

    suspend fun cachedVideoUri(artworkId: String): Uri? = withContext(Dispatchers.IO) {
        validateArtworkId(artworkId)
        completedFile(artworkId)
            .takeIf { it.isFile && it.length() > 0L }
            ?.let(Uri::fromFile)
            ?.also { uri -> updateState(artworkId, VideoState(localUri = uri)) }
    }

    suspend fun ensureVideo(artworkId: String): Uri {
        cachedVideoUri(artworkId)?.let { return it }

        val download = synchronized(downloadLock) {
            downloads[artworkId] ?: scope.async(start = kotlinx.coroutines.CoroutineStart.LAZY) {
                updateState(artworkId, VideoState(isDownloading = true))
                try {
                    val uri = Uri.fromFile(download(artworkId))
                    updateState(artworkId, VideoState(localUri = uri))
                    uri
                } catch (error: Throwable) {
                    updateState(artworkId, VideoState())
                    throw error
                }
            }.also { deferred ->
                downloads[artworkId] = deferred
                deferred.invokeOnCompletion {
                    synchronized(downloadLock) {
                        if (downloads[artworkId] === deferred) downloads.remove(artworkId)
                    }
                }
                deferred.start()
            }
        }
        return download.await()
    }

    fun close() {
        scope.cancel()
    }

    private fun download(artworkId: String, allowResume: Boolean = true): File {
        validateArtworkId(artworkId)
        if (!cacheDirectory.exists() && !cacheDirectory.mkdirs() && !cacheDirectory.isDirectory) {
            throw IOException("Could not create video cache directory")
        }

        val completedFile = completedFile(artworkId)
        if (completedFile.isFile && completedFile.length() > 0L) return completedFile

        val partialFile = partialFile(artworkId)
        val partialSize = if (allowResume && partialFile.isFile) partialFile.length() else 0L
        val connection = (URL("$BASE_URL${artworkId}_video.mp4").openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            useCaches = false
            requestMethod = "GET"
            if (partialSize > 0L) setRequestProperty("Range", "bytes=$partialSize-")
        }

        try {
            val responseCode = connection.responseCode
            if (responseCode == HTTP_RANGE_NOT_SATISFIABLE) {
                partialFile.delete()
                if (allowResume) return download(artworkId, allowResume = false)
                throw IOException("Video download failed with HTTP $responseCode")
            }
            if (responseCode != HttpURLConnection.HTTP_OK && responseCode != HttpURLConnection.HTTP_PARTIAL) {
                throw IOException("Video download failed with HTTP $responseCode")
            }

            val isResuming = responseCode == HttpURLConnection.HTTP_PARTIAL && partialSize > 0L
            if (isResuming) {
                val contentRange = connection.getHeaderField("Content-Range")
                if (contentRange?.startsWith("bytes $partialSize-") != true) {
                    partialFile.delete()
                    return download(artworkId, allowResume = false)
                }
            } else if (partialFile.exists() && !partialFile.delete()) {
                throw IOException("Could not reset partial video file")
            }

            connection.inputStream.use { input ->
                FileOutputStream(partialFile, isResuming).use { output ->
                    input.copyTo(output, COPY_BUFFER_SIZE)
                    output.fd.sync()
                }
            }
            if (partialFile.length() <= 0L) throw IOException("Downloaded video is empty")

            if (completedFile.exists() && !completedFile.delete()) {
                throw IOException("Could not replace cached video")
            }
            if (!partialFile.renameTo(completedFile)) {
                throw IOException("Could not finalize cached video")
            }
            return completedFile
        } finally {
            connection.disconnect()
        }
    }

    private fun completedFile(artworkId: String) = File(cacheDirectory, "${artworkId}_video.mp4")

    private fun partialFile(artworkId: String) = File(cacheDirectory, "${artworkId}_video.mp4.part")

    private fun updateState(artworkId: String, state: VideoState) {
        _videoStates.update { it + (artworkId to state) }
    }

    private fun validateArtworkId(artworkId: String) {
        require(artworkId.matches(SAFE_ARTWORK_ID)) { "Invalid artwork ID" }
    }

    private companion object {
        const val BASE_URL = "https://www.bio-matic.com/files/paleonto/"
        const val CACHE_DIRECTORY = "PeriodVideos"
        const val CONNECT_TIMEOUT_MILLIS = 15_000
        const val READ_TIMEOUT_MILLIS = 30_000
        const val COPY_BUFFER_SIZE = 1024 * 1024
        const val HTTP_RANGE_NOT_SATISFIABLE = 416
        val SAFE_ARTWORK_ID = Regex("[A-Za-z0-9_-]+")
    }
}
