package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.domain.PaymentPlatform
import com.nexters.gamss.payment.domain.PaymentStatus
import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import java.time.Instant

/**
 * [PaymentStatus] 의 조건을 쿼리로 옮긴 것이다. 도메인이 JPA 를 모르게 여기 둔다. 상태를 더하면 `when` 이
 * 컴파일 오류로 알려 주고, 두 규칙이 같은지는 StatusCriterionIntegrationTest 가 본다.
 */
class StatusCriterion(
    private val status: PaymentStatus,
) : PaymentCriterion {
    override fun toSpecification() =
        Specification<Payment> { root, _, cb ->
            val refund = RefundPredicates(root, cb)
            val consumePending = consumePending(root, cb)
            when (status) {
                PaymentStatus.NORMAL -> cb.and(refund.none, cb.not(consumePending))
                PaymentStatus.PARTIALLY_REFUNDED -> refund.partial
                PaymentStatus.REFUNDED -> refund.full
                PaymentStatus.CONSUME_PENDING -> cb.and(refund.none, consumePending)
            }
        }

    private fun consumePending(
        root: Root<Payment>,
        cb: CriteriaBuilder,
    ): Predicate {
        val consumePlatforms = PaymentPlatform.entries.filter { it.requiresConsume }
        return cb.and(root.get<PaymentPlatform>("platform").`in`(consumePlatforms), cb.isNull(root.get<Instant>("consumedAt")))
    }

    /** [com.nexters.gamss.payment.domain.RefundProgress] 의 쿼리판. */
    private class RefundPredicates(
        root: Root<Payment>,
        cb: CriteriaBuilder,
    ) {
        private val refunded = root.get<Long>("refundedTokens")
        private val granted = root.get<Long>("grantedTokens")

        val none: Predicate = cb.equal(refunded, 0L)
        val full: Predicate = cb.equal(refunded, granted)
        val partial: Predicate = cb.and(cb.greaterThan(refunded, 0L), cb.lessThan(refunded, granted))
    }
}
