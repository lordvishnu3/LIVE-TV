package com.example.livetv

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import com.example.livetv.databinding.ActivityPlayerBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem

class PlayerActivity : ComponentActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val title = intent.getStringExtra("title") ?: "Channel"
        val url = intent.getStringExtra("url") ?: ""
        binding.playerView.keepScreenOn = true
        binding.playerView.controllerShowTimeoutMs = 3000
        binding.playerView.setControllerOnFullScreenModeChangedListener { full ->
            toggleFullscreen(full)
        }

        player = ExoPlayer.Builder(this).build()
        binding.playerView.player = player
        val item = MediaItem.Builder().setUri(url).setLiveConfiguration(
            MediaItem.LiveConfiguration.Builder().setMaxPlaybackSpeed(1.02f).build()
        ).setMediaId(title).build()
        player?.setMediaItem(item)
        player?.prepare()
        player?.play()
        enterImmersive()
    }

    private fun toggleFullscreen(full: Boolean) {
        if (full) enterImmersive() else exitImmersive()
    }

    private fun enterImmersive() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    private fun exitImmersive() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.playerView.player = null
        player?.release()
        player = null
    }
}
