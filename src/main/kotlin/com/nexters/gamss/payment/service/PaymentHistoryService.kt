package com.nexters.gamss.payment.service

import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.domain.PaymentEnvironment
import com.nexters.gamss.payment.domain.PaymentSales
import com.nexters.gamss.payment.repository.PaymentRepository
import com.nexters.gamss.payment.service.search.PaymentCriteria
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/** 운영자가 보는 결제 내역과 판매 집계. 지급과 회수는 [PurchaseGrantService] 와 회수 처리기들이 맡는다. */
@Service
class PaymentHistoryService(
    private val paymentRepository: PaymentRepository,
) {
    @Transactional(readOnly = true)
    fun search(
        criteria: PaymentCriteria,
        pageable: Pageable,
    ): Page<Payment> = paymentRepository.findAll(criteria.toSpecification(), pageable)

    /** 매출로 볼 판매. Sandbox(심사, TestFlight, Google 테스트 구매)는 실제 매출이 아니라 뺀다. */
    @Transactional(readOnly = true)
    fun productionSalesBetween(
        from: Instant,
        to: Instant,
    ): PaymentSales = PaymentSales(paymentRepository.findSales(PaymentEnvironment.PRODUCTION, from, to))
}
