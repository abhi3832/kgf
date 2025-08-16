package com.weblite.kgf.ui.screens.game.aviatorGameUtils

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weblite.kgf.Api2.MainViewModel
import com.weblite.kgf.R
import com.weblite.kgf.data.GetLastCrashPointResponse
import kotlinx.coroutines.delay
import kotlin.math.pow
import kotlin.math.sin

@SuppressLint("DefaultLocale")
@Composable
fun FlyingPlane(
    showTakeoff: MutableState<Boolean>,
    matchParentSize: Modifier = Modifier,
    value: State<GetLastCrashPointResponse?>,
    viewModel: MainViewModel = hiltViewModel()
) {

    val lastCrashValue = viewModel.lastCrashPoint.collectAsState()

    LaunchedEffect(Unit) {
        Log.d("GetLastCrashPoint","Value got here : ${lastCrashValue.value?.crashPoint}")
    }

    val context = LocalContext.current
    val multiplierValue = remember { mutableStateOf(1.0) }

    LaunchedEffect(showTakeoff.value) {
        if (showTakeoff.value) {
            val target = lastCrashValue.value?.crashPoint ?: 6.50 // Use the passed `value`
            val updateInterval = 16L // ~60fps
            var multiplier = 1.0
            var startTime = System.currentTimeMillis()

            while (multiplier < target) {
                val elapsed = (System.currentTimeMillis() - startTime).toDouble()

                multiplier = if (multiplier < 1.3) {
                    val slowElapsed = elapsed / 4000.0
                    val m = 1.0 + slowElapsed * 0.2

                    if (m >= 1.3) {
                        val timeAt1_3 = (m - 1.3) / 0.1
                        startTime = System.currentTimeMillis() - (timeAt1_3 * 2500).toLong()
                        1.3
                    } else {
                        m
                    }
                } else {
                    val fastElapsed = elapsed / 2500.0
                    1.3 + fastElapsed * 0.6
                }

                multiplierValue.value = multiplier
                delay(updateInterval)
            }

            showTakeoff.value = false
        }
    }


    val multiplier = String.format("%.2fx", multiplierValue.value)

    val time = remember(multiplierValue.value) {
        (((multiplierValue.value - 1.0) / (lastCrashValue.value?.crashPoint ?: (6.50 - 1.0)))).toFloat().coerceIn(0f, 1f)
    }

    // load the plane and crash gifs
    val planeBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.plane)
    }
    val bgBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.bg)
    }

    // ONLY CURVE ----- NO TIME RELATED LOGIC HERE
    BoxWithConstraints(modifier = matchParentSize.fillMaxWidth().background(color = Color.Green)) {
        val screenWidth = constraints.maxWidth.toFloat()
        val screenHeight = constraints.maxHeight.toFloat()
        val planeSizePx = with(LocalDensity.current) { 40.dp.toPx() }

        val rawPlaneX = time * (screenWidth - planeSizePx)
        val maxAllowedX = screenWidth * 0.7f
        val planeX = rawPlaneX.coerceAtMost(maxAllowedX)

        // Base curve value (before oscillation)
        val curveValue = (time.toDouble().pow(0.8) * 1.4).toFloat().coerceIn(0f, 1f)
        val maxVerticalTravel = screenHeight - planeSizePx
        val basePlaneY = maxVerticalTravel * (1f - curveValue)

        // Hover thresholds
        val hoverXThreshold = screenWidth * 0.7f
        val hoverYThreshold = screenHeight * 0.4f

        // Track if hover mode has started
        val hoverStartTime = remember { mutableStateOf(0L) }
        val isHoverMode = planeX >= hoverXThreshold || basePlaneY <= hoverYThreshold

        if (isHoverMode && hoverStartTime.value == 0L) {
            hoverStartTime.value = System.currentTimeMillis()
        }

        // Oscillation logic
        val infiniteTransition = rememberInfiniteTransition(label = "Oscillation")
        val oscillationPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ), label = "Phase"
        )

        val oscillationOffset = if (isHoverMode) {
            val amplitude = screenHeight * 0.015f
            (sin(oscillationPhase * 2 * Math.PI) * amplitude).toFloat()
        } else {
            0f
        }

        val planeY = basePlaneY + oscillationOffset

        // Background image
        Image(
            bitmap = bgBitmap.asImageBitmap(),
            contentDescription = "Sky",
            contentScale = ContentScale.Crop,
            modifier = matchParentSize
        )

        // Red path (only path)
        Canvas(modifier = Modifier.matchParentSize()) {
            val steps = 100
            val startX = 0f
            val endX = planeX
            val path = Path()

            path.moveTo(startX, screenHeight)

            for (i in 0..steps) {
                val progress = i / steps.toFloat()
                val x = startX + (endX - startX) * progress
                val normalizedProgress = x / (screenWidth - planeSizePx)
                val yFactor = (normalizedProgress.toDouble().pow(0.8) * 1.4).toFloat()
                val baseY = screenHeight - yFactor * (screenHeight - planeSizePx)
                val y = baseY + if (isHoverMode) oscillationOffset else 0f

                path.lineTo(x, y)
            }

            path.lineTo(endX, screenHeight)
            path.close()

            drawPath(
                path = path,
                color = Color(0xFF8B0000).copy(alpha = 0.6f)
            )
        }

        // Plane image
        Image(
            bitmap = planeBitmap.asImageBitmap(),
            contentDescription = "Plane",
            modifier = Modifier
                .size(90.dp)
                .graphicsLayer {
                    translationX = planeX
                    translationY = planeY
                }
        )

        // Multiplier value
        Text(
            text = multiplier,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }

}