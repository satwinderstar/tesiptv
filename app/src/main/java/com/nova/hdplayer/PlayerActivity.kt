package com.nova.hdplayer

import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class PlayerActivity : Activity() {
    private lateinit var view: PlayerView
    private var player: ExoPlayer? = null
    private var position = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_FULLSCREEN)
        view = PlayerView(this).apply { setShowSubtitleButton(true); setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS) }
        setContentView(view)
        title = intent.getStringExtra("title")
    }

    override fun onStart() {
        super.onStart()
        val http = DefaultHttpDataSource.Factory().setUserAgent("NovaHDPlayer/1.0").setAllowCrossProtocolRedirects(true)
        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(DefaultDataSource.Factory(this, http)))
            .build().also {
                view.player = it
                it.addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        Toast.makeText(this@PlayerActivity, "ਵੀਡੀਓ ਨਹੀਂ ਚੱਲੀ: ${error.errorCodeName}", Toast.LENGTH_LONG).show()
                    }
                })
                it.setMediaItem(MediaItem.fromUri(intent.getStringExtra("url") ?: return finish()), position)
                it.prepare(); it.play()
            }
    }

    override fun dispatchKeyEvent(event: KeyEvent) = view.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun onStop() {
        player?.let { position = if (it.isCurrentMediaItemLive) 0L else it.currentPosition; it.release() }
        player = null
        super.onStop()
    }
}
