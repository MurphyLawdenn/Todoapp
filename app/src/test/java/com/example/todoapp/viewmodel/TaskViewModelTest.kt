package com.example.todoapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.todoapp.data.FakeTaskDao
import com.example.todoapp.data.FakeTaskDao.Operation
import com.example.todoapp.data.Priority
import com.example.todoapp.data.Task
import com.example.todoapp.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = UnconfinedTestDispatcher()

    private lateinit var dao: FakeTaskDao
    private lateinit var viewModel: TaskViewModel

    private val active = Task(id = 1, title = "Active", priority = Priority.HIGH)
    private val done = Task(id = 2, title = "Done", isCompleted = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        dao = FakeTaskDao()
        viewModel = TaskViewModel(TaskRepository(dao))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `filter defaults to ALL`() {
        assertEquals(FilterType.ALL, viewModel.currentFilter.value)
    }

    @Test
    fun `setFilter updates the current filter`() {
        viewModel.setFilter(FilterType.COMPLETED)

        assertEquals(FilterType.COMPLETED, viewModel.currentFilter.value)
    }

    @Test
    fun `displayedTasks follows the selected filter`() {
        val observed = mutableListOf<List<Task>>()
        val observer = Observer<List<Task>> { observed += it }
        viewModel.displayedTasks.observeForever(observer)

        viewModel.insertTask(active)
        viewModel.insertTask(done)

        assertEquals(listOf(active, done), viewModel.displayedTasks.value)

        viewModel.setFilter(FilterType.ACTIVE)
        assertEquals(listOf(active), viewModel.displayedTasks.value)

        viewModel.setFilter(FilterType.COMPLETED)
        assertEquals(listOf(done), viewModel.displayedTasks.value)

        viewModel.setFilter(FilterType.ALL)
        assertEquals(listOf(active, done), viewModel.displayedTasks.value)

        viewModel.displayedTasks.removeObserver(observer)
    }

    @Test
    fun `insertTask persists the task`() {
        viewModel.insertTask(active)

        assertEquals(listOf(Operation.Insert(active)), dao.operations)
        assertEquals(listOf(active), viewModel.allTasks.value)
    }

    @Test
    fun `updateTask persists the new values`() {
        viewModel.insertTask(active)
        dao.operations.clear()

        val renamed = active.copy(title = "Renamed")
        viewModel.updateTask(renamed)

        assertEquals(listOf(Operation.Update(renamed)), dao.operations)
        assertEquals(listOf(renamed), viewModel.allTasks.value)
    }

    @Test
    fun `deleteTask removes the task`() {
        viewModel.insertTask(active)
        dao.operations.clear()

        viewModel.deleteTask(active)

        assertEquals(listOf(Operation.Delete(active)), dao.operations)
        assertEquals(emptyList<Task>(), viewModel.allTasks.value)
    }

    @Test
    fun `toggleTaskCompleted flips completion in both directions`() {
        viewModel.insertTask(active)
        dao.operations.clear()

        viewModel.toggleTaskCompleted(active)

        assertEquals(listOf(Operation.Update(active.copy(isCompleted = true))), dao.operations)
        assertEquals(listOf(active.copy(isCompleted = true)), viewModel.completedTasks.value)

        dao.operations.clear()
        viewModel.toggleTaskCompleted(active.copy(isCompleted = true))

        assertEquals(listOf(Operation.Update(active)), dao.operations)
        assertEquals(listOf(active), viewModel.activeTasks.value)
    }

    @Test
    fun `deleteCompletedTasks keeps the active ones`() {
        viewModel.insertTask(active)
        viewModel.insertTask(done)
        dao.operations.clear()

        viewModel.deleteCompletedTasks()

        assertEquals(listOf(Operation.DeleteCompleted), dao.operations)
        assertEquals(listOf(active), viewModel.allTasks.value)
        assertEquals(1, viewModel.activeTaskCount.value)
    }
}
