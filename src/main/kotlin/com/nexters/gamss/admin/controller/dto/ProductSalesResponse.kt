package com.nexters.gamss.admin.controller.dto

import com.nexters.gamss.payment.domain.ProductSales
import io.swagger.v3.oas.annotations.media.Schema

data class ProductSalesResponse(
    @field:Schema(description = "상품 ID", example = "token_300000")
    val productId: String,
    @field:Schema(description = "이 상품의 판매 합계")
    val tally: SalesTallyResponse,
) {
    companion object {
        fun from(sales: ProductSales) = ProductSalesResponse(sales.productId, SalesTallyResponse.from(sales.tally))
    }
}
