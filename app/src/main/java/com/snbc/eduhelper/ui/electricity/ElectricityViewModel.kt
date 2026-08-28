package com.snbc.eduhelper.ui.electricity

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snbc.eduhelper.data.model.DormElectricityInfo
import com.snbc.eduhelper.data.repository.DormElectricityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class ElectricityUiState(
    val boundRoom: String? = null,
    val electricityInfo: DormElectricityInfo? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val inputRoomText: String = "",
    val inputError: String? = null,
    val isResetDialogVisible: Boolean = false,
    val toastMessage: String? = null
)

class ElectricityViewModel : ViewModel() {

    private val repository = DormElectricityRepository.getInstance()

    private val _uiState = MutableStateFlow(ElectricityUiState())
    val uiState: StateFlow<ElectricityUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.boundDormRoomFlow.collect { savedRoom ->
                _uiState.update {
                    it.copy(
                        boundRoom = savedRoom,
                        inputRoomText = savedRoom ?: it.inputRoomText
                    )
                }
                if (!savedRoom.isNullOrBlank() && _uiState.value.electricityInfo == null) {
                    queryElectricity(savedRoom)
                }
            }
        }
    }

    fun onInputRoomChange(text: String) {
        _uiState.update {
            it.copy(
                inputRoomText = text,
                inputError = null
            )
        }
    }

    fun bindAndQuery(room: String) {
        val trimmed = room.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(inputError = "请输入宿舍房间号") }
            return
        }

        // 验证基本格式 (例如 3-302, 1-106 等，支持纯中文或标准数字短横线)
        if (!trimmed.contains("-") && trimmed.length < 3) {
            _uiState.update { it.copy(inputError = "房间格式参考：3-302、1-106") }
            return
        }

        repository.bindRoom(trimmed)
        _uiState.update {
            it.copy(
                boundRoom = trimmed,
                inputError = null
            )
        }
        queryElectricity(trimmed)
    }

    fun queryElectricity(room: String = _uiState.value.boundRoom.orEmpty()) {
        val targetRoom = room.trim().ifBlank { return }

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = repository.fetchElectricityInfo(targetRoom)
            result.onSuccess { info ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        electricityInfo = info,
                        errorMessage = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "电表查询失败，请检查网络或房间号"
                    )
                }
            }
        }
    }

    fun refresh() {
        val currentRoom = _uiState.value.boundRoom
        if (!currentRoom.isNullOrBlank()) {
            queryElectricity(currentRoom)
        }
    }

    fun showResetDialog() {
        _uiState.update { it.copy(isResetDialogVisible = true) }
    }

    fun hideResetDialog() {
        _uiState.update { it.copy(isResetDialogVisible = false) }
    }

    fun confirmResetRoom() {
        repository.unbindRoom()
        _uiState.update {
            it.copy(
                boundRoom = null,
                electricityInfo = null,
                inputRoomText = "",
                inputError = null,
                errorMessage = null,
                isResetDialogVisible = false,
                toastMessage = "已解绑宿舍房间号"
            )
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
