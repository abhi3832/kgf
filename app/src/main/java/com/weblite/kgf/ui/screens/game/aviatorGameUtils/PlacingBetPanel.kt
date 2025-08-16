package com.weblite.kgf.ui.screens.game.aviatorGameUtils

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weblite.kgf.ui.screens.game.Mode

@Composable
fun BettingPanel(
    showTakeoff: MutableState<Boolean>,
    mode: MutableState<Mode>,
    amount: MutableState<Int>,
    autoCashOutEnabled: MutableState<Boolean>,
    autoCashOutValue: MutableState<String>
) {
    // State




    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color(0xFF121212), shape = RoundedCornerShape(8.dp)),
        color = Color(0xFF121212)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Mode toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E), shape = RoundedCornerShape(50))
                    .padding(4.dp)
            ) {
                Mode.entries.forEach { m ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { mode.value = m }
                            .background(
                                if (mode.value == m) Color.Black else Color.Transparent,
                                shape = RoundedCornerShape(50)
                            )
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = m.displayName,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (mode.value == m) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Amount selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { if (amount.value > 1) amount.value -= 1 },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF1E1E1E))
                ) {
                    Text("-", color = Color.White, fontSize = 20.sp)
                }
                Text(
                    text = "$amount₹",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Color.White,
                    fontSize = 18.sp
                )
                Button(
                    onClick = { amount.value += 10 },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF1E1E1E))
                ) {
                    Text("+", color = Color.White, fontSize = 20.sp)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Preset buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(10, 100, 500, 1000).forEach { preset ->
                    Button(
                        onClick = { amount.value = preset },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF1E1E1E)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "$preset", color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Bet button
            Button(
                onClick = { /* place bet */ },
                colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF00C853)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BET", color = Color.White, fontSize = 16.sp)
                    Text("$amount₹", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Auto Play & Cash Out
            if(mode.value == Mode.AUTO){

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { /* toggle auto play */ },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF00C853))
                    ) {
                        Text("AUTO PLAY", color = Color.White)
                    }

                    Spacer(Modifier.width(16.dp))

                    Text("Auto Cash Out", color = Color.White)
                    Switch(
                        checked = autoCashOutEnabled.value,
                        onCheckedChange = { autoCashOutEnabled.value = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White)
                    )

                    OutlinedTextField(
                        value = autoCashOutValue.value,
                        onValueChange = { autoCashOutValue.value = it },
                        modifier = Modifier.width(64.dp).height(36.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                        singleLine = true,
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            backgroundColor = Color(0xFF1E1E1E),
                            focusedBorderColor = Color.Gray,
                            unfocusedBorderColor = Color.Gray,
                            textColor = Color.White
                        )
                    )
                }
            }
        }
    }
}