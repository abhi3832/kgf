package com.weblite.kgf.ui.screens.game

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.weblite.components.BettingPopupDialog
import com.example.weblite.components.CompactExcelTableforK3
import com.example.weblite.components.HistoryTabButton
import com.example.weblite.components.MyHistoryTableforK3
import com.example.weblite.components.SuccessMessage
import com.weblite.kgf.Api2.MainViewModel
import com.weblite.kgf.Api2.PeriodIdUIEventForK3
import com.weblite.kgf.Api2.PlaceBetUIEventForK3
import com.weblite.kgf.R
import com.weblite.kgf.data.BidRequest
import com.weblite.kgf.ui.screens.KGFLogoText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class K3Ball(
    val number: Int,
    val multiplier: String,
    val backgroundColor: Color
)

data class K3BetOption(
    val name: String,
    val multiplier: String,
    val backgroundColor: Color
)

// Function to get drawable resource for K3 balls (3-18)
fun getK3BallDrawable(number: Int): Int {
    return when (number) {
        3 -> R.drawable.ball3
        4 -> R.drawable.ball4
        5 -> R.drawable.ball5
        6 -> R.drawable.ball6
        7 -> R.drawable.ball7
        8 -> R.drawable.ball8
        9 -> R.drawable.ball9
        10 -> R.drawable.ball10
        11 -> R.drawable.ball11
        12 -> R.drawable.ball12
        13 -> R.drawable.ball13
        14 -> R.drawable.ball14
        15 -> R.drawable.ball15
        16 -> R.drawable.ball16
        17 -> R.drawable.ball17
        18 -> R.drawable.ball18
        else -> R.drawable.ball3 // fallback
    }
}

@SuppressLint("LogNotTimber")
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun K3Ui30(
    variant: String,
    onBack: () -> Unit,
    onShowTopBar: (Boolean) -> Unit,
    onShowBottomBar: (Boolean) -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    var selectedHistoryTab by remember { mutableStateOf("Game History") }
    var showBettingPopup by remember { mutableStateOf(false) }
    var selectedNumberForBetting by remember { mutableStateOf<Int?>(null) }
    var selectedBetTypeForBetting by remember { mutableStateOf<String?>(null) }
    var totalBalance by remember { mutableStateOf(17436677.65) }
    var showSuccessMessage by remember { mutableStateOf(false) }


    var secondsRemaining by remember { mutableIntStateOf(30) }
    var showPeriodId by remember { mutableStateOf("") }
    var serverEpochTime by remember { mutableStateOf<Long?>(null) }
    var lastFetchedMinute by remember { mutableStateOf<Long?>(null) }

    var userId by remember { mutableStateOf<String?>(null) }
    var betTotal by remember { mutableStateOf(0) }

    val gameHistoryForK3 = viewModel.gameHistoryK3.collectAsState()
    val myGameHistoryForK3 = viewModel.myGameHistoryK3.collectAsState()

    val scope = rememberCoroutineScope()
    val context = LocalContext.current


    // fetch userId as soon as You click this page
    LaunchedEffect(Unit) {
        userId = viewModel.getUerId()
        Log.d("CheckUserIdFromUi","userId value : $userId")
        viewModel.fetchPeriodIdForK3(userId ?: "")
        viewModel.getGameHistoryForK3(userId ?: "")
        viewModel.getMyGameHistoryForK3(userId ?: "")
    }


    // update Ui
    LaunchedEffect(Unit) {
        viewModel.periodIdForK3.collect { event ->
            when (event) {
                is PeriodIdUIEventForK3.Success -> {
                    val datetime = event.response.result.dateTime
                    val current = event.response.result.currentTime

                    showPeriodId = datetime
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val serverTime = LocalDateTime.parse(current, formatter)
                        .atZone(ZoneId.systemDefault())
                        .toEpochSecond()

                    if (serverEpochTime == null) {
                        serverEpochTime = serverTime
                    }
                }

                is PeriodIdUIEventForK3.Failure -> {
                    showPeriodId = "Error Fetching Period Id"
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(true) {
        while (true) {
            serverEpochTime?.let { base ->
                val now = Instant.now().epochSecond
                val elapsed = now - base

                secondsRemaining = (30 - (elapsed % 30)).toInt()

                val currentMinuteCycle = elapsed / 30
                if (lastFetchedMinute != currentMinuteCycle) {
                    lastFetchedMinute = currentMinuteCycle
                    viewModel.fetchPeriodIdForK3(userId ?: "")
                    viewModel.getGameHistoryForK3(userId ?: "")
                    viewModel.getMyGameHistoryForK3(userId ?: "")
                }
            }
            delay(1000)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.placeBetForK3.collect{ event ->
            when(event){
                is PlaceBetUIEventForK3.Success -> {
                    totalBalance -= betTotal
                    showSuccessMessage = true
                }
                is PlaceBetUIEventForK3.Failure -> {
                    showToast("Unable To Place Bet",context)
                }
                else -> {}
            }

        }
    }


    LaunchedEffect(Unit) {
        onShowTopBar(false)
        onShowBottomBar(false)
    }

    // K3 balls data (3-18) with multipliers matching your image
    val k3Balls = listOf(
        K3Ball(3, "207.36X", Color(0xFFE53935)),
        K3Ball(4, "69.12X", Color(0xFF4CAF50)),
        K3Ball(5, "34.56X", Color(0xFFE53935)),
        K3Ball(6, "20.74X", Color(0xFF4CAF50)),
        K3Ball(7, "13.83X", Color(0xFFE53935)),
        K3Ball(8, "9.88X", Color(0xFF4CAF50)),
        K3Ball(9, "8.3X", Color(0xFFE53935)),
        K3Ball(10, "7.64X", Color(0xFF4CAF50)),
        K3Ball(11, "7.64X", Color(0xFFE53935)),
        K3Ball(12, "8.3X", Color(0xFF4CAF50)),
        K3Ball(13, "9.88X", Color(0xFFE53935)),
        K3Ball(14, "13.83X", Color(0xFF4CAF50)),
        K3Ball(15, "20.74X", Color(0xFFE53935)),
        K3Ball(16, "34.56X", Color(0xFF4CAF50)),
        K3Ball(17, "69.12X", Color(0xFFE53935)),
        K3Ball(18, "207.36X", Color(0xFF4CAF50))
    )

    // Bet options (Big, Small, Odd, Even)
    val betOptions = listOf(
        K3BetOption("Big", "1.92X", Color(0xFFE53935)),
        K3BetOption("Small", "1.92X", Color(0xFF4CAF50)),
        K3BetOption("Odd", "1.92X", Color(0xFFFFC107)),
        K3BetOption("Even", "1.92X", Color(0xFF2196F3))
    )

    // Game History Data for K3
    val k3GameHistoryData = remember {
        listOf(
            listOf("2507031461", "Loading...", "Loading...", "Loading..."),
            listOf("2507031460", "3", "Odd", "Small"),
            listOf("2507031459", "8", "Even", "Small"),
            listOf("2507031458", "13", "Odd", "Big"),
            listOf("2507031457", "8", "Even", "Small"),
            listOf("2507031456", "13", "Odd", "Big"),
            listOf("2507031455", "5", "Odd", "Small"),
            listOf("2507031454", "6", "Even", "Small"),
            listOf("2507031453", "8", "Even", "Small"),
            listOf("2507031452", "10", "Even", "Big")
        )
    }

    // My History Data for K3
    val k3MyHistoryData = remember {
        listOf(
            listOf("2506190211", "Small", "10000", "Loss", "0.00"),
            listOf("2505261338", "Big", "10", "Loss", "0.00"),
            listOf("2505220715", "Big", "1", "Loss", "0.00"),
            listOf("2505220715", "Small", "1", "Win", "1.92"),
            listOf("2505220715", "Odd", "1", "Win", "1.92"),
            listOf("2505220715", "Even", "1", "Loss", "0.00"),
            listOf("2505220714", "4", "1", "Loss", "0.00"),
            listOf("2505220714", "3", "1", "Loss", "0.00"),
            listOf("2505220714", "7", "1", "Loss", "0.00"),
            listOf("2505220714", "8", "1", "Loss", "0.00")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.height(52.dp),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                title = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = "App Logo",
                                modifier = Modifier
                                    .size(58.dp)
                                    .padding(end = 8.dp)
                            )
                            KGFLogoText()
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                windowInsets = WindowInsets(0)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)
        ) {
            // Wallet Balance Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RectangleShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "₹ ${String.format("%,.2f", totalBalance)}",
                            fontSize = 24.sp,
                            fontWeight = Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Wallet Balance",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFFE53935
                                    )
                                ),
                                shape = RoundedCornerShape(25.dp)
                            ) {
                                Text("Withdraw", color = Color.White, fontSize = 14.sp)
                            }
                            Button(
                                onClick = { },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF4CAF50
                                    )
                                ),
                                shape = RoundedCornerShape(25.dp)
                            ) {
                                Text("Deposit", color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // K3 Lotre 30s Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Card(
                            modifier = Modifier,
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFF6B35)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "K3 Lotre 30sec",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            // Game Info Card with timer and dice
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Period and Time Remaining Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Period",
                                    color = Color.Black,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = showPeriodId,
                                    color = Color.Black,
                                    fontSize = 18.sp,
                                    fontWeight = Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                //val formatted = String.format("%02d:%02d", secondsRemaining / 60, secondsRemaining % 60)
                                Text(
                                    text = "Time Remaining",
                                    color = Color.Black,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = String.format("00:%02d", secondsRemaining),
                                    color = Color(0xFFFF6B35),
                                    fontSize = 18.sp,
                                    fontWeight = Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .background(
                                    color = Color(0xFF39C780), // Outer bright green border
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(8.dp) // Thickness of green border
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = Color(0xFF2E7D32), // Dark green background inside
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(3) { index ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .background(
                                                    Color.LightGray,
                                                    RoundedCornerShape(12.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.dice),
                                                contentDescription = "Dice ${index + 1}",
                                                modifier = Modifier.size(55.dp),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                    }
                                }
                            }
                        }

                    }
                }
            }

            // COMBINED GAME SECTION - Balls and Bet Options
            item {

                val isDisabled = secondsRemaining <= 5

                    Card(
                        modifier = Modifier.fillMaxWidth().alpha(if (isDisabled) 0.5f else 1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // K3 Balls Grid (3-18) - UPDATED TO USE BALL IMAGES
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.height(330.dp),
                                userScrollEnabled = false
                            ) {
                                items(k3Balls) { ball ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.clickable {
                                            if(!isDisabled){
                                                selectedNumberForBetting = ball.number
                                                selectedBetTypeForBetting = ball.multiplier
                                                showBettingPopup = true
                                            }
                                        }
                                    ) {
                                        // Use actual ball image instead of colored circle
                                        Image(
                                            painter = painterResource(id = getK3BallDrawable(ball.number)),
                                            contentDescription = "Ball ${ball.number}",
                                            modifier = Modifier
                                                .size(45.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = ball.multiplier,
                                            fontSize = 15.sp,
                                            fontWeight = Bold,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }

                            // Big/Small/Odd/Even Selection
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                betOptions.forEach { option ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                if(!isDisabled){
                                                    selectedNumberForBetting = null
                                                    selectedBetTypeForBetting = option.name
                                                    showBettingPopup = true
                                                }
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
//                                            .height(60.dp)
                                                .background(
                                                    option.backgroundColor,
                                                    RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = option.name,
                                                    color = Color.White,
                                                    fontWeight = Bold,
                                                    fontSize = 16.sp
                                                )
                                                Text(
                                                    text = option.multiplier,
                                                    color = Color.White,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            }

            // History Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HistoryTabButton(
                        text = "Game History",
                        isSelected = selectedHistoryTab == "Game History",
                        onClick = { selectedHistoryTab = "Game History" },
                        modifier = Modifier.weight(1f)
                    )
                    HistoryTabButton(
                        text = "My History",
                        isSelected = selectedHistoryTab == "My History",
                        onClick = { selectedHistoryTab = "My History" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Results Table
            item {
                when (selectedHistoryTab) {
                    "Game History" -> {
                        gameHistoryForK3.value?.result?.history?.let { CompactExcelTableforK3(data = it) }
                    }

                    "My History" -> {
                        myGameHistoryForK3.value?.result?.history.let {
                            if (it != null) {
                                MyHistoryTableforK3(it)
                            }
                        }
                    }
                }
            }

            // Pagination
//            item {
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Button(
//                        onClick = { },
//                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
//                        shape = RoundedCornerShape(8.dp)
//                    ) {
//                        Text("Previous", color = Color.White, fontSize = 14.sp)
//                    }
//
//                    Text(
//                        text = "Page 1 / 27",
//                        fontSize = 16.sp,
//                        fontWeight = Bold,
//                        color = Color.Black
//                    )
//
//                    Button(
//                        onClick = { },
//                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B35)),
//                        shape = RoundedCornerShape(8.dp)
//                    ) {
//                        Text("Next", color = Color.White, fontSize = 14.sp)
//                    }
//                }
//            }
        }

        // SHOW BETTING POPUP
        if (showBettingPopup) {
            BettingPopupDialog(
                selectedNumber = selectedNumberForBetting,
                selectedColor = selectedBetTypeForBetting,
                onDismiss = {
                    showBettingPopup = false
                },
                onConfirmBet = { number, betType, amount, multiplier ->
                    Log.d("BetDetails","Number : $number, Type : $betType, Amount : $amount, Multiplier : $multiplier")
                    betTotal = amount * multiplier
                    Log.d("BetDetails","Total Bet : $betTotal")

                    scope.launch {
                        val request = BidRequest(
                            userId = userId ?: "",
                            bidNum = number.toString(),
                            bidType = betType ?: "",
                            period = showPeriodId,
                            price = betTotal.toString(),
                            quantity = multiplier.toString()
                        )
                        viewModel.placeBetForK3(request)
                        delay(500)
                        viewModel.getMyGameHistoryForK3(userId ?: "")
                    }
                }
            )
        }

        if (showSuccessMessage) {
            SuccessMessage(
                message = "K3 bet saved successfully.",
                isVisible = showSuccessMessage,
                onDismiss = { showSuccessMessage = false }
            )
        }
    }
}

fun showToast(msg: String, context : Context){
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}



@Preview(showSystemUi = true)
@Composable
fun K3GameUIPreview() {
    val navController = rememberNavController()
//    K3Ui30(
//        variant = "",
//        onBack = { navController.popBackStack() },
//        onShowTopBar = {}, // or { show -> /* handle preview logic */ }
//        onShowBottomBar = {} // same here
//    )
   // ResultTableUI()
}