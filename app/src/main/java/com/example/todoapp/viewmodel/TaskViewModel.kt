package com.example.todoapp.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskDatabase
import com.example.todoapp.repository.TaskRepository
import kotlinx.coroutines.launch

enum class FilterType { ALL, ACTIVE, COMPLETED }

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val allTasks: LiveData<List<Task>>
    val activeTasks: LiveData<List<Task>>
    val completedTasks: LiveData<List<Task>>
    val activeTaskCount: LiveData<Int>

    private val _currentFilter = MutableLiveData(FilterType.ALL)
    val currentFilter: LiveData<FilterType> = _currentFilter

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

    fun insertTask(task: Task) = viewModelScope.launch {
        repository.insertTask(task)
    }

    fun updateTask(task: Task) = viewModelScope.launch {
        repository.updateTask(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        repository.deleteTask(task)
    }

    fun toggleTaskCompleted(task: Task) = viewModelScope.launch {
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun deleteCompletedTasks() = viewModelScope.launch {
        repository.deleteCompletedTasks()
    }
}
