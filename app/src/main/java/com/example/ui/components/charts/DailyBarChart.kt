package com.example.ui.components.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.util.CurrencyUtils
import com.example.ui.viewmodel.DailyStat

@Composable
fun DailyBarChart(
    dailyStats: List<DailyStat>,
    dailyAverage: Double,
    selectedDay: DailyStat?,
    onDaySelected: (DailyStat?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (dailyStats.isEmpty()) {
        return
    }

    val maxAmount = remember(dailyStats) {
        val max = dailyStats.maxOfOrNull { it.totalExpense } ?: 0.0
        if (max > 0) max * 1.2 else 1000000.0
    }

    val animationProgress = remember(dailyStats) { Animatable(0f) }
    LaunchedEffect(dailyStats) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
    }

    val scrollState = rememberScrollState()

    // Auto scroll to today or peak day on first load
    LaunchedEffect(Unit) {
        val todayIndex = dailyStats.indexOfFirst { it.isToday }
        if (todayIndex > 5) {
            scrollState.scrollTo((todayIndex * 34).coerceAtMost(scrollState.maxValue))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_bar_chart")
    ) {
        // Top row info: Selected day tooltip or month average
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedDay != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ngày ${selectedDay.dayOfMonth} (${selectedDay.dayOfWeek}): ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = CurrencyUtils.formatVnd(selectedDay.totalExpense),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedDay.totalExpense > 0) ExpenseRed else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Trung bình: ${CurrencyUtils.formatVndCompact(dailyAverage)}/ngày",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Chạm cột để xem chi tiết",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }

        // Horizontal scrollable chart canvas
        val itemWidth = 32.dp
        val chartHeight = 160.dp
        val totalWidth = itemWidth * dailyStats.size + 32.dp

        val primaryColor = MaterialTheme.colorScheme.primary
        val peakColor = ExpenseRed
        val todayBorderColor = MaterialTheme.colorScheme.secondary
        val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
        val onSurfaceColor = MaterialTheme.colorScheme.onSurface
        val avgLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
        ) {
            Canvas(
                modifier = Modifier
                    .width(totalWidth)
                    .height(chartHeight)
                    .pointerInput(dailyStats) {
                        detectTapGestures { offset ->
                            val clickedIndex = ((offset.x - 16.dp.toPx()) / itemWidth.toPx()).toInt()
                            if (clickedIndex in dailyStats.indices) {
                                onDaySelected(dailyStats[clickedIndex])
                            } else {
                                onDaySelected(null)
                            }
                        }
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val bottomPadding = 30.dp.toPx()
                val graphHeight = canvasHeight - bottomPadding

                // Draw average line
                if (dailyAverage > 0 && maxAmount > 0) {
                    val avgY = graphHeight - (dailyAverage / maxAmount * graphHeight).toFloat()
                    drawLine(
                        color = avgLineColor,
                        start = Offset(0f, avgY),
                        end = Offset(canvasWidth, avgY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                // Draw bars for each day
                val barWidth = 18.dp.toPx()
                val progress = animationProgress.value

                dailyStats.forEachIndexed { index, stat ->
                    val x = 16.dp.toPx() + (index * itemWidth.toPx()) + (itemWidth.toPx() - barWidth) / 2f
                    val barHeight = if (maxAmount > 0) {
                        ((stat.totalExpense / maxAmount * graphHeight) * progress).toFloat()
                    } else 0f

                    val isSelected = selectedDay?.dayOfMonth == stat.dayOfMonth
                    val barY = graphHeight - barHeight

                    // Background bar slot
                    drawRoundRect(
                        color = surfaceVariantColor.copy(alpha = 0.4f),
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, graphHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Active spending bar
                    if (barHeight > 0) {
                        val barColor = when {
                            stat.isPeakDay -> peakColor
                            isSelected -> primaryColor
                            else -> primaryColor.copy(alpha = 0.75f)
                        }

                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, barY),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }

                    // Draw today indicator ring or dot
                    if (stat.isToday) {
                        drawCircle(
                            color = todayBorderColor,
                            radius = 3.dp.toPx(),
                            center = Offset(x + barWidth / 2f, graphHeight + 6.dp.toPx())
                        )
                    }
                }
            }

            // Labels row overlay for day numbers & day of week
            Row(
                modifier = Modifier
                    .width(totalWidth)
                    .height(chartHeight)
                    .padding(start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                dailyStats.forEach { stat ->
                    val isSelected = selectedDay?.dayOfMonth == stat.dayOfMonth
                    Column(
                        modifier = Modifier
                            .width(itemWidth)
                            .height(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${stat.dayOfMonth}",
                            fontSize = 10.sp,
                            fontWeight = if (stat.isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                stat.isToday -> MaterialTheme.colorScheme.primary
                                isSelected -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}
