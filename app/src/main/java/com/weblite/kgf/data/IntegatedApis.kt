package com.weblite.kgf.data

import com.google.gson.annotations.SerializedName

//Deposit history

data class DepositHistoryResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: List<DepositHistoryItem>
)

data class DepositHistoryItem(
    @SerializedName("recharge_sl")
    val rechargeSl: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("order_no")
    val orderNo: String,

    @SerializedName("user_mobile")
    val userMobile: String,

    @SerializedName("user_name")
    val userName: String,

    @SerializedName("pay_amount")
    val payAmount: String,

    @SerializedName("txn_id")
    val txnId: String,

    @SerializedName("step_2")
    val step2: String,

    @SerializedName("pay_id")
    val payId: String?,  // nullable

    @SerializedName("status")
    val statusValue: String,

    @SerializedName("reason")
    val reason: String?,  // nullable

    @SerializedName("rejected_at")
    val rejectedAt: String,

    @SerializedName("update_date")
    val updateDate: String?,  // nullable

    @SerializedName("post_date")
    val postDate: String,

    @SerializedName("file")
    val file: String?,  // nullable

    @SerializedName("bonus_amount")
    val bonusAmount: String,

    @SerializedName("total_amount")
    val totalAmount: String,

    @SerializedName("approved")
    val approved: String,

    @SerializedName("commission")
    val commission: String
)


// deposit request

data class DepositRequest(
    @SerializedName("pay_amount")
    val amount: Int,

    @SerializedName("utr_no")
    val utrNo: String,

    @SerializedName("mobile")
    val mobile: String,

    @SerializedName("user_id")
    val userId : String,

    @SerializedName("txn_id")
    val txnId: String
)

data class DepositResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: DepositResult
)

data class DepositResult(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("order_no")
    val orderNo: String,

    @SerializedName("user_mobile")
    val userMobile: String,

    @SerializedName("pay_amount")
    val payAmount: Int,

    @SerializedName("bonus_amount")
    val bonusAmount: Int,

    @SerializedName("txn_id")
    val txnId: String,

    @SerializedName("step_2")
    val step2: String,

    @SerializedName("post_date")
    val postDate: String,

    @SerializedName("id")
    val id: Int
)

// Upi withdraw Request

data class UpiWithdrawRequest(
    @SerializedName("amount")
    val amount: Int,

    @SerializedName("paymentMethod")
    val paymentMethod: String,

    @SerializedName("upiId")
    val upiId: String,

    @SerializedName("upiProvider")
    val upiProvider: String
)

data class WithdrawResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: WithdrawResult
)

data class WithdrawResult(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("amount")
    val amount: Int,

    @SerializedName("payment_method")
    val paymentMethod: String,

    @SerializedName("username")
    val username: String?,

    @SerializedName("account_no")
    val accountNo: String?,

    @SerializedName("ifsc_code")
    val ifscCode: String?,

    @SerializedName("upi_id")
    val upiId: String?,

    @SerializedName("upi_provider")
    val upiProvider: String?,

    @SerializedName("transaction_id")
    val transactionId: String,

    @SerializedName("step_2")
    val step2: String,

    @SerializedName("created_at")
    val createdAt: String
)







// Bank With draw Request and response
data class BankWithdrawRequest(
    @SerializedName("amount")
    val amount: Int,

    @SerializedName("paymentMethod")
    val paymentMethod: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("accountNo")
    val accountNo: String,

    @SerializedName("ifsccode")
    val ifscCode: String,

    @SerializedName("user_id")
    val userId : String
)

data class BankWithdrawResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: BankWithdrawResult
)

data class BankWithdrawResult(
    @SerializedName("user_id")
    val userId: String,

    @SerializedName("amount")
    val amount: Int,

    @SerializedName("payment_method")
    val paymentMethod: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("account_no")
    val accountNo: String,

    @SerializedName("ifsc_code")
    val ifscCode: String,

    @SerializedName("upi_id")
    val upiId: String?,  // nullable

    @SerializedName("upi_provider")
    val upiProvider: String?,  // nullable

    @SerializedName("transaction_id")
    val transactionId: String,

    @SerializedName("step_2")
    val step2: String,

    @SerializedName("created_at")
    val createdAt: String
)



// withdraw historyresponse

data class WithdrawHistoryResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: Map<String, WithdrawHistoryItem>
)

data class WithdrawHistoryItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("amount")
    val amount: String,

    @SerializedName("payment_method")
    val paymentMethod: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("account_no")
    val accountNumber: String,

    @SerializedName("ifsc_code")
    val ifscCode: String,

    @SerializedName("upi_id")
    val upiId: String?,

    @SerializedName("upi_provider")
    val upiProvider: String?,

    @SerializedName("transaction_id")
    val transactionId: String,

    @SerializedName("step_2")
    val step2: String,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("rejection_reason")
    val rejectionReason: String?,  // nullable

    @SerializedName("rejected_at")
    val rejectedAt: String
)

//withdraw add bank upi
data class UpiDetailsRequestWithDraw(
    @SerializedName("userName")
    val userName: String,

    @SerializedName("upi_id")
    val upiId: String,

    @SerializedName("upiProvider")
    val upiProvider: String,

    @SerializedName("user_id")
    val userId: String
)

data class UpiDetailsResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: UpiDetailsResult
)

data class UpiDetailsResult(
    @SerializedName("user_sl")
    val userSl: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("upi_id")
    val upiId: String,

    @SerializedName("upi_provider")
    val upiProvider: String,

    @SerializedName("curr_dt")
    val currentDateTime: String
)

// withdraw add bank api

data class BankDetailsRequestWithDraw(
    @SerializedName("bank")
    val bank: String,

    @SerializedName("recipient_name")
    val recipientName: String,

    @SerializedName("account_number")
    val accountNumber: String,

    @SerializedName("phone_number")
    val phoneNumber: String,

    @SerializedName("ifsc_code")
    val ifscCode: String,

    @SerializedName("user_id")
    val userId: String,


)

data class BankDetailsResponseWithDraw(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val message: String,

    @SerializedName("result")
    val result: BankDetailsResultWithDraw
)

data class BankDetailsResultWithDraw(
    @SerializedName("user_sl")
    val userSl: String,

    @SerializedName("contact_no")
    val contactNo: String,

    @SerializedName("bank_name")
    val bankName: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("account_no")
    val accountNo: String,

    @SerializedName("ifsc_code")
    val ifscCode: String,

    @SerializedName("curr_dt")
    val currentDateTime: String,

    @SerializedName("id")
    val id: Int
)

//-------------

data class PeriodIdResponse(
    @SerializedName("status") val status : String,
    @SerializedName("status_code") val statusCode : Int,
    @SerializedName("msg") val msg : String,
    @SerializedName("result") val result: List<ResultItem>
)
data class ResultItem(
    @SerializedName("datetime") val dateTime: String,
    @SerializedName("current") val currentTime: String
)



data class ThirtySecondBetRequest(
    @SerializedName("userid") val userId: String,
    @SerializedName("bidNum") val bidNum: String,
    @SerializedName("bidType") val bidType: String,
    @SerializedName("period") val period: String,
    @SerializedName("quantity") val quantity: String,
    @SerializedName("price") val price: String,
    @SerializedName("agree") val agree: String,
    @SerializedName("boost") val boost: String
)

data class SaveBetResponse(
    @SerializedName("status") val status: String,
    @SerializedName("status_code") val statusCode: Int,
    @SerializedName("msg") val message: String,
    @SerializedName("result") val result: BetResult
)
data class BetResult(
    @SerializedName("userid") val userId: String,
    @SerializedName("bidNum") val bidNum: String,
    @SerializedName("bidType") val bidType: String,
    @SerializedName("period") val period: String,
    @SerializedName("price") val price: String,
    @SerializedName("quantity") val quantity: String,
    @SerializedName("created_at") val createdAt: String
)


// K3-30 sec period Id


data class PeriodIdResponseK3(
    @SerializedName("status") val status : String,
    @SerializedName("status_code") val statusCode : Int,
    @SerializedName("msg") val msg : String,
    @SerializedName("result") val result: ResultItemK3
)
data class ResultItemK3(
    @SerializedName("datetime") val dateTime: String,
    @SerializedName("current_dt") val currentTime: String
)


// place bet 30 sec
data class BidRequest(
    @SerializedName("userid") val userId: String,
    @SerializedName("bidNum") val bidNum: String,
    @SerializedName("bidType") val bidType: String,
    @SerializedName("period") val period: String,
    @SerializedName("price") val price: String,
    @SerializedName("quantity") val quantity: String
)

data class BidResponse(
    @SerializedName("status") val status: String,
    @SerializedName("status_code") val statusCode: Int,
    @SerializedName("msg") val message: String,
    @SerializedName("result") val result: BidResult
)

data class BidResult(
    @SerializedName("userid") val userId: String,
    @SerializedName("bidNum") val bidNum: String,
    @SerializedName("bidType") val bidType: String,
    @SerializedName("period") val period: String,
    @SerializedName("price") val price: String,
    @SerializedName("quantity") val quantity: String,
    @SerializedName("created_at") val createdAt: String
)


// game history

data class GameHistoryResponse(
    @SerializedName("status") val status: String,
    @SerializedName("status_code") val statusCode: Int,
    @SerializedName("msg") val message: String,
    @SerializedName("result") val result: GameHistoryResult
)

data class GameHistoryResult(
    @SerializedName("history") val history: List<GameHistoryItem>,
    @SerializedName("latest_id") val latestId: String,
    @SerializedName("spinImage") val spinImage: GameHistoryItem
)

data class GameHistoryItem(
    @SerializedName("id") val id: String,
    @SerializedName("datetime") val datetime: String,
    @SerializedName("timer") val timer: String,
    @SerializedName("bidNum") val bidNum: String,
    @SerializedName("bidOddEven") val bidOddEven: String,
    @SerializedName("bidBigSmall") val bidBigSmall: String,
    @SerializedName("status") val status: String,
    @SerializedName("adminWinNum") val adminWinNum: String,
    @SerializedName("current_dt") val currentDt: String,
    @SerializedName("finalBidBigSmall") val finalBidBigSmall: String,
    @SerializedName("finalBidOddEven") val finalBidOddEven: String
)

// my history for k3


data class MyGameHistoryResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("status_code")
    val statusCode: Int,

    @SerializedName("msg")
    val msg: String,

    @SerializedName("result")
    val result: MyGameHistoryResult
)

data class MyGameHistoryResult(
    @SerializedName("history")
    val history: List<MyBetHistoryItem>,
)


data class MyBetHistoryItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("bidNum")
    val bidNum: String,

    @SerializedName("bidType")
    val bidType: String,

    @SerializedName("period")
    val period: String,

    @SerializedName("boost")
    val boost: String?,  // nullable

    @SerializedName("userid")
    val userId: String,

    @SerializedName("price")
    val price: String,

    @SerializedName("quantity")
    val quantity: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("bet_choice_status")
    val betChoiceStatus: String,

    @SerializedName("bet_choice_result")
    val betChoiceResult: String,

    @SerializedName("totalamount")
    val totalAmount: String,

    @SerializedName("adminWinStatus")
    val adminWinStatus: String,

    @SerializedName("adminWinBid")
    val adminWinBid: String,

    @SerializedName("adminWinTotal")
    val adminWinTotal: String,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("calculated_totalAmount")
    val calculatedTotalAmount: Double
)




