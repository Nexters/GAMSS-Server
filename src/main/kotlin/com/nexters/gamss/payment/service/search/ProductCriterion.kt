package com.nexters.gamss.payment.service.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification

class ProductCriterion(
    private val productId: String,
) : PaymentCriterion {
    override fun toSpecification() = Specification<Payment> { root, _, cb -> cb.equal(root.get<String>("productId"), productId) }
}
