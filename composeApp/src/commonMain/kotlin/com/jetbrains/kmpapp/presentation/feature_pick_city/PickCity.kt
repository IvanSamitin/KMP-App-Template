@file:OptIn(ExperimentalMaterial3Api::class)

package com.jetbrains.kmpapp.presentation.feature_pick_city

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PickCityRoot(
    viewModel: PickCityViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PickCityScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun PickCityScreen(
    state: PickCityState,
    onAction: (PickCityAction) -> Unit,
) {
    Column(modifier = Modifier.fillMaxHeight()) {
        CenterAlignedTopAppBar(
            title = {
                Text(text = "Выберите город")
            },
        )
        state.listCity.forEach { city ->
            ListItem(
                headlineContent = {
                    Text(text = city.name)
                },
                modifier = Modifier.clickable {
                    onAction(PickCityAction.CityClick(city))
                },
            )
        }
    }
}
