package com.nexters.gamss.payment.domain

/**
 * 결제 여러 건을 더한 값. 금액은 정가 기준이라 스토어가 실제로 받은 금액(수수료, 할인, 현지 통화 반영)과 다르다.
 */
data class SalesTally(
    val paymentCount: Long,
    val quantity: Long,
    val grantedTokens: Long,
    val refundedTokens: Long,
    val salesAmountKrw: Long,
    val refundedAmountKrw: Long,
) {
    val netSalesAmountKrw: Long get() = salesAmountKrw - refundedAmountKrw

    operator fun plus(other: SalesTally) =
        SalesTally(
            paymentCount + other.paymentCount,
            quantity + other.quantity,
            grantedTokens + other.grantedTokens,
            refundedTokens + other.refundedTokens,
            salesAmountKrw + other.salesAmountKrw,
            refundedAmountKrw + other.refundedAmountKrw,
        )

    companion object {
        val EMPTY = SalesTally(0, 0, 0, 0, 0, 0)
    }
}
