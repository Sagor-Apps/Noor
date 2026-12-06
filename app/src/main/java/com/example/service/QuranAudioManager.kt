package com.example.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.domain.model.ReciterOption
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class QuranPlaybackState(
    val activeSurahNumber: Int? = null,
    val activeSurahTitle: String = "",
    val reciterName: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val downloadingSurahs: Set<Int> = emptySet(),
    val downloadProgress: Map<Int, Float> = emptyMap(),
    val errorMessage: String? = null,
)

@Singleton
class QuranAudioManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val okHttpClient = OkHttpClient()

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var progressJob: Job? = null

    private fun ensureController(onReady: (MediaController) -> Unit) {
        val existing = controller
        if (existing != null && existing.isConnected) {
            onReady(existing)
            return
        }
        val token = SessionToken(context, ComponentName(context, QuranPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching {
                    val ctrl = future.get()
                    controller = ctrl
                    attachListener(ctrl)
                    onReady(ctrl)
                }.onFailure { err ->
                    _state.update { it.copy(errorMessage = err.localizedMessage, isBuffering = false) }
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun attachListener(ctrl: MediaController) {
        ctrl.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startProgressLoop() else progressJob?.cancel()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _state.update {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        durationMs = ctrl.duration.coerceAtLeast(0L),
                    )
                }
                if (playbackState == Player.STATE_ENDED) {
                    _state.update { it.copy(isPlaying = false, positionMs = 0L) }
                }
            }
        })
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val ctrl = controller
                if (ctrl != null && ctrl.isPlaying) {
                    _state.update {
                        it.copy(
                            positionMs = ctrl.currentPosition.coerceAtLeast(0L),
                            durationMs = ctrl.duration.coerceAtLeast(0L),
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    fun localAudioFile(reciterId: String, surahNumber: Int): File {
        val dir = File(context.filesDir, "quran_audio/$reciterId")
        return File(dir, "$surahNumber.mp3")
    }

    fun isSurahDownloaded(reciterId: String, surahNumber: Int): Boolean {
        val file = localAudioFile(reciterId, surahNumber)
        return file.exists() && file.length() > 1024L
    }

    fun playSurah(surahNumber: Int, surahTitle: String, reciter: ReciterOption) {
        val localFile = localAudioFile(reciter.id, surahNumber)
        val uri = if (localFile.exists() && localFile.length() > 1024L) {
            Uri.fromFile(localFile)
        } else {
            Uri.parse("${reciter.baseAudioUrl}/$surahNumber.mp3")
        }

        _state.update {
            it.copy(
                activeSurahNumber = surahNumber,
                activeSurahTitle = surahTitle,
                reciterName = reciter.nameEnglish,
                isBuffering = true,
                errorMessage = null,
            )
        }

        ensureController { ctrl ->
            val mediaItem = MediaItem.Builder()
                .setMediaId("${reciter.id}_$surahNumber")
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(surahTitle)
                        .setArtist(reciter.nameEnglish)
                        .build()
                )
                .build()
            ctrl.setMediaItem(mediaItem)
            ctrl.prepare()
            ctrl.play()
        }
    }

    fun togglePlayPause() {
        val ctrl = controller ?: return
        if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        _state.update { it.copy(positionMs = positionMs) }
    }

    fun stopPlayback() {
        controller?.stop()
        _state.update {
            it.copy(isPlaying = false, isBuffering = false, positionMs = 0L, activeSurahNumber = null)
        }
    }

    fun downloadSurah(surahNumber: Int, reciter: ReciterOption, onComplete: (Boolean) -> Unit = {}) {
        if (_state.value.downloadingSurahs.contains(surahNumber)) return
        scope.launch {
            _state.update {
                it.copy(
                    downloadingSurahs = it.downloadingSurahs + surahNumber,
                    downloadProgress = it.downloadProgress + (surahNumber to 0f),
                    errorMessage = null,
                )
            }
            val success = withContext(Dispatchers.IO) {
                runCatching {
                    val url = "${reciter.baseAudioUrl}/$surahNumber.mp3"
                    val request = Request.Builder().url(url).build()
                    val response = okHttpClient.newCall(request).execute()
                    if (!response.isSuccessful) error("HTTP ${response.code}")
                    val body = response.body ?: error("Empty body")
                    val total = body.contentLength()
                    val target = localAudioFile(reciter.id, surahNumber)
                    target.parentFile?.mkdirs()
                    val temp = File(target.parentFile, "${surahNumber}.tmp")
                    body.byteStream().use { input ->
                        FileOutputStream(temp).use { output ->
                            val buf = ByteArray(8192)
                            var downloaded = 0L
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                output.write(buf, 0, read)
                                downloaded += read
                                if (total > 0L) {
                                    val pct = (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                    _state.update { st ->
                                        st.copy(downloadProgress = st.downloadProgress + (surahNumber to pct))
                                    }
                                }
                            }
                        }
                    }
                    temp.renameTo(target)
                }.isSuccess
            }
            _state.update {
                it.copy(
                    downloadingSurahs = it.downloadingSurahs - surahNumber,
                    downloadProgress = it.downloadProgress - surahNumber,
                )
            }
            onComplete(success)
        }
    }

    fun deleteDownloadedSurah(reciterId: String, surahNumber: Int) {
        val file = localAudioFile(reciterId, surahNumber)
        if (file.exists()) file.delete()
    }
}
