package com.example.todoapp.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.*
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskDatabase
import com.example.todoapp.repository.TaskRepository
import com.example.todoapp.util.Event
import kotlinx.coroutines.launch

enum class FilterType { ALL, ACTIVE, COMPLETED }

enum class TaskOperation { INSERT, UPDATE, DELETE, TOGGLE, DELETE_COMPLETED }

sealed class TaskEvent {
    object TaskInserted : TaskEvent()
    object TaskUpdated : TaskEvent()
    data class TaskDeleted(val task: Task) : TaskEvent()
    object CompletedTasksDeleted : TaskEvent()
    data class Failure(val operation: TaskOperation, val cause: Throwable) : TaskEvent()
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val allTasks: LiveData<List<Task>>
    val activeTasks: LiveData<List<Task>>
    val completedTasks: LiveData<List<Task>>
    val activeTaskCount: LiveData<Int>

    private val _currentFilter = MutableLiveData(FilterType.ALL)
    val currentFilter: LiveData<FilterType> = _currentFilter

    private val _events = MutableLiveData<Event<TaskEvent>>()
    val events: LiveData<Event<TaskEvent>> = _events

    val displayedTasks: LiveData<List<Task>>

    init {
        val taskDao = TaskDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        allTasks = repository.allTasks
        activeTasks = repository.activeTasks
        completedTasks = repository.completedTasks
        activeTaskCount = repository.activeTaskCount

        displayedTasks = _currentFilter.switchMap { filter ->
            when (filter) {
                FilterType.ALL -> allTasks
                FilterType.ACTIVE -> activeTasks
                FilterType.COMPLETED -> completedTasks
            }
        }
    }

    fun setFilter(filter: FilterType) {
        _currentFilter.value = filter
    }

    fun insertTask(task: Task) = launchOperation(TaskOperation.INSERT, TaskEvent.TaskInserted) {
        repository.insertTask(task)
    }

    fun updateTask(task: Task) = launchOperation(TaskOperation.UPDATE, TaskEvent.TaskUpdated) {
        repository.updateTask(task)
    }

    fun deleteTask(task: Task) = launchOperation(TaskOperation.DELETE, TaskEvent.TaskDeleted(task)) {
        repository.deleteTask(task)
    }

    fun toggleTaskCompleted(task: Task) = launchOperation(TaskOperation.TOGGLE, null) {
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun deleteCompletedTasks() = launchOperation(TaskOperation.DELETE_COMPLETED, TaskEvent.CompletedTasksDeleted) {
        repository.deleteCompletedTasks()
    }

    /**
     * Runs a database operation, emitting [onSuccess] only once it actually succeeded and
     * turning any failure into a [TaskEvent.Failure] instead of an uncaught coroutine exception.
     */
    private fun launchOperation(
        operation: TaskOperation,
        onSuccess: TaskEvent?,
        block: suspend () -> Unit
    ) = viewModelScope.launch {
        try {
            block()
            onSuccess?.let { _events.value = Event(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Task operation $operation failed", e)
            _events.value = Event(TaskEvent.Failure(operation, e))
        }
    }

    companion object {
        private const val TAG = "TaskViewModel"
    }
}
