package com.example.todoapp.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.R
import com.example.todoapp.data.Priority
import com.example.todoapp.data.Task
import com.example.todoapp.databinding.ItemTaskBinding

class TaskAdapter(
    private val onTaskChecked: (Task) -> Unit,
    private val onTaskEdit: (Task) -> Unit,
    private val onTaskDelete: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getTaskAtOrNull(position: Int): Task? =
        if (position in 0 until itemCount) getItem(position) else null

    fun rebindVisibleItems() = notifyItemRangeChanged(0, itemCount)

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            with(binding) {
                // Title
                tvTaskTitle.text = task.title
                tvTaskDescription.text = task.description

                // Description visibility
                if (task.description.isBlank()) {
                    tvTaskDescription.visibility = android.view.View.GONE
                } else {
                    tvTaskDescription.visibility = android.view.View.VISIBLE
                }

                // Checkbox - remove listener first to avoid triggering on bind
                cbTaskDone.setOnCheckedChangeListener(null)
                cbTaskDone.isChecked = task.isCompleted

                // Strikethrough when completed
                if (task.isCompleted) {
                    tvTaskTitle.paintFlags = tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTaskTitle.alpha = 0.5f
                    tvTaskDescription.alpha = 0.5f
                } else {
                    tvTaskTitle.paintFlags = tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTaskTitle.alpha = 1.0f
                    tvTaskDescription.alpha = 1.0f
                }

                // Priority indicator color
                val priorityColor = when (task.priority) {
                    Priority.HIGH -> ContextCompat.getColor(itemView.context, R.color.priority_high)
                    Priority.MEDIUM -> ContextCompat.getColor(itemView.context, R.color.priority_medium)
                    Priority.LOW -> ContextCompat.getColor(itemView.context, R.color.priority_low)
                }
                viewPriorityIndicator.setBackgroundColor(priorityColor)

                // Priority label
                tvPriority.text = when (task.priority) {
                    Priority.HIGH -> itemView.context.getString(R.string.priority_high)
                    Priority.MEDIUM -> itemView.context.getString(R.string.priority_medium)
                    Priority.LOW -> itemView.context.getString(R.string.priority_low)
                }
                tvPriority.setTextColor(priorityColor)

                // Listeners
                cbTaskDone.setOnCheckedChangeListener { _, _ ->
                    onTaskChecked(task)
                }

                btnDeleteTask.setOnClickListener {
                    onTaskDelete(task)
                }

                root.setOnClickListener {
                    onTaskEdit(task)
                }
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem == newItem
    }
}
