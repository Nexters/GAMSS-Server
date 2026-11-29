package com.nexters.gamss.payment.domain

import java.time.Instant
import java.time.LocalDate

/** 판매 집계 대상 결제들. 날짜를 어느 시간대로 자를지는 부르는 쪽이 [dateOf] 로 정한다. */
class PaymentSales(
    sales: List<PaymentSale>,
) {
    private val sales: List<PaymentSale> = sales.toList()

    fun total(): SalesTally = tallyOf(sales)

    /** 상품 ID 순. 팔리지 않은 상품은 없다. */
    fun byProduct(): List<ProductSales> =
        sales
            .groupBy { it.productId }
            .toSortedMap()
            .map { (productId, sold) -> ProductSales(productId, tallyOf(sold)) }

    /** [dates] 순서대로 하루씩. 판매가 없는 날도 0 으로 채우고, [dates] 밖의 날 판매는 뺀다. */
    fun daily(
        dates: List<LocalDate>,
        dateOf: (Instant) -> LocalDate,
    ): List<DailySales> {
        val byDate = sales.groupBy { dateOf(it.purchasedAt) }
        return dates.map { DailySales(it, tallyOf(byDate[it].orEmpty())) }
    }

    private fun tallyOf(sold: List<PaymentSale>): SalesTally = sold.fold(SalesTally.EMPTY) { tally, sale -> tally + sale.tally() }
}
