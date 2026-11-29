package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification
import java.time.Instant

/** 구매 시각이 [[from], [to]) 반열림 구간에 드는 결제. */
class PurchasePeriodCriterion(
    private val from: Instant,
    private val to: Instant,
) : PaymentCriterion {
    init {
        require(from < to) { "기간의 시작은 끝보다 앞서야 합니다: $from ~ $to" }
    }

    override fun toSpecification() =
        Specification<Payment> { root, _, cb ->
            cb.and(cb.greaterThanOrEqualTo(root.get(PURCHASED_AT), from), cb.lessThan(root.get(PURCHASED_AT), to))
        }

    private companion object {
        const val PURCHASED_AT = "purchasedAt"
    }
}
