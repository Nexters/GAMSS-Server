package com.nexters.gamss.payment.service

import com.nexters.gamss.global.exception.BusinessException
import com.nexters.gamss.global.exception.ErrorCode
import com.nexters.gamss.payment.apple.AppleTransactionSignatureException
import com.nexters.gamss.payment.domain.PaymentPlatform
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PaymentMetricsTest {
    private val registry = SimpleMeterRegistry()
    private val metrics = PaymentMetrics(registry)

    @Test
    fun `실패가 없어도 모든 태그 조합이 0 으로 등록돼 있다`() {
        assertEquals(2 * VerifyFailureReason.entries.size, registry.find(PaymentMetrics.VERIFY_FAILURE_METRIC).counters().size)
        assertEquals(2 * 2, registry.find(PaymentMetrics.GRANT_METRIC).counters().size)
        assertEquals(2, registry.find(PaymentMetrics.REFUND_METRIC).counters().size)
        assertEquals(2 * WebhookFailureReason.entries.size, registry.find(PaymentMetrics.WEBHOOK_FAILURE_METRIC).counters().size)
        assertEquals(2, registry.find(PaymentMetrics.UNMATCHED_METRIC).counters().size)
        assertEquals(0.0, registry.find(PaymentMetrics.VERIFY_FAILURE_METRIC).counters().sumOf { it.count() })
    }

    @Test
    fun `같은 503 이어도 거래 서명 실패는 signature 로, 스토어 장애는 store_api_error 로 센다`() {
        metrics.recordVerifyFailure(PaymentPlatform.APPLE, AppleTransactionSignatureException())
        metrics.recordVerifyFailure(PaymentPlatform.APPLE, BusinessException(ErrorCode.PAYMENT_STORE_UNAVAILABLE))
        metrics.recordVerifyFailure(PaymentPlatform.APPLE, BusinessException(ErrorCode.PAYMENT_STORE_UNAVAILABLE))

        assertEquals(1.0, verifyFailures("apple", "signature"))
        assertEquals(2.0, verifyFailures("apple", "store_api_error"))
        assertEquals(0.0, verifyFailures("google", "store_api_error"))
    }

    @Test
    fun `에러 코드로 검증 실패 사유를 정한다`() {
        val expected =
            mapOf(
                ErrorCode.PURCHASE_ACCESS_DENIED to VerifyFailureReason.ACCOUNT_MISMATCH,
                ErrorCode.PAYMENT_ACCOUNT_NOT_FOUND to VerifyFailureReason.ACCOUNT_MISMATCH,
                ErrorCode.PURCHASE_CANCELLED to VerifyFailureReason.REVOKED,
                ErrorCode.PAYMENT_PRODUCT_UNAVAILABLE to VerifyFailureReason.UNKNOWN_PRODUCT,
                ErrorCode.PAYMENT_STORE_UNAVAILABLE to VerifyFailureReason.STORE_API_ERROR,
                ErrorCode.PURCHASE_INVALID to VerifyFailureReason.INVALID,
                ErrorCode.PURCHASE_PRODUCT_MISMATCH to VerifyFailureReason.INVALID,
                ErrorCode.PURCHASE_QUANTITY_UNSUPPORTED to VerifyFailureReason.INVALID,
            )

        expected.forEach { (code, reason) -> assertEquals(reason, VerifyFailureReason.of(BusinessException(code)), code.name) }
    }

    @Test
    fun `구매와 관계없는 에러 코드는 검증 실패로 세지 않는다`() {
        assertNull(VerifyFailureReason.of(BusinessException(ErrorCode.WITHDRAWN_MEMBER)))

        metrics.recordVerifyFailure(PaymentPlatform.GOOGLE, BusinessException(ErrorCode.WITHDRAWN_MEMBER))

        assertEquals(0.0, registry.find(PaymentMetrics.VERIFY_FAILURE_METRIC).counters().sumOf { it.count() })
    }

    private fun verifyFailures(
        platform: String,
        reason: String,
    ): Double =
        registry
            .get(PaymentMetrics.VERIFY_FAILURE_METRIC)
            .tags("platform", platform, "reason", reason)
            .counter()
            .count()
}
