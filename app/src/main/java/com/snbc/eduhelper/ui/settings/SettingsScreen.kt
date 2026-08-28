package com.snbc.eduhelper.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToWallpaper: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 120.dp)
        ) {
            Text(
                text = "设置",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            // Educational Account Status Card
            SettingsAccountCard(
                account = state.account,
                studentProfile = state.studentProfile,
                lastSyncTime = state.lastSyncTime,
                onLoginClick = viewModel::showLoginDialog,
                onReSyncClick = viewModel::reSync,
                onLogoutClick = viewModel::logout,
                onCardClick = viewModel::showProfileDialog
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Appearance & Wallpaper Config
            AppearanceSettingsGroup(
                state = state,
                viewModel = viewModel,
                onNavigateToWallpaper = onNavigateToWallpaper
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Schedule Display Config
            ScheduleDisplaySettingsGroup(
                state = state,
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Semester Config
            SemesterSettingsGroup(
                state = state,
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Timetable Config
            TimetableSettingsGroup(
                state = state,
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Todo Preferences
            TodoSettingsGroup(
                state = state,
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // About Application
            AboutSettingsGroup(
                state = state,
                viewModel = viewModel,
                onNavigateToAbout = onNavigateToAbout
            )
        }

        // BottomSheets Container
        SettingsBottomSheets(
            state = state,
            viewModel = viewModel
        )
    }
}
