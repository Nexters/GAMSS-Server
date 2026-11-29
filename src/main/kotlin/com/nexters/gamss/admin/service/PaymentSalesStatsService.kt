package com.nexters.gamss.admin.service

import com.nexters.gamss.payment.service.PaymentHistoryService
import org.springframework.stereotype.Service

/**
 * 백오피스 판매 통계(#248). 최근 며칠을 KST 날짜로 자른다([KstDashboardDates]).
 *
 * 원화 매출은 내지 않는다. Apple 거래의 price 는 Apple 이 매출 인식에 쓰지 말라는 값이고, 정확한 매출은
 * App Store Connect 와 Play Console 보고서가 기준이다.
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
