package com.example.todoapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `fromPriority returns enum name`() {
        assertEquals("LOW", converters.fromPriority(Priority.LOW))
        assertEquals("MEDIUM", converters.fromPriority(Priority.MEDIUM))
        assertEquals("HIGH", converters.fromPriority(Priority.HIGH))
    }

    @Test
    fun `toPriority parses enum name`() {
        assertEquals(Priority.LOW, converters.toPriority("LOW"))
        assertEquals(Priority.MEDIUM, converters.toPriority("MEDIUM"))
        assertEquals(Priority.HIGH, converters.toPriority("HIGH"))
    }

    @Test
    fun `conversion round trips for every priority`() {
        Priority.values().forEach { priority ->
            assertEquals(priority, converters.toPriority(converters.fromPriority(priority)))
        }
    }

    @Test
    fun `toPriority rejects unknown value`() {
        assertThrows(IllegalArgumentException::class.java) { converters.toPriority("URGENT") }
    }
}
