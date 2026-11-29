package com.nexters.gamss.payment.domain

/**
 * 결제 한 건의 상태. 컬럼으로 두지 않고 회수량과 consume 여부에서 계산한다. 두면 회수와 consume 이 그 컬럼까지
 * 함께 맞춰야 해서 둘이 어긋날 수 있다.
 *
 * 각 상태의 조건은 서로 겹치지 않아 결제 하나는 정확히 한 상태에 들어간다. 환불된 결제는 consume 여부와 상관없이
 * 환불 상태다. 운영자가 먼저 알아야 할 것이 환불이기 때문이다.
 */
enum class PaymentStatus {
    NORMAL {
        override fun matches(
            refund: RefundProgress,
            consumePending: Boolean,
        ) = refund.none && !consumePending
    },
    PARTIALLY_REFUNDED {
        override fun matches(
            refund: RefundProgress,
            consumePending: Boolean,
        ) = refund.partial
    },
    REFUNDED {
        override fun matches(
            refund: RefundProgress,
            consumePending: Boolean,
        ) = refund.full
    },

    /** Google 은 consume 해야 같은 상품을 다시 살 수 있다. 오래 남아 있으면 Google 이 자동 환불한다. */
    CONSUME_PENDING {
        override fun matches(
            refund: RefundProgress,
            consumePending: Boolean,
        ) = refund.none && consumePending
    },
    ;

    protected abstract fun matches(
        refund: RefundProgress,
        consumePending: Boolean,
    ): Boolean

    companion object {
        fun of(
            platform: PaymentPlatform,
            grantedTokens: Long,
            refundedTokens: Long,
            consumed: Boolean,
        ): PaymentStatus {
            val refund = RefundProgress(grantedTokens, refundedTokens)
            val consumePending = platform.requiresConsume && !consumed
            return entries.single { it.matches(refund, consumePending) }
        }
    }
}
