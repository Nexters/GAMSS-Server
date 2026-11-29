package com.nexters.gamss.admin.service

import com.nexters.gamss.global.exception.BusinessException
import com.nexters.gamss.global.exception.ErrorCode
import com.nexters.gamss.payment.domain.PaymentEnvironment
import com.nexters.gamss.payment.domain.PaymentPlatform
import com.nexters.gamss.payment.domain.PaymentStatus
import com.nexters.gamss.payment.repository.search.EnvironmentCriterion
import com.nexters.gamss.payment.repository.search.PaymentCriteria
import com.nexters.gamss.payment.repository.search.PlatformCriterion
import com.nexters.gamss.payment.repository.search.PurchasePeriodCriterion
import com.nexters.gamss.payment.repository.search.StatusCriterion
import com.nexters.gamss.payment.repository.search.StoreIdCriterion
import com.nexters.gamss.payment.repository.search.SubjectCriterion
import java.time.LocalDate

/**
 * 백오피스 결제 목록 요청. 기간은 KST 날짜로 받아 [from] 00:00 부터 [to] 다음 날 00:00 전까지 본다.
 * 회원은 결제에 직접 붙지 않으므로 [memberId] 를 쿼터 주체로 바꾼 뒤에 조건이 된다([criteria]).
 */
data class AdminPaymentQuery(
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val platform: PaymentPlatform? = null,
    val status: PaymentStatus? = null,
    val environment: PaymentEnvironment? = null,
    val memberId: Long? = null,
    val storeId: String? = null,
) {
    init {
        if ((from == null) != (to == null)) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }
        if (from != null && to != null && from > to) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }
    }

    fun criteria(subjectKey: String?): PaymentCriteria =
        PaymentCriteria(
            listOfNotNull(
                period(),
                platform?.let(::PlatformCriterion),
                status?.let(::StatusCriterion),
                environment?.let(::EnvironmentCriterion),
                subjectKey?.let(::SubjectCriterion),
                storeId?.trim()?.takeIf { it.isNotEmpty() }?.let(::StoreIdCriterion),
            ),
        )

    private fun period(): PurchasePeriodCriterion? {
        if (from == null || to == null) {
            return null
        }
        return PurchasePeriodCriterion(KstDashboardDates.startOfDay(from), KstDashboardDates.startOfNextDay(to))
    }
}
