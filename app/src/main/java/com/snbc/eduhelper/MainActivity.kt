package com.snbc.eduhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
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
        // 回到前台时立即重算周次/学期状态: 进程在后台跨天或跨周后, 界面不再显示旧日期的数据
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                com.snbc.eduhelper.data.repository.ScheduleRepository.getInstance().refreshTermState()
            }
        })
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
