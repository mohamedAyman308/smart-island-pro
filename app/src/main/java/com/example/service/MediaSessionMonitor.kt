package com.example.service

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import com.example.data.model.MediaPlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MediaSessionMonitor(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _mediaState = MutableStateFlow(MediaPlaybackState())
    val mediaState: StateFlow<MediaPlaybackState> = _mediaState.asStateFlow()

    private var activeController: MediaController? = null
    private var sessionsManager: MediaSessionManager? = null
    private var listenerComponent: ComponentName? = null
    private var progressJob: Job? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            syncFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            syncFromController(activeController)
        }

        override fun onSessionDestroyed() {
            refreshActiveSessions()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            attachBestController(controllers.orEmpty())
        }

    fun attach(componentName: ComponentName) {
        listenerComponent = componentName
        val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            ?: return
        sessionsManager = manager
        runCatching {
            manager.addOnActiveSessionsChangedListener(sessionsChangedListener, componentName)
            val current = manager.getActiveSessions(componentName)
            attachBestController(current)
        }
    }

    fun detach() {
        progressJob?.cancel()
        activeController?.let { runCatching { it.unregisterCallback(controllerCallback) } }
        activeController = null
        sessionsManager?.let {
            runCatching { it.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        }
        _mediaState.value = MediaPlaybackState()
    }

    fun refreshActiveSessions() {
        val manager = sessionsManager ?: return
        val comp = listenerComponent ?: return
        runCatching {
            attachBestController(manager.getActiveSessions(comp))
        }
    }

    fun togglePlayPause() {
        val controller = activeController ?: return
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (playing) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun pauseIfPlaying() {
        val controller = activeController ?: return
        if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
            controller.transportControls.pause()
        }
    }

    fun skipToNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipToPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        activeController?.transportControls?.seekTo(positionMs)
    }

    private fun attachBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.metadata != null
        } ?: controllers.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            activeController?.let { runCatching { it.unregisterCallback(controllerCallback) } }
            activeController = chosen
            chosen?.registerCallback(controllerCallback)
        }
        syncFromController(chosen)
    }

    private fun syncFromController(controller: MediaController?) {
        if (controller == null) {
            progressJob?.cancel()
            _mediaState.value = MediaPlaybackState()
            return
        }

        val metadata = controller.metadata
        val playback = controller.playbackState
        val state = playback?.state ?: PlaybackState.STATE_NONE
        val isPlaying = state == PlaybackState.STATE_PLAYING
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val art = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val position = computeCurrentPosition(playback, duration)

        _mediaState.value = MediaPlaybackState(
            isActive = title.isNotBlank() || isPlaying,
            isPlaying = isPlaying,
            title = title,
            artist = artist,
            album = album,
            packageName = controller.packageName,
            positionMs = position,
            durationMs = duration,
            artwork = art,
        )

        progressJob?.cancel()
        if (isPlaying && duration > 0L) {
            progressJob = scope.launch {
                while (isActive) {
                    delay(500L)
                    val cur = activeController ?: break
                    val pb = cur.playbackState ?: break
                    if (pb.state != PlaybackState.STATE_PLAYING) break
                    val pos = computeCurrentPosition(pb, duration)
                    _mediaState.value = _mediaState.value.copy(positionMs = pos)
                }
            }
        }
    }

    private fun computeCurrentPosition(playback: PlaybackState?, durationMs: Long): Long {
        if (playback == null) return 0L
        var pos = playback.position
        if (playback.state == PlaybackState.STATE_PLAYING && playback.lastPositionUpdateTime > 0L) {
            val delta = SystemClock.elapsedRealtime() - playback.lastPositionUpdateTime
            pos += (delta * playback.playbackSpeed).toLong()
        }
        return if (durationMs > 0L) pos.coerceIn(0L, durationMs) else pos.coerceAtLeast(0L)
    }
}
