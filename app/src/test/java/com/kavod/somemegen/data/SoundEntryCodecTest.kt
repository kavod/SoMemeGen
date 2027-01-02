package com.kavod.somemegen.data

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundEntryCodecTest {
    @Test
    fun roundTripPreservesEntries() {
        val entries = listOf(
            SoundEntry("first-id", "Mème sonore 🎉", "first-id.mp3"),
            SoundEntry("second-id", "Autre son", "second-id.ogg"),
        )

        val decoded = SoundEntryCodec.decode(SoundEntryCodec.encode(entries))

        assertEquals(entries, decoded)
    }

    @Test
    fun decodeReturnsEmptyForMissingOrMalformedData() {
        assertTrue(SoundEntryCodec.decode(null).isEmpty())
        assertTrue(SoundEntryCodec.decode("").isEmpty())
        assertTrue(SoundEntryCodec.decode("not-base64").isEmpty())
        assertTrue(SoundEntryCodec.decode(Base64.getEncoder().encodeToString(byteArrayOf(0, 0))).isEmpty())
    }

    @Test
    fun decodeRejectsUnsupportedVersion() {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeInt(2)
            output.writeInt(0)
        }
        val encoded = Base64.getEncoder().encodeToString(bytes.toByteArray())

        assertTrue(SoundEntryCodec.decode(encoded).isEmpty())
    }
}
