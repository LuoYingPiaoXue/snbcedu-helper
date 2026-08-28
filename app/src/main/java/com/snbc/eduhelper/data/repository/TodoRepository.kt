package com.snbc.eduhelper.data.repository

import com.snbc.eduhelper.model.TodoItem
import kotlinx.coroutines.flow.StateFlow

class TodoRepository private constructor() {

    private val scheduleRepository = ScheduleRepository.getInstance()

    val todosFlow: StateFlow<List<TodoItem>> = scheduleRepository.todosFlow

    fun addTodo(
        title: String,
        targetTime: String? = null,
        isBetweenClasses: Boolean = false,
        relatedCourseName: String? = null,
        dayOfWeek: Int = 1,
        dueDate: String? = null
    ): TodoItem? {
        return scheduleRepository.addTodo(title, targetTime, isBetweenClasses, relatedCourseName, dayOfWeek, dueDate)
    }

    fun updateTodo(todo: TodoItem) {
        scheduleRepository.updateTodo(todo)
    }

    fun deleteTodo(todoId: String) {
        scheduleRepository.deleteTodo(todoId)
    }

    fun toggleTodo(todoId: String) {
        scheduleRepository.toggleTodo(todoId)
    }

    suspend fun clearMockTodos() {
        scheduleRepository.clearMockTodos()
    }

    suspend fun clearAllTodos() {
        scheduleRepository.clearAllTodos()
    }

    companion object {
        @Volatile
        private var instance: TodoRepository? = null

        fun getInstance(): TodoRepository {
            return instance ?: synchronized(this) {
                instance ?: TodoRepository().also { instance = it }
            }
        }
    }
}
