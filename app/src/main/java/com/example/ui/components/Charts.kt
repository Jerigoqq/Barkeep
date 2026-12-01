package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AlcoholCategory
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import java.util.Locale

data class BarChartPoint(
    val label: String,
    val valueMl: Int
)

data class CategorySlice(
    val category: AlcoholCategory,
    val totalMl: Int
)

@Composable
fun ConsumptionBarChart(
    points: List<BarChartPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = (points.maxOfOrNull { it.valueMl } ?: 0).coerceAtLeast(100)
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bar_chart_anim"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(top = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val y = h - (h / gridSteps) * i
                drawLine(
                    color = GlassBorder,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.isNotEmpty()) {
                val slotWidth = w / points.size
                val barWidth = (slotWidth * 0.52f).coerceAtMost(28.dp.toPx())

                points.forEachIndexed { index, pt ->
                    val ratio = (pt.valueMl.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * animProgress
                    val barHeight = (h * ratio).coerceAtLeast(if (pt.valueMl > 0) 6.dp.toPx() else 2.dp.toPx())
                    val left = slotWidth * index + (slotWidth - barWidth) / 2f
                    val top = h - barHeight

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (pt.valueMl > 0) {
                                listOf(ChampagneGold, AmberGlow.copy(alpha = 0.78f))
                            } else {
                                listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                            },
                            startY = top,
                            endY = h
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                    if (pt.valueMl > 0) {
                        Text(
                            text = "${pt.valueMl}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    slices: List<CategorySlice>,
    totalLitres: Double,
    modifier: Modifier = Modifier
) {
    val totalMl = slices.sumOf { it.totalMl }.coerceAtLeast(1)
    val animRatio by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "donut_anim"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(132.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(132.dp)) {
                val strokeWidth = 18.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                if (slices.isEmpty() || slices.sumOf { it.totalMl } == 0) {
                    drawArc(
                        color = GlassBorder,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    var startAngle = -90f
                    slices.forEach { slice ->
                        val sweep = (slice.totalMl.toFloat() / totalMl.toFloat()) * 360f * animRatio
                        if (sweep > 1f) {
                            drawArc(
                                color = slice.category.accentColor,
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2.5f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format(Locale.US, "%.1f L", totalLitres),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = IvoryText
                )
                Text(
                    text = "In Stock",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (slices.isEmpty()) {
                Text(
                    text = "No stock added yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )
            } else {
                slices.take(6).forEach { slice ->
                    val pct = ((slice.totalMl.toFloat() / totalMl.toFloat()) * 100f).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(slice.category.accentColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = slice.category.shortName,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.2fL", slice.totalMl / 1000.0)} ($pct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver
                        )
                    }
                }
            }
        }
    }
}
