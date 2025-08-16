package com.weblite.kgf.Api2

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
import com.weblite.kgf.data.SaveBetResponse
import com.weblite.kgf.data.ThirtySecondBetRequest
import com.weblite.kgf.data.UpiDetailsRequestWithDraw
import com.weblite.kgf.data.UpiDetailsResponse
import com.weblite.kgf.data.WithdrawHistoryResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("web/Api/userLogin")
    suspend fun loginUser(@Body request: LoginRequest): Response<LoginResponse>


    @POST("web/Api/userSignup")
    suspend fun signupUser(@Body request: SignupRequest): Response<SignupResponse>


    @GET("web/Api/dashboard")
    suspend fun getDashboard(@Query("user_id") userId: String?): Response<DashboardResponse>



    @POST("web/Api/send_otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>



    @POST("web/Api/verify_otp")
    suspend fun verifyOtp(
        @Query("mobile_no") mobileNo: String?,
        @Body request: VerifyOtpRequest
    ): Response<VerifyOtpResponse>

    @POST("web/Api/update_password")
    suspend fun updatePassword(
        @Query("mobile_no") mobileNo: String,
        @Body body: Map<String, String>
    ): Response<UpdatePasswordResponse>

    @GET("web/Api/profile")
    suspend fun getUserProfile(
        @Query("user_id") userId: String
    ): Response<ProfileResponseWrapper>

    @GET("web/Api/myCommissions")
    suspend fun getCommissions(@Query("user_id") userId: String?): Response<CommissionResponse>

    @GET("web/Api/promotionView")
    suspend fun getPromotionView(@Query("user_id") userId: String): Response<PromotionViewResponse>

    // newRequests

    @GET("web/Api/wingo30SecPeriodID")
    suspend fun getThirtySecondPeriodID() : Response<PeriodIdResponse>

    @POST("web/Api/wingo30SecBet")
    suspend fun getThirtySecondBet(@Body request: ThirtySecondBetRequest) : Response<SaveBetResponse>

    @GET("web/Api/k3periodID")
    suspend fun getThirtySecondPeriodIDForK3(@Query("user_id") userId: String): Response<PeriodIdResponseK3>

    @POST("/web/Api/k3_30SecBet")
    suspend fun placeBet3Sec(@Body request: BidRequest) : Response<BidResponse>

    @GET("web/Api/getGameHistory")
    suspend fun getK3GameHistory(@Query("user_id") userId: String) : Response<GameHistoryResponse>

    @GET("web/Api/k3_30sec_MyHistory")
    suspend fun getMyK3GameHistory(@Query("user_id") userId: String) : Response<MyGameHistoryResponse>

    @POST("web/Api/userAddBank")
    suspend fun withDrawAddBank(@Body request : BankDetailsRequestWithDraw): Response<BankDetailsResponseWithDraw>

    @POST("/web/Api/userUpiDetails")
    suspend fun withDrawAddUpi(@Body request : UpiDetailsRequestWithDraw) : Response<UpiDetailsResponse>

    @GET("web/Api/userWithdrawHistory")
    suspend fun getWithDrawlHistory( @Query("user_id") userId : String) : Response<WithdrawHistoryResponse>

    @POST("web/Api/userWithdrawRequest")
    suspend fun userWithDrawRequest(@Body request : BankWithdrawRequest) : Response<BankWithdrawResponse>

    @POST("web/Api/storeDeposite")
    suspend fun depositAmount(@Body request : DepositRequest) : Response<DepositResponse>

    @GET("")
    suspend fun getDepositHistory(@Query("user_id") userId : String) : Response<DepositHistoryResponse>

    // Aviator Game
    @GET("web/Api/get_current_periodID")
    suspend fun getAviatorGamePeriod() : Response<AviatorPeriodIdResponse>

    @POST("web/Api/get_crash_point")
    suspend fun getLastCrashPoint(@Body request : GetLastCrashPointRequest) : Response<GetLastCrashPointResponse>

    @POST("web/Api/user_place_bet")
    suspend fun aviatorPlaceBet(@Body request : AviatorBetRequest) : Response<AviatorBetResponse>
}
