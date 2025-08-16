package com.weblite.kgf.Api2

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.runtime.State
import com.weblite.kgf.data.AviatorPeriodIdResponse
import com.weblite.kgf.data.BankDetailsRequestWithDraw
import com.weblite.kgf.data.BankDetailsResponseWithDraw
import com.weblite.kgf.data.BankWithdrawRequest
import com.weblite.kgf.data.BankWithdrawResponse
import com.weblite.kgf.data.BidRequest
import com.weblite.kgf.data.BidResponse
import com.weblite.kgf.data.DepositHistoryResponse
import com.weblite.kgf.data.DepositRequest
import com.weblite.kgf.data.DepositResponse
import com.weblite.kgf.data.GameHistoryResponse
import com.weblite.kgf.data.GetLastCrashPointRequest
import com.weblite.kgf.data.GetLastCrashPointResponse
import com.weblite.kgf.data.MyGameHistoryResponse
import com.weblite.kgf.data.PeriodIdResponse
import com.weblite.kgf.data.PeriodIdResponseK3
import com.weblite.kgf.data.UpiDetailsRequestWithDraw
import com.weblite.kgf.data.UpiDetailsResponse
import com.weblite.kgf.data.WithdrawHistoryResponse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow


@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {


    private val _profileResponse = MutableStateFlow<ProfileResponse?>(null)
    val profileResponse: StateFlow<ProfileResponse?> = _profileResponse

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError

    fun getUerId() : String ?{
        return repository.getUserId()
    }


    var loginState = mutableStateOf<Resource<LoginResponse>?>(null)
        private set

    fun login(mobile: String, password: String) {
        viewModelScope.launch {
            loginState.value = Resource.Loading()
            try {
                val response = repository.loginUser(mobile, password)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("LOGIN_RESPONSE", "Success: $it")
                        loginState.value = Resource.Success(it)
                    } ?: run {
                        loginState.value = Resource.Error("Empty response")
                        Log.e("LOGIN_RESPONSE", "Empty body")
                    }
                } else {
                    loginState.value = Resource.Error("Server error: ${response.code()}")
                    Log.e("LOGIN_RESPONSE", "Error: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                loginState.value = Resource.Error("Exception: ${e.message}")
                Log.e("LOGIN_RESPONSE", "Exception", e)
            }
        }
    }

    fun resetLoginState() {
        loginState.value = null
    }

    var signupState = mutableStateOf<Resource<SignupResponse>?>(null)
        private set

    fun signup(mobile: String, password: String, confirmPassword: String, referral: String) {
        viewModelScope.launch {
            signupState.value = Resource.Loading()
            try {
                val response = repository.signupUser(mobile, password, confirmPassword, referral)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("SIGNUP_RESPONSE", "Success: $it")
                        signupState.value = Resource.Success(it)
                    } ?: run {
                        signupState.value = Resource.Error("Empty response")
                        Log.e("SIGNUP_RESPONSE", "Empty body")
                    }
                } else {
                    signupState.value = Resource.Error("Server error: ${response.code()}")
                    Log.e("SIGNUP_RESPONSE", "Error: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                signupState.value = Resource.Error("Exception: ${e.message}")
                Log.e("SIGNUP_RESPONSE", "Exception", e)
            }
        }
    }

    fun resetSignupState() {
        signupState.value = null
    }


    var dashboardState = mutableStateOf<Resource<DashboardResponse>?>(null)
        private set

    fun fetchDashboard(userId: String?) {
        viewModelScope.launch {
            dashboardState.value = Resource.Loading()
            try {
                val response = repository.getDashboard(userId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("DASHBOARD_RESPONSE", "Success: $it")
                        dashboardState.value = Resource.Success(it)
                    } ?: run {
                        dashboardState.value = Resource.Error("Empty response")
                    }
                } else {
                    dashboardState.value =
                        Resource.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                dashboardState.value = Resource.Error("Exception: ${e.message}")
            }
        }
    }

    fun resetDashboardState() {
        dashboardState.value = null
    }

    var sendOtpState = mutableStateOf<Resource<SendOtpResponse>?>(null)
        private set

    fun sendOtp(mobile: String) {
        viewModelScope.launch {
            sendOtpState.value = Resource.Loading()
            try {
                val response = repository.sendOtp(mobile)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("SEND_OTP_RESPONSE", "Success: $it")
                        sendOtpState.value = Resource.Success(it)
                    } ?: run {
                        sendOtpState.value = Resource.Error("Empty response")
                        Log.e("SEND_OTP_RESPONSE", "Empty body")
                    }
                } else {
                    sendOtpState.value = Resource.Error("Server error: ${response.code()}")
                    Log.e("SEND_OTP_RESPONSE", "Error: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                sendOtpState.value = Resource.Error("Exception: ${e.message}")
                Log.e("SEND_OTP_RESPONSE", "Exception", e)
            }
        }
    }

    fun resetSendOtpState() {
        sendOtpState.value = null
    }

    var verifyOtpState = mutableStateOf<Resource<VerifyOtpResponse>?>(null)
        private set

    fun verifyOtp(mobile: String?, otp: String, newPass: String, confirmPass: String) {
        viewModelScope.launch {
            verifyOtpState.value = Resource.Loading()
            try {
                val response = repository.verifyOtp(mobile, otp, newPass, confirmPass)
                if (response.isSuccessful) {
                    response.body()?.let {
                        verifyOtpState.value = Resource.Success(it)
                        Log.d("VERIFY_OTP_RESPONSE", "Success: $it")
                    } ?: run {
                        verifyOtpState.value = Resource.Error("Empty response")
                    }
                } else {
                    verifyOtpState.value = Resource.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                verifyOtpState.value = Resource.Error("Exception: ${e.message}")
            }
        }
    }

    fun resetVerifyOtpState() {
        verifyOtpState.value = null
    }

    private val _updatePasswordState = mutableStateOf<Resource<UpdatePasswordResponse>?>(null)
    val updatePasswordState: State<Resource<UpdatePasswordResponse>?> = _updatePasswordState
//    None of the following candidates is applicable:
//    object State : Any
//    typealias State = Int


    fun updatePassword(mobile: String, password: String) {
        viewModelScope.launch {
            _updatePasswordState.value = Resource.Loading()
            try {
                val response = repository.updatePassword(mobile, password)
                if (response.isSuccessful) {
                    response.body()?.let {
                        _updatePasswordState.value = Resource.Success(it)//Assignment type mismatch: actual type is 'Resource.Success<VerifyOtpResponse>',
                    } ?: run {
                        _updatePasswordState.value = Resource.Error("Empty response")
                    }
                } else {
                    _updatePasswordState.value = Resource.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                _updatePasswordState.value = Resource.Error("Exception: ${e.message}")
            }
        }
    }


    fun resetUpdatePasswordState() {
        _updatePasswordState.value = null//Unresolved reference '_updatePasswordState'.
    }

    // get profile
    var commissionState = mutableStateOf<Resource<CommissionResponse>?>(null)
        private set
    fun fetchCommissions(userId: String?) {
        viewModelScope.launch {
            commissionState.value = Resource.Loading()
            try {
                val response = repository.getCommissions(userId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("COMMISSION_RESPONSE", "Success: $it")
                        commissionState.value = Resource.Success(it)
                    } ?: run {
                        commissionState.value = Resource.Error("Empty response")
                    }
                } else {
                    commissionState.value = Resource.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                commissionState.value = Resource.Error("Exception: ${e.message}")
            }
        }
    }

    fun resetCommissionState() {
        commissionState.value = null
    }

    ///direct and indirect
    // State
    var promotionViewState = mutableStateOf<Resource<PromotionViewResponse>?>(null)
        private set

    // Fetch Function
    fun fetchPromotionView(userId: String) {
        viewModelScope.launch {
            promotionViewState.value = Resource.Loading()
            try {
                val response = repository.getPromotionView(userId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        promotionViewState.value = Resource.Success(it)
                    } ?: run {
                        promotionViewState.value = Resource.Error("Empty response")
                    }
                } else {
                    promotionViewState.value = Resource.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                promotionViewState.value = Resource.Error("Exception: ${e.message}")
            }
        }
    }

    //  Reset function
    fun resetPromotionViewState() {
        promotionViewState.value = null
    }

    sealed class UiState<out T> {
        object Loading : UiState<Nothing>()
        data class Success<T>(val data: T) : UiState<T>()
        data class Error(val message: String) : UiState<Nothing>()
    }

    private val _profileResult = MutableStateFlow<Result<ProfileResponse>?>(null)
    val profileResult: StateFlow<Result<ProfileResponse>?> = _profileResult

    private val _profileState = MutableStateFlow<Result<ProfileResponse>?>(null)
    val profileState: StateFlow<Result<ProfileResponse>?> = _profileState

    fun fetchUserProfile(userId: String) {
        viewModelScope.launch {
            val result = repository.fetchUserProfile(userId)
            _profileState.value = result
        }
    }

    private val _periodId = MutableSharedFlow<PeriodIdUIEvent>()
    var periodId : SharedFlow<PeriodIdUIEvent> = _periodId

    fun fetchPeriodId(){
        viewModelScope.launch {
            Log.d("Check123","Request Launched")
            val result = repository.getPeriodId()
            result.fold(
                onSuccess = {
                    _periodId.emit(PeriodIdUIEvent.Success(it.copy()))
                },
                onFailure = {
                    _periodId.emit(PeriodIdUIEvent.Failure(it.message ?: "Unknown Error"))
                }
            )
        }
    }


    private val _periodIdForK3 = MutableSharedFlow<PeriodIdUIEventForK3>()
    val periodIdForK3 : SharedFlow<PeriodIdUIEventForK3> = _periodIdForK3

    @SuppressLint("LogNotTimber")
    fun fetchPeriodIdForK3(userId : String){
        viewModelScope.launch {
            Log.d("Check123","Request Launched")
            val result = repository.getPeriodIdForK3(userId)
            result.fold(
                onSuccess = {
                    _periodIdForK3.emit(PeriodIdUIEventForK3.Success(it.copy()))
                },
                onFailure = {
                    _periodIdForK3.emit(PeriodIdUIEventForK3.Failure(it.message ?: "Unknown Error"))
                }
            )
        }
    }

    private val _placeBetForK3 = MutableSharedFlow<PlaceBetUIEventForK3>()
    val placeBetForK3 : SharedFlow<PlaceBetUIEventForK3> = _placeBetForK3

    @SuppressLint("LogNotTimber")
    fun placeBetForK3(request: BidRequest){
        viewModelScope.launch {
            try {
                val result = repository.placeBetFor30SecK3(request)
                result.fold(
                    onSuccess = { response ->
                       if(response.status == "success"){
                          _placeBetForK3.emit(PlaceBetUIEventForK3.Success(response))
                       }
                        else{
                           _placeBetForK3.emit(PlaceBetUIEventForK3.Failure("Error Occurred!!"))
                       }
                    },
                    onFailure = {
                        _placeBetForK3.emit(PlaceBetUIEventForK3.Failure("Error Occurred!!"))
                    }
                )
            }
            catch (e : Exception){
                _placeBetForK3.emit(PlaceBetUIEventForK3.Failure("Exception Occurred!!"))
            }
        }
    }

    private val _gameHistoryK3 = MutableStateFlow<GameHistoryResponse?>(null)
    val gameHistoryK3 : StateFlow<GameHistoryResponse?> = _gameHistoryK3

    @SuppressLint("LogNotTimber")
    fun getGameHistoryForK3(userId : String){
        viewModelScope.launch {
            try {
                val result = repository.getGameHistory(userId)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success" && response.result.history.isNotEmpty()){
                            _gameHistoryK3.value = response
                        }
                        else{
                            _gameHistoryK3.value = null
                        }
                    },
                    onFailure = {
                        _gameHistoryK3.value = null
                    }
                )
            }
            catch (e : Exception){
                _gameHistoryK3.value = null
            }
        }
    }

    private val _myGameHistoryK3 = MutableStateFlow<MyGameHistoryResponse?>(null)
    val myGameHistoryK3 : StateFlow<MyGameHistoryResponse?> = _myGameHistoryK3

    @SuppressLint("LogNotTimber")
    fun getMyGameHistoryForK3(userId : String){
        viewModelScope.launch {
            try {
                val result = repository.getMyGameHistory(userId)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success" && response.result.history.isNotEmpty()){
                            _myGameHistoryK3.value = response
                        }
                        else{
                            _myGameHistoryK3.value = null
                        }
                    },
                    onFailure = {
                        _myGameHistoryK3.value = null
                    }
                )
            }
            catch (e : Exception){
                _myGameHistoryK3.value = null
            }
        }
    }

    private val _addBankWithDraw = MutableSharedFlow<AddBankWithDrawUIEvent>()
    val addBankWithDraw : SharedFlow<AddBankWithDrawUIEvent> = _addBankWithDraw

    fun addBankWithDraw(request : BankDetailsRequestWithDraw){
        viewModelScope.launch {
            try {
                val result = repository.withDrawAddBank(request)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _addBankWithDraw.emit(AddBankWithDrawUIEvent.Success(response))
                        }
                        else{
                            _addBankWithDraw.emit(AddBankWithDrawUIEvent.Failure("Failed"))
                        }
                    },
                    onFailure = {
                        _addBankWithDraw.emit(AddBankWithDrawUIEvent.Failure("Error Occurred"))
                    }
                )
            }
            catch (e : Exception){
                _addBankWithDraw.emit(AddBankWithDrawUIEvent.Failure("Exception Occurred!"))
            }
        }
    }

    private val _addUpiWithDraw = MutableSharedFlow<AddUpiWithDrawUIEvent>()
    val addUpiWithDraw : SharedFlow<AddUpiWithDrawUIEvent> = _addUpiWithDraw

    fun addUpiWithDraw(request : UpiDetailsRequestWithDraw){
        viewModelScope.launch {
            try {
                val result = repository.withDrawAddUpi(request)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _addUpiWithDraw.emit(AddUpiWithDrawUIEvent.Success(response))
                        }
                        else{
                            _addUpiWithDraw.emit(AddUpiWithDrawUIEvent.Failure("Failed"))
                        }
                    },
                    onFailure = {
                        _addUpiWithDraw.emit(AddUpiWithDrawUIEvent.Failure("Error Occurred"))
                    }
                )
            }
            catch (e : Exception){
                _addUpiWithDraw.emit(AddUpiWithDrawUIEvent.Failure("Exception Occurred!"))
            }
        }
    }

    private val _showWithDrawlHistory = MutableStateFlow<WithdrawHistoryResponse?>(null)
    val showWithDrawlHistory : StateFlow<WithdrawHistoryResponse?> = _showWithDrawlHistory

    fun showWithDrawHistory(userId: String){
        viewModelScope.launch {
            try {
                val result = repository.getWihDrawlHistory(userId)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _showWithDrawlHistory.value = response
                        }
                        else{
                            _showWithDrawlHistory.value = null
                        }
                    },
                    onFailure = {
                        _showWithDrawlHistory.value = null
                    }
                )
            }
            catch (e : Exception){
                _showWithDrawlHistory.value = null
            }
        }
    }

    private val _withDraw = MutableStateFlow<BankWithdrawResponse?>(null)
    val withDraw : StateFlow<BankWithdrawResponse?> = _withDraw

    fun withDraw(request : BankWithdrawRequest){
        viewModelScope.launch {
            try {
                val result = repository.userWithDrawRequest(request)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _withDraw.value = response
                        }
                        else{
                            _withDraw.value = null
                        }
                    },
                    onFailure = {
                        _withDraw.value = null
                    }
                )
            }
            catch (e : Exception){
                _withDraw.value = null
            }
        }
    }

    private val _depositAmount = MutableStateFlow<DepositResponse?>(null)
    val depositAmount : StateFlow<DepositResponse?> = _depositAmount

    fun withDraw(request : DepositRequest){
        viewModelScope.launch {
            try {
                val result = repository.userDepositRequest(request)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _depositAmount.value = response
                        }
                        else{
                            _depositAmount.value = null
                        }
                    },
                    onFailure = {
                        _depositAmount.value = null
                    }
                )
            }
            catch (e : Exception){
                _depositAmount.value = null
            }
        }
    }

    private val _depositHistory = MutableStateFlow<DepositHistoryResponse?>(null)
    val depositHistory : StateFlow<DepositHistoryResponse?> = _depositHistory

    fun getDepositHistory(userId: String){
        viewModelScope.launch {
            try {
                val result = repository.getDepositHistory(userId)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _depositHistory.value = response
                        }
                        else{
                            _depositHistory.value = null
                        }
                    },
                    onFailure = {
                        _depositHistory.value = null
                    }
                )
            }
            catch (e : Exception){
                _depositHistory.value = null
            }
        }
    }

    // ->>>>>>>>>>>>>>>>> Aviator Game Period UI  Event

    private val _aviatorGamePeriodIdEvent = MutableSharedFlow<AviatorGamePeriodIdUIEvent>()
    var aviatorGamePeriodIdEvent : SharedFlow<AviatorGamePeriodIdUIEvent> = _aviatorGamePeriodIdEvent

    fun aviatorGamePeriodId(userId: String){
        viewModelScope.launch {
            try {
                val result = repository.getAviatorGamePeriodId(userId)
                result.fold(
                    onSuccess = { response ->
                        if(response.status == "success"){
                            _aviatorGamePeriodIdEvent.emit(AviatorGamePeriodIdUIEvent.Success(response))
                        }
                        else{
                            _aviatorGamePeriodIdEvent.emit(AviatorGamePeriodIdUIEvent.Failure("Failed"))
                        }
                    },
                    onFailure = {
                        _aviatorGamePeriodIdEvent.emit(AviatorGamePeriodIdUIEvent.Failure("Error Occurred"))
                    }
                )
            }
            catch (e : Exception){
                _aviatorGamePeriodIdEvent.emit(AviatorGamePeriodIdUIEvent.Failure("Exception Occurred!"))
            }
        }
    }

    private val _lastCrashPoint = MutableStateFlow<GetLastCrashPointResponse?>(null)
    val lastCrashPoint : StateFlow<GetLastCrashPointResponse?> = _lastCrashPoint



    suspend fun getLastCrashPoint(response: GetLastCrashPointRequest): Double {
        return try {
            val result = repository.getLastCrashPoint(response)  // suspend call
            result.fold(
                onSuccess = { res ->
                    if (res.status) {
                        _lastCrashPoint.value = res
                        res.crashPoint
                    } else {
                        _lastCrashPoint.value = null
                        0.0
                    }
                },
                onFailure = {
                    _lastCrashPoint.value = null
                    0.0
                }
            )
        } catch (e: Exception) {
            _lastCrashPoint.value = null
            0.0
        }
    }

    fun resetLastCrashPoint() {
        _lastCrashPoint.value = null
    }
}



// ->>>>>>>>>>>>>>>>> Aviator Game Period UI  Event


sealed class AviatorGamePeriodIdUIEvent {
    data class Success(val response: AviatorPeriodIdResponse) : AviatorGamePeriodIdUIEvent()
    data class Failure(val msg: String) : AviatorGamePeriodIdUIEvent()
}


sealed class PeriodIdUIEvent {
    data class Success(val response: PeriodIdResponse) : PeriodIdUIEvent()
    data class Failure(val msg: String) : PeriodIdUIEvent()
}

sealed class PeriodIdUIEventForK3 {
    data class Success(val response: PeriodIdResponseK3) : PeriodIdUIEventForK3()
    data class Failure(val msg: String) : PeriodIdUIEventForK3()
}

sealed class PlaceBetUIEventForK3 {
    data class Success(val response: BidResponse) : PlaceBetUIEventForK3()
    data class Failure(val msg: String) : PlaceBetUIEventForK3()
}

sealed class AddBankWithDrawUIEvent{
    data class Success(val response : BankDetailsResponseWithDraw) : AddBankWithDrawUIEvent()
    data class Failure(val msg: String) : AddBankWithDrawUIEvent()
}

sealed class AddUpiWithDrawUIEvent{
    data class Success(val response : UpiDetailsResponse) : AddUpiWithDrawUIEvent()
    data class Failure(val msg: String) : AddUpiWithDrawUIEvent()
}