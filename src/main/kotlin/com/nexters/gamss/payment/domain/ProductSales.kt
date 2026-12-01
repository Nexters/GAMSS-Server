package com.nexters.gamss.payment.domain

/** [unitTokens] 는 상품 1개의 토큰 양이다. 화면이 상품 ID 대신 "30만 토큰"처럼 보여 줄 때 쓴다. */
data class ProductSales(
    val productId: String,
    val unitTokens: Long,
    val tally: SalesTally,
)
