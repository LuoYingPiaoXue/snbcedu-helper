package com.snbc.eduhelper.ui.schedule

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The dashed lines of the timetable's grid: one between each pair of weekday columns, and one
 * under every period but the last.
 *
 * Meant to be drawn in one pass behind all the columns, so the lines run unbroken from the first
 * column to the last and from the first period to the last, whatever each column draws over them.
 *
 * @param sections How many periods a day has, which is how many rows the grid has.
 * @param sectionHeight How tall each period is.
 * @param color Colour of the lines.
 */
internal fun DrawScope.drawGridLines(
    sections: Int,
    sectionHeight: Dp,
    color: Color
) {
    val stroke = Dp.Hairline.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))
    val columnWidth = size.width / 7f

    for (column in 0 until 7) {
        val x = columnWidth * column
        drawLine(color, Offset(x, 0f), Offset(x, size.height), stroke, pathEffect = dash)
    }

    val rowHeight = sectionHeight.toPx()
    for (section in 1 until sections) {
        val y = rowHeight * section
        drawLine(color, Offset(0f, y), Offset(size.width, y), stroke, pathEffect = dash)
    }
}
