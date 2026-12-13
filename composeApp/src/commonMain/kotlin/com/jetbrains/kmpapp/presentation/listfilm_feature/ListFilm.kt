@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.jetbrains.kmpapp.presentation.listfilm_feature

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.jetbrains.kmpapp.domain.filterScheduleByCinemaId
import com.jetbrains.kmpapp.domain.model.CinemaSchedule
import com.jetbrains.kmpapp.domain.model.HallSchedule
import com.jetbrains.kmpapp.domain.model.Movie
import com.jetbrains.kmpapp.domain.model.Schedule
import com.jetbrains.kmpapp.presentation.ui.components.Calendar
import com.jetbrains.kmpapp.presentation.ui.components.SegmentedControl
import com.jetbrains.kmpapp.presentation.ui.model.SessionUi
import com.jetbrains.kmpapp.presentation.ui.util.BackHandler
import com.jetbrains.kmpapp.presentation.ui.util.shimmerEffect
import com.jetbrains.kmpapp.presentation.ui.util.toggleList
import kotlin.math.absoluteValue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SharedTransitionScope.ListFilmRoot(
    viewModel: ListFilmViewModel = koinViewModel(),
    animatedVisibilityScope: AnimatedVisibilityScope?,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ListFilmScreen(
        state = state,
        animatedVisibilityScope = animatedVisibilityScope,
        onAction = viewModel::onAction,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SharedTransitionScope.ListFilmScreen(
    state: ListFilmState,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onAction: (ListFilmAction) -> Unit,
) {
    val pagerState = rememberPagerState {
        state.listSchedule.size
    }

    var previousTab by remember { mutableStateOf<TabType?>(null) }

    LaunchedEffect(state.selectedButton) {
        if (previousTab != null && previousTab != state.selectedButton) {
            pagerState.animateScrollToPage(0)
            onAction(ListFilmAction.CloseAllBottomShield)
        }
        previousTab = state.selectedButton
    }

    BackHandler(state.isMenuOpen && state.showCityPicker) {
        onAction(ListFilmAction.UpdateCityPicker)
    }

    BackHandler(state.isMenuOpen && state.showCinemaPicker) {
        onAction(ListFilmAction.UpdateCinemaPicker)
    }

    BackHandler(
        !(state.isMenuOpen && (state.showCityPicker || state.showCinemaPicker)) &&
            (state.isCalendarOpen || state.isMenuOpen),
    ) {
        onAction(ListFilmAction.CloseAllBottomShield)
    }

    when {
        state.isLoading -> {
            PreLoader()
        }

        else -> {
            MainMenu(
                state = state,
                onAction = onAction,
                animatedVisibilityScope = animatedVisibilityScope,
                pagerState = pagerState,
            )
        }
    }
}

@Composable
private fun PreLoader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
    ) {
        Column(Modifier.width(350.dp)) {
            Box(
                Modifier
                    .aspectRatio(0.7f / 1f)
                    .clip(
                        RoundedCornerShape(12.dp),
                    )
                    .width(350.dp)
                    .shimmerEffect(),
            )
            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Spacer(
                        Modifier
                            .height(25.dp)
                            .fillMaxWidth(0.6f)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmerEffect(),
                    )

                    Spacer(Modifier.height(8.dp))

                    Spacer(
                        Modifier
                            .height(20.dp)
                            .fillMaxWidth(0.4f)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmerEffect(),
                    )
                }
                Spacer(Modifier.size(20.dp).clip(CircleShape).shimmerEffect())
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(
                Modifier.height(36.dp).fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .shimmerEffect(),
            )
        }
    }
}

@Composable
fun rememberSidePadding(): Dp {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current

    return with(density) {
        val screenWidthPx = windowInfo.containerSize.width
        val screenWidthDp = screenWidthPx / density.density
        (screenWidthDp * 0.09f).dp
    }
}

@OptIn(ExperimentalTime::class)
@Composable
fun SharedTransitionScope.MainMenu(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    state: ListFilmState,
    onAction: (ListFilmAction) -> Unit,
) {
    Column(modifier = modifier) {
        Box {
            HorizontalPager(
                state = pagerState,
                pageSpacing = 16.dp,
                contentPadding = PaddingValues(horizontal = rememberSidePadding(), vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(1f),
            ) { page ->

                val transition = updateTransition(
                    targetState = state.isMenuOpen || state.isCalendarOpen,
                )

                val animatedBlurRadius by transition.animateDp(
                    transitionSpec = {
                        tween(durationMillis = 350, easing = LinearEasing)
                    },
                ) { enabled ->
                    if (enabled) 4.dp else 0.dp
                }

                Column(
                    Modifier
                        .graphicsLayer {
                            val pageOffset = (
                                (pagerState.currentPage - page) + pagerState
                                    .currentPageOffsetFraction
                                ).absoluteValue
                            alpha = lerp(
                                start = 0.25f,
                                stop = 1f,
                                fraction = 1f - pageOffset.coerceIn(0f, 1f),
                            )
                        }
                        .fillMaxHeight()
                        .then(
                            if (state.isMenuOpen || state.isCalendarOpen) {
                                Modifier
                                    .clickable {
                                        onAction(ListFilmAction.CloseAllBottomShield)
                                    }
                                    .blur(radius = animatedBlurRadius)
                            } else {
                                Modifier
                            },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val scrollState = rememberLazyListState()
                    LaunchedEffect(pagerState.currentPage, state.listSchedule) {
                        scrollState.animateScrollToItem(0)
                    }

                    FilmItem(
                        schedule = state.listSchedule[page],
                        state = state,
                        animatedVisibilityScope = animatedVisibilityScope,
                        scrollState = scrollState,
                        onAction = onAction,
                    )
                }
            }

            if (state.isCalendarOpen || state.isMenuOpen) {
                BlurredBackground {
                    onAction(ListFilmAction.CloseAllBottomShield)
                }
            }

            ElevatedCard(
                modifier = Modifier
                    .align(alignment = Alignment.BottomCenter).zIndex(3f)
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors()
                    .copy(containerColor = CardDefaults.cardColors().containerColor.copy(alpha = 0.95f)),

            ) {
                var selectedDate by rememberSaveable {
                    mutableIntStateOf(
                        Clock.System.todayIn(TimeZone.currentSystemDefault())
                            .dayOfYear,
                    )
                }
                AnimatedVisibility(state.isCalendarOpen) {
                    Calendar(calendars = state.listCalendarDate, selectedDate = selectedDate) {
                        selectedDate = it.dayOfYear
                        onAction(ListFilmAction.ChangeDataClick(it))
                    }
                }
                AnimatedVisibility(state.isMenuOpen) {
                    BottomMenu(state = state, onAction = onAction)
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                ) {
                    SegmentedControl(
                        options = toggleList,
                        selected = state.selectedButton.index,
                        onSelected = {
                            onAction(
                                ListFilmAction.ToggleButtonClick(
                                    TabType.Companion.fromIndex(
                                        it,
                                    ),
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = {
                        onAction(ListFilmAction.OpenMenu)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlurredBackground(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .zIndex(2f)
            .background(Color.DarkGray.copy(alpha = 0.1f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onClick()
            },

    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomMenu(
    modifier: Modifier = Modifier,
    state: ListFilmState,
    onAction: (ListFilmAction) -> Unit,
) {
    val selectedCinemaName = state.listCinema
        .firstOrNull { it.id == state.selectedCinemaId }
        ?.name

    AnimatedContent(
        targetState = state.showCityPicker to state.showCinemaPicker,
    ) { (showCityPicker, showCinemaPicker) ->
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            when {
                showCityPicker -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                IconButton(onClick = { onAction(ListFilmAction.UpdateCityPicker) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                    )
                                }
                            }

                            Text(
                                text = "Выберете город",
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier,
                            )
                            Spacer(Modifier.weight(1f))
                        }

                        state.listCities.forEach {
                            BottomMenuItem(text = it.name, enabled = true) {
                                onAction(ListFilmAction.ChangeCity(it))
                            }
                        }
                    }
                }

                showCinemaPicker -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                IconButton(onClick = { onAction(ListFilmAction.UpdateCinemaPicker) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = null,
                                    )
                                }
                            }

                            Text(
                                text = "Выберете кинотеатр",
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier,
                            )
                            Spacer(Modifier.weight(1f))
                        }

                        state.listCinema.forEach {
                            BottomMenuItem(text = it.name, enabled = true) {
                                onAction(ListFilmAction.ChangeCinema(it))
                            }
                        }
                    }
                }

                else -> {
                    if (state.isUserLogin) {
                        Row(
                            Modifier
                                .padding(horizontal = 8.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Профиль",
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                                Text(
                                    text = "ivsers5@gmail.com",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                            IconButton(onClick = {
                                onAction(ListFilmAction.LogOut)
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    } else {
                        Button(
                            onClick = {
                                onAction(ListFilmAction.NavigateToRegistration)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = "Войти", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    BottomMenuItem(text = "Заказы", enabled = state.isUserLogin) {
                        onAction(ListFilmAction.NavigateToOrders)
                    }
                    BottomMenuItem(text = "Город", enabled = true, extendedText = state.city) {
                        onAction(ListFilmAction.UpdateCityPicker)
                    }
                    BottomMenuItem(text = "Кинотеатр", enabled = true, extendedText = selectedCinemaName) {
                        onAction(ListFilmAction.UpdateCinemaPicker)
                    }
                    BottomMenuItem(text = "О кинотеатре", enabled = true) {
                        onAction(ListFilmAction.NavigateToAboutCinema)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomMenuItem(
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean,
    extendedText: String? = null,
    onClick: () -> Unit,
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { onClick() }
                .padding(8.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                color = if (enabled) Color.Unspecified else Color.Gray,
            )
            Row {
                extendedText?.let {
                    Text(it)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (enabled) LocalContentColor.current else Color.Gray,
                )
            }
        }
        HorizontalDivider()
    }
}

@Composable
fun SharedTransitionScope.FilmItem(
    modifier: Modifier = Modifier,
    schedule: Schedule,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    state: ListFilmState,
    onAction: (ListFilmAction) -> Unit,
    scrollState: LazyListState = rememberLazyListState(),
) {
    val cinemaSchedules = remember(schedule, state.selectedCinemaId) {
        filterScheduleByCinemaId(schedule, state.selectedCinemaId)
    }

    LazyColumn(
        modifier = modifier
            .width(350.dp)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        state = scrollState,
        contentPadding = WindowInsets.safeDrawing.asPaddingValues(),
    ) {
        item {
            Box {
                val painter = rememberAsyncImagePainter(schedule.movie.image)
                val painterState by painter.state.collectAsState()

                when (painterState) {
//                AsyncImagePainter.State.Empty ->
//                is AsyncImagePainter.State.Error ->
//                is AsyncImagePainter.State.Loading ->

                    is AsyncImagePainter.State.Success -> {
                        val image = painter
                        Box(
                            modifier = Modifier
                                .then(
                                    animatedVisibilityScope?.let {
                                        Modifier.sharedBounds(
                                            sharedContentState = rememberSharedContentState(
                                                key = "image/${schedule.movie.image}",
                                            ),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                            clipInOverlayDuringTransition = OverlayClip(
                                                RoundedCornerShape(8.dp),
                                            ),
                                        )
                                    } ?: Modifier,
                                ),

                        ) {
                            Image(
                                painter = image,
                                contentDescription = null,
                                modifier = Modifier
                                    .width(350.dp)
                                    .clip(
                                        RoundedCornerShape(8.dp),
                                    )
                                    .clickable {
                                        onAction(
                                            ListFilmAction.MovieClick(
                                                schedule.movie,
                                            ),
                                        )
                                    },

                                contentScale = ContentScale.FillWidth,
                            )
                            Box(modifier = Modifier.padding(8.dp)) {
                                ElevatedCard(
                                    colors = CardDefaults.cardColors()
                                        .copy(containerColor = Color.DarkGray.copy(alpha = 0.7f)),
                                ) {
                                    Text(
                                        text = schedule.movie.age,
                                        modifier = Modifier.padding(8.dp),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Box(
                            Modifier
                                .width(350.dp)
                                .aspectRatio(0.7f / 1f)
                                .clip(
                                    RoundedCornerShape(12.dp),
                                )
                                .shimmerEffect(),
                        )
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))

            if (cinemaSchedules.isEmpty()) {
                Text(
                    text = "Нет сеансов в выбранном кинотеатре",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                )
            } else {
                cinemaSchedules.forEachIndexed { index, schedules ->
                    CinemaDropDownMenu(
                        isOpen = cinemaSchedules.size == 1,
                        cinemaSchedule = schedules,
                        movie = schedule.movie,
                        onAction = onAction,
                    )
                    if (cinemaSchedules.size - 1 != index) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun CinemaDropDownMenu(
    modifier: Modifier = Modifier,
    cinemaSchedule: CinemaSchedule,
    isOpen: Boolean = false,
    movie: Movie,
    onAction: (ListFilmAction) -> Unit,
) {
    var isOpen by remember {
        mutableStateOf(isOpen)
    }

    val animateRotation by animateFloatAsState(
        targetValue = if (isOpen) 180f else 0f,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable {
                    isOpen = !isOpen
                },

        ) {
            Column {
                val sessionCount = cinemaSchedule.listHallSchedule.sumOf { it.sessions.size }

                Text(
                    text = cinemaSchedule.cinema.name,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "$sessionCount сеанса",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.graphicsLayer {
                    rotationZ = animateRotation
                },
            )
        }

        AnimatedVisibility(isOpen) {
            HallScheduleList(
                listHallSchedule = cinemaSchedule.listHallSchedule,
                onAction = onAction,
                movie = movie,
            )
        }
    }
}

@Composable
fun HallScheduleList(
    listHallSchedule: List<HallSchedule>,
    onAction: (ListFilmAction) -> Unit,
    movie: Movie,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        listHallSchedule.forEach { hallSchedule ->
            Text(text = hallSchedule.hall.name, style = MaterialTheme.typography.titleLarge)
            FlowRow(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                maxItemsInEachRow = 3,
            ) {
                hallSchedule.sessions.forEach {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CardDefaults.shape)
                            .clickable {
                                onAction(
                                    ListFilmAction.SessionClick(
                                        SessionUi(
                                            session = it,
                                            hall = hallSchedule.hall,
                                            movie = movie,
                                        ),
                                    ),
                                )
                            },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = it.startTime,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 20.sp,
                            )
                            Text(
                                text = "От ${it.listSelectedSeat.minOf { it.price }} руб",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
