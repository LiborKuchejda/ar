package me.pitstopo.ar

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var track: String? = null
    private var artist: String? = null
    private var playing = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                "com.spotify.music.metadatachanged" -> {
                    track = intent.getStringExtra("track")
                    artist = intent.getStringExtra("artist")
                }
                "com.spotify.music.playbackstatechanged" -> {
                    playing = intent.getBooleanExtra("playing", false)
                }
            }
            show()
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

        val filter = IntentFilter().apply {
            addAction("com.spotify.music.metadatachanged")
            addAction("com.spotify.music.playbackstatechanged")
        }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    override fun onDestroy() {
        unregisterReceiver(receiver)
        super.onDestroy()
    }

    private fun show() {
        status.text = if (track == null) {
            "Play a song or podcast in Spotify\n(enable Device Broadcast Status in Spotify settings)"
        } else {
            "$artist - $track\n${if (playing) "playing" else "paused"}"
        }
    }
}
