package com.snbc.eduhelper.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.model.ScheduleEvent
import com.snbc.eduhelper.ui.common.AppSectionTitle
import com.snbc.eduhelper.ui.common.AppTokens

/** Events of the days to come, under their heading. */
@Composable
fun UpcomingEventsSection(
    upcomingEvents: List<ScheduleEvent>,
    semesterStartDate: String,
    onEventClick: (ScheduleEvent) -> Unit,
    onEventLongClick: (ScheduleEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        AppSectionTitle(text = "未来日程")

        if (upcomingEvents.isEmpty()) {
            TimelineNotice(text = "暂无后续日程计划，点击右下角 ＋ 随时安排")
        } else {
            Column(
                modifier = Modifier.padding(horizontal = AppTokens.PageMargin),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                upcomingEvents.forEach { event ->
                    UpcomingEventCard(
                        event = event,
                        semesterStartDate = semesterStartDate,
                        onClick = { onEventClick(event) },
                        onLongClick = { onEventLongClick(event) },
                        onDelete = onDeleteEvent
                    )
                }
            }
        }
    }
}
