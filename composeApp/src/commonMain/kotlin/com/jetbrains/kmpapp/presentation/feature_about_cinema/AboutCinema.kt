package com.jetbrains.kmpapp.presentation.feature_about_cinema

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.jetbrains.kmpapp.presentation.ui.components.CustomTopAppBar
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.presentation.ui.components.GoogleMaps
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AboutCinemaRoot(
    viewModel: AboutCinemaViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AboutCinemaScreen(
        state = state,
        onNavigateBack = viewModel::navigateBack,
        openMaps = viewModel::openMaps
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutCinemaScreen(
    state: AboutCinemaState,
    onNavigateBack: () -> Unit,
    openMaps: (Cinema) -> Unit
) {
    Column {
        CustomTopAppBar(titleText = "О кинотеатре") {
            onNavigateBack()
        }


        Column {
            if (state.listCinema.size == 1) {
                CinemaItem(cinema = state.listCinema[0])
            } else {
                state.listCinema.forEach {
                    CinemaItemExpanded(cinema = it, openMaps = openMaps)
                }
            }
        }
    }
}

@Composable
fun CinemaItemExpanded(modifier: Modifier = Modifier, cinema: Cinema, openMaps: (Cinema) -> Unit) {
    Column {
        var isExpanded by remember {
            mutableStateOf(false)
        }

        val animateIcon by animateFloatAsState(
            targetValue = if (isExpanded) 180f else 0f
        )
        Card(
            modifier = modifier
                .padding(8.dp)
                .clip(CardDefaults.shape)
                .clickable {
                    isExpanded = !isExpanded
                }

        ) {

            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)

                ) {
                    Column {
                        Text(text = cinema.name, style = MaterialTheme.typography.titleLarge)
                        Text(text = cinema.address, style = MaterialTheme.typography.bodyMedium)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            openMaps(cinema)
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.graphicsLayer {
                                rotationZ = animateIcon
                            }
                        )
                    }

                }
                AnimatedVisibility(
                    visible = isExpanded
                ) {
                    HorizontalDivider(Modifier.fillMaxWidth())
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(text = cinema.city, style = MaterialTheme.typography.titleMedium)
                        Text(text = cinema.contactNumber)
                        Text(text = cinema.workingHours)
                    }


                }
            }
        }
    }
}

@Composable
fun CinemaItem(modifier: Modifier = Modifier, cinema: Cinema) {
    Card(modifier = modifier.padding(8.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(text = cinema.name, style = MaterialTheme.typography.titleLarge)
            Text(text = "${cinema.city}, ${cinema.address}")

            Text(text = cinema.contactNumber)
            Text(text = cinema.workingHours)
        }
    }
}

