package com.snbc.eduhelper.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.unit.dp

/**
 * The icons this app needs that Miuix does not ship.
 *
 * Each one is built the way [top.yukonga.miuix.kmp.icon.MiuixIcons] builds theirs: a 24dp vector
 * filled black, which [top.yukonga.miuix.kmp.basic.Icon] tints.
 */
object AppIcons {
    /** Lightning bolt. */
    val Bolt: ImageVector by lazy {
        ImageVector.Builder(
            name = "Bolt",
            defaultWidth = 24.0.dp,
            defaultHeight = 24.0.dp,
            viewportWidth = 24.0f,
            viewportHeight = 24.0f,
        ).apply {
            // The stroke rounds the corners of the filled outline; it is not an outline of its own.
            addPath(
                pathData = listOf(
                    PathNode.MoveTo(13.8f, 2.5f),
                    PathNode.LineTo(5.5f, 13.4f),
                    PathNode.HorizontalTo(10.8f),
                    PathNode.LineTo(9.6f, 21.5f),
                    PathNode.LineTo(18.5f, 10.2f),
                    PathNode.HorizontalTo(13.0f),
                    PathNode.Close,
                ),
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }
}
