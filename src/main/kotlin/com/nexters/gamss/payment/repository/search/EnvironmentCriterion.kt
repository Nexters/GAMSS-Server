package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.domain.PaymentEnvironment
import org.springframework.data.jpa.domain.Specification

class EnvironmentCriterion(
    private val environment: PaymentEnvironment,
) : PaymentCriterion {
    override fun toSpecification() =
        Specification<Payment> { root, _, cb -> cb.equal(root.get<PaymentEnvironment>("environment"), environment) }
}
