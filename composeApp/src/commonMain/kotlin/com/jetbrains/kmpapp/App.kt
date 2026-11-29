package com.jetbrains.kmpapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.presentation.navigation.RootNavHost
import com.jetbrains.kmpapp.presentation.ui.theme.CinemaProTheme
import io.github.alexzhirkevich.cupertino.ExperimentalCupertinoApi
import io.github.alexzhirkevich.cupertino.adaptive.AdaptiveTheme
import io.github.alexzhirkevich.cupertino.adaptive.CupertinoThemeSpec
import io.github.alexzhirkevich.cupertino.adaptive.ExperimentalAdaptiveApi
import io.github.alexzhirkevich.cupertino.adaptive.MaterialThemeSpec
import io.github.alexzhirkevich.cupertino.adaptive.Theme
import org.koin.compose.getKoin


@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun App() {
    CinemaProTheme {

        Scaffold(
            modifier = Modifier.fillMaxSize(),
        ) {
            val cityRepository: CityRepository = getKoin().get()
            RootNavHost(cityRepository = cityRepository)
        }
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun MyTheme(
    theme: Theme,
    content: @Composable () -> Unit
) {
    AdaptiveTheme(
        target = theme,
        material = MaterialThemeSpec.Default(),
        cupertino = CupertinoThemeSpec.Default(),
        content = content
    )
}
