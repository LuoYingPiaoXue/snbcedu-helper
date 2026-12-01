package com.snbc.eduhelper.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToWallpaper: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AppPage(
            title = "设置",
            scrollBehavior = scrollBehavior,
            isContentScrolled = isScrolledBack(listState)
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .pageScroll(scrollBehavior),
                overscrollEffect = null,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 96.dp
                )
            ) {
                item(key = "account") {
                    SettingsAccountCard(
                        account = state.account,
                        studentProfile = state.studentProfile,
                        lastSyncTime = state.lastSyncTime,
                        onLoginClick = viewModel::showLoginDialog,
                        onReSyncClick = viewModel::reSync,
                        onLogoutClick = viewModel::logout,
                        onCardClick = viewModel::showProfileDialog,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                item(key = "appearance") {
                    AppearanceSettingsGroup(
                        state = state,
                        viewModel = viewModel,
                        onNavigateToWallpaper = onNavigateToWallpaper
                    )
                }

                item(key = "schedule_display") {
                    ScheduleDisplaySettingsGroup(
                        state = state,
                        viewModel = viewModel
                    )
                }

                item(key = "semester") {
                    SemesterSettingsGroup(
                        state = state,
                        viewModel = viewModel
                    )
                }

                item(key = "timetable") {
                    TimetableSettingsGroup(
                        state = state,
                        viewModel = viewModel
                    )
                }

                item(key = "todo") {
                    TodoSettingsGroup(
                        state = state,
                        viewModel = viewModel
                    )
                }

                item(key = "about") {
                    AboutSettingsGroup(
                        state = state,
                        viewModel = viewModel,
                        onNavigateToAbout = onNavigateToAbout
                    )
                }
            }
        }

        // BottomSheets Container
        SettingsBottomSheets(
            state = state,
            viewModel = viewModel
        )
    }
}
