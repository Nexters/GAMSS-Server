package com.nexters.gamss.admin.controller.dto

import com.nexters.gamss.admin.service.AdminPayment
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

data class AdminPaymentResponse(
    @field:Schema(description = "결제 ID", example = "1")
    val id: Long,
    @field:Schema(description = "결제 주체에 지금 연결된 회원 ID. 탈퇴해 연결이 없으면 null", example = "42")
    val memberId: Long?,
    @field:Schema(description = "스토어", allowableValues = ["APPLE", "GOOGLE"])
    val platform: String,
    @field:Schema(description = "스토어 환경", allowableValues = ["PRODUCTION", "SANDBOX"])
    val environment: String,
    @field:Schema(
        description = "결제 상태. 환불이 consume 대기보다 앞선다.",
        allowableValues = ["NORMAL", "PARTIALLY_REFUNDED", "REFUNDED", "CONSUME_PENDING"],
    )
    val status: String,
    @field:Schema(description = "상품 ID", example = "token_300000")
    val productId: String,
    @field:Schema(description = "상품 1개의 토큰 양", example = "300000")
    val unitTokens: Long,
    @field:Schema(description = "구매 수량", example = "1")
    val quantity: Int,
    @field:Schema(description = "지급한 토큰", example = "300000")
    val grantedTokens: Long,
    @field:Schema(description = "회수한 토큰", example = "0")
    val refundedTokens: Long,
    @field:Schema(description = "정가 기준 판매액(원). 결제 당시 정가 x 수량", example = "990")
    val listAmountKrw: Long,
    @field:Schema(description = "판매액 중 환불로 빠진 몫(원)", example = "0")
    val refundedAmountKrw: Long,
    @field:Schema(description = "거래 키. Apple 은 transactionId, Google 은 purchaseToken 의 SHA-256 hex", example = "2000000123456789")
    val storeTransactionKey: String,
    @field:Schema(description = "Google orderId. Apple 은 null", example = "GPA.1234-5678-9012-34567")
    val storeOrderId: String?,
    @field:Schema(description = "구매 일시")
    val purchasedAt: Instant,
    @field:Schema(description = "Google consume 완료 일시. Apple 이거나 아직이면 null")
    val consumedAt: Instant?,
) {
    companion object {
        fun from(adminPayment: AdminPayment): AdminPaymentResponse {
            val payment = adminPayment.payment
            return AdminPaymentResponse(
                id = payment.id,
                memberId = adminPayment.memberId,
                platform = payment.platform.name,
                environment = payment.environment.name,
                status = payment.status().name,
                productId = payment.productId,
                unitTokens = payment.unitTokens(),
                quantity = payment.quantity,
                grantedTokens = payment.grantedTokens,
                refundedTokens = payment.refundedTokens,
                listAmountKrw = payment.listAmountKrw,
                refundedAmountKrw = payment.refundedAmountKrw(),
                storeTransactionKey = payment.storeTransactionKey,
                storeOrderId = payment.storeOrderId,
                purchasedAt = payment.purchasedAt,
                consumedAt = payment.consumedAt,
            )
        }
    }
}
