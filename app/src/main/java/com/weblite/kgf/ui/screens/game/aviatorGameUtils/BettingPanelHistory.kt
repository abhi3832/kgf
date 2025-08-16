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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.weblite.kgf.ui.screens.game.BetEntry
import com.weblite.kgf.ui.screens.game.BetTab

fun sampleBets(): List<BetEntry> = listOf(
    BetEntry("98XXXX16", 250, 570.0),
    BetEntry("23XXXX69", 70, 159.6),
    BetEntry("52XXXX40", 60, 0.0),
    BetEntry("07XXXX49", 320, 729.6),
    BetEntry("02XXXX85", 390, 0.0),
    BetEntry("49XXXX51", 100, 228.0),
    BetEntry("18XXXX88", 160, 0.0),
    BetEntry("72XXXX45", 80, 182.4),
    BetEntry("20XXXX09", 70, 0.0)
)


@Composable
fun BettingPanelHistory() {
    var selectedTab by remember { mutableStateOf(BetTab.ALL) }
    val bets = sampleBets()

    Column(
        modifier = Modifier
            .fillMaxWidth().height(500.dp)
            .padding(16.dp)
    ) {
        // Tab Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2C2C2C), RoundedCornerShape(50))
                .padding(4.dp)
        ) {
            BetTab.entries.forEach { tab ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = tab }
                        .background(
                            if (selectedTab == tab) Color.Black else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.title,
                        color = Color.White,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Table Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("User", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Bet, ₹", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Cash out, ₹", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bets List
        LazyColumn {
            items(bets) { bet ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            color = if (bet.cashOut > 0) Color(0xFF004D00) else Color(0xFF2C2C2C),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = bet.user, color = Color.White)
                    Text(text = "₹${bet.bet}", color = Color.White)
                    Text(text = "₹${"%.2f".format(bet.cashOut)}", color = Color.White)
                }
            }
        }
    }
}