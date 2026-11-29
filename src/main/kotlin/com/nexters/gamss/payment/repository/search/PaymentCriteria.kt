package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification

/** 결제 목록 조건의 모음. 모두 만족하는 결제만 고른다. 비어 있으면 전체다. */
class PaymentCriteria(
    criteria: List<PaymentCriterion>,
) {
    private val criteria: List<PaymentCriterion> = criteria.toList()

    fun toSpecification(): Specification<Payment> = Specification.allOf(criteria.map { it.toSpecification() })
}
