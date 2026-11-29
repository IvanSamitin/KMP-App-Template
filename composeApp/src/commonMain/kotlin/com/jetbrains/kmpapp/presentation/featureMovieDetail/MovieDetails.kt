@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.jetbrains.kmpapp.presentation.featureMovieDetail

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.jetbrains.kmpapp.presentation.ui.components.CustomTopAppBar
import com.jetbrains.kmpapp.presentation.ui.components.ErrorState
import com.jetbrains.kmpapp.presentation.ui.components.LoadingIndicator
import com.jetbrains.kmpapp.domain.model.Movie
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SharedTransitionScope.MovieDetailsRoot(
    viewModel: MovieDetailsViewModel = koinViewModel<MovieDetailsViewModel>(),
    animatedVisibilityScope: AnimatedVisibilityScope?
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MovieDetailsScreen(
        state = state,
        onAction = viewModel::onAction,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedTransitionScope.MovieDetailsScreen(
    animatedVisibilityScope: AnimatedVisibilityScope?,
    state: MovieDetailsState,
    onAction: (MovieDetailsAction) -> Unit,
) {

    when {
        state.loading -> {
            LoadingIndicator()
        }

        state.error != null -> {
            ErrorState(
                modifier = Modifier,
                onClick = { },
                state.error
            )
        }

        state.movieDetails != null -> {

            val scrollState = rememberScrollState()
            Column {
                CustomTopAppBar(titleText = state.movieDetails.name) {
                    onAction(MovieDetailsAction.NavigateBack)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TopCard(
                            animatedVisibilityScope = animatedVisibilityScope,
                            posterUrl = state.movieDetails.image,
                        )
                        MovieData(movieDetails = state.movieDetails)
                    }
                    HorizontalDivider(
                        Modifier
                            .padding(vertical = 8.dp)
                    )

                    MovieDescription(
                        description = state.movieDetails.description,
                    )
//                    DescriptionBottomShield(
//                        description = state.movieDetails.description,
//                        isOpen = state.isSheetOpen,
//                        onAction = onAction
//                    )
                }
            }
        }
    }
}

@Composable
fun MovieDescription(
    modifier: Modifier = Modifier,
    description: String?,
) {
    Text(
        text = description ?: "Описание не добавлено",
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier.widthIn(max = 710.dp),

        )
//    description?.let {
//        TextButton(onClick = { onAction(MovieDetailsAction.SheetUpdate) }) {
//            Text(text = "Читать полностью")
//        }
//    }
}


@Composable
private fun SharedTransitionScope.TopCard(
    modifier: Modifier = Modifier,
    posterUrl: String?,
    animatedVisibilityScope: AnimatedVisibilityScope?,

    ) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        AsyncImage(
            model = posterUrl,
            contentDescription = null,
            modifier =
                Modifier
                    .padding(6.dp)
                    .clip(
                        RoundedCornerShape(8.dp),
                    )
                    .widthIn(max = 350.dp)
                    .then(
                        animatedVisibilityScope?.let {
                            Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState(key = "image/$posterUrl"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(8.dp))
                            )
                        } ?: Modifier
                    ),
        )
    }
}


@Composable
private fun MovieData(
    modifier: Modifier = Modifier,
    movieDetails: Movie?,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "${movieDetails?.ratingKinopoisk ?: "Нет оценок"}, ",
            style = MaterialTheme.typography.labelLarge,
        )
        movieDetails?.year?.let {
            Text(
                text = "$it, ",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
    Row {
        movieDetails?.genres?.let {
            Text(
                text = it.joinToString(", "),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
    Row {
        movieDetails?.countries?.let {
            Text(
                text = it.joinToString(separator = ", ", postfix = ", "),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        movieDetails?.filmLength?.let {
            Text(
                text = "$it мин, ",
                style = MaterialTheme.typography.labelLarge,
            )
        }
        movieDetails?.age?.let {
            Text(
                text = "Рейтинг: ${movieDetails?.age}",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DescriptionBottomShield(
    modifier: Modifier = Modifier,
    description: String?,
    isOpen: Boolean,
    onAction: (MovieDetailsAction) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    if (isOpen) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                onAction(MovieDetailsAction.SheetUpdate)
            },
            modifier = modifier
        ) {
            Text(
                text = description ?: "Описание не добавлено",
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}
