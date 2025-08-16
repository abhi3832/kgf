package com.weblite.kgf.data

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


// aviator bet placing

data class AviatorBetRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("period") val period: String,
    @SerializedName("bet_amount") val betAmount: String,
    @SerializedName("bet1") val bet1: String,
    @SerializedName("bet2") val bet2: String
)

data class AviatorBetResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("betId") val betId: Int
)

// get last crash point

data class GetLastCrashPointRequest(
    @SerializedName("period_id")
    val periodId: String
)

data class GetLastCrashPointResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("period_id")
    val periodId: String,

    @SerializedName("crash_point")
    val crashPoint: Double
)





data class AviatorPeriodIdResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val msg: String,

    @SerializedName("result")
    val result: Result
)

data class Result(
    @SerializedName("period_id")
    val periodId: String,

    @SerializedName("start_time")
    val startTime: String
)
