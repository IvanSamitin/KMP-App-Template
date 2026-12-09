package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitViewController
import com.jetbrains.kmpapp.LocalNativeViewFactory
import com.jetbrains.kmpapp.domain.model.Cinema

@Composable
actual fun GoogleMaps(
    cinema: Cinema,
) {
    val factory = LocalNativeViewFactory.current
    UIKitViewController(
        modifier = Modifier.fillMaxSize(),
        factory = {
            factory.createMapView(
                name = cinema.name,
                longitude = cinema.longitude,
                latitude = cinema.latitude,
            )
        },
    )
}
