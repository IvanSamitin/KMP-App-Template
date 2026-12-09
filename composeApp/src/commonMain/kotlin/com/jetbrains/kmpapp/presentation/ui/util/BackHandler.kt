package com.jetbrains.kmpapp.presentation.ui.util

import androidx.compose.runtime.Composable

@Composable
expect fun BackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)
