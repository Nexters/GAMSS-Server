package com.nexters.gamss.admin.service

import com.nexters.gamss.payment.domain.Payment

/** 결제와 그 주체에 지금 연결된 회원. 탈퇴해 매핑이 없으면 [memberId] 가 null 이다. */
data class AdminPayment(
    val payment: Payment,
    val memberId: Long?,
)
