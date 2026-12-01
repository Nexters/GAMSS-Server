package com.nexters.gamss.admin.controller.dto

import com.nexters.gamss.admin.service.PaymentSalesStats
import io.swagger.v3.oas.annotations.media.Schema

data class PaymentSalesStatsResponse(
    @field:Schema(description = "기간 전체 합계")
    val total: SalesTallyResponse,
    @field:Schema(description = "상품별 합계(상품 1개의 토큰 양이 적은 순, 같으면 상품 ID 순, 팔린 상품만)")
    val products: List<ProductSalesResponse>,
    @field:Schema(description = "일별 합계(오래된 날부터, 판매가 없는 날도 0 으로 포함)")
    val daily: List<DailySalesResponse>,
) {
    companion object {
        fun from(stats: PaymentSalesStats) =
            PaymentSalesStatsResponse(
                total = SalesTallyResponse.from(stats.total),
                products = stats.products.map(ProductSalesResponse::from),
                daily = stats.daily.map(DailySalesResponse::from),
            )
    }
}
