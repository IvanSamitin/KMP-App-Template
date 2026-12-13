@file:OptIn(ExperimentalCupertinoApi::class)

package com.jetbrains.kmpapp.presentation.session_feature

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jetbrains.kmpapp.presentation.ui.components.CinemaScreen
import com.jetbrains.kmpapp.presentation.ui.components.CustomTopAppBar
import com.jetbrains.kmpapp.presentation.ui.components.ErrorState
import com.jetbrains.kmpapp.presentation.ui.components.LoadingIndicator
import com.jetbrains.kmpapp.presentation.ui.theme.SeatColor
import io.github.alexzhirkevich.cupertino.ExperimentalCupertinoApi
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SessionRoot(
    viewModel: SessionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SessionScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    state: SessionState,
    onAction: (SessionAction) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        CustomTopAppBar(
            titleText = state.sessionUi?.movie?.name ?: "",
            backClick = { onAction(SessionAction.NavigateBack) },
        )
        when {
            state.isLoading -> {
                LoadingIndicator()
            }

            state.error != null -> {
                ErrorState(
                    errorText = state.error.asString(),
                    onClick = { onAction(SessionAction.Retry) },
                )
            }

            else -> {
                SessionContent(state = state, onAction = onAction)
            }
        }
        AnimatedVisibility(!state.isLoading && state.error == null && state.numberOfSelected != 0) {
            FinallyPrice(state = state, onAction = onAction)
        }

        if (state.showAlertDialog) {
            AlertDialog(
                confirmButton = {
                    Button(onClick = {
                        onAction(SessionAction.CloseAlertDialog)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Понятно")
                    }
                },
                onDismissRequest = {
                    onAction(SessionAction.CloseAlertDialog)
                },
                title = {
                    Text(text = "Ограничение")
                },
                text = {
                    Text(text = "За один раз можно заказть не более 5 билетов")
                },
            )
        }
    }
}

@Composable
private fun ColumnScope.SessionContent(
    state: SessionState,
    onAction: (SessionAction) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .weight(1f)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = state.sessionUi?.session?.startTime ?: "",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = state.sessionUi?.hall?.name ?: "",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "Конец - ${state.sessionUi?.session?.endTime}",
            style = MaterialTheme.typography.bodyLarge,
        )

        Hall(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            state = state,
            onAction = onAction,
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SeatInfo(title = "Выбранно", color = SeatColor.freeSeat)
                SeatInfo(
                    title = "${state.sessionUi?.session?.listSelectedSeat?.minOfOrNull { it.price } ?: 0} Р",
                    color = SeatColor.selectedSeat,
                )
                SeatInfo(title = "Занято", color = SeatColor.busySeat)
            }
        }
    }
}

@Composable
fun FinallyPrice(
    modifier: Modifier = Modifier,
    state: SessionState,
    onAction: (SessionAction) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(top = 8.dp).safeDrawingPadding().padding(horizontal = 8.dp),

    ) {
        Row {
            Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null)
            Text(text = "${state.numberOfSelected} выбранных мест на ${state.summaryPrice}Р")
        }
        Button(
            onClick = {
                onAction(SessionAction.ToPayment)
            },
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Text(text = "Далее")
        }
    }
}

@Composable
fun SeatInfo(modifier: Modifier = Modifier, title: String, color: Color) {
    Row(
        modifier = modifier.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    color = color,
                ),
        )
        Spacer(Modifier.width(4.dp))
        Text(text = title, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun Hall(
    modifier: Modifier = Modifier,
    state: SessionState,
    onAction: (SessionAction) -> Unit,
) {
    val selectedSeats = state.selectedSeats

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CinemaScreen()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp),
            ) {
                val seatsByRow = remember(state.sessionUi?.session?.listSelectedSeat) {
                    (state.sessionUi?.session?.listSelectedSeat ?: emptyList())
                        .groupBy { it.rowNumber }
                }
                seatsByRow.forEach { (rowNumber, seatsInRow) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = rowNumber.toString(),
                            modifier = Modifier.padding(end = 4.dp),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            seatsInRow.forEach {
                                val isSelected = it in state.selectedSeats
                                Box(
                                    modifier = Modifier
                                        .size(27.dp)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(percent = 25))
                                        .background(
                                            color = if (it.isReserved) {
                                                SeatColor.busySeat
                                            } else if (isSelected) {
                                                SeatColor.selectedSeat
                                            } else {
                                                SeatColor.freeSeat
                                            },
                                        )
                                        .clickable(!it.isReserved) {
                                            val newSet = if (isSelected) {
                                                selectedSeats - it
                                            } else {
                                                selectedSeats + it
                                            }
                                            onAction(SessionAction.SelectedSeat(newSet))
                                        },
                                ) {
                                    if (isSelected) {
                                        Text(
                                            text = (it.seatNumber).toString(),
                                            Modifier.align(Alignment.Center),
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = rowNumber.toString(),
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

// @OptIn(ExperimentalMaterial3Api::class)
// @Composable
// fun KinoBar() {
//    var selectedTab by remember {
//        mutableIntStateOf(0)
//    }
//
//    val pagerState = rememberPagerState {
//        tabItem.size
//    }
//
//    val sheetState = rememberModalBottomSheetState()
//
//    LaunchedEffect(true){
//        sheetState.show()
//    }
//
//    LaunchedEffect(selectedTab) {
//        pagerState.animateScrollToPage(selectedTab)
//    }
//
//    LaunchedEffect(pagerState.currentPage) {
//        selectedTab = pagerState.currentPage
//    }
//
//    ModalBottomSheet(
//        sheetState = sheetState,
//        onDismissRequest = {},
//    ) {
//        Column {
//            SecondaryTabRow(
//                containerColor = Color.Transparent,
//                selectedTabIndex = selectedTab
//            ) {
//                tabItem.forEachIndexed { index, item ->
//                    Tab(
//                        selected = selectedTab == index,
//                        onClick = { selectedTab = index },
//                        text = { Text(item.title) },
//                        icon = { Icon(imageVector = item.icon, contentDescription = null) }
//                    )
//                }
//            }
//            HorizontalPager(
//                modifier = Modifier.height(350.dp),
//                state = pagerState,
//            ) { index ->
//                LazyVerticalGrid(
//                    columns = GridCells.Fixed(2),
//                ) {
//                    items(4) {
//
//                    }
//                }
//            }
//            Row {
//                OutlinedButton(modifier = Modifier.weight(1f), onClick = {}) {
//                    Text("Отмена")
//                }
//                Button(modifier = Modifier.weight(1f), onClick = {}) {
//                    Text("Продолжить")
//                }
//            }
//        }
//    }
// }
