package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitViewController
import com.jetbrains.kmpapp.LocalNativeViewFactory
import com.jetbrains.kmpapp.domain.model.Cinema
import platform.Foundation.NSURL
import platform.UIKit.UIApplication


@Composable
actual fun GoogleMaps(
    cinema: Cinema
) {
    val factory = LocalNativeViewFactory.current
    UIKitViewController(
        modifier = Modifier.fillMaxSize(),
        factory = {
            factory.createMapView(
                name = cinema.name,
                longitude = cinema.longitude,
                latitude = cinema.latitude
            )
        }
    )
}