package com.nexters.gamss.admin.service

import com.nexters.gamss.payment.service.PaymentHistoryService
import org.springframework.stereotype.Service

/**
 * 백오피스 판매 통계(#248). 최근 며칠을 KST 날짜로 자른다([KstDashboardDates]).
 *
 * 매출은 상품 정가 x 수량이라 스토어 수수료와 할인이 빠지지 않았다. 정산액은 App Store Connect 와
 * Play Console 보고서가 기준이다.
 */
@Service
class PaymentSalesStatsService(
    private val paymentHistoryService: PaymentHistoryService,
) {
    fun stats(days: Int): PaymentSalesStats {
        val today = KstDashboardDates.today()
        val sales =
            paymentHistoryService.productionSalesBetween(
                KstDashboardDates.daysAgoStart(today, days),
                KstDashboardDates.startOfNextDay(today),
            )
        return PaymentSalesStats(
            total = sales.total(),
            products = sales.byProduct(),
            daily = sales.daily(KstDashboardDates.dateAxis(today, days), KstDashboardDates::dateOf),
        )
    }
}
