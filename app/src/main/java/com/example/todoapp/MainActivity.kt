package com.example.todoapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoapp.databinding.ActivityMainBinding
import com.example.todoapp.ui.AddEditTaskDialog
import com.example.todoapp.ui.SwipeToDeleteCallback
import com.example.todoapp.ui.TaskAdapter
import com.example.todoapp.viewmodel.FilterType
import com.example.todoapp.viewmodel.TaskViewModel
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: TaskViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupFab()
        setupFilterChips()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskChecked = { task ->
                viewModel.toggleTaskCompleted(task)
            },
            onTaskEdit = { task ->
                showAddEditDialog(task)
            },
            onTaskDelete = { task ->
                viewModel.deleteTask(task)
                Snackbar.make(binding.root, R.string.task_deleted, Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo) {
                        viewModel.insertTask(task)
                    }
                    .show()
            }
        )

        binding.recyclerView.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            setHasFixedSize(true)
        }

        // Swipe to delete
        val swipeCallback = SwipeToDeleteCallback(this) { position ->
            val task = taskAdapter.getTaskAt(position) ?: return@SwipeToDeleteCallback
            viewModel.deleteTask(task)
            Snackbar.make(binding.root, R.string.task_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.undo) {
                    viewModel.insertTask(task)
                }
                .show()
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.recyclerView)
    }

    private fun setupFab() {
        binding.fab.setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener { viewModel.setFilter(FilterType.ALL) }
        binding.chipActive.setOnClickListener { viewModel.setFilter(FilterType.ACTIVE) }
        binding.chipCompleted.setOnClickListener { viewModel.setFilter(FilterType.COMPLETED) }
    }

    private fun observeViewModel() {
        viewModel.displayedTasks.observe(this) { tasks ->
            taskAdapter.submitList(tasks)

            // Show/hide empty state
            if (tasks.isEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.activeTaskCount.observe(this) { count ->
            binding.toolbar.subtitle = resources.getQuantityString(
                R.plurals.tasks_remaining, count, count
            )
        }

        viewModel.currentFilter.observe(this) { filter ->
            binding.chipAll.isChecked = filter == FilterType.ALL
            binding.chipActive.isChecked = filter == FilterType.ACTIVE
            binding.chipCompleted.isChecked = filter == FilterType.COMPLETED
        }
    }

    private fun showAddEditDialog(task: com.example.todoapp.data.Task?) {
        val dialog = AddEditTaskDialog(task) { savedTask ->
            if (task != null) {
                viewModel.updateTask(savedTask)
                Snackbar.make(binding.root, R.string.task_updated, Snackbar.LENGTH_SHORT).show()
            } else {
                viewModel.insertTask(savedTask)
                Snackbar.make(binding.root, R.string.task_added, Snackbar.LENGTH_SHORT).show()
            }
        }
        dialog.show(supportFragmentManager, AddEditTaskDialog.TAG)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_clear_completed -> {
                showClearCompletedDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showClearCompletedDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.clear_completed_title)
            .setMessage(R.string.clear_completed_message)
            .setPositiveButton(R.string.confirm) { _, _ ->
                viewModel.deleteCompletedTasks()
                Snackbar.make(binding.root, R.string.completed_cleared, Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
