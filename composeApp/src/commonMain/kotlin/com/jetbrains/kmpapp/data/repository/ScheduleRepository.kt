package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.dto.CalendarDto
import com.jetbrains.kmpapp.data.local.InMemoryCache
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Cinema
import com.jetbrains.kmpapp.domain.model.CinemaSchedule
import com.jetbrains.kmpapp.domain.model.Hall
import com.jetbrains.kmpapp.domain.model.HallSchedule
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Schedule
import com.jetbrains.kmpapp.domain.model.Seat
import com.jetbrains.kmpapp.domain.model.Session
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format

class ScheduleRepository(private val api: CinemaApi, private val inMemoryCache: InMemoryCache) {

//    suspend fun getMovie(date: LocalDate, city: String): Result<List<Schedule>, DataError> {
//
//        inMemoryCache.readCache(date)?.let { cachedResult ->
//            @Suppress("UNCHECKED_CAST")
//            return cachedResult as Result<List<Schedule>, DataError>
//        }
//
//        val result = fetch(date)
//
//        inMemoryCache.writeCache(date, result)
//
//        return result
//    }
//
//    @OptIn(ExperimentalTime::class)
//    private fun fetch(date: LocalDate): Result<List<Schedule>, DataError> {
//        val currentDay =
//            Clock.System.todayIn(TimeZone.currentSystemDefault()).format(LocalDate.Formats.ISO)
//        val nextDay =
//            Clock.System.todayIn(TimeZone.currentSystemDefault())
//                .plus(1, DateTimeUnit.DAY)
//                .format(LocalDate.Formats.ISO)
//        return try {
//            println("совершон запрос")
//            val response = when (date.format(LocalDate.Formats.ISO)) {
//                currentDay -> schedules1
//                nextDay -> {
//                    schedules2
//                }
//
//                else -> emptyList()
//            }
//            Result.Success(response)
//        } catch (e: Exception) {
//            Result.Error(DataError.Network.SERVER_ERROR)
//        }
//    }

    suspend fun getMovie(date: LocalDate, city: Int): Result<List<Schedule>, DataError> {
        val stringDate = date.format(LocalDate.Formats.ISO)
        println(stringDate)
        return api.getSchedule(cityId = city, date = stringDate)
    }

    // KINO-4: занятость мест всегда запрашивается с сервера по ID сеанса,
    // без кеширования — снимок из афиши может устареть.
    suspend fun getSession(sessionId: Int): Result<Session, DataError> = api.getSession(sessionId)
}

val hall1 = Hall(
    name = "IMAX Зал",
    rowNumber = 7,
    seatNumber = 10,
)

val hall2 = Hall(
    name = "3D Зал",
    rowNumber = 6,
    seatNumber = 10,
)

val hall3 = Hall(
    name = "Стандартный Зал",
    rowNumber = 16,
    seatNumber = 10,
)

val halls = listOf(hall1, hall2, hall3)

val movie1 = Movie(
    image = "https://kinopoiskapiunofficial.tech/images/posters/kp/258687.jpg",
    name = "Интерстеллар",
    description = "Фантастический эпос " +
        "о группе исследователей, которые используют недавно обнаруженную " +
        "червоточину для преодоления огромных расстояний в путешествии за " +
        "пределы нашей галактики",
    age = "12+",
    year = 2025,
    genres = listOf("Боевик", "Фантастика"),
    countries = listOf("США", "Россия"),
    filmLength = 221,
    ratingKinopoisk = 8.1,
)

val movie2 = Movie(
    image = "https://kinopoiskapiunofficial.tech/images/posters/kp/447301.jpg",
    name = "Начало",
    description = "Профессионал по проникновению в сны получает уникальную возможность " +
        "совершить идеальное преступление - внедрить идею в сознание жертвы",
    age = "16+",
    year = 2025,
    genres = listOf("Боевик", "Фантастика"),
    countries = listOf("США", "Россия"),
    filmLength = 221,
    ratingKinopoisk = 8.1,
)

val movie3 = Movie(
    image = "https://kinopoiskapiunofficial.tech/images/posters/kp/5003510.jpg",
    name = "F1",
    description = "Хакер Нео узнает шокирующую правду о реальности и своей роли в войне против её контролеров",
    age = "16+",
    year = 2025,
    genres = listOf("Боевик", "Фантастика"),
    countries = listOf("США", "Россия"),
    filmLength = 221,
    ratingKinopoisk = 8.1,
)

val movie4 = Movie(
    image = "https://kinopoiskapiunofficial.tech/images/posters/kp/1048334.jpg",
    name = "Джокер",
    description = "История о человеке, который превращается в психопата и террориста в Готэме",
    age = "18+",
    year = 2025,
    genres = listOf("Боевик", "Фантастика"),
    countries = listOf("США", "Россия"),
    filmLength = 221,
    ratingKinopoisk = 8.1,
)

val movie5 = Movie(
    image = "https://kinopoiskapiunofficial.tech/images/posters/kp/2213.jpg",
    name = "Титаник",
    description = "Романтическая драма о любви между пассажирами знаменитого корабля, заканчивающаяся трагедией",
    age = "12+",
    year = 2025,
    genres = listOf("Боевик", "Фантастика"),
    countries = listOf("США", "Россия"),
    filmLength = 221,
    ratingKinopoisk = 8.1,
)

val movies = listOf(movie1, movie2, movie3, movie4, movie5)

fun createMockSeats(maxRows: Int, seatsPerRow: Int, price: Int): List<Seat> {
    val seats = mutableListOf<Seat>()

    for (row in 1..maxRows) {
        for (seat in 1..seatsPerRow) {
            seats.add(
                Seat(
                    id = row + seat,
                    rowNumber = row,
                    seatNumber = seat,
                    price = price, // минимум 100
                    isReserved = false, // случайно забронировано
                ),
            )
        }
    }
    return seats
}

fun createMockSeat(rowNumber: Int): List<Seat> {
    val seats = mutableListOf<Seat>()
    for (seat in 1..12) {
        seats.add(
            Seat(
                id = seat,
                rowNumber = rowNumber,
                seatNumber = seat,
                price = 400,
                isReserved = false,
            ),
        )
    }
    return seats
}

val mockSeatsList1 =
    createMockSeats(maxRows = 7, seatsPerRow = 8, price = 400) + createMockSeat(8) + createMockSeat(
        9,
    )
val mockSeatsList2 = createMockSeats(maxRows = 6, seatsPerRow = 10, price = 300) // 6x10
val mockSeatsList3 = createMockSeats(maxRows = 16, seatsPerRow = 10, price = 500) // 16x10

val session1 = Session(
    id = 1,
    startTime = "10:00",
    endTime = "12:49",
    listSelectedSeat = mockSeatsList1,
)

val session2 = Session(
    id = 2,
    startTime = "13:30",
    endTime = "16:18",
    listSelectedSeat = mockSeatsList2,
)

val session3 = Session(
    id = 3,
    startTime = "17:00",
    endTime = "19:49",
    listSelectedSeat = mockSeatsList3,
)

val session4 = Session(
    id = 4,
    startTime = "20:30",
    endTime = "23:19",
    listSelectedSeat = mockSeatsList1,
)

val session5 = Session(
    id = 5,
    startTime = "21:15",
    endTime = "23:54",
    listSelectedSeat = mockSeatsList2,
)

val sessions = listOf(session1, session2, session3, session4, session5)

val hallSchedule1 = HallSchedule(
    id = 1,
    hall = hall1,
    sessions = sessions,
)

val hallSchedule2 = HallSchedule(
    id = 2,
    hall = hall2,
    sessions = sessions,
)

val hallSchedule3 = HallSchedule(
    id = 3,
    hall = hall3,
    sessions = sessions,
)

val hallSchedule4 = HallSchedule(
    id = 4,
    hall = hall1,
    sessions = sessions,
)

val hallSchedule5 = HallSchedule(
    id = 5,
    hall = hall2,
    sessions = sessions,
)

val hallSchedules1 = listOf(hallSchedule1, hallSchedule2, hallSchedule3)

val hallSchedules2 = listOf(hallSchedule4, hallSchedule5)

val cinema1 = Cinema(
    id = 1,
    name = "Крутой кинчик",
    address = "ул. Пушкина, дом 288",
    workingHours = "11:00 - 01:00",
    contactNumber = "+7 (934) 654-35-89",
    cityId = 1,
    city = "Энгельс",
    latitude = 51.48774,
    longitude = 46.12517,
)

val cinema2 = Cinema(
    id = 2,
    name = "Суперский кинчик",
    address = "ул. Тельмана, дом 1488",
    workingHours = "10:00 - 02:00",
    contactNumber = "+7 (987) 768-78-23",
    cityId = 2,
    city = "Саратов",
    latitude = 51.54125,
    longitude = 46.01445,
)

val cinemaSchedule1 = CinemaSchedule(
    cinemaId = cinema1.id,
    cinema = cinema1,
    listHallSchedule = hallSchedules1,
)

val cinemaSchedule2 = CinemaSchedule(
    cinemaId = cinema1.id,
    cinema = cinema1,
    listHallSchedule = hallSchedules2,
)

val cinemaSchedule3 = CinemaSchedule(
    cinemaId = cinema2.id,
    cinema = cinema2,
    listHallSchedule = hallSchedules1,
)

val cinemaSchedule4 = CinemaSchedule(
    cinemaId = cinema2.id,
    cinema = cinema2,
    listHallSchedule = hallSchedules2,
)

val schedule1 = Schedule(
    date = "22.09.2025",
    movie = movie1,
    listCinemaSchedule = listOf(cinemaSchedule1, cinemaSchedule3),
)

val schedule2 = Schedule(
    date = "22.09.2025",
    movie = movie2,
    listCinemaSchedule = listOf(cinemaSchedule1),
)

val schedule3 = Schedule(
    date = "22.09.2025",
    movie = movie3,
    listCinemaSchedule = listOf(cinemaSchedule2, cinemaSchedule4),
)

val schedule4 = Schedule(
    date = "23.09.2025",
    movie = movie4,
    listCinemaSchedule = listOf(cinemaSchedule1, cinemaSchedule2),
)

val schedule5 = Schedule(
    date = "23.09.2025",
    movie = movie5,
    listCinemaSchedule = listOf(cinemaSchedule1, cinemaSchedule2),
)

val schedules1 = listOf(schedule1, schedule2, schedule3)

val schedules2 = listOf(schedule4, schedule5)

val calendarSepDto = listOf(
    CalendarDto(isSelected = false, date = "2025-11-01T00:00:00"),
    CalendarDto(isSelected = true, date = "2025-11-02T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-03T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-04T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-05T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-06T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-07T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-08T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-09T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-10T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-11T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-12T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-13T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-14T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-15T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-16T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-17T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-18T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-19T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-20T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-21T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-22T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-23T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-24T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-25T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-26T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-27T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-28T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-29T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-11-30T00:00:00"),
)

val calendarOctDto = listOf(
    CalendarDto(isSelected = true, date = "2025-10-01T00:00:00"),
    CalendarDto(isSelected = true, date = "2025-10-02T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-03T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-04T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-05T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-06T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-07T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-08T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-09T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-10T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-11T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-12T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-13T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-14T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-15T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-16T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-17T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-18T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-19T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-20T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-21T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-22T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-23T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-24T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-25T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-26T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-27T00:00:00"),
    CalendarDto(isSelected = true, date = "2025-10-28T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-29T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-30T00:00:00"),
    CalendarDto(isSelected = false, date = "2025-10-31T00:00:00"),
)

val calendars: List<CalendarDto> = calendarSepDto + calendarOctDto
