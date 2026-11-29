package com.nexters.gamss.payment.repository.search

import com.nexters.gamss.payment.domain.Payment
import org.springframework.data.jpa.domain.Specification

/**
 * 고객 문의에서 받은 스토어 ID 로 찾는다. Apple 은 transactionId 가 거래 키 그대로이고, Google 은 거래 키가
 * purchaseToken 의 해시라 고객이 아는 orderId 로 찾는다. 어느 쪽인지 몰라도 되게 둘 다 본다.
 */
class StoreIdCriterion(
    private val storeId: String,
) : PaymentCriterion {
    init {
        require(storeId.isNotBlank() && storeId == storeId.trim()) { "스토어 ID 는 앞뒤 공백 없이 비어 있지 않아야 합니다: '$storeId'" }
        require(storeId.length <= MAX_LENGTH) { "스토어 ID 는 ${MAX_LENGTH}자 이하여야 합니다: ${storeId.length}" }
    }

    override fun toSpecification() =
        Specification<Payment> { root, _, cb ->
            cb.or(cb.equal(root.get<String>("storeTransactionKey"), storeId), cb.equal(root.get<String>("storeOrderId"), storeId))
        }

    companion object {
        /** `payment.store_order_id` 길이. 거래 키(64자)보다 길다. */
        const val MAX_LENGTH = 128
    }
}
