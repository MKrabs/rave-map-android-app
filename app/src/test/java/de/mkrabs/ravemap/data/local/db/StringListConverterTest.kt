package de.mkrabs.ravemap.data.local.db

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class StringListConverterTest {

    private lateinit var converter: StringListConverter

    @Before
    fun setUp() {
        converter = StringListConverter()
    }

    @Test
    fun `empty list converts and back`() {
        val json = converter.fromStringList(emptyList())
        val result = converter.toStringList(json)
        assertEquals(emptyList<String>(), result)
    }

    @Test
    fun `list with items converts correctly`() {
        val original = listOf("party", "rave", "techno")
        val json = converter.fromStringList(original)
        val result = converter.toStringList(json)
        assertEquals(original, result)
    }

    @Test
    fun `single item list works`() {
        val original = listOf("solo")
        val json = converter.fromStringList(original)
        val result = converter.toStringList(json)
        assertEquals(original, result)
    }
}
