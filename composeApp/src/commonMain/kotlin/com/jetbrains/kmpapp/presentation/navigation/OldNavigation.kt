package com.jetbrains.kmpapp.presentation.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.presentation.featureMovieDetail.MovieDetailsRoot
import com.jetbrains.kmpapp.presentation.featureMovieDetail.MovieDetailsViewModel
import com.jetbrains.kmpapp.presentation.feature_about_cinema.AboutCinemaRoot
import com.jetbrains.kmpapp.presentation.feature_orders.OrdersRoot
import com.jetbrains.kmpapp.presentation.feature_payment.PaymentRoot
import com.jetbrains.kmpapp.presentation.feature_payment.PaymentViewModel
import com.jetbrains.kmpapp.presentation.feature_pick_city.PickCityRoot
import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigation
import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmRoot
import com.jetbrains.kmpapp.presentation.navigation.Screen.*
import com.jetbrains.kmpapp.presentation.navigation.Screen.AboutCinema
import com.jetbrains.kmpapp.presentation.navigation.Screen.ListFilm
import com.jetbrains.kmpapp.presentation.navigation.Screen.MovieDetails
import com.jetbrains.kmpapp.presentation.navigation.Screen.Order
import com.jetbrains.kmpapp.presentation.navigation.Screen.Payment
import com.jetbrains.kmpapp.presentation.navigation.Screen.PickCityScreen
import com.jetbrains.kmpapp.presentation.navigation.Screen.RegistrationScreen
import com.jetbrains.kmpapp.presentation.navigation.Screen.Session
import com.jetbrains.kmpapp.presentation.session_feature.SessionRoot
import com.jetbrains.kmpapp.presentation.session_feature.SessionViewModel
import com.jetbrains.kmpapp.presentation.ui.components.CustomTopAppBar
import com.jetbrains.kmpapp.presentation.ui.components.GoogleMaps
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
import com.jetbrains.kmpapp.presentation.ui.util.ObserveAsEvents
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun RootNavHost(
    modifier: Modifier = Modifier,
    cityRepository: CityRepository,
) {
    val navController = rememberNavController()
    ObserveAsEvents(
        flow = NavigationChannel.navigationEventsChannelFlow
    ) { event ->
        when (event) {
            is NavigationEvent.OnNavigateBack -> navController.navigateUp()

            is NavigationEvent.OnSessionClick -> {
                navController.navigate(Session(Json.encodeToString(event.session)))
            }

            is NavigationEvent.OnMovieDetailsClick -> {
                navController.navigate(
                    MovieDetails(
                        Json.encodeToString(event.movie)
                    )
                )

            }

            is NavigationEvent.NavigateToRegistration -> {
                navController.navigate(RegistrationScreen)
            }

            is NavigationEvent.NavigateToListScreen -> {
                navController.navigate(ListFilm) {
                    popUpTo(0)
                }
            }

            is NavigationEvent.OnPaymentClick -> {
                navController.navigate(
                    Payment(
                        sessionId = event.sessionId,
                        seats = Json.encodeToString(event.seats)
                    )
                )
            }

            NavigationEvent.NavigateToListOrder -> {
                navController.navigate(Order)
            }

            is NavigationEvent.AboutCinema -> {
                navController.navigate(AboutCinema)
            }

            is NavigationEvent.ToMaps -> navController.navigate(
                Maps(
                    Json.encodeToString(event.cinema),
                )
            )

        }
    }

    val startDestination by produceState<Screen?>(initialValue = null) {
        value = cityRepository.getCurrentCity().first()?.let { ListFilm }
            ?: PickCityScreen
    }
    startDestination?.let { destination ->
        SharedTransitionLayout {
            NavHost(
                navController = navController,
                startDestination = destination,

                ) {
                composable<ListFilm> {
                    ListFilmRoot(
                        animatedVisibilityScope = this
                    )
                }

                composable<AboutCinema>(
                    enterTransition = {
                        fadeIn(tween(400)) + slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(400, easing = LinearOutSlowInEasing)
                        )
                    },
                    popExitTransition = {
                        fadeOut(tween(400)) + slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(400, easing = LinearOutSlowInEasing)
                        )
                    }
                ) {
                    AboutCinemaRoot()
                }

                composable<Payment> {
                    val args = it.toRoute<Payment>()
                    val viewModel = koinViewModel<PaymentViewModel>(parameters = {
                        parametersOf(args.sessionId, Json.decodeFromString<Set<Seat>>(args.seats))
                    })
                    PaymentRoot(viewModel)
                }

                composable<PickCityScreen> {
                    PickCityRoot()
                }


                composable<Order> {
                    OrdersRoot()
                }

                composable<RegistrationScreen> {
                    RegistrationNavigation()
                }

                composable<Maps> {
                    val args = Json.decodeFromString<Cinema>(it.toRoute<Maps>().cinema)
                    Column {
                        CustomTopAppBar(titleText = args.name) {
                            navController.navigateUp()
                        }
                        GoogleMaps(args)
                    }
                }

                composable<Session> {
                    val args = Json.decodeFromString<SessionUi>(it.toRoute<Session>().sessionUi)
                    val viewModel = koinViewModel<SessionViewModel>(parameters = {
                        parametersOf(args)
                    })
                    SessionRoot(
                        viewModel = viewModel
                    )
                }

                composable<MovieDetails> {
//                    val args = Json.decodeFromString<Movie>(it.toRoute<MovieDetails>().movie)
//                    val viewModel = koinViewModel<MovieDetailsViewModel>(parameters = {
//                        parametersOf(args)
//                    })

                    val viewModel = koinViewModel<MovieDetailsViewModel>()
                    MovieDetailsRoot(
                        animatedVisibilityScope = this,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}