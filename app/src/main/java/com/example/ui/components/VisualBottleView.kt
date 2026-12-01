package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AlcoholCategory
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import kotlin.math.sin

@Composable
fun VisualBottleView(
    fillFraction: Float,
    category: AlcoholCategory,
    modifier: Modifier = Modifier,
    width: Dp = 112.dp,
    height: Dp = 220.dp,
    isScanning: Boolean = false,
    showGraduations: Boolean = true
) {
    val clampedFill = fillFraction.coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = clampedFill,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bottle_fill"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "bottle_fx")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    Box(modifier = modifier.width(width).height(height)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val neckWidth = w * 0.24f
            val neckLeft = (w - neckWidth) / 2f
            val neckRight = neckLeft + neckWidth
            val bodyLeft = w * 0.14f
            val bodyRight = w * 0.86f
            val capTop = h * 0.04f
            val collarY = h * 0.12f
            val shoulderStartY = h * 0.26f
            val shoulderEndY = h * 0.37f
            val bodyBottom = h * 0.94f
            val innerBaseBottom = h * 0.90f

            val bottlePath = Path().apply {
                moveTo(neckLeft, collarY)
                lineTo(neckLeft, shoulderStartY)
                cubicTo(
                    neckLeft, shoulderStartY + (shoulderEndY - shoulderStartY) * 0.45f,
                    bodyLeft, shoulderStartY + (shoulderEndY - shoulderStartY) * 0.35f,
                    bodyLeft, shoulderEndY
                )
                lineTo(bodyLeft, bodyBottom - w * 0.08f)
                quadraticTo(bodyLeft, bodyBottom, bodyLeft + w * 0.08f, bodyBottom)
                lineTo(bodyRight - w * 0.08f, bodyBottom)
                quadraticTo(bodyRight, bodyBottom, bodyRight, bodyBottom - w * 0.08f)
                lineTo(bodyRight, shoulderEndY)
                cubicTo(
                    bodyRight, shoulderStartY + (shoulderEndY - shoulderStartY) * 0.35f,
                    neckRight, shoulderStartY + (shoulderEndY - shoulderStartY) * 0.45f,
                    neckRight, shoulderStartY
                )
                lineTo(neckRight, collarY)
                close()
            }

            // Glass interior subtle backdrop
            drawPath(
                path = bottlePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.07f),
                        Color.White.copy(alpha = 0.03f)
                    )
                )
            )

            // Liquid clipped inside bottle body
            val fillableTop = shoulderEndY - (h * 0.03f)
            val fillableHeight = innerBaseBottom - fillableTop
            val liquidSurfaceY = innerBaseBottom - (fillableHeight * animatedFill)

            if (animatedFill > 0.01f) {
                clipPath(bottlePath) {
                    val liquidPath = Path().apply {
                        moveTo(0f, bodyBottom + 10f)
                        lineTo(0f, liquidSurfaceY)
                        val amplitude = if (animatedFill in 0.05f..0.95f) h * 0.012f else 0f
                        val steps = 24
                        for (i in 0..steps) {
                            val x = (w / steps) * i
                            val y = liquidSurfaceY + sin(wavePhase + i * 0.35f) * amplitude
                            lineTo(x, y)
                        }
                        lineTo(w, bodyBottom + 10f)
                        close()
                    }
                    drawPath(
                        path = liquidPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                category.liquidColor.copy(alpha = 0.92f),
                                category.liquidDeepColor.copy(alpha = 0.98f)
                            ),
                            startY = liquidSurfaceY,
                            endY = innerBaseBottom
                        )
                    )

                    // Bright meniscus line
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(bodyLeft, liquidSurfaceY),
                        end = Offset(bodyRight, liquidSurfaceY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Thick glass base reflection
            drawRoundRect(
                color = Color.White.copy(alpha = 0.09f),
                topLeft = Offset(bodyLeft + 4.dp.toPx(), innerBaseBottom),
                size = Size((bodyRight - bodyLeft) - 8.dp.toPx(), bodyBottom - innerBaseBottom - 2.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            // Gold foil cap & neck band
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(ChampagneGold.copy(alpha = 0.7f), AmberGlow, ChampagneGold)
                ),
                topLeft = Offset(neckLeft - 2.dp.toPx(), capTop),
                size = Size(neckWidth + 4.dp.toPx(), collarY - capTop),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            // Bottle outline
            drawPath(
                path = bottlePath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ChampagneGold.copy(alpha = 0.85f),
                        IvoryText.copy(alpha = 0.35f),
                        ChampagneGold.copy(alpha = 0.75f)
                    )
                ),
                style = Stroke(width = 2.dp.toPx())
            )

            // Vertical specular glass highlight
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(bodyLeft + w * 0.08f, shoulderEndY + 8.dp.toPx()),
                end = Offset(bodyLeft + w * 0.08f, innerBaseBottom - 10.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Graduated level ticks
            if (showGraduations) {
                val ticks = listOf(0.25f, 0.50f, 0.75f, 1.0f)
                ticks.forEach { t ->
                    val ty = innerBaseBottom - (fillableHeight * t)
                    drawLine(
                        color = ChampagneGold.copy(alpha = 0.55f),
                        start = Offset(bodyRight - w * 0.14f, ty),
                        end = Offset(bodyRight - w * 0.03f, ty),
                        strokeWidth = 1.3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Optional scanning laser line
            if (isScanning) {
                val scanY = capTop + (bodyBottom - capTop) * scanProgress
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, AmberGlow, ChampagneGold, AmberGlow, Color.Transparent)
                    ),
                    start = Offset(0f, scanY),
                    end = Offset(w, scanY),
                    strokeWidth = 2.5.dp.toPx()
                )
            }
        }
    }
}

@Composable
fun MiniBottleGauge(
    fillFraction: Float,
    category: AlcoholCategory,
    modifier: Modifier = Modifier
) {
    VisualBottleView(
        fillFraction = fillFraction,
        category = category,
        modifier = modifier,
        width = 36.dp,
        height = 68.dp,
        showGraduations = false
    )
}
