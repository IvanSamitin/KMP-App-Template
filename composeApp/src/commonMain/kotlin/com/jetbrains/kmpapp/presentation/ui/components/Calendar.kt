package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jetbrains.kmpapp.domain.model.CalendarDate
import com.jetbrains.kmpapp.domain.model.fullDate
import com.jetbrains.kmpapp.presentation.ui.util.ui_text.asUiText
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.todayIn

@OptIn(ExperimentalTime::class)
@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    calendars: List<CalendarDate>,
    selectedDate: Int,
    onClick: (LocalDate) -> Unit,
) {
    Column(modifier = modifier) {
        val zonedDateTime = Clock.System.todayIn(TimeZone.currentSystemDefault()).month.number

        val distinctMonths by remember {
            mutableStateOf(calendars.map { it.month }.distinct().sorted())
        }

        var index by remember { mutableIntStateOf(zonedDateTime) }
        val pagerState = rememberPagerState {
            distinctMonths.size
        }

        LaunchedEffect(pagerState.currentPage) {
            index = distinctMonths[pagerState.currentPage]
        }

        val scope = rememberCoroutineScope()

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(onClick = {
                scope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
            }) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }

            Text(text = Month(index).asUiText().asString())

            IconButton(onClick = {
                scope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                )
            }
        }

        WeekDaysHeader()

        HorizontalPager(
            state = pagerState,
        ) { page ->
            val month = distinctMonths[page]
            val calendarByMonth = calendars.filter { it.month == month }
            CalendarGrid(
                calendar = calendarByMonth,
                selectedDate = selectedDate,
                onClick = onClick,
            )
        }

        HorizontalDivider(Modifier.padding(bottom = 8.dp, start = 8.dp, end = 8.dp))
    }
}

@Composable
fun WeekDaysHeader() {
    val weekDays = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth(),
    ) {
        weekDays.forEach { day ->
            Text(
                text = day,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun CalendarGrid(
    calendar: List<CalendarDate>,
    selectedDate: Int,
    onClick: (LocalDate) -> Unit,
) {
    Column {
        val weeks = getCalendarWeeks(calendar)

        weeks.forEach { week ->
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Для каждой недели - 7 дней
                for (dayOfWeek in 1..7) {
                    val calendarDate = week.find { it.dayOfWeek == dayOfWeek }

                    CalendarDay(
                        date = calendarDate,
                        modifier = Modifier.weight(1f),
                        selectedDate = selectedDate,
                        onClick = onClick,
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarDay(
    date: CalendarDate?,
    modifier: Modifier = Modifier,
    selectedDate: Int,
    onClick: (LocalDate) -> Unit,
) {
    Box(
        modifier = modifier.padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (date != null) {
            DateButton(
                text = date.date.toString(),
                date = date.fullDate(),
                isEnabled = date.isSelected,
                isSelected = selectedDate == date.fullDate().dayOfYear,
                onClick = onClick,
            )
        } else {
            Text(text = "", textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DateButton(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    text: String,
    isEnabled: Boolean,
    date: LocalDate,
    onClick: (LocalDate) -> Unit,
) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.onSecondary
                } else if (isEnabled) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                } else {
                    Color.Transparent
                },
            )
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape,
            )
            .then(
                if (isEnabled) {
                    Modifier.clickable(onClick = { onClick(date) })
                } else {
                    Modifier
                },
            ),

    ) {
        Text(
            text = text,
            textAlign = TextAlign.Center,
            color = if (isEnabled) Color.Unspecified else LocalContentColor.current.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

fun getCalendarWeeks(calendar: List<CalendarDate>): List<List<CalendarDate>> {
    val allDates = calendar
    val weeks = mutableListOf<MutableList<CalendarDate>>()
    val currentWeek = mutableListOf<CalendarDate>()

    // Найдем первый день месяца
    val firstDate = allDates.minByOrNull { it.date } ?: return emptyList()
    val firstDayOfWeek = firstDate.dayOfWeek

    // Группируем даты по неделям
    var currentDayOfWeek = firstDayOfWeek

    allDates.sortedBy { it.date }.forEach { date ->
        // Заполняем пропущенные дни недели
        while (currentDayOfWeek < date.dayOfWeek) {
            // Можно добавить null или пустой объект
            currentDayOfWeek++
        }

        currentWeek.add(date)
        currentDayOfWeek = date.dayOfWeek

        if (currentDayOfWeek == 7) { // воскресенье
            weeks.add(currentWeek.toMutableList())
            currentWeek.clear()
            currentDayOfWeek = 1 // понедельник
        }
    }

    // Добавляем последнюю неполную неделю
    if (currentWeek.isNotEmpty()) {
        weeks.add(currentWeek)
    }

    return weeks
}
