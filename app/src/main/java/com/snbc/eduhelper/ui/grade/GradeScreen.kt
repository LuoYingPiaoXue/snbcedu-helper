package com.snbc.eduhelper.ui.grade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.StatusView
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import com.snbc.eduhelper.ui.settings.LoginBottomSheet
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Report
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun GradeScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GradeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    BackHandler(onBack = onBack)

    AppPage(
        title = "成绩查询",
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        isContentScrolled = isScrolledBack(listState),
        modifier = modifier,
        actions = {
            GlassIconButton(onClick = { viewModel.refresh() }) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                    contentDescription = "刷新",
                    modifier = Modifier.size(24.dp),
                    tint = MiuixTheme.colorScheme.onSurface
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .pageScroll(scrollBehavior),
            overscrollEffect = null,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = 32.dp
            )
        ) {
            item(key = "student") {
                // 顶部学生与学期信息卡片
                GradeStudentCard(
                    studentName = state.studentName,
                    studentId = state.studentId,
                    selectedSemesterName = state.selectedSemesterName,
                    onSemesterClick = { viewModel.showSemesterBottomSheet() },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item(key = "report_header") {
                // 成绩单标题栏与类型筛选胶囊
                GradeReportHeaderSection(
                    gradeTypeName = state.gradeTypeName,
                    onGradeTypeClick = { viewModel.toggleGradeTypeMenu(true) }
                )
            }

            // 动态内容列表分发
            when {
                state.isNotLoggedIn -> {
                    item(key = "not_logged_in") {
                        StatusView(
                            title = "请先登录教务账号",
                            icon = MiuixIcons.Symbol.Lock,
                            message = "需要教务账号与密码以同步您的学期与历年考试成绩",
                            actionLabel = "立即登录教务系统",
                            onAction = { viewModel.showLoginDialog() }
                        )
                    }
                }

                state.isLoading -> {
                    item(key = "loading") {
                        StatusView(
                            title = if (state.isConnecting) "正在连接教务系统…" else "正在加载成绩数据…",
                            message = "通过强智移动端高速通道获取中"
                        )
                    }
                }

                state.errorMessage != null -> {
                    item(key = "error") {
                        StatusView(
                            title = "成绩加载失败",
                            icon = MiuixIcons.Symbol.Report,
                            tint = MiuixTheme.colorScheme.error,
                            message = state.errorMessage,
                            actionLabel = "重新获取",
                            onAction = { viewModel.refresh() }
                        )
                    }
                }

                state.courses.isEmpty() -> {
                    item(key = "empty") {
                        StatusView(
                            title = "暂无该学期成绩数据",
                            icon = MiuixIcons.Symbol.Notes,
                            message = "可能是该学期成绩尚未录入，或请尝试切换其他学期",
                            actionLabel = "刷新重试",
                            onAction = { viewModel.refresh() }
                        )
                    }
                }

                else -> {
                    // The table sits on one card: its rows are small text, which a wallpaper
                    // would otherwise show through.
                    item(key = "table") {
                        LiquidGlassCard(
                            shape = AppTokens.TileShape,
                            elevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppTokens.PageMargin)
                                .padding(top = 4.dp, bottom = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                GradeTableHeaderRow()
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))

                                state.courses.forEachIndexed { index, item ->
                                    GradeTableRow(item = item)

                                    if (index < state.courses.size - 1) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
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
