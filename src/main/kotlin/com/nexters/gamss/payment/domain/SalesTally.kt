package com.nexters.gamss.payment.domain

/** 결제 여러 건을 더한 값. 건수, 판매 수량, 지급 토큰, 회수 토큰을 함께 센다. */
data class SalesTally(
    val paymentCount: Long,
    val quantity: Long,
    val grantedTokens: Long,
    val refundedTokens: Long,
) {
    operator fun plus(other: SalesTally) =
        SalesTally(
            paymentCount + other.paymentCount,
            quantity + other.quantity,
            grantedTokens + other.grantedTokens,
            refundedTokens + other.refundedTokens,
        )

    companion object {
        val EMPTY = SalesTally(0, 0, 0, 0)
    }
}
