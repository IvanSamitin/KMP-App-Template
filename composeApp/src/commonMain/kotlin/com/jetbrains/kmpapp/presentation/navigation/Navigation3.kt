// package com.jetbrains.kmpapp.presentation.navigation
//
// import androidx.compose.animation.ExperimentalSharedTransitionApi
// import androidx.compose.animation.SharedTransitionLayout
// import androidx.compose.foundation.layout.Column
// import androidx.compose.runtime.Composable
// import androidx.compose.runtime.getValue
// import androidx.compose.runtime.produceState
// import androidx.compose.runtime.rememberCoroutineScope
// import androidx.compose.ui.Modifier
// import androidx.navigation3.runtime.NavBackStack
// import androidx.navigation3.runtime.NavKey
// import androidx.navigation3.runtime.entryProvider
// import androidx.navigation3.runtime.rememberNavBackStack
// import androidx.navigation3.ui.NavDisplay
// import androidx.savedstate.serialization.SavedStateConfiguration
// import com.jetbrains.kmpapp.data.repository.CityRepository
// import com.jetbrains.kmpapp.domain.model.Cinema
// import com.jetbrains.kmpapp.domain.model.Movie
// import com.jetbrains.kmpapp.domain.model.Seat
// import com.jetbrains.kmpapp.presentation.featureMovieDetail.MovieDetailsRoot
// import com.jetbrains.kmpapp.presentation.featureMovieDetail.MovieDetailsViewModel
// import com.jetbrains.kmpapp.presentation.feature_about_cinema.AboutCinemaRoot
// import com.jetbrains.kmpapp.presentation.feature_orders.OrdersRoot
// import com.jetbrains.kmpapp.presentation.feature_payment.PaymentRoot
// import com.jetbrains.kmpapp.presentation.feature_payment.PaymentViewModel
// import com.jetbrains.kmpapp.presentation.feature_pick_city.PickCityRoot
// import com.jetbrains.kmpapp.presentation.feature_registration.RegistrationNavigation
// import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmRoot
// import com.jetbrains.kmpapp.presentation.navigation.Screen.AboutCinema
// import com.jetbrains.kmpapp.presentation.navigation.Screen.ListFilm
// import com.jetbrains.kmpapp.presentation.navigation.Screen.MovieDetails
// import com.jetbrains.kmpapp.presentation.navigation.Screen.Order
// import com.jetbrains.kmpapp.presentation.navigation.Screen.Payment
// import com.jetbrains.kmpapp.presentation.navigation.Screen.PickCityScreen
// import com.jetbrains.kmpapp.presentation.navigation.Screen.RegistrationScreen
// import com.jetbrains.kmpapp.presentation.navigation.Screen.Session
// import com.jetbrains.kmpapp.presentation.session_feature.SessionRoot
// import com.jetbrains.kmpapp.presentation.session_feature.SessionViewModel
// import com.jetbrains.kmpapp.presentation.ui.components.CustomTopAppBar
// import com.jetbrains.kmpapp.presentation.ui.components.GoogleMaps
// import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
// import com.jetbrains.kmpapp.presentation.ui.util.NavigationChannel
// import com.jetbrains.kmpapp.presentation.ui.util.NavigationEvent
// import com.jetbrains.kmpapp.presentation.ui.util.ObserveAsEvents
// import kotlinx.coroutines.flow.first
// import kotlinx.coroutines.launch
// import kotlinx.serialization.json.Json
// import kotlinx.serialization.modules.SerializersModule
// import kotlinx.serialization.modules.polymorphic
// import org.koin.compose.viewmodel.koinViewModel
// import org.koin.core.parameter.parametersOf
//
//
// @OptIn(ExperimentalSharedTransitionApi::class)
// @Composable
// fun RootNavHost(
//    modifier: Modifier = Modifier,
//    cityRepository: CityRepository,
// ) {
//
//    val startDestination by produceState<Screen?>(initialValue = null) {
//        value = cityRepository.getCurrentCity().first()?.let { ListFilm }
//            ?: PickCityScreen
//    }
//
//    val config = SavedStateConfiguration {
//        serializersModule = SerializersModule {
//            polymorphic(NavKey::class) {
//                subclass(ListFilm::class, ListFilm.serializer())
//                subclass(RegistrationScreen::class, RegistrationScreen.serializer())
//                subclass(PickCityScreen::class, PickCityScreen.serializer())
//                subclass(Session::class, Session.serializer())
//                subclass(MovieDetails::class, MovieDetails.serializer())
//                subclass(Payment::class, Payment.serializer())
//                subclass(Order::class, Order.serializer())
//                subclass(AboutCinema::class, AboutCinema.serializer())
//            }
//        }
//    }
//
//
//    val backStack = rememberNavBackStack(config, ListFilm)
//
//    ObserveAsEvents(
//        flow = NavigationChannel.navigationEventsChannelFlow
//    ) { event ->
//        when (event) {
//            is NavigationEvent.OnNavigateBack -> backStack.removeLastOrNull()
//
//            is NavigationEvent.OnSessionClick -> {
//                backStack.add(Session(Json.encodeToString(event.session)))
//            }
//
//            is NavigationEvent.OnMovieDetailsClick -> {
//                backStack.add(
//                    MovieDetails(
//                        Json.encodeToString(event.movie)
//                    )
//                )
//            }
//
//            is NavigationEvent.NavigateToRegistration -> {
//                backStack.add(RegistrationScreen)
//            }
//
//            is NavigationEvent.NavigateToListScreen -> {
//                backStack.clear()
//                backStack.add(ListFilm)
//            }
//
//            is NavigationEvent.OnPaymentClick -> {
//                backStack.add(
//                    Payment(
//                        sessionId = event.sessionId,
//                        seats = Json.encodeToString(event.seats)
//                    )
//                )
//            }
//
//            NavigationEvent.NavigateToListOrder -> {
//                backStack.add(Order)
//            }
//
//            is NavigationEvent.AboutCinema -> {
//                backStack.add(AboutCinema)
//            }
//
//            is NavigationEvent.ToMaps -> backStack.add(
//                Screen.Maps(
//                    Json.encodeToString(event.cinema),
//                )
//            )
//        }
//    }
//
//
//    SharedTransitionLayout {
//        NavDisplay(
//            backStack = backStack,
//            entryProvider = entryProvider {
//                entry<ListFilm> {
//                    ListFilmRoot(
//                        animatedVisibilityScope = null
//                    )
//                }
//
//                entry<AboutCinema> {
//                    AboutCinemaRoot()
//                }
//
//                entry<Payment> {
//                    val args = it
//                    val viewModel = koinViewModel<PaymentViewModel>(parameters = {
//                        parametersOf(args.sessionId, Json.decodeFromString<Set<Seat>>(args.seats))
//                    })
//                    PaymentRoot(viewModel)
//                }
//                entry<PickCityScreen> {
//                    PickCityRoot()
//                }
//
//                entry<Order> {
//                    OrdersRoot()
//                }
//
//                entry<RegistrationScreen> {
//                    RegistrationNavigation()
//                }
//
//                entry<Session> {
//                    val args = Json.decodeFromString<SessionUi>(it.sessionUi)
//                    val viewModel = koinViewModel<SessionViewModel>(parameters = {
//                        parametersOf(args)
//                    })
//                    SessionRoot(
//                        viewModel = viewModel
//                    )
//                }
//
//                entry<MovieDetails> {
//                    val args = Json.decodeFromString<Movie>(it.movie)
//                    val viewModel = koinViewModel<MovieDetailsViewModel>(parameters = {
//                        parametersOf(args)
//                    })
//                    MovieDetailsRoot(
//                        animatedVisibilityScope = null,
//                        viewModel = viewModel
//                    )
//                }
//                entry<Screen.Maps> {
//                    val args = Json.decodeFromString<Cinema>(it.cinema)
//                    Column {
//                        CustomTopAppBar(titleText = args.name) {
//                            backStack.removeLastOrNull()
//                        }
//                        GoogleMaps(args)
//                    }
//                }
//            }
//        )
//    }
// }
