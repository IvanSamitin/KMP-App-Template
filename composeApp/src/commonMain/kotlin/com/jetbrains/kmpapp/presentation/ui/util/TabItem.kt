package com.jetbrains.kmpapp.presentation.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

data class TabItem(
    val title: String,
    val icon: ImageVector
)

val tabItem = listOf(
    TabItem("Комбо", icon = Icons.Default.Person),
    TabItem("Попкорн", icon = Icons.Default.Person),
    TabItem("Напитки", icon = Icons.Default.Person)
)
