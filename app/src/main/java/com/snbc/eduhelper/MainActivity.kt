package com.snbc.eduhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.snbc.eduhelper.ui.MainScreen
import com.snbc.eduhelper.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.snbc.eduhelper.data.AcademicTermManager.init(this)
        com.snbc.eduhelper.data.repository.ScheduleRepository.init(this)
        com.snbc.eduhelper.data.repository.DormElectricityRepository.init(this)
        enableEdgeToEdge()
        setContent {
            val navOwner = rememberNavigationEventDispatcherOwner(parent = null)
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides navOwner) {
                AppTheme {
                    MainScreen()
                }
            }
        }
    }
}
