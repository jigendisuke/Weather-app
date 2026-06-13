package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

// Represents a falling rain drop
private data class RainDrop(
    val xPercent: Float,
    val speed: Float,
    val length: Float,
    val width: Float,
    val opacity: Float
)

// Represents a drifting snowflake
private data class SnowFlake(
    val xPercent: Float,
    val speed: Float,
    val radius: Float,
    val driftAmplitude: Float,
    val driftFrequency: Float,
    val opacity: Float
)

// Represents a cloud bubble in custom drawings
private data class CustomCloud(
    val xPercent: Float,
    val yPercent: Float,
    val scaleX: Float,
    val scaleY: Float,
    val speed: Float,
    val size: Float,
    val opacity: Float
)

@Composable
fun WeatherCanvas(
    condition: String,
    isDay: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_visuals")

    // General tick from 0f to 1f for ongoing animations
    val animationTick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "animation_tick"
    )

    // Quick cycle for fast loops (e.g. rain, rotates)
    val fastTick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fast_tick"
    )

    // Flash trigger for storm lightning
    val thunderFlash by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 5000
                0.0f at 0
                0.0f at 2200
                0.8f at 2250
                0.0f at 2300
                0.9f at 2350
                0.0f at 2450
                0.0f at 5000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "lightning_flash"
    )

    // Pre-calculated random entities so they persist across recompositions
    val rainDrops = remember {
        List(45) {
            RainDrop(
                xPercent = Random.nextFloat(),
                speed = Random.nextFloat() * 0.4f + 0.6f, // Speed factor
                length = Random.nextFloat() * 15f + 25f,
                width = Random.nextFloat() * 1.5f + 1f,
                opacity = Random.nextFloat() * 0.4f + 0.3f
            )
        }
    }

    val stormDrops = remember {
        List(80) {
            RainDrop(
                xPercent = Random.nextFloat(),
                speed = Random.nextFloat() * 0.5f + 0.8f,
                length = Random.nextFloat() * 25f + 35f,
                width = Random.nextFloat() * 2f + 1f,
                opacity = Random.nextFloat() * 0.5f + 0.4f
            )
        }
    }

    val snowFlakes = remember {
        List(35) {
            SnowFlake(
                xPercent = Random.nextFloat(),
                speed = Random.nextFloat() * 0.1f + 0.1f,
                radius = Random.nextFloat() * 4f + 3f,
                driftAmplitude = Random.nextFloat() * 25f + 10f,
                driftFrequency = Random.nextFloat() * 3f + 1f,
                opacity = Random.nextFloat() * 0.5f + 0.5f
            )
        }
    }

    val atmosphereClouds = remember {
        List(5) {
            CustomCloud(
                xPercent = Random.nextFloat(),
                yPercent = Random.nextFloat() * 0.3f + 0.1f,
                scaleX = Random.nextFloat() * 0.4f + 0.8f,
                scaleY = Random.nextFloat() * 0.2f + 0.7f,
                speed = Random.nextFloat() * 0.05f + 0.02f,
                size = Random.nextFloat() * 80f + 100f,
                opacity = Random.nextFloat() * 0.15f + 0.1f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        when (condition) {
            "Sunny" -> {
                drawSunnyVisuals(width, height, fastTick, isDay)
            }
            "Rainy" -> {
                drawRainyVisuals(width, height, animationTick, rainDrops)
            }
            "Cloudy" -> {
                drawCloudyVisuals(width, height, animationTick, atmosphereClouds)
            }
            "Stormy" -> {
                drawStormyVisuals(width, height, animationTick, thunderFlash, stormDrops)
            }
            "Snowy" -> {
                drawSnowyVisuals(width, height, animationTick, snowFlakes)
            }
            else -> {
                drawSunnyVisuals(width, height, fastTick, isDay)
            }
        }
    }
}

private fun DrawScope.drawSunnyVisuals(
    width: Float,
    height: Float,
    rotationDegrees: Float,
    isDay: Boolean
) {
    val sunCenter = Offset(width * 0.75f, height * 0.25f)
    val sunRadius = 45f

    if (isDay) {
        // Draw elegant pulsating golden warm sun halo
        val pulsation = sin(Math.toRadians(rotationDegrees.toDouble())).toFloat()
        val haloRadius1 = sunRadius + 20f + pulsation * 8f
        val haloRadius2 = sunRadius + 45f - pulsation * 5f

        drawCircle(
            color = Color(0x1BFFD54F),
            radius = haloRadius2,
            center = sunCenter
        )

        drawCircle(
            color = Color(0x38FFE082),
            radius = haloRadius1,
            center = sunCenter
        )

        // Draw rotated golden sunbeams
        rotate(degrees = rotationDegrees, pivot = sunCenter) {
            val rayCount = 12
            val rayLength = 32f
            for (i in 0 until rayCount) {
                val angleRad = Math.toRadians((i * (360f / rayCount)).toDouble())
                val startX = sunCenter.x + (sunRadius + 10f) * kotlin.math.cos(angleRad).toFloat()
                val startY = sunCenter.y + (sunRadius + 10f) * kotlin.math.sin(angleRad).toFloat()
                val endX = sunCenter.x + (sunRadius + 10f + rayLength) * kotlin.math.cos(angleRad).toFloat()
                val endY = sunCenter.y + (sunRadius + 10f + rayLength) * kotlin.math.sin(angleRad).toFloat()

                drawLine(
                    color = Color(0xCCFFD54F),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 5f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }

        // Draw primary core glowing Sun circle
        drawCircle(
            color = Color(0xFFFFC107),
            radius = sunRadius,
            center = sunCenter
        )
    } else {
        // Night Mode - Draw beautiful crescent Moon
        val moonCenter = Offset(width * 0.75f, height * 0.25f)
        val moonRadius = 40f

        // Draw moon halo
        drawCircle(
            color = Color(0x1C90CAF9),
            radius = moonRadius + 20f,
            center = moonCenter
        )

        // Draw custom crescent path
        val moonPath = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(moonCenter, moonRadius))
        }
        val overlayPath = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(Offset(moonCenter.x - 14f, moonCenter.y - 8f), moonRadius))
        }

        val finalMoonPath = Path.combine(
            androidx.compose.ui.graphics.PathOperation.Difference,
            moonPath,
            overlayPath
        )

        drawPath(
            path = finalMoonPath,
            color = Color(0xFFECEFF1)
        )
        
        // Draw tiny blinking star particles
        val stars = listOf(
            Offset(width * 0.2f, height * 0.15f),
            Offset(width * 0.35f, height * 0.35f),
            Offset(width * 0.15f, height * 0.5f),
            Offset(width * 0.5f, height * 0.2f),
            Offset(width * 0.65f, height * 0.45f)
        )
        
        stars.forEachIndexed { i, offset ->
            val blink = sin(Math.toRadians(rotationDegrees.toDouble() * 1.5 + (i * 45))).toFloat()
            val starOpacity = (blink * 0.4f + 0.6f).coerceIn(0.1f, 1.0f)
            drawCircle(
                color = Color.White.copy(alpha = starOpacity),
                radius = 3f,
                center = offset
            )
        }
    }
}

private fun DrawScope.drawRainyVisuals(
    width: Float,
    height: Float,
    tick: Float,
    drops: List<RainDrop>
) {
    drops.forEach { drop ->
        // Calculate dynamic y position matching speed & continuous loop wrapping
        val initialY = -50f
        val distance = height + 100f
        val currentProgress = (tick * drop.speed) % 1.0f
        val dropY = initialY + currentProgress * distance

        // Rain angle (slightly slanted representing slight warm wind)
        val dropX = (drop.xPercent * width) - (currentProgress * 30f)

        // Draw drop line segment
        drawLine(
            color = Color(0xFF81D4FA).copy(alpha = drop.opacity),
            start = Offset(dropX, dropY),
            end = Offset(dropX - 4f, dropY + drop.length),
            strokeWidth = drop.width,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Draw small realistic impact splash ripples at bottom of the main display card
        if (dropY > height - 40f && drop.opacity > 0.4f) {
            val rippleRadius = (1.0f - ((height - dropY) / 40f)) * 12f
            val rippleOpacity = (((height - dropY) / 40f) * 0.3f).coerceIn(0f, 0.3f)
            drawCircle(
                color = Color(0xFFE0F7FA).copy(alpha = rippleOpacity),
                radius = rippleRadius,
                center = Offset(dropX - 4f, height - 5f),
                style = Stroke(width = 1.5f)
            )
        }
    }
}

private fun DrawScope.drawCloudyVisuals(
    width: Float,
    height: Float,
    tick: Float,
    clouds: List<CustomCloud>
) {
    // Draw beautiful, interactive drifting clouds in background
    clouds.forEach { cloud ->
        val driftX = (width * ((cloud.xPercent + tick * cloud.speed) % 1.0f))
        val driftY = height * cloud.yPercent

        // Draw complex fluffy overlapping bubble shape via multiple circles
        val baseSize = cloud.size
        val cloudColor = Color(0xFFECEFF1).copy(alpha = cloud.opacity)

        drawCircle(
            color = cloudColor,
            radius = baseSize * cloud.scaleX * 0.5f,
            center = Offset(driftX, driftY)
        )
        drawCircle(
            color = cloudColor,
            radius = baseSize * cloud.scaleX * 0.4f,
            center = Offset(driftX - baseSize * 0.4f, driftY + baseSize * 0.1f)
        )
        drawCircle(
            color = cloudColor,
            radius = baseSize * cloud.scaleX * 0.45f,
            center = Offset(driftX + baseSize * 0.4f, driftY + baseSize * 0.05f)
        )
    }
}

private fun DrawScope.drawStormyVisuals(
    width: Float,
    height: Float,
    tick: Float,
    flashOpacity: Float,
    drops: List<RainDrop>
) {
    // Draw lightning brief background white-out
    if (flashOpacity > 0.05f) {
        drawRect(
            color = Color.White.copy(alpha = flashOpacity),
            size = Size(width, height)
        )

        // Draw realistic branching lightning rod starting from sky
        if (flashOpacity > 0.4f) {
            val lightningPath = Path().apply {
                moveTo(width * 0.6f, -10f)
                lineTo(width * 0.52f, height * 0.3f)
                lineTo(width * 0.58f, height * 0.28f)
                lineTo(width * 0.45f, height * 0.65f)
                lineTo(width * 0.5f, height * 0.62f)
                lineTo(width * 0.38f, height * 0.95f)
            }
            drawPath(
                path = lightningPath,
                color = Color(0xE6FFF59D),
                style = Stroke(width = 4f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
    }

    // Heavy stormy slanted sheets of rain
    drops.forEach { drop ->
        val initialY = -60f
        val distance = height + 120f
        val currentProgress = (tick * drop.speed) % 1.0f
        val dropY = initialY + currentProgress * distance

        // Heavy wind tilt of rain parameters
        val dropX = (drop.xPercent * width) - (currentProgress * 80f)

        drawLine(
            color = Color(0xFF90CAF9).copy(alpha = drop.opacity),
            start = Offset(dropX, dropY),
            end = Offset(dropX - 10f, dropY + drop.length),
            strokeWidth = drop.width * 1.3f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnowyVisuals(
    width: Float,
    height: Float,
    tick: Float,
    flakes: List<SnowFlake>
) {
    flakes.forEach { flake ->
        // Fall position
        val initialY = -20f
        val distance = height + 40f
        val currentProgress = (tick * flake.speed) % 1.0f
        val flakeY = initialY + currentProgress * distance

        // Sine horizontal swaying drift representing drifting quiet snow
        val waveOffset = sin(Math.toRadians((flakeY * flake.driftFrequency).toDouble())).toFloat() * flake.driftAmplitude
        val flakeX = (flake.xPercent * width) + waveOffset

        // Draw snowy fluffy circular soft particle
        drawCircle(
            color = Color.White.copy(alpha = flake.opacity),
            radius = flake.radius,
            center = Offset(flakeX, flakeY)
        )
    }
}
