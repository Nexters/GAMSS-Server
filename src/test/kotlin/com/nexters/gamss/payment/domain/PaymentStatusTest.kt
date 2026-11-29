package com.nexters.gamss.payment.domain

import com.nexters.gamss.payment.domain.PaymentPlatform.APPLE
import com.nexters.gamss.payment.domain.PaymentPlatform.GOOGLE
import kotlin.test.Test
import kotlin.test.assertEquals

class PaymentStatusTest {
    @Test
    fun `회수가 없으면 정상이다`() {
        assertEquals(PaymentStatus.NORMAL, PaymentStatus.of(APPLE, 3_000, 0, consumed = false))
        assertEquals(PaymentStatus.NORMAL, PaymentStatus.of(GOOGLE, 3_000, 0, consumed = true))
    }

    @Test
    fun `일부만 회수하면 부분 환불이고 전부 회수하면 전액 환불이다`() {
        assertEquals(PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.of(APPLE, 3_000, 1_000, consumed = false))
        assertEquals(PaymentStatus.REFUNDED, PaymentStatus.of(APPLE, 3_000, 3_000, consumed = false))
    }

    @Test
    fun `consume 하지 않은 Google 결제는 consume 대기다`() {
        assertEquals(PaymentStatus.CONSUME_PENDING, PaymentStatus.of(GOOGLE, 3_000, 0, consumed = false))
    }

    @Test
    fun `consume 하지 않았어도 환불됐으면 환불 상태가 앞선다`() {
        assertEquals(PaymentStatus.REFUNDED, PaymentStatus.of(GOOGLE, 3_000, 3_000, consumed = false))
        assertEquals(PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.of(GOOGLE, 3_000, 1, consumed = false))
    }

    @Test
    fun `모든 회수량과 consume 조합은 정확히 한 상태에 들어간다`() {
        for (platform in PaymentPlatform.entries) {
            for (refunded in listOf(0L, 1L, 2_999L, 3_000L)) {
                for (consumed in listOf(true, false)) {
                    PaymentStatus.of(platform, 3_000, refunded, consumed)
                }
            }
        }
    }
}
