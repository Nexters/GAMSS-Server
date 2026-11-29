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
                sale("2026-11-01T01:00:00Z", "token_500k", quantity = 2, unitTokens = 500_000, unitPrice = 1_500, refunded = 500_000),
                sale("2026-11-01T02:00:00Z", "token_300k", quantity = 1, unitTokens = 300_000, unitPrice = 990),
                sale("2026-11-03T01:00:00Z", "token_300k", quantity = 1, unitTokens = 300_000, unitPrice = 990),
                sale("2026-11-03T02:00:00Z", "token_1m", quantity = 1, unitTokens = 1_000_000, unitPrice = 2_500),
            ),
        )

    @Test
    fun `합계는 건수 수량 지급 회수 판매액 환불액을 모두 더한다`() {
        assertEquals(SalesTally(4, 5, 2_600_000, 500_000, 7_480, 1_500), sales.total())
        assertEquals(5_980, sales.total().netSalesAmountKrw)
    }

    @Test
    fun `상품별 합계는 상품 1개의 토큰 양이 적은 순이다`() {
        assertEquals(
            listOf(
                ProductSales("token_300k", 300_000, SalesTally(2, 2, 600_000, 0, 1_980, 0)),
                ProductSales("token_500k", 500_000, SalesTally(1, 2, 1_000_000, 500_000, 3_000, 1_500)),
                ProductSales("token_1m", 1_000_000, SalesTally(1, 1, 1_000_000, 0, 2_500, 0)),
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
                DailySales(LocalDate.parse("2026-11-03"), SalesTally(2, 2, 1_300_000, 0, 3_490, 0)),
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
        unitTokens: Long,
        unitPrice: Long,
        refunded: Long = 0,
    ) = PaymentSale(Instant.parse(purchasedAt), productId, quantity, unitTokens * quantity, refunded, unitPrice * quantity)
}
