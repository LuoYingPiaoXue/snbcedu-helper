package com.snbc.eduhelper.ui.todo

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snbc.eduhelper.data.repository.ScheduleRepository
import com.snbc.eduhelper.model.CourseItem
import com.snbc.eduhelper.model.TodoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Views of the todo list; [label] is what its filter tab says. */
enum class TodoFilter(val label: String) {
    ALL("全部"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成")
}

@Immutable
data class TodoUiState(
    val allTodos: List<TodoItem> = emptyList(),
    val filteredTodos: List<TodoItem> = emptyList(),
    val selectedFilter: TodoFilter = TodoFilter.ALL,
    val todayCourses: List<CourseItem> = emptyList(),
    val allCount: Int = 0,
    val inProgressCount: Int = 0,
    val completedCount: Int = 0,
    val isTodoEditSheetVisible: Boolean = false,
    val editingTodo: TodoItem? = null,
    val isActionMenuVisible: Boolean = false,
    val selectedTodoForAction: TodoItem? = null
)

class TodoViewModel : ViewModel() {

    private val repository = ScheduleRepository.getInstance()

    private val _selectedFilter = MutableStateFlow(TodoFilter.ALL)
    private val _isTodoEditSheetVisible = MutableStateFlow(false)
    private val _editingTodo = MutableStateFlow<TodoItem?>(null)
    private val _isActionMenuVisible = MutableStateFlow(false)
    private val _selectedTodoForAction = MutableStateFlow<TodoItem?>(null)

    init {
        repository.cleanExpiredTodos()
    }

    val uiState: StateFlow<TodoUiState> = combine(
        repository.todosFlow,
        repository.coursesFlow,
        _selectedFilter,
        _isTodoEditSheetVisible,
        _editingTodo,
        _isActionMenuVisible,
        _selectedTodoForAction
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val todos = args[0] as List<TodoItem>
        @Suppress("UNCHECKED_CAST")
        val courses = args[1] as List<CourseItem>
        val filter = args[2] as TodoFilter
        val isEditVisible = args[3] as Boolean
        val editing = args[4] as TodoItem?
        val isMenuVisible = args[5] as Boolean
        val menuTodo = args[6] as TodoItem?

        val allCount = todos.size
        val inProgressCount = todos.count { !it.isDone }
        val completedCount = todos.count { it.isDone }

        val filtered = when (filter) {
            TodoFilter.ALL -> todos
            TodoFilter.IN_PROGRESS -> todos.filter { !it.isDone }
            TodoFilter.COMPLETED -> todos.filter { it.isDone }
        }

        TodoUiState(
            allTodos = todos,
            filteredTodos = filtered,
            selectedFilter = filter,
            todayCourses = courses,
            allCount = allCount,
            inProgressCount = inProgressCount,
            completedCount = completedCount,
            isTodoEditSheetVisible = isEditVisible,
            editingTodo = editing,
            isActionMenuVisible = isMenuVisible,
            selectedTodoForAction = menuTodo
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodoUiState()
    )

    fun setFilter(filter: TodoFilter) {
        _selectedFilter.value = filter
    }

    fun toggleTodo(todoId: String) {
        repository.toggleTodo(todoId)
    }

    fun showAddTodoSheet() {
        _editingTodo.value = null
        _isTodoEditSheetVisible.value = true
    }

    fun showEditTodoSheet(todo: TodoItem) {
        _editingTodo.value = todo
        _isTodoEditSheetVisible.value = true
        _isActionMenuVisible.value = false
        _selectedTodoForAction.value = null
    }

    fun dismissTodoEditSheet() {
        _isTodoEditSheetVisible.value = false
        _editingTodo.value = null
    }

    fun saveTodo(
        title: String,
        dueDate: String? = null
    ) {
        val currentEditing = _editingTodo.value
        if (currentEditing != null) {
            repository.updateTodo(
                currentEditing.copy(
                    title = title.trim(),
                    dueDate = dueDate?.trim()?.ifEmpty { null }
                )
            )
        } else {
            repository.addTodo(
                title = title,
                dueDate = dueDate
            )
        }
        dismissTodoEditSheet()
    }

    fun showTodoActionMenu(todo: TodoItem) {
        _selectedTodoForAction.value = todo
        _isActionMenuVisible.value = true
    }

    fun dismissTodoActionMenu() {
        _isActionMenuVisible.value = false
        _selectedTodoForAction.value = null
    }

    fun deleteTodo(todoId: String) {
        repository.deleteTodo(todoId)
        dismissTodoActionMenu()
    }
}
