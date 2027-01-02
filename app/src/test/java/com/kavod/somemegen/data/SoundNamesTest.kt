package com.kavod.somemegen.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SoundNamesTest {
    @Test
    fun displayNameIsCleanedAndExtensionRemoved() {
        val name = SoundNames.fromDisplayName("  Mon\t super\nson.mp3  ")

        assertEquals("Mon super son", name)
    }

    @Test
    fun missingNameUsesDefault() {
        assertEquals("Mème sonore", SoundNames.fromDisplayName(null))
        assertEquals("Mème sonore", SoundNames.fromDisplayName("   "))
    }

    @Test
    fun longNameIsTruncated() {
        val name = SoundNames.fromDisplayName("a".repeat(80) + ".mp3")

        assertEquals("a".repeat(60), name)
    }
}
