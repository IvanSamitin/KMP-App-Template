package com.jetbrains.kmpapp.presentation.ui.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class TicketShape(
    val cornerRadius: Dp = 15.dp,
    val notchRadius: Dp = 8.dp,
    val perforationGap: Dp = 10.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val firstRectHeight = (size.height) * 0.75f
        val cornerRadiusPx = with(density) { cornerRadius.toPx() }

        val notchRadiusPx = with(density) { notchRadius.toPx() }
        val gap = with(density) { perforationGap.toPx() }

        val path1 = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    radiusX = cornerRadiusPx,
                    radiusY = cornerRadiusPx
                )
            )

            arcTo(
                rect = Rect(
                    center = Offset(x = 0f, y = firstRectHeight),
                    radius = 80f
                ),
                startAngleDegrees = -90f,
                sweepAngleDegrees = 180f,
                forceMoveTo = true
            )

            arcTo(
                rect = Rect(
                    center = Offset(x = size.width, y = firstRectHeight),
                    radius = 80f
                ),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 180f,
                forceMoveTo = true
            )

            var x = notchRadiusPx + 84f
            while (x < size.width - notchRadiusPx - 80) {
                arcTo(
                    rect = Rect(
                        center = Offset(x = x, y = firstRectHeight),
                        radius = 10f

                    ),
                    startAngleDegrees = 1f,
                    sweepAngleDegrees = 359f,
                    forceMoveTo = true
                )

                x += gap
            }
        }
        return Outline.Generic(path1)
    }
}