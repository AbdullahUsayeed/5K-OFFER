package com.usayeedautomotives.carlauncher.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Reads live playback metadata from the active MediaSession (Spotify, YouTube Music, etc.)
 * without requiring Spotify SDK or account access.
 *
 * Requires the user to grant Notification Access once via Settings.
 */
object MediaSessionReader {

    private val _state = MutableStateFlow(MediaPlaybackState())
    val state: StateFlow<MediaPlaybackState> = _state

    private var activeController: android.media.session.MediaController? = null

    fun play()           { activeController?.transportControls?.play() }
    fun pause()          { activeController?.transportControls?.pause() }
    fun skipToNext()     { activeController?.transportControls?.skipToNext() }
    fun skipToPrevious() { activeController?.transportControls?.skipToPrevious() }
    fun togglePlayPause() {
        val ctrl = activeController ?: return
        if (ctrl.playbackState?.state == PlaybackState.STATE_PLAYING) pause() else play()
    }

    fun refresh(context: Context) {
        try {
            val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE)
                    as? MediaSessionManager ?: return

            val listenerComponent = ComponentName(context, CarNotificationListenerService::class.java)
            val controllers = manager.getActiveSessions(listenerComponent)

            // Pick the first actively playing session, or the first one available
            val controller = controllers.firstOrNull { ctrl ->
                ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
            } ?: controllers.firstOrNull()

            if (controller == null) {
                activeController = null
                _state.value = MediaPlaybackState()
                return
            }

            activeController = controller

            val metadata = controller.metadata
            val playback = controller.playbackState

            val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
            val artist = (
                metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ).orEmpty()
            val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
            val position = playback?.position ?: 0L
            val isPlaying = playback?.state == PlaybackState.STATE_PLAYING

            _state.value = MediaPlaybackState(
                title = title,
                artist = artist,
                isPlaying = isPlaying,
                positionMs = position,
                durationMs = duration,
                packageName = controller.packageName ?: ""
            )
        } catch (_: SecurityException) {
            // Notification access not granted yet — leave state empty
        } catch (_: Exception) {
            // Any other failure — silently ignore
        }
    }

    /**
     * Returns true if the user has granted Notification Listener access
     * (needed for MediaSessionManager.getActiveSessions).
     */
    fun isPermissionGranted(context: Context): Boolean {
        val flat = android.provider.Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val component = ComponentName(context, CarNotificationListenerService::class.java)
        return flat.contains(component.flattenToString())
    }
}

/**
 * Minimal NotificationListenerService — we don't use notifications directly,
 * but the system requires this service to be declared and enabled before
 * MediaSessionManager.getActiveSessions() is allowed.
 */
class CarNotificationListenerService : NotificationListenerService()
