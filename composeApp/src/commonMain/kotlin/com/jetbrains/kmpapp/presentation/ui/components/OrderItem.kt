package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.jetbrains.kmpapp.domain.model.Order
import com.jetbrains.kmpapp.presentation.ui.util.TicketShape
import kmp_app_template.composeapp.generated.resources.Res
import kmp_app_template.composeapp.generated.resources.barcode_test
import org.jetbrains.compose.resources.painterResource

@Composable
fun OrderItem(modifier: Modifier = Modifier, order: Order) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                TicketShape(),
            ),
    ) {
        val isDarkTheme = isSystemInDarkTheme()

        val cardMainGradientColor = if (!isDarkTheme) {
            Color(0xFF000000).copy(alpha = 0.85f)
        } else {
            Color(0xFF2D2D2D).copy(alpha = 0.85f)
        }

        AsyncImage(
            model = order.movie.image,
            contentDescription = null,
            modifier = Modifier
                .height(600.dp)
                .blur(radius = 4.dp)
                .fillMaxSize(),

            contentScale = ContentScale.FillHeight,
        )
        Card(
            colors = CardDefaults.cardColors()
                .copy(containerColor = Color.Unspecified.copy(alpha = 0.1f)),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                cardMainGradientColor,
                                Color(0xFF141414).copy(alpha = 0.25f),
                            ),
                        ),
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Text(
                        text = order.movie.name,
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = order.hall.name,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )

                    Text(
                        text = order.session.startTime,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        val seatList = order.listSeat
                            .sortedBy { it.rowNumber }
                            .groupBy { it.rowNumber }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Ряд",
                                color = Color.White,
                            )
                            seatList.map { it.key }.forEach {
                                Text(
                                    text = it.toString(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Место",
                                color = Color.White,
                            )
                            seatList.map { it.value }.forEach { seatPerRow ->
                                Text(
                                    text = seatPerRow.joinToString { it.seatNumber.toString() },
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors()
                .copy(containerColor = Color.Unspecified.copy(alpha = 0.1f)),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF141414).copy(alpha = 0.3f),
                                cardMainGradientColor,
                            ),
                        ),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight(0.25f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (order.ticketNumber == null) {
                        Text(
                            text = "Срок действия истек",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier,
                        )
                    } else {
                        Image(
                            painter = painterResource(Res.drawable.barcode_test),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            colorFilter = ColorFilter.tint(
                                color = Color.White,
                            ),
                        )
                    }
                }
            }
        }
    }
}
