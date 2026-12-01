package com.nexters.gamss.admin.controller

import com.nexters.gamss.admin.controller.dto.AdminPaymentResponse
import com.nexters.gamss.admin.controller.dto.PaymentSalesStatsResponse
import com.nexters.gamss.admin.service.AdminPaymentQuery
import com.nexters.gamss.admin.service.AdminPaymentService
import com.nexters.gamss.admin.service.PaymentSalesStatsService
import com.nexters.gamss.global.response.ApiResponse
import com.nexters.gamss.global.response.PageResponse
import com.nexters.gamss.payment.domain.PaymentEnvironment
import com.nexters.gamss.payment.domain.PaymentPlatform
import com.nexters.gamss.payment.domain.PaymentStatus
import com.nexters.gamss.payment.service.search.StoreIdCriterion
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@Tag(name = "백오피스 결제", description = "관리자용 결제 내역과 판매 통계 API (ROLE_ADMIN 필요)")
@Validated
@RestController
@RequestMapping("/api/admin/payments")
class AdminPaymentController(
    private val paymentService: AdminPaymentService,
    private val salesStatsService: PaymentSalesStatsService,
) {
    @Operation(
        summary = "결제 목록 조회",
        description =
            "결제를 구매 시각 최신순으로 조회합니다. 모든 필터는 선택이고 함께 주면 모두 만족하는 결제만 봅니다.\n\n" +
                "- from, to: 구매일(KST, 양끝 포함). 둘 다 주거나 둘 다 빼야 합니다.\n" +
                "- memberId: 그 회원의 쿼터 주체로 찾습니다. 탈퇴해 연결이 없는 회원은 빈 목록이니 storeId 로 찾습니다.\n" +
                "- storeId: Apple transactionId 나 Google orderId 와 정확히 같은 결제.\n" +
                "- productId: 그 상품의 결제.\n\n" +
                "**실패 응답**\n\n" +
                "| error.code | HTTP | 설명 |\n" +
                "|---|---|---|\n" +
                "| INVALID_INPUT | 400 | from, to 중 하나만 줌, from 이 to 보다 늦음, storeId 128자 초과 |\n" +
                "| MEMBER_NOT_FOUND | 404 | 존재하지 않는 회원 |",
    )
    @GetMapping
    fun list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate?,
        @RequestParam(required = false) platform: PaymentPlatform?,
        @RequestParam(required = false) status: PaymentStatus?,
        @RequestParam(required = false) environment: PaymentEnvironment?,
        @RequestParam(required = false) memberId: Long?,
        @RequestParam(required = false) @Size(max = StoreIdCriterion.MAX_LENGTH) storeId: String?,
        @RequestParam(required = false) @Size(max = PRODUCT_ID_MAX_LENGTH) productId: String?,
        @RequestParam(defaultValue = "0") @Min(0) page: Int,
        @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) size: Int,
    ): ApiResponse<PageResponse<AdminPaymentResponse>> {
        val query = AdminPaymentQuery(from, to, platform, status, environment, memberId, storeId, productId)
        return ApiResponse.success(PageResponse.from(paymentService.search(query, page, size), AdminPaymentResponse::from))
    }

    @Operation(
        summary = "판매 통계",
        description =
            "최근 days 일(KST, 오늘 포함)의 결제 건수, 상품별 판매 수량, 지급 토큰, 회수 토큰, 정가 기준 매출을 합계와 일별로 냅니다.\n\n" +
                "- Sandbox 결제(심사, TestFlight, Google 테스트 구매)는 뺍니다.\n" +
                "- 회수 토큰은 환불된 날이 아니라 구매한 날에 셉니다.\n" +
                "- 매출은 정가 x 수량이라 스토어 수수료와 할인이 빠지지 않았습니다. 정산액은 App Store Connect 와 Play Console 보고서가 기준입니다.",
    )
    @GetMapping("/stats")
    fun stats(
        @RequestParam(defaultValue = "30") @Min(1) @Max(MAX_STATS_DAYS) days: Int,
    ): ApiResponse<PaymentSalesStatsResponse> = ApiResponse.success(PaymentSalesStatsResponse.from(salesStatsService.stats(days)))

    private companion object {
        const val MAX_PAGE_SIZE = 100L
        const val MAX_STATS_DAYS = 365L

        // payment.product_id 길이
        const val PRODUCT_ID_MAX_LENGTH = 100
    }
}
