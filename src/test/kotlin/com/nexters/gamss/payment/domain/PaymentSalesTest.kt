package com.nexters.gamss.payment.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals

class PaymentSalesTest {
    private val sales =
        PaymentSales(
            listOf(
                sale("2026-11-01T01:00:00Z", "token_500000", quantity = 2, granted = 1_000_000, refunded = 500_000),
                sale("2026-11-01T02:00:00Z", "token_300000", quantity = 1, granted = 300_000),
                sale("2026-11-03T01:00:00Z", "token_300000", quantity = 1, granted = 300_000),
            ),
        )

    @Test
    fun `합계는 건수 수량 지급 회수를 모두 더한다`() {
        assertEquals(SalesTally(3, 4, 1_600_000, 500_000), sales.total())
    }

    @Test
    fun `상품별 합계는 상품 ID 순이다`() {
        assertEquals(
            listOf(
                ProductSales("token_300000", SalesTally(2, 2, 600_000, 0)),
                ProductSales("token_500000", SalesTally(1, 2, 1_000_000, 500_000)),
            ),
            sales.byProduct(),
        )
    }

    @Test
    fun `일별 합계는 판매 없는 날을 0 으로 채우고 축 밖의 날은 뺀다`() {
        val dates = listOf(LocalDate.parse("2026-11-02"), LocalDate.parse("2026-11-03"))

        assertEquals(
            listOf(
                DailySales(LocalDate.parse("2026-11-02"), SalesTally.EMPTY),
                DailySales(LocalDate.parse("2026-11-03"), SalesTally(1, 1, 300_000, 0)),
            ),
            sales.daily(dates) { it.atOffset(ZoneOffset.UTC).toLocalDate() },
        )
    }

    @Test
    fun `판매가 없으면 합계는 0 이다`() {
        assertEquals(SalesTally.EMPTY, PaymentSales(emptyList()).total())
    }

    private fun sale(
        purchasedAt: String,
        productId: String,
        quantity: Int,
        granted: Long,
        refunded: Long = 0,
    ) = PaymentSale(Instant.parse(purchasedAt), productId, quantity, granted, refunded)
}
