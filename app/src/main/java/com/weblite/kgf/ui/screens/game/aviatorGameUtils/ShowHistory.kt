package com.weblite.kgf.ui.screens.game.aviatorGameUtils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ShowHistory(showHistoryPopUp: MutableState<Boolean>, history : List<Any>, onClick : () -> Unit) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            ShowHistoryItem(history)
        }

        IconButton(onClick =  onClick ) {
            Icon(imageVector = Icons.Default.History, contentDescription = "History", tint = Color.White)
        }
    }
}