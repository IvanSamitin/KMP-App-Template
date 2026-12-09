package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.runtime.Composable
import com.jetbrains.kmpapp.domain.model.Cinema

@Composable
expect fun GoogleMaps(
    cinema: Cinema,
)
