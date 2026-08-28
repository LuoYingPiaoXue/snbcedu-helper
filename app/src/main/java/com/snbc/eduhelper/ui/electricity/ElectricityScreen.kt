package com.snbc.eduhelper.ui.electricity

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snbc.eduhelper.ui.common.LiquidGlassIconButton
import com.snbc.eduhelper.ui.common.SubScreenTopBar
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ElectricityScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ElectricityViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(onBack = onBack)

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val pageTitle = if (!state.boundRoom.isNullOrBlank()) {
        "宿舍电表 (${state.boundRoom})"
    } else {
        "宿舍电费查询"
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // 顶部导航与操作栏（全透明、沉浸式、圆形 Liquid Glass 按钮）
            SubScreenTopBar(
                title = pageTitle,
                subtitle = if (!state.boundRoom.isNullOrBlank()) "校园电控实时监测看板" else "绑定房间号后实时速查",
                onBack = onBack,
                actions = {
                    if (!state.boundRoom.isNullOrBlank()) {
                        LiquidGlassIconButton(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "刷新电表数据",
                            onClick = { viewModel.refresh() }
                        )
                        LiquidGlassIconButton(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "重新绑定宿舍",
                            onClick = { viewModel.showResetDialog() }
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (state.boundRoom.isNullOrBlank()) {
                // 分支 A：未绑定宿舍
                ElectricityBindingCard(
                    inputRoomText = state.inputRoomText,
                    inputError = state.inputError,
                    isLoading = state.isLoading,
                    onInputChange = viewModel::onInputRoomChange,
                    onBindClick = { viewModel.bindAndQuery(state.inputRoomText) }
                )
            } else {
                // 分支 B：已绑定宿舍，展示看板
                when {
                    state.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(36.dp),
                                    color = MiuixTheme.colorScheme.primary,
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "正在查询宿舍电表数据…",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                    state.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "⚠️", fontSize = 40.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "查询失败",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.errorMessage ?: "未知错误",
                                    fontSize = 13.sp,
                                    color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { viewModel.refresh() }) {
                                    Text(text = "重新获取", fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    state.electricityInfo != null -> {
                        val info = state.electricityInfo!!
                        ElectricityDashboardCard(info = info)
                        Spacer(modifier = Modifier.height(12.dp))
                        ElectricityStatusGrid(info = info)
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        // 解绑重置确认对话框
        ElectricityResetConfirmDialog(
            isVisible = state.isResetDialogVisible,
            roomName = state.boundRoom.orEmpty(),
            onConfirm = { viewModel.confirmResetRoom() },
            onCancel = { viewModel.hideResetDialog() }
        )
    }
}
