package com.kavod.somemegen.data

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.Base64

internal object SoundEntryCodec {
    private const val VERSION = 1
    private const val MAX_SOUNDS = 1_000

    fun encode(entries: List<SoundEntry>): String {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeInt(VERSION)
            output.writeInt(entries.size)
            entries.forEach { entry ->
                output.writeUTF(entry.id)
                output.writeUTF(entry.name)
                output.writeUTF(entry.fileName)
            }
        }
        return Base64.getEncoder().encodeToString(bytes.toByteArray())
    }

    fun decode(encoded: String?): List<SoundEntry> {
        if (encoded.isNullOrBlank()) return emptyList()

        return try {
            val bytes = Base64.getDecoder().decode(encoded)
            DataInputStream(ByteArrayInputStream(bytes)).use { input ->
                if (input.readInt() != VERSION) return emptyList()
                val count = input.readInt()
                if (count !in 0..MAX_SOUNDS) return emptyList()

                val entries = ArrayList<SoundEntry>(count)
                repeat(count) {
                    entries += SoundEntry(
                        id = input.readUTF(),
                        name = input.readUTF(),
                        fileName = input.readUTF(),
                    )
                }
                entries
            }
        } catch (_: IOException) {
            emptyList()
        } catch (_: IllegalArgumentException) {
            emptyList()
        }
    }
}
