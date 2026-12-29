package com.nexters.gamss.payment.controller

import com.nexters.gamss.payment.controller.dto.AppleNotificationRequest
import com.nexters.gamss.payment.domain.PaymentPlatform
import com.nexters.gamss.payment.service.AppleNotificationOutcome
import com.nexters.gamss.payment.service.AppleNotificationService
import com.nexters.gamss.payment.service.PaymentMetrics
import com.nexters.gamss.payment.service.WebhookFailureReason
import io.swagger.v3.oas.annotations.Hidden
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

/**
 * App Store Server Notifications V2 수신. 공개 경로이고 `signedPayload` 서명 검증이 유일한 인증이다.
 *
 * Apple 은 200~206 을 성공으로 보고, 그 밖의 응답이면 Production 에서만 1·12·24·48·72시간 뒤에 다시 보낸다(Sandbox 는
 * 다시 보내지 않는다). 처리했거나 처리할 필요가 없으면 200, 서명 실패는 400, 일시적인 실패는 503 이다. 응답 본문은 쓰지 않는다.
 */
@Hidden
@RestController
class AppleWebhookController(
    private val notificationService: AppleNotificationService,
    private val metrics: PaymentMetrics,
) {
    @PostMapping("/api/webhooks/apple")
    fun receive(
        @RequestBody(required = false) body: AppleNotificationRequest?,
    ): ResponseEntity<Void> {
        // 실패는 웹훅에서만 센다. 알림 기록 대사 배치도 같은 서비스를 부르지만 배치 실패는 따로 센다.
        // 서명 거부(REJECTED)는 서비스가 이미 세므로 여기서 다시 세지 않는다.
        val outcome =
            try {
                notificationService.handle(body?.signedPayload.orEmpty())
            } catch (e: RuntimeException) {
                metrics.recordWebhookFailure(PaymentPlatform.APPLE, WebhookFailureReason.ERROR)
                throw e
            }
        val status =
            when (outcome) {
                AppleNotificationOutcome.ACK -> {
                    HttpStatus.OK
                }

                AppleNotificationOutcome.REJECTED -> {
                    HttpStatus.BAD_REQUEST
                }

                AppleNotificationOutcome.RETRY -> {
                    metrics.recordWebhookFailure(PaymentPlatform.APPLE, WebhookFailureReason.ERROR)
                    HttpStatus.SERVICE_UNAVAILABLE
                }
            }
        return ResponseEntity.status(status).build()
    }
}
