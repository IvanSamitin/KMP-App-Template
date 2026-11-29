package com.jetbrains.kmpapp.data.repository

import com.jetbrains.kmpapp.data.dto.PaymentDto
import com.jetbrains.kmpapp.data.network.CinemaApi
import com.jetbrains.kmpapp.domain.error_handling.DataError
import com.jetbrains.kmpapp.domain.error_handling.Result
import com.jetbrains.kmpapp.domain.model.Order


import kotlinx.coroutines.delay


class OrderRepository(
    private val api: CinemaApi
) {
    suspend fun getUserOrders(): Result<List<Order>, DataError> {
        return try {
            Result.Success(listOrder)
        } catch (e: Exception) {
            Result.Error(DataError.Network.SERVER_ERROR)
        }
    }

    suspend fun payment(sessionId: Int, seatId: List<Int>): Result<Order, DataError> = api.payment(
        PaymentDto(sessionId, seatId)
    )

//    suspend fun payment(sessionId: Int, seatId: List<Int>): Result<Order, DataError> {
//        return try {
//            delay(2000)
//            val res = listOrder.first()
//            Result.Success(res)
//        } catch (e: Exception){
//            Result.Error(DataError.Network.SERVER_ERROR)
//        }
//    }
}

val listOrder = listOf(
    Order(
        movie = movie1,
        hall = hall1,
        session = session1,
        cinema = cinema1,
        listSeat = mockSeatsList1.shuffled().take(4),
        ticketNumber = "rfcdtvgybhjk"
    ),
    Order(
        movie = movie2,
        hall = hall2,
        session = session2,
        cinema = cinema2,
        listSeat = mockSeatsList2.shuffled().take(4),
        ticketNumber = "rfcdtvgybhjk"
    ),
    Order(
        movie = movie3,
        hall = hall3,
        session = session3,
        cinema = cinema2,
        listSeat = mockSeatsList3.shuffled().take(4),
        ticketNumber = null
    )
)