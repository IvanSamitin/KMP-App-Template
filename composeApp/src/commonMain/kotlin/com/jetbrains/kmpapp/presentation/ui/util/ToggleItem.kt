package com.jetbrains.kmpapp.presentation.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.graphics.vector.ImageVector

data class ToggleItem(
    val text: String?,
    val icon: ImageVector?
)

val toggleList = listOf(
    ToggleItem(
        text = "Сегодня",
        icon = null
    ),
    ToggleItem(
        text = "Завтра",
        icon = null
    ),
    ToggleItem(
        text = null,
        icon = Icons.Default.DateRange
    ),
)