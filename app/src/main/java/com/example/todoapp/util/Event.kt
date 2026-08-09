package com.example.todoapp.util

/**
 * Wrapper that makes a [androidx.lifecycle.LiveData] value consumable exactly once,
 * so re-delivered values (configuration changes, new observers) are ignored.
 */
class Event<out T>(private val content: T) {

    private var handled = false

    fun getContentIfNotHandled(): T? =
        if (handled) null else {
            handled = true
            content
        }
}
