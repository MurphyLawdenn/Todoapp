package com.example.todoapp.viewmodel

import android.content.Context
import androidx.lifecycle.*
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskDatabase
import com.example.todoapp.repository.TaskRepository
import kotlinx.coroutines.launch

enum class FilterType { ALL, ACTIVE, COMPLETED }

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    val allTasks: LiveData<List<Task>> = repository.allTasks
    val activeTasks: LiveData<List<Task>> = repository.activeTasks
    val completedTasks: LiveData<List<Task>> = repository.completedTasks
    val activeTaskCount: LiveData<Int> = repository.activeTaskCount

    private val _currentFilter = MutableLiveData(FilterType.ALL)
    val currentFilter: LiveData<FilterType> = _currentFilter

    val displayedTasks: LiveData<List<Task>> = _currentFilter.switchMap { filter ->
        when (filter) {
            FilterType.ALL -> allTasks
            FilterType.ACTIVE -> activeTasks
            FilterType.COMPLETED -> completedTasks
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

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TaskViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            val dao = TaskDatabase.getDatabase(context).taskDao()
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(TaskRepository(dao)) as T
        }
    }
}
