package com.nexters.gamss.admin.controller.dto

import com.nexters.gamss.payment.domain.ProductSales
import io.swagger.v3.oas.annotations.media.Schema

data class ProductSalesResponse(
    @field:Schema(description = "상품 ID", example = "token_300k")
    val productId: String,
    @field:Schema(description = "상품 1개의 토큰 양", example = "300000")
    val unitTokens: Long,
    @field:Schema(description = "이 상품의 판매 합계")
    val tally: SalesTallyResponse,
) {
    companion object {
        fun from(sales: ProductSales) = ProductSalesResponse(sales.productId, sales.unitTokens, SalesTallyResponse.from(sales.tally))
    }
}
