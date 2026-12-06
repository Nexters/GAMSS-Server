package com.nexters.gamss.payment.domain

/**
 * 결제가 일어난 스토어. 이름이 `payment.platform` 과 원장 멱등 키(`purchase:{platform}:...`)에 그대로
 * 들어가므로, 상수 이름을 바꾸면 과거 결제와 원장 기록을 찾지 못한다.
 *
 * [requiresConsume] 는 지급 뒤 스토어에 consume 을 알려야 하는지다. Google 은 consume 하지 않으면 같은 상품을
 * 다시 살 수 없고, 오래 두면 자동 환불한다.
 */
enum class PaymentPlatform(
    val requiresConsume: Boolean,
) {
    APPLE(requiresConsume = false),
    GOOGLE(requiresConsume = true),
}
