package com.example.todoapp.ui

import com.example.todoapp.data.Priority
import com.example.todoapp.data.Task
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskDiffCallbackTest {

    private val callback = TaskAdapter.TaskDiffCallback()

    private val task = Task(id = 1, title = "Walk the dog", createdAt = 100L)

    @Test
    fun `items with the same id are the same item`() {
        assertTrue(callback.areItemsTheSame(task, task.copy(title = "Walk the cat")))
    }

    @Test
    fun `items with different ids are different items`() {
        assertFalse(callback.areItemsTheSame(task, task.copy(id = 2)))
    }

    @Test
    fun `identical contents are equal`() {
        assertTrue(callback.areContentsTheSame(task, task.copy()))
    }

    @Test
    fun `any changed field makes the contents differ`() {
        assertFalse(callback.areContentsTheSame(task, task.copy(title = "Other")))
        assertFalse(callback.areContentsTheSame(task, task.copy(description = "Other")))
        assertFalse(callback.areContentsTheSame(task, task.copy(isCompleted = true)))
        assertFalse(callback.areContentsTheSame(task, task.copy(priority = Priority.HIGH)))
        assertFalse(callback.areContentsTheSame(task, task.copy(createdAt = 200L)))
    }
}
