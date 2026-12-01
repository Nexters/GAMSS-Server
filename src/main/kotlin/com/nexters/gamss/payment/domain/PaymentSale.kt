package com.nexters.gamss.payment.domain

import java.time.Instant

/** 판매 집계에 쓰는 결제 한 건의 값. 회수는 환불된 날이 아니라 이 구매에 붙는다. */
data class PaymentSale(
    val purchasedAt: Instant,
    val productId: String,
    val quantity: Int,
    val grantedTokens: Long,
    val refundedTokens: Long,
    val listAmountKrw: Long,
) {
    /** 상품 1개의 토큰 양. 지급량은 토큰 양 x 수량이다. */
    fun unitTokens(): Long = grantedTokens / quantity

    fun tally() =
        SalesTally(
            paymentCount = 1,
            quantity = quantity.toLong(),
            grantedTokens = grantedTokens,
            refundedTokens = refundedTokens,
            salesAmountKrw = listAmountKrw,
            refundedAmountKrw = RefundProgress(grantedTokens, refundedTokens).refundedShareOf(listAmountKrw),
        )
}
