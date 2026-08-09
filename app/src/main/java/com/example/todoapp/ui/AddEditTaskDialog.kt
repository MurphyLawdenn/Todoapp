package com.example.todoapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.todoapp.R
import com.example.todoapp.data.Priority
import com.example.todoapp.data.Task
import com.example.todoapp.databinding.DialogAddEditTaskBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddEditTaskDialog(
    private val task: Task? = null,
    private val onSave: (Task) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: DialogAddEditTaskBinding? = null
    private val binding get() = _binding!!

    private var selectedPriority: Priority = task?.priority ?: Priority.MEDIUM

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        with(binding) {
            // Title
            tvDialogTitle.text = if (task != null)
                getString(R.string.edit_task)
            else
                getString(R.string.add_task)

            // Fill existing data if editing
            task?.let {
                etTaskTitle.setText(it.title)
                etTaskDescription.setText(it.description)
            }

            // Set initial priority selection
            updatePriorityButtons(selectedPriority)
        }
    }

    private fun setupListeners() {
        with(binding) {
            btnPriorityLow.setOnClickListener {
                selectedPriority = Priority.LOW
                updatePriorityButtons(Priority.LOW)
            }
            btnPriorityMedium.setOnClickListener {
                selectedPriority = Priority.MEDIUM
                updatePriorityButtons(Priority.MEDIUM)
            }
            btnPriorityHigh.setOnClickListener {
                selectedPriority = Priority.HIGH
                updatePriorityButtons(Priority.HIGH)
            }

            btnSave.setOnClickListener {
                saveTask()
            }

            btnCancel.setOnClickListener {
                dismiss()
            }
        }
    }

    private fun updatePriorityButtons(priority: Priority) {
        with(binding) {
            btnPriorityLow.isSelected = priority == Priority.LOW
            btnPriorityMedium.isSelected = priority == Priority.MEDIUM
            btnPriorityHigh.isSelected = priority == Priority.HIGH

            // Update button styles
            val activeAlpha = 1.0f
            val inactiveAlpha = 0.4f
            btnPriorityLow.alpha = if (priority == Priority.LOW) activeAlpha else inactiveAlpha
            btnPriorityMedium.alpha = if (priority == Priority.MEDIUM) activeAlpha else inactiveAlpha
            btnPriorityHigh.alpha = if (priority == Priority.HIGH) activeAlpha else inactiveAlpha
        }
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text?.toString()?.trim() ?: ""
        val description = binding.etTaskDescription.text?.toString()?.trim() ?: ""

        if (title.isEmpty()) {
            binding.tilTaskTitle.error = getString(R.string.error_title_empty)
            return
        }
        if (title.length > MAX_TITLE_LENGTH) {
            binding.tilTaskTitle.error = getString(R.string.error_title_too_long, MAX_TITLE_LENGTH)
            return
        }
        if (description.length > MAX_DESCRIPTION_LENGTH) {
            binding.tilTaskDescription.error =
                getString(R.string.error_description_too_long, MAX_DESCRIPTION_LENGTH)
            return
        }
        binding.tilTaskTitle.error = null
        binding.tilTaskDescription.error = null

        val savedTask = if (task != null) {
            task.copy(
                title = title,
                description = description,
                priority = selectedPriority
            )
        } else {
            Task(
                title = title,
                description = description,
                priority = selectedPriority
            )
        }

        onSave(savedTask)
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddEditTaskDialog"
        const val MAX_TITLE_LENGTH = 200
        const val MAX_DESCRIPTION_LENGTH = 2000
    }
}
