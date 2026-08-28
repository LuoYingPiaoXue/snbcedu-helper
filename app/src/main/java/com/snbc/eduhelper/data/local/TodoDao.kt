package com.snbc.eduhelper.data.local

import com.snbc.eduhelper.model.TodoItem
import kotlinx.coroutines.flow.Flow

/**
 * 待办事项数据访问接口 (TodoDao)
 */
interface TodoDao {
    fun getAllTodosFlow(): Flow<List<TodoItem>>
    suspend fun getAllTodos(): List<TodoItem>
    suspend fun insertTodo(todo: TodoItem)
    suspend fun updateTodo(todo: TodoItem)
    suspend fun deleteTodo(todoId: String)
    suspend fun clearMockTodos()
    suspend fun clearAllTodos()
}
