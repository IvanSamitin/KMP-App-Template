package com.jetbrains.kmpapp.di


import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.local.PreferencesDataSource
import com.jetbrains.kmpapp.data.local.createDataStore
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.data.repository.CalendarRepository
import com.jetbrains.kmpapp.data.repository.CinemaRepository
import com.jetbrains.kmpapp.data.repository.CityRepository
import com.jetbrains.kmpapp.data.repository.OrderRepository
import com.jetbrains.kmpapp.data.repository.ScheduleRepository
import com.jetbrains.kmpapp.data.repository.UserRepository
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.domain.validator.ValidateCardDate
import com.jetbrains.kmpapp.domain.validator.ValidateCardNumber
import com.jetbrains.kmpapp.domain.validator.ValidateCvc
import com.jetbrains.kmpapp.domain.validator.ValidateEmail
import com.jetbrains.kmpapp.domain.validator.ValidateLogin
import com.jetbrains.kmpapp.domain.validator.ValidatePassword
import com.jetbrains.kmpapp.domain.validator.ValidateRepeatedPassword
import com.jetbrains.kmpapp.presentation.featureMovieDetail.MovieDetailsViewModel
import com.jetbrains.kmpapp.presentation.feature_about_cinema.AboutCinemaViewModel
import com.jetbrains.kmpapp.presentation.feature_orders.OrdersViewModel
import com.jetbrains.kmpapp.presentation.feature_payment.PaymentViewModel
import com.jetbrains.kmpapp.presentation.feature_pick_city.PickCityViewModel
import com.jetbrains.kmpapp.presentation.feature_registration.login.LoginViewModel
import com.jetbrains.kmpapp.presentation.feature_registration.registration.RegistrationViewModel
import com.jetbrains.kmpapp.presentation.listfilm_feature.ListFilmViewModel
import com.jetbrains.kmpapp.presentation.session_feature.SessionViewModel
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module


expect val DataStoreModule: Module

val dataModule = module {
    single {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        HttpClient {
//            defaultRequest { url("https://rickandmortyapi.com/api/") }

            install(Logging) {
                logger = Logger.SIMPLE
            }

            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
        }
    }
    single<CinemaApi> {
        CinemaApi(get())
    }

    singleOf(::InMemoryCache)



    singleOf(::PreferencesDataSource)


    singleOf(::ScheduleRepository)

    singleOf(::CityRepository)

    singleOf(::OrderRepository)

    singleOf(::CinemaRepository)

    singleOf(::CalendarRepository)

    singleOf(::UserRepository)
}

val domainModule = module {
    factoryOf(::ValidateEmail)

    factoryOf(::ValidatePassword)

    factoryOf(::ValidateRepeatedPassword)

    factoryOf(::ValidateLogin)

    factoryOf(::ValidateCardNumber)

    factoryOf(::ValidateCardDate)

    factoryOf(::ValidateCvc)
}

val viewModelModule = module {
    viewModelOf(::ListFilmViewModel)

    viewModelOf(::PickCityViewModel)

    viewModelOf(::LoginViewModel)

    viewModelOf(::RegistrationViewModel)

    viewModelOf(::OrdersViewModel)

    viewModel { (sessionUi: SessionUi) ->
        SessionViewModel(sessionUi, get())
    }

    viewModel { (sessionId: Int, seats: Set<Seat>) ->
        PaymentViewModel(sessionId, seats, get(), get(), get(), get())
    }

    viewModelOf(::MovieDetailsViewModel)

    viewModelOf(::AboutCinemaViewModel)

}


fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            dataModule,
            viewModelModule,
            domainModule,
            DataStoreModule,
        )
    }
}
