package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification

/** 한 쿼터 주체의 결제. 결제는 탈퇴 후에도 남도록 회원이 아니라 주체에 붙는다. */
class SubjectCriterion(
    private val subjectKey: String,
) : PaymentCriterion {
    override fun toSpecification() = Specification<Payment> { root, _, cb -> cb.equal(root.get<String>("subjectKey"), subjectKey) }
}
