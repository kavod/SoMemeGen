package com.kavod.somemegen.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kavod.somemegen.R
import com.kavod.somemegen.data.SoundEntry
import com.kavod.somemegen.data.SoundRepository
import com.kavod.somemegen.player.SoundPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SoundViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application
    private val repository = SoundRepository(application)
    private val player = SoundPlayer(
        onStarted = ::handleStarted,
        onCompleted = ::handleCompleted,
        onError = ::handlePlaybackError,
    )

    var sounds by mutableStateOf(repository.load())
        private set
    var playingId by mutableStateOf<String?>(null)
        private set
    var pendingId by mutableStateOf<String?>(null)
        private set
    var isImporting by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun importSound(uri: Uri) {
        if (isImporting) return
        isImporting = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repository.import(uri) }
            }
            isImporting = false
            result.onSuccess { entry ->
                sounds = sounds + entry
                message = app.getString(R.string.import_success, entry.name)
            }.onFailure {
                message = app.getString(R.string.import_error)
            }
        }
    }

    fun toggleSound(entry: SoundEntry) {
        if (playingId == entry.id || pendingId == entry.id) {
            stop()
            return
        }

        val file = try {
            repository.fileFor(entry)
        } catch (_: Exception) {
            message = app.getString(R.string.file_missing)
            return
        }
        if (!file.isFile) {
            message = app.getString(R.string.file_missing)
            return
        }

        playingId = null
        pendingId = entry.id
        player.play(entry.id, file)
    }

    fun stop() {
        player.stop()
        playingId = null
        pendingId = null
    }

    fun deleteSound(entry: SoundEntry) {
        if (playingId == entry.id || pendingId == entry.id) stop()
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repository.delete(entry) }
            }
            result.onSuccess { deleted ->
                if (deleted) {
                    sounds = sounds.filterNot { it.id == entry.id }
                } else {
                    message = app.getString(R.string.delete_error)
                }
            }.onFailure {
                message = app.getString(R.string.delete_error)
            }
        }
    }

    fun onMessageShown() {
        message = null
    }

    override fun onCleared() {
        player.stop()
        super.onCleared()
    }

    private fun handleStarted(id: String) {
        if (pendingId == id) {
            pendingId = null
            playingId = id
        }
    }

    private fun handleCompleted(id: String) {
        if (playingId == id || pendingId == id) {
            playingId = null
            pendingId = null
        }
    }

    private fun handlePlaybackError(id: String) {
        if (playingId == id || pendingId == id) {
            playingId = null
            pendingId = null
            message = app.getString(R.string.playback_error)
        }
    }
}
