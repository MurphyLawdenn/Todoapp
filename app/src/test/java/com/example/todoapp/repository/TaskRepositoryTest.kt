package com.example.todoapp.repository

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.todoapp.data.FakeTaskDao
import com.example.todoapp.data.FakeTaskDao.Operation
import com.example.todoapp.data.Priority
import com.example.todoapp.data.Task
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class TaskRepositoryTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var dao: FakeTaskDao
    private lateinit var repository: TaskRepository

    @Before
    fun setUp() {
        dao = FakeTaskDao()
        repository = TaskRepository(dao)
    }

    @Test
    fun `exposes the dao streams`() {
        assertEquals(dao.getAllTasks(), repository.allTasks)
        assertEquals(dao.getActiveTasks(), repository.activeTasks)
        assertEquals(dao.getCompletedTasks(), repository.completedTasks)
        assertEquals(dao.getActiveTaskCount(), repository.activeTaskCount)
    }

    @Test
    fun `insertTask delegates to the dao`() = runTest {
        val task = Task(id = 1, title = "Walk the dog", priority = Priority.HIGH)

        repository.insertTask(task)

        assertEquals(listOf(Operation.Insert(task)), dao.operations)
    }

    @Test
    fun `updateTask delegates to the dao`() = runTest {
        val task = Task(id = 1, title = "Walk the dog")
        repository.insertTask(task)
        dao.operations.clear()

        val updated = task.copy(title = "Walk the cat")
        repository.updateTask(updated)

        assertEquals(listOf(Operation.Update(updated)), dao.operations)
    }

    @Test
    fun `deleteTask delegates to the dao`() = runTest {
        val task = Task(id = 1, title = "Walk the dog")
        repository.insertTask(task)
        dao.operations.clear()

        repository.deleteTask(task)

        assertEquals(listOf(Operation.Delete(task)), dao.operations)
    }

    @Test
    fun `deleteCompletedTasks delegates to the dao`() = runTest {
        repository.deleteCompletedTasks()

        assertEquals(listOf(Operation.DeleteCompleted), dao.operations)
    }

    @Test
    fun `dao streams reflect the writes made through the repository`() = runTest {
        val active = Task(id = 1, title = "Active")
        val done = Task(id = 2, title = "Done", isCompleted = true)

        repository.insertTask(active)
        repository.insertTask(done)

        assertEquals(listOf(active, done), repository.allTasks.value)
        assertEquals(listOf(active), repository.activeTasks.value)
        assertEquals(listOf(done), repository.completedTasks.value)
        assertEquals(1, repository.activeTaskCount.value)

        repository.deleteCompletedTasks()

        assertEquals(listOf(active), repository.allTasks.value)
        assertEquals(emptyList<Task>(), repository.completedTasks.value)
    }
}
