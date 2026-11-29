package com.nexters.gamss.payment.service

import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.repository.PaymentRepository
import com.nexters.gamss.payment.repository.search.PaymentCriteria
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** 결제 기록 조회(백오피스). 지급과 회수는 [PurchaseGrantService] 와 회수 처리기들이 맡는다. */
@Service
class PaymentQueryService(
    private val paymentRepository: PaymentRepository,
) {
    @Transactional(readOnly = true)
    fun search(
        criteria: PaymentCriteria,
        pageable: Pageable,
    ): Page<Payment> = paymentRepository.findAll(criteria.toSpecification(), pageable)
}
