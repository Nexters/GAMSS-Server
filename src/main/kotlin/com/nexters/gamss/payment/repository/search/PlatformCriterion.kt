package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.domain.PaymentPlatform
import org.springframework.data.jpa.domain.Specification

class PlatformCriterion(
    private val platform: PaymentPlatform,
) : PaymentCriterion {
    override fun toSpecification() = Specification<Payment> { root, _, cb -> cb.equal(root.get<PaymentPlatform>("platform"), platform) }
}
