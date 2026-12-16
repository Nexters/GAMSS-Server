package com.nexters.gamss.payment.service

import com.nexters.gamss.global.exception.BusinessException
import com.nexters.gamss.global.exception.ErrorCode
import com.nexters.gamss.payment.apple.AppleTransactionSignatureException
import com.nexters.gamss.payment.domain.PaymentEnvironment
import com.nexters.gamss.payment.domain.PaymentPlatform
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component

/**
 * 결제 경로의 지급·회수 건수와 실패를 지표로 남긴다(#247).
 *
 * 태그 조합은 모두 기동할 때 0 으로 등록한다. 처음 생길 때 등록하면 Prometheus `increase()` 가 그 첫 증가를 세지 않아,
 * 처음 난 실패의 경보가 조용히 빠진다([com.nexters.gamss.tokenlimit.service.TokenQuotaRecorder] 와 같은 이유).
 *
 * 이미 다른 이름으로 세고 있는 실패는 여기서 다시 세지 않는다. App Store 알림 서명 거부는
 * [AppleNotificationService.REJECTED_METRIC], RTDN push 인증 실패는 HTTP 401·403 응답 수, consume 실패와 적체는
 * [GooglePurchaseConsumer.FAILURE_METRIC]·[GoogleConsumeRetryScheduler.STALE_METRIC] 가 맡는다.
 */
@Component
class PaymentMetrics(
    meterRegistry: MeterRegistry,
) {
    private val verifyFailures: Map<Pair<PaymentPlatform, VerifyFailureReason>, Counter> =
        PaymentPlatform.entries
            .flatMap { platform -> VerifyFailureReason.entries.map { platform to it } }
            .associateWith { (platform, reason) ->
                Counter
                    .builder(VERIFY_FAILURE_METRIC)
                    .description("앱이 보낸 구매를 검증하거나 지급하지 못한 횟수(사유별)")
                    .tag("platform", platform.tag)
                    .tag("reason", reason.tag)
                    .register(meterRegistry)
            }

    private val grants: Map<Pair<PaymentPlatform, PaymentEnvironment>, Counter> =
        PaymentPlatform.entries
            .flatMap { platform -> PaymentEnvironment.entries.map { platform to it } }
            .associateWith { (platform, environment) ->
                Counter
                    .builder(GRANT_METRIC)
                    .description("새로 지급한 구매 건수. 같은 거래의 재요청은 세지 않는다")
                    .tag("platform", platform.tag)
                    .tag("environment", environment.name.lowercase())
                    .register(meterRegistry)
            }

    private val refunds: Map<PaymentPlatform, Counter> =
        PaymentPlatform.entries.associateWith { platform ->
            Counter
                .builder(REFUND_METRIC)
                .description("환불로 토큰을 더 회수한 건수. 환불 취소와 이미 맞춰진 회수는 세지 않는다")
                .tag("platform", platform.tag)
                .register(meterRegistry)
        }

    private val webhookFailures: Map<Pair<PaymentPlatform, WebhookFailureReason>, Counter> =
        PaymentPlatform.entries
            .flatMap { platform -> WebhookFailureReason.entries.map { platform to it } }
            .associateWith { (platform, reason) ->
                Counter
                    .builder(WEBHOOK_FAILURE_METRIC)
                    .description("스토어 웹훅을 처리하지 못한 횟수(사유별). 인증 실패는 따로 센다")
                    .tag("platform", platform.tag)
                    .tag("reason", reason.tag)
                    .register(meterRegistry)
            }

    private val unmatched: Map<PaymentPlatform, Counter> =
        PaymentPlatform.entries.associateWith { platform ->
            Counter
                .builder(UNMATCHED_METRIC)
                .description("스토어 알림·대사로 들어온 구매의 주인을 계정 토큰으로 찾지 못한 건수. 수동 처리 대상이다")
                .tag("platform", platform.tag)
                .register(meterRegistry)
        }

    /** 사유를 알 수 없는 예외(지급과 관계없는 오류 등)는 세지 않는다. 그런 오류는 5xx 지표가 맡는다. */
    fun recordVerifyFailure(
        platform: PaymentPlatform,
        e: BusinessException,
    ) {
        val reason = VerifyFailureReason.of(e) ?: return
        verifyFailures.getValue(platform to reason).increment()
    }

    fun recordGrant(
        platform: PaymentPlatform,
        environment: PaymentEnvironment,
    ) {
        grants.getValue(platform to environment).increment()
    }

    fun recordRefund(platform: PaymentPlatform) {
        refunds.getValue(platform).increment()
    }

    fun recordWebhookFailure(
        platform: PaymentPlatform,
        reason: WebhookFailureReason,
    ) {
        webhookFailures.getValue(platform to reason).increment()
    }

    fun recordUnmatched(platform: PaymentPlatform) {
        unmatched.getValue(platform).increment()
    }

    private val PaymentPlatform.tag: String
        get() = name.lowercase()

    companion object {
        const val VERIFY_FAILURE_METRIC = "gamss.payment.verify.failure"
        const val GRANT_METRIC = "gamss.payment.grant"
        const val REFUND_METRIC = "gamss.payment.refund"
        const val WEBHOOK_FAILURE_METRIC = "gamss.payment.webhook.failure"
        const val UNMATCHED_METRIC = "gamss.payment.unmatched"
    }
}

/**
 * 앱 구매 경로의 실패 사유. 사유는 에러 코드로 정하고, 같은 에러 코드(503)로 나가는 거래 서명 실패만 예외 타입으로 가른다.
 * 에러 코드는 앱이 거래를 끝낼지(finish) 정하는 계약이라, 지표를 위해 바꾸지 않는다.
 */
enum class VerifyFailureReason(
    val tag: String,
) {
    /** App Store 거래 서명을 확인하지 못했다. 대개 루트 인증서나 bundleId 설정 문제다. */
    SIGNATURE("signature"),

    /** 구매에 실린 계정 토큰이 요청한 회원의 것이 아니거나 주인을 모른다. */
    ACCOUNT_MISMATCH("account_mismatch"),

    /** 이미 취소되거나 환불된 구매다. */
    REVOKED("revoked"),

    /** 카탈로그에 없거나 판매 중이 아닌 상품이다. 돈은 나갔으므로 수동 처리 대상이다. */
    UNKNOWN_PRODUCT("unknown_product"),

    /** 스토어와 통신하지 못했거나 스토어 응답을 믿을 수 없다. 앱이 다시 보낸다. */
    STORE_API_ERROR("store_api_error"),

    /** 지급할 수 없는 거래다(소모성이 아님, 요청과 다른 상품, 여러 개를 산 Google 구매 등). */
    INVALID("invalid"),
    ;

    companion object {
        fun of(e: BusinessException): VerifyFailureReason? {
            if (e is AppleTransactionSignatureException) {
                return SIGNATURE
            }
            return when (e.errorCode) {
                ErrorCode.PURCHASE_ACCESS_DENIED, ErrorCode.PAYMENT_ACCOUNT_NOT_FOUND -> ACCOUNT_MISMATCH
                ErrorCode.PURCHASE_CANCELLED -> REVOKED
                ErrorCode.PAYMENT_PRODUCT_UNAVAILABLE -> UNKNOWN_PRODUCT
                ErrorCode.PAYMENT_STORE_UNAVAILABLE -> STORE_API_ERROR
                ErrorCode.PURCHASE_INVALID, ErrorCode.PURCHASE_PRODUCT_MISMATCH, ErrorCode.PURCHASE_QUANTITY_UNSUPPORTED -> INVALID
                else -> null
            }
        }
    }
}

/** 스토어 웹훅 실패 사유. 인증 실패는 기존 지표가 세므로 여기 두지 않는다. */
enum class WebhookFailureReason(
    val tag: String,
) {
    /** 본문을 읽을 수 없다. 다시 받아도 같아 ack 한다. */
    INVALID_PAYLOAD("invalid_payload"),

    /** 처리하지 못해 스토어에 다시 보내 달라고 응답했다(5xx). */
    ERROR("error"),
}
