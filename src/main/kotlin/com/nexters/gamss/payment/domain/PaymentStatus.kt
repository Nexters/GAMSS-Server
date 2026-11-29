package com.nexters.gamss.payment.domain

/**
 * 결제 한 건의 상태. 컬럼으로 두지 않고 회수량과 consume 여부에서 계산한다. 두면 회수와 consume 이 그 컬럼까지
 * 함께 맞춰야 해서 둘이 어긋날 수 있다.
 *
 * 환불이 consume 대기보다 앞선다. 환불된 결제는 consume 여부와 상관없이 운영자가 먼저 알아야 할 것이 환불이다.
 * 조회 조건([com.nexters.gamss.payment.repository.PaymentSearchSpecifications])도 이 순서를 따른다.
 */
enum class PaymentStatus {
    NORMAL,
    PARTIALLY_REFUNDED,
    REFUNDED,

    /** Google 은 consume 해야 같은 상품을 다시 살 수 있다. 오래 남아 있으면 Google 이 자동 환불한다. */
    CONSUME_PENDING,
    ;

    companion object {
        fun of(
            platform: PaymentPlatform,
            grantedTokens: Long,
            refundedTokens: Long,
            consumed: Boolean,
        ): PaymentStatus {
            if (refundedTokens >= grantedTokens) {
                return REFUNDED
            }
            if (refundedTokens > 0) {
                return PARTIALLY_REFUNDED
            }
            if (platform == PaymentPlatform.GOOGLE && !consumed) {
                return CONSUME_PENDING
            }
            return NORMAL
        }
    }
}
