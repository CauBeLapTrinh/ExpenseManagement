package com.example.ui.components.charts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.util.CurrencyUtils
import com.example.ui.viewmodel.CategoryStat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveDonutChart(
    categoryStats: List<CategoryStat>,
    totalAmount: Double,
    selectedCategory: CategoryStat?,
    onCategorySelected: (CategoryStat?) -> Unit,
    modifier: Modifier = Modifier,
    isIncomeChart: Boolean = false
) {
    if (categoryStats.isEmpty() || totalAmount <= 0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Chưa có dữ liệu ${if (isIncomeChart) "thu nhập" else "chi tiêu"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Thêm giao dịch để xem biểu đồ phân tích",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
        return
    }

    // Animation progress
    val animationProgress = remember(categoryStats) { Animatable(0f) }
    LaunchedEffect(categoryStats) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_donut_chart"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(220.dp)
                    .pointerInput(categoryStats) {
                        detectTapGestures { offset ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val dx = offset.x - center.x
                            val dy = offset.y - center.y
                            val distance = sqrt((dx * dx + dy * dy).toDouble())

                            val outerRadius = size.width / 2f
                            val innerRadius = outerRadius - 38.dp.toPx()

                            if (distance in innerRadius..outerRadius) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                if (angle < 0) angle += 360f
                                // Align with -90deg start
                                val normalizedAngle = (angle + 90f) % 360f

                                var currentAngle = 0f
                                var clickedStat: CategoryStat? = null
                                for (stat in categoryStats) {
                                    val sweep = (stat.totalAmount / totalAmount * 360f).toFloat()
                                    if (normalizedAngle >= currentAngle && normalizedAngle < currentAngle + sweep) {
                                        clickedStat = stat
                                        break
                                    }
                                    currentAngle += sweep
                                }
                                onCategorySelected(clickedStat)
                            } else {
                                onCategorySelected(null)
                            }
                        }
                    }
            ) {
                val strokeWidth = 32.dp.toPx()
                val activeStrokeWidth = 40.dp.toPx()
                val radius = (size.minDimension - activeStrokeWidth) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                // Background track
                drawCircle(
                    color = Color.LightGray.copy(alpha = 0.15f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                val progress = animationProgress.value

                categoryStats.forEach { stat ->
                    val rawSweep = (stat.totalAmount / totalAmount * 360f).toFloat()
                    val sweepAngle = (rawSweep * progress).coerceAtLeast(0.5f)
                    val isSelected = selectedCategory?.categoryId == stat.categoryId
                    val currentStroke = if (isSelected) activeStrokeWidth else strokeWidth
                    val color = if (selectedCategory != null && !isSelected) {
                        stat.composeColor.copy(alpha = 0.35f)
                    } else {
                        stat.composeColor
                    }

                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle - 2f, // small gap
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = currentStroke, cap = StrokeCap.Round)
                    )

                    startAngle += rawSweep
                }
            }

            // Center summary text inside Donut
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .clickable { onCategorySelected(null) }
            ) {
                if (selectedCategory != null) {
                    Text(
                        text = selectedCategory.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = selectedCategory.composeColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = CurrencyUtils.formatVnd(selectedCategory.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = String.format("%.1f%% • %d giao dịch", selectedCategory.percentage, selectedCategory.count),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = if (isIncomeChart) "Tổng Thu Nhập" else "Tổng Chi Tiêu",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyUtils.formatVnd(totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${categoryStats.size} danh mục",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Category Legend Chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categoryStats.forEach { stat ->
                val isSelected = selectedCategory?.categoryId == stat.categoryId
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) stat.composeColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, stat.composeColor) else null,
                    modifier = Modifier.clickable { onCategorySelected(stat) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(stat.composeColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stat.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${String.format("%.0f", stat.percentage)}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = stat.composeColor
                        )
                    }
                }
            }
        }
    }
}
