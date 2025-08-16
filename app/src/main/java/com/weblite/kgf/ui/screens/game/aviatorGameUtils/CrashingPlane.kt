package com.weblite.kgf.ui.screens.game.aviatorGameUtils

import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.weblite.kgf.R


@Composable
fun CrashingPlane(){

    val context = LocalContext.current

    val planeBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.bladegif)
    }

    val infiniteTransition = rememberInfiniteTransition()

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Plane image
    Image(
        bitmap = planeBitmap.asImageBitmap(),
        contentDescription = "Crashing Plane",
        modifier = Modifier.size(80.dp).graphicsLayer {
            rotationZ = rotation
            transformOrigin = TransformOrigin.Center
        }
    )


}