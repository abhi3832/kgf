package com.weblite.kgf.ui.screens.game.aviatorGameUtils

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun RunwayLineHorizontal(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()
    val offsetX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f, // total shift
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier
            .height(10.dp)
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineWidth = size.width / 50
            val spacing = lineWidth / 2
            val y = size.height / 2

            var x = -offsetX
            while (x < size.width) {
                drawRect(
                    color = Color.White,
                    topLeft = Offset(x, y - 5),
                    size = Size(lineWidth, 10f)
                )
                x += lineWidth + spacing
            }
        }
    }
}

@Composable
fun RunwayLineVertical(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()
    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier
            // line width
            .fillMaxWidth() // <<< Set desired height instead of full screen
            .background(Color.Transparent)
    ) {
        Canvas(modifier = Modifier.height(190.dp).align(Alignment.TopStart)) {
            val centerX = size.width / 2
            val baseLineHeight = size.height / 20
            val baseSpacing = baseLineHeight / 2

            var y = 0f
            var scale = 1f
            while (y < size.height) {
                val lineHeight = baseLineHeight * scale
                val spacing = baseSpacing * scale

                drawRect(
                    color = Color.White,
                    topLeft = Offset(centerX - 5f, y),
                    size = Size(10f, lineHeight)
                )

                y += lineHeight + spacing
                scale *= 1.12f // Make lines smaller and spaced wider as we go down
            }
        }
    }
}