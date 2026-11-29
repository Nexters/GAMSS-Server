package com.nexters.gamss.admin.controller

import com.nexters.gamss.admin.service.KstDashboardDates
import com.nexters.gamss.admin.service.PaymentSalesStats
import com.nexters.gamss.admin.service.PaymentSalesStatsService
import com.nexters.gamss.global.security.JwtIssuer
import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.domain.PaymentEnvironment
import com.nexters.gamss.payment.domain.PaymentPlatform
import com.nexters.gamss.payment.domain.SalesTally
import com.nexters.gamss.payment.repository.PaymentRepository
import com.nexters.gamss.support.TestcontainersConfig
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals

/** 결제 테이블에는 다른 테스트가 커밋한 행도 있어, 넣기 전과 후의 차이로 본다. */
@SpringBootTest
@Import(TestcontainersConfig::class)
@Transactional
class AdminPaymentStatsIntegrationTest {
    @Autowired
    private lateinit var context: WebApplicationContext

    @Autowired
    private lateinit var jwtIssuer: JwtIssuer

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    @Autowired
    private lateinit var statsService: PaymentSalesStatsService

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        mockMvc =
            MockMvcBuilders
                .webAppContextSetup(context)
                .apply<DefaultMockMvcBuilder>(springSecurity())
                .build()
    }

    @Test
    fun `Sandbox 결제는 판매 통계에서 빠진다`() {
        val todayStart = KstDashboardDates.startOfDay(KstDashboardDates.today())
        val before = statsService.stats(1)

        payment(todayStart, environment = PaymentEnvironment.SANDBOX)
        payment(todayStart, environment = PaymentEnvironment.PRODUCTION)

        assertEquals(SalesTally(1, 1, 300_000, 0, 990, 0), statsService.stats(1).total - before.total)
    }

    @Test
    fun `KST 오늘 0시 직전 구매는 어제로 센다`() {
        val today = KstDashboardDates.today()
        val todayStart = KstDashboardDates.startOfDay(today)
        val before = statsService.stats(2)

        payment(todayStart.minusMillis(1), quantity = 2)
        payment(todayStart)

        val after = statsService.stats(2)
        assertEquals(listOf(today.minusDays(1), today), after.daily.map { it.date })
        assertEquals(SalesTally(1, 2, 600_000, 0, 1_980, 0), after.dailyOn(0) - before.dailyOn(0))
        assertEquals(SalesTally(1, 1, 300_000, 0, 990, 0), after.dailyOn(1) - before.dailyOn(1))
    }

    @Test
    fun `상품별로 판매 수량과 회수 토큰, 정가 기준 판매액과 환불액을 센다`() {
        val todayStart = KstDashboardDates.startOfDay(KstDashboardDates.today())
        val before = statsService.stats(1)

        payment(todayStart, productId = PRODUCT, quantity = 3, refunded = 300_000)

        assertEquals(
            SalesTally(1, 3, 900_000, 300_000, 2_970, 990),
            statsService.stats(1).productTally(PRODUCT) - before.productTally(PRODUCT),
        )
    }

    @Test
    fun `일수만큼 일별 합계를 내려준다`() {
        mockMvc
            .get("/api/admin/payments/stats") {
                header(HttpHeaders.AUTHORIZATION, "Bearer ${jwtIssuer.issueAdminToken("admin@gamss.kr")}")
                param("days", "7")
            }.andExpect {
                status { isOk() }
                jsonPath("$.data.daily.length()") { value(7) }
                jsonPath("$.data.daily[6].date") { value(KstDashboardDates.today().toString()) }
                jsonPath("$.data.total.paymentCount") { exists() }
            }
    }

    private fun payment(
        purchasedAt: Instant,
        environment: PaymentEnvironment = PaymentEnvironment.PRODUCTION,
        productId: String = "token_300000",
        quantity: Int = 1,
        refunded: Long = 0,
    ) {
        val payment =
            Payment(
                subjectKey = "e".repeat(64),
                platform = PaymentPlatform.APPLE,
                storeTransactionKey = UUID.randomUUID().toString().replace("-", ""),
                storePurchaseToken = null,
                storeOrderId = null,
                productId = productId,
                quantity = quantity,
                grantedTokens = 300_000L * quantity,
                listAmountKrw = 990L * quantity,
                environment = environment,
                purchasedAt = purchasedAt,
            )
        payment.refundTo(refunded)
        paymentRepository.saveAndFlush(payment)
    }

    private fun PaymentSalesStats.dailyOn(index: Int): SalesTally = daily[index].tally

    private fun PaymentSalesStats.productTally(productId: String): SalesTally =
        products.firstOrNull { it.productId == productId }?.tally ?: SalesTally.EMPTY

    private operator fun SalesTally.minus(other: SalesTally) =
        SalesTally(
            paymentCount - other.paymentCount,
            quantity - other.quantity,
            grantedTokens - other.grantedTokens,
            refundedTokens - other.refundedTokens,
            salesAmountKrw - other.salesAmountKrw,
            refundedAmountKrw - other.refundedAmountKrw,
        )

    private companion object {
        val PRODUCT = "token_stats_${UUID.randomUUID().toString().take(8)}"
    }
}
