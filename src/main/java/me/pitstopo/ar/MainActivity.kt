package me.pitstopo.ar

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var controller: MediaController? = null
    private var metadata: MediaMetadata? = null
    private var playback: PlaybackState? = null

    private val callback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            this@MainActivity.metadata = metadata
            show()
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            playback = state
            show()
        }

        override fun onSessionDestroyed() {
            controller = null
            metadata = null
            playback = null
            connect()
        }
    }

    private val ticker = object : Runnable {
        override fun run() {
            show()
            status.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 24f
        }
        setContentView(status)
        show()
        status.postDelayed(ticker, 1000)
        status.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val audio = getSystemService(AudioManager::class.java)
                audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            }
            true
        }
        if (!hasAccess()) {
            val settings = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            if (settings.resolveActivity(packageManager) != null) startActivity(settings)
        }
    }

    override fun onResume() {
        super.onResume()
        connect()
    }

    override fun onDestroy() {
        status.removeCallbacks(ticker)
        controller?.unregisterCallback(callback)
        super.onDestroy()
    }

    private fun hasAccess(): Boolean =
        Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
            .contains(Listener::class.java.name)

    private fun connect() {
        if (!hasAccess()) return
        val manager = getSystemService(MediaSessionManager::class.java)
        val session = try {
            manager.getActiveSessions(ComponentName(this, Listener::class.java))
                .firstOrNull { it.packageName == "com.spotify.music" }
        } catch (e: SecurityException) {
            null
        }
        controller?.unregisterCallback(callback)
        controller = session
        metadata = session?.metadata
        playback = session?.playbackState
        session?.registerCallback(callback)
        show()
    }

    private fun show() {
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0
        val state = playback
        val playing = state?.state == PlaybackState.STATE_PLAYING
        val position = if (state == null) 0L else {
            val at = state.position
            if (playing) at + ((SystemClock.elapsedRealtime() - state.lastPositionUpdateTime) * state.playbackSpeed).toLong()
            else at
        }
        val time = if (duration > 0) "\n${time(position)} / ${time(duration)}" else ""
        status.text = (if (title == null) {
            if (hasAccess()) "Play a song or podcast in Spotify"
            else "Allow ar to read notifications in Settings"
        } else {
            "$artist - $title\n${if (playing) "playing" else "paused"}$time"
        }) + "\ntouch to play/pause"
    }

    private fun time(ms: Long): String {
        val seconds = ms / 1000
        return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    }
}
