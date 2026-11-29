package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification

/** 결제 목록의 조건 하나. 조건이 늘면 구현을 하나 더할 뿐 다른 조건과 조회 코드는 그대로다. */
fun interface PaymentCriterion {
    fun toSpecification(): Specification<Payment>
}
