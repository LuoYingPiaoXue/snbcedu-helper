package com.snbc.eduhelper.ui.grade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snbc.eduhelper.ui.common.LiquidGlassIconButton
import com.snbc.eduhelper.ui.common.SubScreenTopBar
import com.snbc.eduhelper.ui.settings.LoginBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GradeScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GradeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            item {
                // 顶部导航与操作栏（全透明、沉浸式、圆形 Liquid Glass 按钮）
                SubScreenTopBar(
                    title = "学期考试成绩",
                    subtitle = "教务系统直连成绩与学分明细",
                    onBack = onBack,
                    actions = {
                        LiquidGlassIconButton(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "刷新",
                            onClick = { viewModel.refresh() }
                        )
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 1. 顶部学生与学期信息卡片 (精简 Liquid Glass 风格)
                GradeStudentCard(
                    studentName = state.studentName,
                    studentId = state.studentId,
                    selectedSemesterName = state.selectedSemesterName,
                    onSemesterClick = { viewModel.showSemesterBottomSheet() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. 成绩单标题栏与类型筛选胶囊
                GradeReportHeaderSection(
                    gradeTypeName = state.gradeTypeName,
                    onGradeTypeClick = { viewModel.toggleGradeTypeMenu(true) }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 3. 五列成绩表格表头
                GradeTableHeaderRow()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                )
            }

            // 4. 动态内容列表分发
            when {
                state.isNotLoggedIn -> {
                    item {
                        GradeNotLoggedInView(onOpenLogin = { viewModel.showLoginDialog() })
                    }
                }
                state.isLoading -> {
                    item {
                        GradeLoadingView(isConnecting = state.isConnecting)
                    }
                }
                state.errorMessage != null -> {
                    item {
                        GradeErrorView(
                            errorMessage = state.errorMessage ?: "加载失败",
                            onRetry = { viewModel.refresh() }
                        )
                    }
                }
                state.courses.isEmpty() -> {
                    item {
                        GradeEmptyView(onRefresh = { viewModel.refresh() })
                    }
                }
                else -> {
                    itemsIndexed(
                        items = state.courses,
                        key = { index, item -> "${item.id}_${item.courseNo}_$index" }
                    ) { index, item ->
                        GradeTableRow(item = item)

                        if (index < state.courses.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.5.dp)
                                    .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // 学期切换 BottomSheet
        GradeSemesterBottomSheet(
            isVisible = state.isSemesterBottomSheetVisible,
            selectedSemesterId = state.selectedSemester,
            semesters = state.semesters,
            onDismiss = { viewModel.hideSemesterBottomSheet() },
            onSelectSemester = { semesterId ->
                viewModel.switchSemester(semesterId)
            }
        )

        // 成绩筛选类型 BottomSheet
        GradeTypeBottomSheet(
            isVisible = state.isGradeTypeMenuVisible,
            currentGradeType = state.gradeType,
            onDismiss = { viewModel.toggleGradeTypeMenu(false) },
            onSelectGradeType = { type ->
                viewModel.switchGradeType(type)
            }
        )

        // 教务登录弹窗
        LoginBottomSheet(
            isVisible = state.isLoginDialogVisible,
            isLoading = state.isSyncing,
            errorMessage = state.loginErrorMessage,
            initialAccount = state.studentId.ifEmpty { null },
            onDismiss = { viewModel.hideLoginDialog() },
            onLogin = { userNo, pwd ->
                viewModel.loginAndSync(userNo, pwd)
            }
        )
    }
}
