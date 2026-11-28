package com.example.tvplayer

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_player)
        playerView = findViewById(R.id.playerView)

        val isVideo = intent.getBooleanExtra("video", true)
        if (!isVideo) playerView.controllerShowTimeoutMs = 0 // keep controls visible for music
    }

    override fun onStart() {
        super.onStart()
        val uris = intent.getStringArrayListExtra("uris") ?: return
        val titles = intent.getStringArrayListExtra("titles") ?: arrayListOf()
        val index = intent.getIntExtra("index", 0)

        val items = uris.mapIndexed { i, u ->
            MediaItem.Builder()
                .setUri(u)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(titles.getOrNull(i)).build())
                .build()
        }
        player = ExoPlayer.Builder(this).build().also {
            playerView.player = it
            it.setMediaItems(items, index, 0L)
            it.prepare()
            it.playWhenReady = true
        }
    }

    // Lets the remote's D-pad and media keys control the player
    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        playerView.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun onStop() {
        super.onStop()
        playerView.player = null
        player?.release()
        player = null
    }
}
