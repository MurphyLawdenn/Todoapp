package com.example.todoapp.data

import android.util.Log
import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String?): Priority =
        Priority.entries.firstOrNull { it.name == value }
            ?: DEFAULT_PRIORITY.also {
                Log.w(TAG, "Unknown stored priority '$value', falling back to $it")
            }

    private companion object {
        const val TAG = "Converters"
        val DEFAULT_PRIORITY = Priority.MEDIUM
    }
}
