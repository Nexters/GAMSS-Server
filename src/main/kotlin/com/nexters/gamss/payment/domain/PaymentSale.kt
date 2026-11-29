package com.nexters.gamss.payment.domain

import java.time.Instant

/** 판매 집계에 쓰는 결제 한 건의 값. 회수 토큰은 환불된 날이 아니라 이 구매에 붙는다. */
data class PaymentSale(
    val purchasedAt: Instant,
    val productId: String,
    val quantity: Int,
    val grantedTokens: Long,
    val refundedTokens: Long,
) {
    fun tally() = SalesTally(1, quantity.toLong(), grantedTokens, refundedTokens)
}
