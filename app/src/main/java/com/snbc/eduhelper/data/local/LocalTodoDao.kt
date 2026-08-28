package com.snbc.eduhelper.data.local

import android.content.Context
import android.content.SharedPreferences
import com.snbc.eduhelper.data.MockDataProvider
import com.snbc.eduhelper.model.TodoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 待办事项数据访问对象实现 (支持并发锁保护)
 */
class LocalTodoDao(
    context: Context,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }
) : TodoDao {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("snbc_todos_db", Context.MODE_PRIVATE)

    private val writeMutex = Mutex()

    private val _todosFlow = MutableStateFlow<List<TodoItem>>(emptyList())

    init {
        loadPersistedTodos()
    }

    private fun isMockDisabled(): Boolean {
        if (prefs.getBoolean(KEY_MOCK_DISABLED, false)) return true
        val eduPrefs = appContext.getSharedPreferences("snbc_edu_prefs", Context.MODE_PRIVATE)
        return eduPrefs.getBoolean(KEY_MOCK_DISABLED, false) || !eduPrefs.getString("key_account", null).isNullOrBlank()
    }

    private fun loadPersistedTodos() {
        val disabled = isMockDisabled()
        if (disabled) {
            prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
        }
        val savedJson = prefs.getString(KEY_TODOS_JSON, null)
        if (!savedJson.isNullOrBlank()) {
            try {
                val list = json.decodeFromString<List<TodoItem>>(savedJson)
                _todosFlow.value = if (disabled) list.filterNot { MockDataProvider.isMockTodo(it) } else list
            } catch (e: Exception) {
                _todosFlow.value = if (disabled) emptyList() else MockDataProvider.mockTodos
            }
        } else {
            _todosFlow.value = if (disabled) emptyList() else MockDataProvider.mockTodos
        }
    }

    override fun getAllTodosFlow(): Flow<List<TodoItem>> = _todosFlow.asStateFlow()

    override suspend fun getAllTodos(): List<TodoItem> = withContext(Dispatchers.IO) {
        _todosFlow.value
    }

    override suspend fun insertTodo(todo: TodoItem) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val current = _todosFlow.value
            val updated = current + todo
            _todosFlow.value = updated
            saveToDisk(updated)
        }
    }

    override suspend fun updateTodo(todo: TodoItem) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val current = _todosFlow.value
            val updated = current.map { if (it.id == todo.id) todo else it }
            _todosFlow.value = updated
            saveToDisk(updated)
        }
    }

    override suspend fun deleteTodo(todoId: String) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val current = _todosFlow.value
            val updated = current.filter { it.id != todoId }
            _todosFlow.value = updated
            saveToDisk(updated)
        }
    }

    override suspend fun clearMockTodos() = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
            val current = _todosFlow.value
            val realTodos = current.filterNot { MockDataProvider.isMockTodo(it) }
            _todosFlow.value = realTodos
            saveToDisk(realTodos)
        }
    }

    override suspend fun clearAllTodos(): Unit = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            prefs.edit().putBoolean(KEY_MOCK_DISABLED, true).apply()
            _todosFlow.value = emptyList()
            prefs.edit().remove(KEY_TODOS_JSON).commit()
        }
    }

    private fun saveToDisk(todos: List<TodoItem>) {
        try {
            val jsonStr = json.encodeToString(todos)
            prefs.edit().putString(KEY_TODOS_JSON, jsonStr).apply()
        } catch (e: Exception) {
            android.util.Log.e("LocalTodoDao", "saveToDisk 序列化异常", e)
        }
    }

    companion object {
        private const val KEY_TODOS_JSON = "key_todos_json"
        private const val KEY_MOCK_DISABLED = "key_mock_disabled"
    }
}
