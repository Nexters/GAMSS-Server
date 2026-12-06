package com.nexters.gamss.payment.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RefundProgressTest {
    @Test
    fun `회수량은 0 이상 지급량 이하여야 한다`() {
        assertFailsWith<IllegalArgumentException> { RefundProgress(3_000, -1) }
        assertFailsWith<IllegalArgumentException> { RefundProgress(3_000, 3_001) }
    }

    @Test
    fun `환불액은 회수한 토큰 비율만큼이고 원 단위 아래는 버린다`() {
        assertEquals(0, RefundProgress(300_000, 0).refundedShareOf(990))
        assertEquals(990, RefundProgress(300_000, 300_000).refundedShareOf(990))
        assertEquals(330, RefundProgress(900_000, 300_000).refundedShareOf(990))
        assertEquals(329, RefundProgress(900_000, 299_999).refundedShareOf(990))
    }
}
