package com.example.ui

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin

@Composable
fun SCalBackground(backgroundStyle: String, palette: ColorPalette) {
    val infiniteTransition = rememberInfiniteTransition(label = "background_animations")

    when (backgroundStyle) {
        "Kinetic Wave" -> {
            // Animating phase offset for math sine waves
            val wavePhase1 by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = (2 * Math.PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "wave_phase_1"
            )

            val wavePhase2 by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -(2 * Math.PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "wave_phase_2"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Draw Wave 1
                    val path1 = Path().apply {
                        moveTo(0f, height * 0.75f)
                        for (x in 0..width.toInt() step 5) {
                            val relativeX = x.toFloat() / width
                            val y = height * 0.75f + sin(relativeX * 10f + wavePhase1) * 45f
                            lineTo(x.toFloat(), y)
                        }
                    }

                    // Draw Wave 2
                    val path2 = Path().apply {
                        moveTo(0f, height * 0.78f)
                        for (x in 0..width.toInt() step 5) {
                            val relativeX = x.toFloat() / width
                            val y = height * 0.78f + sin(relativeX * 6f + wavePhase2) * 55f
                            lineTo(x.toFloat(), y)
                        }
                    }

                    drawPath(
                        path = path1,
                        color = palette.primary.copy(alpha = 0.15f),
                        style = Stroke(width = 4f)
                    )
                    drawPath(
                        path = path2,
                        color = palette.accent.copy(alpha = 0.12f),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }

        "Aurora Flow" -> {
            // Colors shifting slowly
            val animatedColor1 by infiniteTransition.animateColor(
                initialValue = palette.background,
                targetValue = palette.primary.copy(alpha = 0.35f),
                animationSpec = infiniteRepeatable(
                    animation = tween(8000, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "aurora_color_1"
            )

            val animatedColor2 by infiniteTransition.animateColor(
                initialValue = palette.accent.copy(alpha = 0.25f),
                targetValue = palette.background,
                animationSpec = infiniteRepeatable(
                    animation = tween(11000, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "aurora_color_2"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(animatedColor1, animatedColor2, palette.background),
                            center = Offset(0f, 0f),
                            radius = 1800f
                        )
                    )
            )
        }

        "Cosmic Dust" -> {
            // Twinkling particles flow
            val twinkleFactor by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "twinkle_stars"
            )

            val shiftFactor by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 100f,
                animationSpec = infiniteRepeatable(
                    animation = tween(20000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "space_drift"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Seeded constellation coordinate locations
                    val coordinates = listOf(
                        Offset(120f, 180f), Offset(450f, 250f), Offset(800f, 120f),
                        Offset(230f, 550f), Offset(650f, 480f), Offset(900f, 720f),
                        Offset(150f, 960f), Offset(550f, 1100f), Offset(850f, 1250f),
                        Offset(300f, 1500f), Offset(700f, 1600f), Offset(100f, 1850f),
                        Offset(500f, 2000f), Offset(900f, 2150f), Offset(200f, 2300f)
                    )

                    coordinates.forEachIndexed { index, coord ->
                        val finalY = (coord.y + shiftFactor) % size.height
                        val brightness = if (index % 2 == 0) twinkleFactor else (1.2f - twinkleFactor)
                        val radius = if (index % 3 == 0) 4f else 7f
                        drawCircle(
                            color = palette.primary.copy(alpha = 0.5f * brightness),
                            radius = radius,
                            center = Offset(coord.x, finalY)
                        )
                    }
                }
            }
        }

        "Obsidian Carbon" -> {
            // Fine slate high-tech diagonal styling
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 45f
                    for (i in 0..(size.width + size.height).toInt() step step.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.02f),
                            start = Offset(i.toFloat(), 0f),
                            end = Offset(i.toFloat() - size.height, size.height),
                            strokeWidth = 1f
                        )
                    }
                }
            }
        }

        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
            )
        }
    }
}
