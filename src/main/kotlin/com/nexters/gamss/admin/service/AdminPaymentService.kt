package com.nexters.gamss.admin.service

import com.nexters.gamss.member.service.MemberService
import com.nexters.gamss.member.service.MemberSocialIdentityService
import com.nexters.gamss.payment.service.PaymentHistoryService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** 백오피스 결제 내역(#248). */
@Service
class AdminPaymentService(
    private val memberService: MemberService,
    private val identityService: MemberSocialIdentityService,
    private val paymentHistoryService: PaymentHistoryService,
) {
    /** 회원으로 찾는데 그 회원에 주체 매핑이 없으면(탈퇴 등) 빈 목록이다. 탈퇴한 회원의 결제는 스토어 ID 로 찾는다. */
    @Transactional(readOnly = true)
    fun search(
        query: AdminPaymentQuery,
        page: Int,
        size: Int,
    ): Page<AdminPayment> {
        val pageable = PageRequest.of(page, size, LATEST_FIRST)
        val subjectKey =
            query.memberId?.let {
                memberService.getById(it)
                identityService.subjectKeyOf(it) ?: return Page.empty(pageable)
            }
        val payments = paymentHistoryService.search(query.criteria(subjectKey), pageable)
        val memberIds = identityService.memberIdsOf(payments.content.map { it.subjectKey }.toSet())
        return payments.map { AdminPayment(it, memberIds[it.subjectKey]) }
    }

    private companion object {
        val LATEST_FIRST: Sort = Sort.by(Sort.Order.desc("purchasedAt"), Sort.Order.desc("id"))
    }
}
