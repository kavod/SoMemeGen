package com.kavod.somemegen.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

class SoundRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val soundsDirectory = File(appContext.filesDir, SOUNDS_DIRECTORY).apply {
        mkdirs()
    }

    fun load(): List<SoundEntry> = SoundEntryCodec.decode(preferences.getString(KEY_SOUNDS, null))

    fun import(uri: Uri): SoundEntry {
        val displayName = queryDisplayName(uri)
        val id = UUID.randomUUID().toString()
        val extension = extensionFor(displayName, appContext.contentResolver.getType(uri))
        val destination = File(soundsDirectory, "$id$extension")

        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Unable to open audio input")
            input.use { source ->
                FileOutputStream(destination).use { output ->
                    source.copyTo(output)
                }
            }
            if (destination.length() == 0L) throw IOException("Empty audio file")

            val entry = SoundEntry(
                id = id,
                name = SoundNames.fromDisplayName(displayName),
                fileName = destination.name,
            )
            if (!save(load() + entry)) throw IOException("Unable to save sound entry")
            return entry
        } catch (error: Exception) {
            destination.delete()
            throw error
        }
    }

    fun delete(entry: SoundEntry): Boolean {
        val current = load()
        if (current.none { it.id == entry.id }) return true
        if (!save(current.filterNot { it.id == entry.id })) return false

        fileFor(entry).delete()
        return true
    }

    fun fileFor(entry: SoundEntry): File {
        if (entry.fileName != File(entry.fileName).name) {
            throw IOException("Invalid audio file name")
        }
        return File(soundsDirectory, entry.fileName)
    }

    private fun save(entries: List<SoundEntry>): Boolean = preferences
        .edit()
        .putString(KEY_SOUNDS, SoundEntryCodec.encode(entries))
        .commit()

    private fun queryDisplayName(uri: Uri): String? = appContext.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    )?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
    }

    private fun extensionFor(displayName: String?, mimeType: String?): String {
        val nameExtension = displayName
            ?.substringAfterLast('.', "")
            ?.takeIf { it.matches(safeExtension) }
        val mimeExtension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
        val extension = nameExtension ?: mimeExtension?.takeIf { it.matches(safeExtension) }
        return if (extension == null) ".audio" else ".$extension"
    }

    private companion object {
        const val PREFERENCES_NAME = "sound_library"
        const val KEY_SOUNDS = "entries"
        const val SOUNDS_DIRECTORY = "sounds"
        val safeExtension = Regex("[A-Za-z0-9]{1,5}")
    }
}
