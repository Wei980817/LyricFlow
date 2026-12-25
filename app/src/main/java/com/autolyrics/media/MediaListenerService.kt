package com.autolyrics.media

import android.content.ComponentName
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MediaListenerService : NotificationListenerService() {

    private lateinit var sessionManager: MediaSessionManager
    private var selectedController: MediaController? = null

    private val sessionsListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            pickBestSession(controllers)
        }

    override fun onCreate() {
        super.onCreate()
        sessionManager = getSystemService(MEDIA_SESSION_SERVICE) as MediaSessionManager
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            sessionManager.addOnActiveSessionsChangedListener(
                sessionsListener,
                ComponentName(this, MediaListenerService::class.java)
            )
            updateSessions()
        } catch (_: SecurityException) { }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            sessionManager.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) { }
        selectedController = null
        MediaTracker.getInstance(this).onMediaSessionChanged(null)
    }

    // Do not query and re-register media sessions for every notification.
    // NotificationListenerService receives notifications from many unrelated apps;
    // active-session and MediaController callbacks are sufficient for media updates.
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Intentionally ignored.
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Intentionally ignored.
    }

    private fun updateSessions() {
        try {
            val controllers = sessionManager.getActiveSessions(
                ComponentName(this, MediaListenerService::class.java)
            )
            pickBestSession(controllers)
        } catch (_: SecurityException) { }
    }

    private fun pickBestSession(controllers: List<MediaController>?) {
        val filtered = controllers?.filter { it.packageName != packageName }
        if (filtered.isNullOrEmpty()) {
            if (selectedController != null) {
                selectedController = null
                MediaTracker.getInstance(this).onMediaSessionChanged(null)
            }
            return
        }

        val playing = filtered.firstOrNull { controller ->
            controller.playbackState?.state == PlaybackState.STATE_PLAYING
        }

        val best = playing ?: filtered.first()

        // Avoid unregistering/registering the same MediaController repeatedly.
        if (selectedController?.sessionToken == best.sessionToken) return

        selectedController = best
        MediaTracker.getInstance(this).onMediaSessionChanged(best)
    }
}
