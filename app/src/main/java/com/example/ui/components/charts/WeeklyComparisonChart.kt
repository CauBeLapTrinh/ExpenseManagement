package com.example.ui.components.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.util.CurrencyUtils
import com.example.ui.viewmodel.WeeklyStat

@Composable
fun WeeklyComparisonChart(
    weeklyStats: List<WeeklyStat>,
    modifier: Modifier = Modifier
) {
    if (weeklyStats.isEmpty()) return

    val maxAmount = remember(weeklyStats) {
        val max = weeklyStats.maxOfOrNull { maxOf(it.totalExpense, it.totalIncome) } ?: 0.0
        if (max > 0) max * 1.15 else 1000000.0
    }

    val animationProgress = remember(weeklyStats) { Animatable(0f) }
    LaunchedEffect(weeklyStats) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_comparison_chart")
    ) {
        // Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(IncomeGreen)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Thu nhập",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ExpenseRed)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Chi tiêu",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Grouped bar chart canvas
        val incomeColor = IncomeGreen
        val expenseColor = ExpenseRed
        val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val groupCount = weeklyStats.size
                val groupWidth = canvasWidth / groupCount
                val singleBarWidth = (groupWidth * 0.32f).coerceAtMost(22.dp.toPx())
                val barSpacing = 4.dp.toPx()
                val progress = animationProgress.value

                weeklyStats.forEachIndexed { index, stat ->
                    val groupCenterX = groupWidth * index + groupWidth / 2f
                    val incomeX = groupCenterX - singleBarWidth - barSpacing / 2f
                    val expenseX = groupCenterX + barSpacing / 2f

                    val incomeHeight = if (maxAmount > 0) {
                        ((stat.totalIncome / maxAmount * canvasHeight) * progress).toFloat()
                    } else 0f
                    val expenseHeight = if (maxAmount > 0) {
                        ((stat.totalExpense / maxAmount * canvasHeight) * progress).toFloat()
                    } else 0f

                    // Slot backgrounds
                    drawRoundRect(
                        color = surfaceVariant.copy(alpha = 0.3f),
                        topLeft = Offset(incomeX, 0f),
                        size = Size(singleBarWidth, canvasHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = surfaceVariant.copy(alpha = 0.3f),
                        topLeft = Offset(expenseX, 0f),
                        size = Size(singleBarWidth, canvasHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Income bar
                    if (incomeHeight > 0) {
                        drawRoundRect(
                            color = incomeColor,
                            topLeft = Offset(incomeX, canvasHeight - incomeHeight),
                            size = Size(singleBarWidth, incomeHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }

                    // Expense bar
                    if (expenseHeight > 0) {
                        drawRoundRect(
                            color = expenseColor,
                            topLeft = Offset(expenseX, canvasHeight - expenseHeight),
                            size = Size(singleBarWidth, expenseHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }

            // Labels row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(28.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                weeklyStats.forEach { stat ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stat.weekLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
