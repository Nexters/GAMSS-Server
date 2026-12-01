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
    @field:Schema(description = "정가 기준 판매액(원). 결제 당시 정가 x 수량이고, 스토어 수수료와 할인은 빼지 않았다.", example = "13860")
    val salesAmountKrw: Long,
    @field:Schema(description = "판매액 중 환불로 빠진 몫(원). 회수한 토큰 비율만큼이다.", example = "990")
    val refundedAmountKrw: Long,
    @field:Schema(description = "정가 기준 순매출(원) = 판매액 - 환불액", example = "12870")
    val netSalesAmountKrw: Long,
) {
    companion object {
        fun from(tally: SalesTally) =
            SalesTallyResponse(
                paymentCount = tally.paymentCount,
                quantity = tally.quantity,
                grantedTokens = tally.grantedTokens,
                refundedTokens = tally.refundedTokens,
                salesAmountKrw = tally.salesAmountKrw,
                refundedAmountKrw = tally.refundedAmountKrw,
                netSalesAmountKrw = tally.netSalesAmountKrw,
            )
    }
}
