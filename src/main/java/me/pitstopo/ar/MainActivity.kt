package me.pitstopo.ar

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : Activity() {
    private lateinit var artist: TextView
    private lateinit var track: TextView
    private lateinit var control: PixelIcon
    private lateinit var current: TextView
    private lateinit var total: TextView
    private lateinit var hint: TextView
    private var controller: MediaController? = null
    private var metadata: MediaMetadata? = null
    private var playback: PlaybackState? = null

    private val accent = Color.parseColor("#FF39FF14")
    private val dim = Color.parseColor("#FF0FA85A")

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
            current.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val pixel = Typeface.createFromAsset(assets, "press_start_2p.ttf")
        artist = label(pixel, 18f, dim)
        track = label(pixel, 18f, accent).apply { setPadding(0, dp(12), 0, 0) }
        control = PixelIcon(this)
        current = label(pixel, 30f, accent)
        total = label(pixel, 12f, dim).apply { setPadding(8, 0, 0, 0) }
        hint = label(pixel, 8f, dim)
        val time = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(16))
            addView(current)
            addView(total)
        }
        val title = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(64), dp(16), 0)
            addView(artist)
            addView(track)
        }
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(time)
            addView(hint)
        }
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(title, FrameLayout.LayoutParams(-1, -2).apply { gravity = Gravity.TOP })
            addView(control, FrameLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER })
            addView(bottom, FrameLayout.LayoutParams(-1, -2).apply {
                gravity = Gravity.BOTTOM
                bottomMargin = dp(24)
            })
        }
        setContentView(root)
        fullscreen()
        show()
        current.postDelayed(ticker, 1000)
        root.setOnTouchListener { _, event ->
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

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) fullscreen()
    }

    override fun onDestroy() {
        current.removeCallbacks(ticker)
        controller?.unregisterCallback(callback)
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun fullscreen() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    private fun label(font: Typeface, size: Float, color: Int) = TextView(this).apply {
        typeface = font
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        includeFontPadding = false
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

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
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        // Spotify appends " • <context>" to the artist key.
        val name = artist.substringBefore(" • ")
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0
        val state = playback
        val playing = state?.state == PlaybackState.STATE_PLAYING
        val position = if (state == null) 0L else {
            val at = state.position
            if (playing) at + ((SystemClock.elapsedRealtime() - state.lastPositionUpdateTime) * state.playbackSpeed).toLong()
            else at
        }
        this.artist.text = if (title == null) "" else name
        track.text = title ?: if (hasAccess()) {
            "PLAY A SONG OR PODCAST IN SPOTIFY"
        } else {
            "ALLOW AR TO READ NOTIFICATIONS IN SETTINGS"
        }
        control.playing = playing
        control.visibility = if (title == null) View.INVISIBLE else View.VISIBLE
        current.text = if (duration > 0) time(position) else ""
        total.text = if (duration > 0) " / ${time(duration)}" else ""
        hint.text = if (title == null) "" else "TOUCH TO PLAY/PAUSE"
    }

    private fun time(ms: Long): String {
        val seconds = ms / 1000
        return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    }
}

class PixelIcon(context: Context) : View(context) {
    var playing = false
        set(value) {
            if (field == value) return
            field = value
            changedAt = SystemClock.uptimeMillis()
            invalidate()
        }

    private var changedAt = SystemClock.uptimeMillis() - 2000

    private val paint = Paint().apply {
        isAntiAlias = false
    }

    // Right-pointing play triangle, 6 rows, 24 pixels.
    private val cells = buildList {
        intArrayOf(2, 4, 6, 6, 4, 2).forEachIndexed { y, width ->
            repeat(width) { add(1 + it to y) }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = (resources.displayMetrics.widthPixels * 0.40f).toInt()
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        val unit = width / 10.0
        val center = width / 2.0
        val ring = width * 0.375
        val spans = 2 * Math.PI / cells.size
        val settle = 400.0 + (cells.size - 1) * 40.0

        cells.forEachIndexed { i, cell ->
            val iconX = center + (cell.first - 3.5) * unit
            val iconY = center + (cell.second - 2.5) * unit
            val speed = 0.6 + (i * 7 % 9) * 0.2
            val angle = i * spans + speed * (now / 1000.0)
            val ringX = center + cos(angle) * ring
            val ringY = center + sin(angle) * ring
            val (x, y) = if (playing) {
                val out = ease(((now - changedAt - i * 30.0) / 300.0).coerceIn(0.0, 1.0))
                lerp(iconX, iconY, ringX, ringY, out)
            } else {
                val pausedAngle = i * spans + speed * (changedAt / 1000.0)
                val startX = center + cos(pausedAngle) * ring
                val startY = center + sin(pausedAngle) * ring
                val back = ease(((now - changedAt - i * 40.0) / 400.0).coerceIn(0.0, 1.0))
                lerp(startX, startY, iconX, iconY, back)
            }
            paint.color = Color.HSVToColor(floatArrayOf((i * 360f / cells.size) % 360f, 0.85f, 1f))
            val half = (unit / 2).toFloat()
            val fx = x.toFloat()
            val fy = y.toFloat()
            canvas.drawRect(fx - half, fy - half, fx + half, fy + half, paint)
        }

        if (playing || now - changedAt < settle) postInvalidateOnAnimation()
    }

    private fun ease(t: Double) = t * t * (3 - 2 * t)

    private fun lerp(ax: Double, ay: Double, bx: Double, by: Double, t: Double) =
        (ax + (bx - ax) * t) to (ay + (by - ay) * t)
}
