package com.weblite.kgf.ui.screens.game.aviatorGameUtils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun ShowPeriodId(period: String, timer: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.fillMaxWidth(0.5f), verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center) {
            Text(
                text = "Period : ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = period,
                fontSize = 14.sp,
                color = Color.LightGray
            )
        }

        Row(modifier = Modifier.fillMaxWidth(0.5f),verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center){
            Text(
                text = "Time : ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "${timer}s",
                fontSize = 14.sp,
                color = Color.LightGray
            )
        }
    }
}