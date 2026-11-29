package com.nexters.gamss.payment.service.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification

/** 결제 목록의 조건 하나. */
fun interface PaymentCriterion {
    fun toSpecification(): Specification<Payment>
}
