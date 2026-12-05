package com.example.todoapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskTest {

    @Test
    fun `defaults leave the task unsaved, active and medium priority`() {
        val before = System.currentTimeMillis()
        val task = Task(title = "Buy milk")
        val after = System.currentTimeMillis()

        assertEquals(0, task.id)
        assertEquals("", task.description)
        assertFalse(task.isCompleted)
        assertEquals(Priority.MEDIUM, task.priority)
        assertTrue(task.createdAt in before..after)
    }

    @Test
    fun `copy only changes the requested fields`() {
        val task = Task(id = 7, title = "Buy milk", description = "2%", createdAt = 100L)

        val toggled = task.copy(isCompleted = true)

        assertTrue(toggled.isCompleted)
        assertEquals(task.id, toggled.id)
        assertEquals(task.title, toggled.title)
        assertEquals(task.description, toggled.description)
        assertEquals(task.priority, toggled.priority)
        assertEquals(task.createdAt, toggled.createdAt)
    }

    @Test
    fun `equality is structural`() {
        val task = Task(id = 1, title = "Walk", createdAt = 1L)

        assertEquals(task, Task(id = 1, title = "Walk", createdAt = 1L))
        assertEquals(task.hashCode(), Task(id = 1, title = "Walk", createdAt = 1L).hashCode())
        assertNotEquals(task, task.copy(title = "Run"))
    }

    @Test
    fun `priority ordering goes from low to high`() {
        assertEquals(listOf(Priority.LOW, Priority.MEDIUM, Priority.HIGH), Priority.values().toList())
        assertTrue(Priority.HIGH.ordinal > Priority.MEDIUM.ordinal)
        assertTrue(Priority.MEDIUM.ordinal > Priority.LOW.ordinal)
    }
}
