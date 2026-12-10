package com.snbc.eduhelper.ui.electricity

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.StatusView
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ElectricityScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ElectricityViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val scrollState = rememberScrollState()

    BackHandler(onBack = onBack)

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val isBound = !state.boundRoom.isNullOrBlank()
    val pageTitle = if (isBound) "宿舍电表 (${state.boundRoom})" else "宿舍电费查询"

    AppPage(
        title = pageTitle,
        subtitle = if (isBound) "校园电控实时监测看板" else "绑定房间号后实时速查",
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        isContentScrolled = isScrolledBack(scrollState),
        modifier = modifier,
        actions = {
            if (isBound) {
                GlassIconButton(onClick = { viewModel.refresh() }) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                        contentDescription = "刷新电表数据",
                        modifier = Modifier.size(24.dp),
                        tint = MiuixTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                GlassIconButton(onClick = { viewModel.showResetDialog() }) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
                        contentDescription = "重新绑定宿舍",
                        modifier = Modifier.size(24.dp),
                        tint = MiuixTheme.colorScheme.onSurface
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .pageScroll(scrollBehavior)
                .padding(top = innerPadding.calculateTopPadding(), bottom = 32.dp)
        ) {
            if (!isBound) {
                // 分支 A：未绑定宿舍
                ElectricityBindingCard(
                    inputRoomText = state.inputRoomText,
                    inputError = state.inputError,
                    isLoading = state.isLoading,
                    onInputChange = viewModel::onInputRoomChange,
                    onBindClick = { viewModel.bindAndQuery(state.inputRoomText) },
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                // 分支 B：已绑定宿舍，展示看板
                val info = state.electricityInfo
                when {
                    state.isLoading -> StatusView(title = "正在查询宿舍电表数据…")
                    state.errorMessage != null -> StatusView(
                        title = "查询失败",
                        icon = MiuixIcons.Symbol.Report,
                        tint = MiuixTheme.colorScheme.error,
                        message = state.errorMessage,
                        actionLabel = "重新获取",
                        onAction = { viewModel.refresh() }
                    )
                    info != null -> {
                        ElectricityDashboardCard(
                            info = info,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(AppTokens.PageMargin))
                        ElectricityStatusGrid(info = info)
                    }
                }
            }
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
