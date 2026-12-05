package com.example.todoapp.data

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority =
        Priority.entries.firstOrNull { it.name == value } ?: Priority.MEDIUM
}
