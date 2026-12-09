package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun CinemaScreen() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(45.dp)
            .padding(16.dp),
    ) {
        val width = size.width
        val height = size.height

        drawArc(
            color = Color.Gray,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(width, height * 2),
            style = Stroke(width = 4f),
        )
    }
}
