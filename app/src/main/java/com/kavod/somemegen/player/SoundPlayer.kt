package com.kavod.somemegen.player

import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File

class SoundPlayer(
    private val onStarted: (String) -> Unit,
    private val onCompleted: (String) -> Unit,
    private val onError: (String) -> Unit,
) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentId: String? = null

    fun play(id: String, file: File) {
        release()
        currentId = id
        val player = MediaPlayer()
        mediaPlayer = player

        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            player.setDataSource(file.absolutePath)
            player.setOnPreparedListener { prepared ->
                if (mediaPlayer === prepared && currentId == id) {
                    try {
                        prepared.start()
                        onStarted(id)
                    } catch (_: IllegalStateException) {
                        release()
                        onError(id)
                    }
                }
            }
            player.setOnCompletionListener { completed ->
                if (mediaPlayer === completed && currentId == id) {
                    release()
                    onCompleted(id)
                }
            }
            player.setOnErrorListener { failed, _, _ ->
                if (mediaPlayer === failed && currentId == id) {
                    release()
                    onError(id)
                }
                true
            }
            player.prepareAsync()
        } catch (_: Exception) {
            if (mediaPlayer === player && currentId == id) {
                release()
                onError(id)
            }
        }
    }

    fun stop() {
        release()
    }

    private fun release() {
        val player = mediaPlayer ?: return
        mediaPlayer = null
        currentId = null
        player.setOnPreparedListener(null)
        player.setOnCompletionListener(null)
        player.setOnErrorListener(null)
        try {
            player.stop()
        } catch (_: IllegalStateException) {
        }
        player.release()
    }
}
