package com.nexters.gamss.payment.domain

/** 한 결제에서 지급한 토큰 중 얼마나 회수했는지. */
data class RefundProgress(
    val grantedTokens: Long,
    val refundedTokens: Long,
) {
    init {
        require(grantedTokens > 0) { "지급량은 양수여야 합니다: $grantedTokens" }
        require(refundedTokens in 0..grantedTokens) { "회수량은 0 이상 지급량($grantedTokens) 이하여야 합니다: $refundedTokens" }
    }

    val none: Boolean get() = refundedTokens == 0L
    val full: Boolean get() = refundedTokens == grantedTokens
    val partial: Boolean get() = !none && !full

    /** [amount] 중 회수한 토큰 비율만큼의 몫. 원 단위 아래는 버린다. */
    fun refundedShareOf(amount: Long): Long = Math.multiplyExact(amount, refundedTokens) / grantedTokens
}
