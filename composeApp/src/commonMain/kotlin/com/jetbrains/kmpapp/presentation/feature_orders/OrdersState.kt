package com.jetbrains.kmpapp.presentation.feature_orders

import com.jetbrains.kmpapp.domain.model.Order


data class OrdersState(
    val listOrders: List<Order> = emptyList(),


    )