package com.example.weblite.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weblite.kgf.data.GameHistoryItem
import com.weblite.kgf.data.MyBetHistoryItem


// Excel-style Game History Table
@Composable
fun CompactExcelTableforK3(data: List<GameHistoryItem>) {
    val pageSize = 15
    var currentPage by remember { mutableStateOf(1) }
    val totalPages = remember(data) { (data.size + pageSize - 1) / pageSize }

    // When data updates, reset to page 1
    LaunchedEffect(data) {
        currentPage = 1
    }

    val currentPageData = remember(data, currentPage) {
        val startIndex = (currentPage - 1) * pageSize
        val endIndex = (startIndex + pageSize).coerceAtMost(data.size)
        data.subList(startIndex, endIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF4CAF50))
                .height(60.dp)
        ) {
            CompactHeaderCell("Period", Modifier.weight(1.2f))
            CompactHeaderCell("Number", Modifier.weight(1f))
            CompactHeaderCell("Odd/Even", Modifier.weight(1f))
            CompactHeaderCell("Big/\nSmall", Modifier.weight(1f))
        }

        // Rows
        currentPageData.forEachIndexed { index, (id, dateTime, timer, bidNum, bidOddEven, bidBigSmall, status) ->
            val backgroundColor = if (index % 2 == 0) Color.White else Color(0xFFF8F8F8)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(backgroundColor)
                    .height(50.dp)
            ) {
                CompactPeriodCell(period = dateTime, modifier = Modifier.weight(1.2f))

                val numberColor = when {
                    bidNum == "Loading..." -> Color(0xFFD2691E)
                    bidNum.toIntOrNull()?.rem(2) != 0 -> Color(0xFFDC143C)
                    else -> Color(0xFF228B22)
                }
                CompactDataCell(text = bidNum, modifier = Modifier.weight(1f), textColor = numberColor)

                val oddEvenColor = when (bidOddEven) {
                    "Even" -> Color(0xFF1E88E5)
                    "Odd" -> Color(0xFFD5C661)
                    else -> Color(0xFFD2691E)
                }
                CompactDataCell(text = bidOddEven, modifier = Modifier.weight(1f), textColor = oddEvenColor)

                val bigSmallColor = when (bidBigSmall) {
                    "Big" -> Color(0xFFE53935)
                    "Small" -> Color(0xFF43A047)
                    else -> Color(0xFFD2691E)
                }
                CompactDataCell(text = bidBigSmall, modifier = Modifier.weight(1f), textColor = bigSmallColor)
            }
        }

        // Pagination Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { if (currentPage > 1) currentPage-- },
                enabled = currentPage > 1
            ) {
                Text("Previous")
            }

            Text("Page $currentPage of $totalPages")

            Button(
                onClick = { if (currentPage < totalPages) currentPage++ },
                enabled = currentPage < totalPages
            ) {
                Text("Next")
            }
        }
    }
}


@Composable
fun CompactHeaderCell(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(0.5.dp, Color.Gray)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun CompactDataCell(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = Color.Black
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(0.5.dp, Color.Gray)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if(text == "") "Loading..." else text,
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CompactPeriodCell(
    period: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(0.5.dp, Color.Gray)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (period.length >= 8) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = period.substring(0, 7),
                    color = Color(0xFFD2691E),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = period.substring(7),
                    color = Color(0xFFD2691E),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = period,
                color = Color(0xFFD2691E),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MyHistoryTableforK3(data: List<MyBetHistoryItem>?) {
    val pageSize = 15
    var currentPage by rememberSaveable { mutableIntStateOf(1) }

    val fullList by rememberUpdatedState(data ?: emptyList())

    // Recalculate totalPages every time the list updates
    val totalPages by remember(fullList) {
        mutableStateOf((fullList.size + pageSize - 1) / pageSize)
    }

    // Reset to page 1 when new data arrives
    LaunchedEffect(fullList) {
        currentPage = 1
    }

    val pagedList by remember {
        derivedStateOf {
            val fromIndex = (currentPage - 1) * pageSize
            val toIndex = (fromIndex + pageSize).coerceAtMost(fullList.size)
            if (fromIndex < toIndex) fullList.subList(fromIndex, toIndex) else emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF4CAF50))
                .height(60.dp)
        ) {
            CompactHeaderCell("Period", Modifier.weight(1.2f))
            CompactHeaderCell("Bes On", Modifier.weight(1f))
            CompactHeaderCell("Bet\nAmount", Modifier.weight(1f))
            CompactHeaderCell("Win/Loss", Modifier.weight(1f))
            CompactHeaderCell("Winning\nAmount", Modifier.weight(1f))
        }

        if (pagedList.isNotEmpty()) {
            pagedList.forEachIndexed { index, row ->
                val backgroundColor = if (index % 2 == 0) Color.White else Color(0xFFF8F8F8)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(backgroundColor)
                        .height(50.dp)
                ) {
                    CompactPeriodCell(row.period, Modifier.weight(1.2f))

                    val besOnColor = when {
                        row.bidNum.equals("Big", true) -> Color(0xFFDC143C)
                        row.bidNum.equals("Small", true) -> Color(0xFF228B22)
                        row.bidNum.equals("Odd", true) -> Color(0xFFE1B143)
                        row.bidNum.equals("Even", true) -> Color(0xFF1E88E5)
                        row.bidNum.toIntOrNull()?.rem(2) == 1 -> Color(0xFFDC143C)
                        else -> Color(0xFF228B22)
                    }

                    CompactDataCell(row.bidNum, Modifier.weight(1f), besOnColor)
                    CompactDataCell(row.price, Modifier.weight(1f), Color(0xFFE53935))

                    val winColor =
                        if (row.status.equals("Win", true)) Color(0xFF228B22) else Color(0xFFDC143C)

                    CompactDataCell(row.status, Modifier.weight(1f), winColor)
                    CompactDataCell(row.calculatedTotalAmount.toString(), Modifier.weight(1f), winColor)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No History Available!")
            }
        }

        // Pagination Controls
        if (fullList.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { if (currentPage > 1) currentPage-- },
                    enabled = currentPage > 1
                ) {
                    Text("Previous")
                }

                Text("Page $currentPage of $totalPages")

                Button(
                    onClick = { if (currentPage < totalPages) currentPage++ },
                    enabled = currentPage < totalPages
                ) {
                    Text("Next")
                }
            }
        }
    }
}


