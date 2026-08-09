package com.example.todoapp.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * In-memory [TaskDao] that keeps the emitted LiveData in sync with the stored tasks
 * and records every write operation in the order it was received.
 */
class FakeTaskDao : TaskDao {

    sealed class Operation {
        data class Insert(val task: Task) : Operation()
        data class Update(val task: Task) : Operation()
        data class Delete(val task: Task) : Operation()
        object DeleteCompleted : Operation()
    }

    val operations = mutableListOf<Operation>()

    private val tasks = mutableListOf<Task>()

    private val allTasks = MutableLiveData<List<Task>>(emptyList())
    private val activeTasks = MutableLiveData<List<Task>>(emptyList())
    private val completedTasks = MutableLiveData<List<Task>>(emptyList())
    private val activeTaskCount = MutableLiveData(0)

    override fun getAllTasks(): LiveData<List<Task>> = allTasks

    override fun getActiveTasks(): LiveData<List<Task>> = activeTasks

    override fun getCompletedTasks(): LiveData<List<Task>> = completedTasks

    override fun getActiveTaskCount(): LiveData<Int> = activeTaskCount

    override suspend fun insertTask(task: Task) {
        operations += Operation.Insert(task)
        tasks.removeAll { it.id == task.id && task.id != 0 }
        tasks += task
        emit()
    }

    override suspend fun updateTask(task: Task) {
        operations += Operation.Update(task)
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) tasks[index] = task
        emit()
    }

    override suspend fun deleteTask(task: Task) {
        operations += Operation.Delete(task)
        tasks.removeAll { it.id == task.id }
        emit()
    }

    override suspend fun deleteCompletedTasks() {
        operations += Operation.DeleteCompleted
        tasks.removeAll { it.isCompleted }
        emit()
    }

    private fun emit() {
        allTasks.value = tasks.toList()
        activeTasks.value = tasks.filterNot { it.isCompleted }
        completedTasks.value = tasks.filter { it.isCompleted }
        activeTaskCount.value = tasks.count { !it.isCompleted }
    }
}
