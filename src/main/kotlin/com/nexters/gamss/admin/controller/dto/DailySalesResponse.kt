package com.nexters.gamss.admin.controller.dto

import com.nexters.gamss.payment.domain.DailySales
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDate

data class DailySalesResponse(
    @field:Schema(description = "KST 날짜", example = "2026-11-29")
    val date: LocalDate,
    @field:Schema(description = "그날 구매의 판매 합계")
    val tally: SalesTallyResponse,
) {
    companion object {
        fun from(sales: DailySales) = DailySalesResponse(sales.date, SalesTallyResponse.from(sales.tally))
    }
}
