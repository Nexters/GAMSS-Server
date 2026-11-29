package com.nexters.gamss.payment.domain

import kotlin.test.Test
import kotlin.test.assertFailsWith

class RefundProgressTest {
    @Test
    fun `회수량은 0 이상 지급량 이하여야 한다`() {
        assertFailsWith<IllegalArgumentException> { RefundProgress(3_000, -1) }
        assertFailsWith<IllegalArgumentException> { RefundProgress(3_000, 3_001) }
    }
}
