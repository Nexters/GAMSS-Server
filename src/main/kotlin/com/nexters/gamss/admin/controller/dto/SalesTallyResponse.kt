package com.nexters.gamss.admin.controller.dto

import com.nexters.gamss.payment.domain.SalesTally
import io.swagger.v3.oas.annotations.media.Schema

data class SalesTallyResponse(
    @field:Schema(description = "결제 건수", example = "12")
    val paymentCount: Long,
    @field:Schema(description = "판매 수량(결제마다 구매 수량을 더한 값)", example = "14")
    val quantity: Long,
    @field:Schema(description = "지급한 토큰", example = "4200000")
    val grantedTokens: Long,
    @field:Schema(description = "그 구매들에서 지금까지 회수한 토큰. 환불된 날이 아니라 구매한 날에 센다.", example = "300000")
    val refundedTokens: Long,
) {
    companion object {
        fun from(tally: SalesTally) = SalesTallyResponse(tally.paymentCount, tally.quantity, tally.grantedTokens, tally.refundedTokens)
    }
}
