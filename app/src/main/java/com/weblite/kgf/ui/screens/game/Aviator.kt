package com.weblite.kgf.ui.screens.game

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weblite.kgf.Api2.AviatorGamePeriodIdUIEvent
import com.weblite.kgf.Api2.MainViewModel
import com.weblite.kgf.data.GetLastCrashPointRequest
import com.weblite.kgf.data.GetLastCrashPointResponse
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.BettingPanel
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.BettingPanelHistory
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.CrashingPlane
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.FlyingPlane
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.RunwayLineHorizontal
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.RunwayLineVertical
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.ShowHistory
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.ShowHistoryDialog
import com.weblite.kgf.ui.screens.game.aviatorGameUtils.ShowPeriodId
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class GameState { COUNTDOWN, TAKEOFF, FETCHING_NEW_ROUND, THINKING }

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AviatorScreen(viewModel: MainViewModel = hiltViewModel(), onBack : () -> Unit){

    val scope = rememberCoroutineScope()
    var secondsRemaining by remember { mutableIntStateOf(15) } // timer
    var prevPeriodId by remember { mutableStateOf("") } // periodId
    var currPeriodId by remember { mutableStateOf("") }
    var serverEpochTime by remember { mutableStateOf<Long>(0) } // latestServer time in epooch

    val showTakeoff = remember { mutableStateOf(false) }
    var takeoffInProgress by remember { mutableStateOf(false) }
    val user = viewModel.getUerId()
    val skippedFirstRound = remember { mutableStateOf(false) }
    val multiplier = viewModel.lastCrashPoint.collectAsState()

    LaunchedEffect(Unit) {
        Log.d("AviatorLog", "Launching initial periodId fetch for user: $user")
        viewModel.aviatorGamePeriodId(userId = user ?: "")
    }

    //var multiplierValue = viewModel.lastCrashPointValue.value

    var gameState by remember { mutableStateOf(GameState.THINKING) }

    LaunchedEffect(Unit) {
        viewModel.aviatorGamePeriodIdEvent.collect { event ->
            when (event) {
                is AviatorGamePeriodIdUIEvent.Success -> {
                    val periodId = event.response.result.periodId
                    val serverTimeResponse = event.response.result.startTime

                  //  Log.d("AviatorLog", "Received periodId: $periodId with serverTime: $serverTimeResponse")

                    currPeriodId = periodId
                    if(prevPeriodId == ""){
                        prevPeriodId = currPeriodId
                    //    Log.d("AviatorLog", "prevPeriodId was empty, set to $prevPeriodId")
                    }
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val serverTime = LocalDateTime.parse(serverTimeResponse, formatter)
                        .atZone(ZoneId.systemDefault())
                        .toEpochSecond()

                   // Log.d("AviatorLog", "Parsed serverEpochTime: $serverTime")
                    serverEpochTime = serverTime
                }

                is AviatorGamePeriodIdUIEvent.Failure -> {
                    prevPeriodId = "Error Fetching Period Id"
                }

                else -> {

                }
            }
        }
    }


    LaunchedEffect(Unit) {
        while (true) {

            when (gameState) {

                GameState.THINKING -> {
                    serverEpochTime.let { base ->
                        val now = Instant.now().epochSecond
                        val elapsed = now - base
                        //Log.d("AviatorLog", "THINKING - now: $now, base: $base, elapsed: $elapsed")

                        // flight already taken off, wait for the next round, skip the current round
                        if(elapsed >= 15){
                            skippedFirstRound.value = true
                            secondsRemaining = 0
                            viewModel.aviatorGamePeriodId(user ?: "")
                            delay(200)
                            if(currPeriodId != prevPeriodId){
                                gameState = GameState.COUNTDOWN
                                skippedFirstRound.value = false
                            }
                        }
                        else{
                            skippedFirstRound.value = false
                            gameState = GameState.COUNTDOWN
                        }
                    }
                }

                GameState.COUNTDOWN -> {
                    serverEpochTime.let { base ->
                        val now = Instant.now().epochSecond
                        val elapsed = now - base
                        val remaining = (15 - (elapsed % 15)).toInt()


                        secondsRemaining = remaining
                        if (remaining <= 1) {
                            takeoffInProgress = true
                            secondsRemaining = 0
                            viewModel.resetLastCrashPoint()
                            viewModel.getLastCrashPoint(GetLastCrashPointRequest(periodId = currPeriodId))

                            val startWait = System.currentTimeMillis()
                            val timeoutMs = 2500L
                            while (
                                (multiplier.value?.crashPoint == null ||
                                        multiplier.value?.crashPoint == 0.0) &&
                                System.currentTimeMillis() - startWait < timeoutMs
                            ) {
                                Log.d("AviatorLog", "Waiting for valid crashPoint, current: ${multiplier.value?.crashPoint}")
                                Log.d("AviatorLog", "Waiting for valid crashPoint, Period: $currPeriodId")

                                viewModel.getLastCrashPoint(GetLastCrashPointRequest(periodId = currPeriodId))
                                delay(50)
                            }

                            Log.d("AviatorLog","-------------------------------------")

                            showTakeoff.value = true
                            gameState = GameState.TAKEOFF
                        }
                    }
                }

                GameState.TAKEOFF -> {
                    if (!showTakeoff.value) {
                        Log.d("AviatorLog", "showTakeoff is false, fetching new periodId and switching to COUNTDOWN")
                        viewModel.aviatorGamePeriodId(user ?: "")
                        delay(200)
                        gameState = GameState.COUNTDOWN
                    }
                }

                GameState.FETCHING_NEW_ROUND -> {

                }
            }

            delay(800)
        }
    }

    val mode = remember { mutableStateOf(Mode.BET) }
    val amount = remember { mutableStateOf(10) }
    val autoCashOutEnabled = remember { mutableStateOf(false) }
    val autoCashOutValue = remember { mutableStateOf("1.1") }
    val showHistoryPopUp = remember { mutableStateOf(false) }
    val history = listOf(7.12,3.0,4.7,4.67,5.6,8.9,4.99,6.82,8.45,7.12,3.66,4.7,4.67,5.6,8.9,4.99,6.82,8.45)

    Column(modifier = Modifier.fillMaxSize()
        .background(color = Color.Black).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center)
    {
        ShowHistory(showHistoryPopUp, history){
            showHistoryPopUp.value = !showHistoryPopUp.value
        }
        ShowPeriodId(currPeriodId,secondsRemaining)
        AviatorGamePlaneUI(showTakeoff,multiplier, skippedFirstRound)
        BettingPanel(showTakeoff,mode,amount,autoCashOutEnabled,autoCashOutValue)
        BettingPanel(showTakeoff, mode, amount, autoCashOutEnabled, autoCashOutValue)
        BettingPanelHistory()

        if(showHistoryPopUp.value){
            ShowHistoryDialog(showHistoryPopUp, history)
        }
    }
}


@Composable
fun AviatorGamePlaneUI(
    showTakeoff: MutableState<Boolean>,
    multiplier: State<GetLastCrashPointResponse?>,
    skippedFirstRound: MutableState<Boolean>
) {

    Box(
        modifier = Modifier
            .fillMaxWidth().height(200.dp) // Sky blue background
    )
    {
        if(skippedFirstRound.value){
            Text("Waiting for the next Round ...", fontSize = 30.sp, textAlign = TextAlign.Center, color = Color.White)
        }
        else{
            when {
                showTakeoff.value -> {
                    FlyingPlane(showTakeoff,Modifier.matchParentSize(),multiplier)
                }
                else -> {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        CrashingPlane()
                    }
                }
            }
        }

        RunwayLineHorizontal(modifier = Modifier.align(Alignment.BottomCenter))
        RunwayLineVertical(modifier = Modifier.align(Alignment.TopStart))
    }
}


enum class BetTab(val title: String) {
    ALL("All Bets"),
    MY("My Bets")
}

data class BetEntry(val user: String, val bet: Int, val cashOut: Double)
enum class Mode(val displayName: String) {
    BET("Bet"),
    AUTO("Auto")
}