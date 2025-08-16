package com.weblite.kgf.Api2

import android.annotation.SuppressLint
import android.util.Log
import com.weblite.kgf.data.AviatorBetRequest
import com.weblite.kgf.data.AviatorBetResponse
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
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun loginUser(mobile: String, pass: String): Response<LoginResponse> {
        val request = LoginRequest(mobile, pass)
        return apiService.loginUser(request)
    }

    fun getUserId() : String?{
        val userId = SharedPrefManager.getString("user_id", "0")
        return userId
    }

    suspend fun signupUser(
        mobile: String,
        pass: String,
        confirmPassword: String,
        referral: String
    ): Response<SignupResponse> {
        val request = SignupRequest(mobile, pass, confirmPassword, referral)
        return apiService.signupUser(request)
    }

    suspend fun getDashboard(userId: String?): Response<DashboardResponse> {
        return apiService.getDashboard(userId)
    }

    suspend fun sendOtp(mobile: String): Response<SendOtpResponse> {
        val request = SendOtpRequest(mobile)
        return apiService.sendOtp(request)
    }

    suspend fun verifyOtp(
        mobile: String?,
        otp: String,
        newPassword: String,
        reenterPassword: String
    ): Response<VerifyOtpResponse> {
        val request = VerifyOtpRequest(
            otp = otp,
            newPassword = newPassword,
            reenterPassword = reenterPassword
        )
        return apiService.verifyOtp(
            mobileNo = mobile,
            request = request
        )
    }

    suspend fun updatePassword(mobile: String, password: String): Response<UpdatePasswordResponse> {
        val body = mapOf("mobile" to mobile, "password" to password)
        return apiService.updatePassword(mobile, body)
    }

    // profile
    suspend fun fetchUserProfile(userId: String): Result<ProfileResponse> {
        return try {
            val response = apiService.getUserProfile(userId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()
                //'result' exists because body() is ProfileResponseWrapper
                //Log.d("API_SUCCESS", "Raw response: ${Gson().toJson(body)}")
                Log.d("API_RESPONSE", "Success: ${response.isSuccessful}, Body: ${response.body()}")
                Result.success(response.body()!!.result)
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
//    suspend fun fetchUserProfileAndLog(userId: String) {
//        try {
//            val response = apiService.getUserProfile(userId)
//
//            if (response.isSuccessful) {
//                val body = response.body()
//                Log.d("API_SUCCESS", "Raw response: ${Gson().toJson(body)}")
//            } else {
//                Log.e("API_ERROR", "HTTP ${response.code()} - ${response.message()}")
//            }
//        } catch (e: Exception) {
//            Log.e("API_EXCEPTION", "Error: ${e.localizedMessage}")
//        }
//    }



    // commission
    suspend fun getCommissions(userId: String?): Response<CommissionResponse> {
        return apiService.getCommissions(userId)
    }

    suspend fun getPromotionView(userId: String): Response<PromotionViewResponse> {
        return apiService.getPromotionView(userId)
    }

    suspend fun getPeriodId() : Result<PeriodIdResponse>{
        return try {
            val response = apiService.getThirtySecondPeriodID()
            if (response.isSuccessful && response.body() != null) {
                Timber.tag("CheckPeriodId").d("Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Timber.tag("CheckPeriodId").d("Failure : $${response.errorBody()?.string()}")
                Result.failure(Exception("Failed to send OTP: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Timber.tag("Check123").d("Error Occurred1 : $e")
            Result.failure(e)
        }
    }

    //

    @SuppressLint("LogNotTimber")
    suspend fun getPeriodIdForK3(userId: String): Result<PeriodIdResponseK3>{
        return try {
            Log.d("CheckPeriodId For K3", "Got USer Id : $userId")
            val response = apiService.getThirtySecondPeriodIDForK3(userId)
            if (response.isSuccessful && response.body() != null) {
                Log.d("CheckPeriodId For K3", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("CheckPeriodId For K3", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send OTP: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("CheckPeriodId For K3", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun placeBetFor30SecK3(request : BidRequest): Result<BidResponse>{
        return try {
            Log.d("CheckBidForK3", "Got request Details : $request")
            val response = apiService.placeBet3Sec(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("CheckBidForK3", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("CheckBidForK3", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send OTP: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("CheckBidForK3", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun getGameHistory(userId : String): Result<GameHistoryResponse>{
        return try {
            Log.d("GameHistoryForK3", "Got request Details : $userId")
            val response = apiService.getK3GameHistory(userId)
            if (response.isSuccessful && response.body() != null) {
                Log.d("GameHistoryForK3", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("GameHistoryForK3", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send OTP: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("GameHistoryForK3", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun getMyGameHistory(userId : String): Result<MyGameHistoryResponse>{
        return try {
            Log.d("MyGameHistoryForK3", "Got request Details : $userId")
            val response = apiService.getMyK3GameHistory(userId)
            if (response.isSuccessful && response.body() != null) {
                Log.d("MyGameHistoryForK3", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("MyGameHistoryForK3", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send OTP: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("MyGameHistoryForK3", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun withDrawAddBank(request : BankDetailsRequestWithDraw): Result<BankDetailsResponseWithDraw>{
        return try {
            Log.d("BankDetailsRequestWithDraw", "Got request Details : $request")
            val response = apiService.withDrawAddBank(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("BankDetailsRequestWithDraw", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("BankDetailsRequestWithDraw", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send BankDetailsRequestWithDraw: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("BankDetailsRequestWithDraw", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun withDrawAddUpi(request : UpiDetailsRequestWithDraw): Result<UpiDetailsResponse>{
        return try {
            Log.d("UpiDetailsRequestWithDraw", "Got request Details : $request")
            val response = apiService.withDrawAddUpi(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("UpiDetailsRequestWithDraw", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("UpiDetailsRequestWithDraw", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send BankDetailsRequestWithDraw: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("UpiDetailsRequestWithDraw", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun getWihDrawlHistory(userId : String): Result<WithdrawHistoryResponse>{
        return try {
            Log.d("GetWihDrawlHistory", "Got request Details : $userId")
            val response = apiService.getWithDrawlHistory(userId)
            if (response.isSuccessful && response.body() != null) {
                Log.d("GetWihDrawlHistory", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("GetWihDrawlHistory", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send BankDetailsRequestWithDraw: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("GetWihDrawlHistory", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun userWithDrawRequest(request : BankWithdrawRequest): Result<BankWithdrawResponse>{
        return try {
            Log.d("UserWithDrawRequest", "Got request Details : $request")
            val response = apiService.userWithDrawRequest(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("UserWithDrawRequest", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("UserWithDrawRequest", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send BankDetailsRequestWithDraw: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("UserWithDrawRequest", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun userDepositRequest(request : DepositRequest): Result<DepositResponse>{
        return try {
            Log.d("DepositRequest", "Got request Details : $request")
            val response = apiService.depositAmount(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("DepositRequest", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("DepositRequest", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send BankDetailsRequestWithDraw: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("DepositRequest", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun getDepositHistory(userId : String): Result<DepositHistoryResponse>{
        return try {
            Log.d("DepositHistoryResponse", "Got request Details : $userId")
            val response = apiService.getDepositHistory(userId)
            if (response.isSuccessful && response.body() != null) {
                Log.d("DepositHistoryResponse", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("DepositHistoryResponse", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send BankDetailsRequestWithDraw: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("DepositHistoryResponse", "Error : $e")
            Result.failure(e)
        }
    }

    // Aviator Game Api
    @SuppressLint("LogNotTimber")
    suspend fun getAviatorGamePeriodId(userId : String): Result<AviatorPeriodIdResponse>{
        return try {
            Log.d("GetAviatorGamePeriodId", "Got request Details : $userId")
            val response = apiService.getAviatorGamePeriod()
            if (response.isSuccessful && response.body() != null) {
                Log.d("GetAviatorGamePeriodId", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("GetAviatorGamePeriodId", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to send GetAviatorGamePeriodId: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("GetAviatorGamePeriodId", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun getLastCrashPoint(request : GetLastCrashPointRequest): Result<GetLastCrashPointResponse>{
        return try {
            Log.d("GetLastCrashPoint", "Got request Details : $request")
            val response = apiService.getLastCrashPoint(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("GetLastCrashPoint", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("GetLastCrashPoint", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to get GetLastCrashPoint: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("GetLastCrashPoint", "Error : $e")
            Result.failure(e)
        }
    }

    @SuppressLint("LogNotTimber")
    suspend fun placeAviatorBet(request : AviatorBetRequest): Result<AviatorBetResponse>{
        return try {
            Log.d("PlaceAviatorBet", "Got request Details : $request")
            val response = apiService.aviatorPlaceBet(request)
            if (response.isSuccessful && response.body() != null) {
                Log.d("PlaceAviatorBet", "Success : ${response.body()}")
                Result.success(response.body()!!)
            } else {
                Log.d("PlaceAviatorBet", "Failure : ${response.errorBody()?.string()}\")")
                Result.failure(Exception("Failed to get PlaceAviatorBet: ${response.errorBody()?.string()}"))
            }
        }
        catch (e : Exception){
            Log.d("PlaceAviatorBet", "Error : $e")
            Result.failure(e)
        }
    }

}
