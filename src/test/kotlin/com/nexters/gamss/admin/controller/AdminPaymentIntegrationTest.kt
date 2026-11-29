package com.nexters.gamss.admin.controller

import com.nexters.gamss.global.security.JwtIssuer
import com.nexters.gamss.member.domain.Member
import com.nexters.gamss.member.domain.MemberSocialIdentity
import com.nexters.gamss.member.repository.MemberRepository
import com.nexters.gamss.member.repository.MemberSocialIdentityRepository
import com.nexters.gamss.payment.domain.Payment
import com.nexters.gamss.payment.domain.PaymentEnvironment
import com.nexters.gamss.payment.domain.PaymentPlatform
import com.nexters.gamss.payment.domain.PaymentStatus
import com.nexters.gamss.payment.repository.PaymentRepository
import com.nexters.gamss.support.TestcontainersConfig
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.containsInAnyOrder
import org.hamcrest.Matchers.everyItem
import org.hamcrest.Matchers.`is`
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext
import java.time.Instant
import java.util.UUID

/** 결제 테이블은 다른 테스트가 커밋한 행도 있어, 목록 단언은 이 테스트가 만든 회원이나 스토어 ID 로 좁혀 본다. */
@SpringBootTest
@Import(TestcontainersConfig::class)
@Transactional
class AdminPaymentIntegrationTest {
    @Autowired
    private lateinit var context: WebApplicationContext

    @Autowired
    private lateinit var jwtIssuer: JwtIssuer

    @Autowired
    private lateinit var memberRepository: MemberRepository

    @Autowired
    private lateinit var identityRepository: MemberSocialIdentityRepository

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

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
    fun `회원의 결제를 구매 최신순으로 보여주고 각 결제에 그 회원을 붙인다`() {
        val (member, subject) = mappedMember()
        val older = payment(subject, purchasedAt = Instant.parse("2026-11-01T00:00:00Z"))
        val newer = payment(subject, purchasedAt = Instant.parse("2026-11-02T00:00:00Z"))
        payment(otherSubject())

        list("memberId" to member.id).andExpect {
            status { isOk() }
            jsonPath("$.data.totalElements") { value(2) }
            jsonPath("$.data.content[*].id") { value(contains(newer.id.toInt(), older.id.toInt())) }
            jsonPath("$.data.content[*].memberId") { value(everyItem(`is`(member.id.toInt()))) }
            jsonPath("$.data.content[0].productId") { value("token_300000") }
            jsonPath("$.data.content[0].grantedTokens") { value(300_000) }
            jsonPath("$.data.content[0].status") { value("NORMAL") }
        }
    }

    @Test
    fun `조건 없이 보면 모든 결제를 구매 최신순으로 보여준다`() {
        val (_, subject) = mappedMember()
        val latest = payment(subject, purchasedAt = Instant.parse("2999-01-01T00:00:00Z"))

        list().andExpect {
            status { isOk() }
            jsonPath("$.data.content[0].id") { value(latest.id.toInt()) }
        }
    }

    @Test
    fun `플랫폼과 환경으로 거른다`() {
        val (member, subject) = mappedMember()
        val googleProduction = payment(subject, platform = PaymentPlatform.GOOGLE)
        payment(subject, platform = PaymentPlatform.GOOGLE, environment = PaymentEnvironment.SANDBOX)
        payment(subject, platform = PaymentPlatform.APPLE)

        list("memberId" to member.id, "platform" to "GOOGLE", "environment" to "PRODUCTION").andExpect {
            jsonPath("$.data.totalElements") { value(1) }
            jsonPath("$.data.content[0].id") { value(googleProduction.id.toInt()) }
        }
    }

    @Test
    fun `상품으로 거른다`() {
        val (member, subject) = mappedMember()
        val large = payment(subject, productId = "token_1000000")
        payment(subject)

        list("memberId" to member.id, "productId" to "token_1000000").andExpect {
            jsonPath("$.data.totalElements") { value(1) }
            jsonPath("$.data.content[0].id") { value(large.id.toInt()) }
        }
    }

    @Test
    fun `Apple 거래 ID 나 Google 주문 ID 로 결제 하나를 찾는다`() {
        val (_, subject) = mappedMember()
        val apple = payment(subject, platform = PaymentPlatform.APPLE)
        val orderId = "GPA.${UUID.randomUUID()}"
        val google = payment(subject, platform = PaymentPlatform.GOOGLE, orderId = orderId)

        list("storeId" to apple.storeTransactionKey).andExpect {
            jsonPath("$.data.totalElements") { value(1) }
            jsonPath("$.data.content[0].id") { value(apple.id.toInt()) }
        }
        list("storeId" to "  $orderId ").andExpect {
            jsonPath("$.data.totalElements") { value(1) }
            jsonPath("$.data.content[0].id") { value(google.id.toInt()) }
            jsonPath("$.data.content[0].storeOrderId") { value(orderId) }
        }
    }

    @Test
    fun `탈퇴해 연결이 끊긴 회원으로는 못 찾고 스토어 ID 로는 회원 없이 찾는다`() {
        val (member, subject) = mappedMember()
        val payment = payment(subject)
        identityRepository.deleteByMemberId(member.id)

        list("memberId" to member.id).andExpect {
            status { isOk() }
            jsonPath("$.data.totalElements") { value(0) }
        }
        list("storeId" to payment.storeTransactionKey).andExpect {
            jsonPath("$.data.content[0].id") { value(payment.id.toInt()) }
            jsonPath("$.data.content[0].memberId") { value(null) }
        }
    }

    /** 2026-11-04 KST 는 2026-11-03T15:00Z 부터 2026-11-04T15:00Z 전까지다. */
    @Test
    fun `기간은 KST 날짜로 양끝을 포함한다`() {
        val (member, subject) = mappedMember()
        payment(subject, purchasedAt = Instant.parse("2026-11-03T14:59:59.999Z"))
        val first = payment(subject, purchasedAt = Instant.parse("2026-11-03T15:00:00Z"))
        val last = payment(subject, purchasedAt = Instant.parse("2026-11-04T14:59:59.999Z"))
        payment(subject, purchasedAt = Instant.parse("2026-11-04T15:00:00Z"))

        list("memberId" to member.id, "from" to "2026-11-04", "to" to "2026-11-04").andExpect {
            jsonPath("$.data.content[*].id") { value(containsInAnyOrder(first.id.toInt(), last.id.toInt())) }
        }
    }

    /** 상태 필터는 [PaymentStatus] 규칙을 쿼리로 옮긴 것이다. 둘이 어긋나면 필터로 고른 결제의 상태가 다르게 나온다. */
    @Test
    fun `상태 필터는 결제마다 계산한 상태와 같은 결제를 고른다`() {
        val (member, subject) = mappedMember()
        val expected =
            mapOf(
                PaymentStatus.NORMAL to
                    listOf(payment(subject), payment(subject, platform = PaymentPlatform.GOOGLE, consumed = true)),
                PaymentStatus.CONSUME_PENDING to listOf(payment(subject, platform = PaymentPlatform.GOOGLE)),
                PaymentStatus.PARTIALLY_REFUNDED to
                    listOf(payment(subject, refunded = 1), payment(subject, platform = PaymentPlatform.GOOGLE, refunded = 299_999)),
                PaymentStatus.REFUNDED to
                    listOf(payment(subject, refunded = 300_000), payment(subject, platform = PaymentPlatform.GOOGLE, refunded = 300_000)),
            )

        expected.forEach { (status, payments) ->
            list("memberId" to member.id, "status" to status.name).andExpect {
                jsonPath("$.data.content[*].id") { value(containsInAnyOrder(*payments.map { it.id.toInt() }.toTypedArray())) }
                jsonPath("$.data.content[*].status") { value(everyItem(`is`(status.name))) }
            }
        }
    }

    @Test
    fun `기간을 한쪽만 주거나 시작이 끝보다 늦으면 400 INVALID_INPUT`() {
        listOf(
            arrayOf("from" to "2026-11-04"),
            arrayOf("to" to "2026-11-04"),
            arrayOf("from" to "2026-11-05", "to" to "2026-11-04"),
            arrayOf("storeId" to "x".repeat(129)),
        ).forEach { params ->
            list(*params).andExpect {
                status { isBadRequest() }
                jsonPath("$.error.code") { value("INVALID_INPUT") }
            }
        }
    }

    @Test
    fun `없는 회원으로 찾으면 404 MEMBER_NOT_FOUND`() {
        list("memberId" to MISSING_MEMBER_ID).andExpect {
            status { isNotFound() }
            jsonPath("$.error.code") { value("MEMBER_NOT_FOUND") }
        }
    }

    @Test
    fun `회원 토큰으로는 결제 내역을 볼 수 없다`() {
        val (member, _) = mappedMember()

        mockMvc
            .get("/api/admin/payments") {
                header(HttpHeaders.AUTHORIZATION, "Bearer ${jwtIssuer.issueAccessToken(member.id)}")
            }.andExpect { status { isForbidden() } }
    }

    private fun list(vararg params: Pair<String, Any>): ResultActionsDsl =
        mockMvc.get("/api/admin/payments") {
            header(HttpHeaders.AUTHORIZATION, adminBearer())
            params.forEach { (name, value) -> param(name, value.toString()) }
        }

    private fun payment(
        subjectKey: String,
        platform: PaymentPlatform = PaymentPlatform.APPLE,
        environment: PaymentEnvironment = PaymentEnvironment.PRODUCTION,
        purchasedAt: Instant = Instant.parse("2026-11-04T00:00:00Z"),
        orderId: String? = null,
        productId: String = "token_300000",
        refunded: Long = 0,
        consumed: Boolean = false,
    ): Payment {
        val payment =
            Payment(
                subjectKey = subjectKey,
                platform = platform,
                storeTransactionKey = UUID.randomUUID().toString().replace("-", ""),
                storePurchaseToken = null,
                storeOrderId = orderId,
                productId = productId,
                quantity = 1,
                grantedTokens = 300_000,
                listAmountKrw = 990,
                environment = environment,
                purchasedAt = purchasedAt,
            )
        payment.refundTo(refunded)
        val saved = paymentRepository.saveAndFlush(payment)
        if (consumed) {
            paymentRepository.markConsumed(saved.id, purchasedAt)
        }
        return saved
    }

    private fun mappedMember(): Pair<Member, String> {
        val member = memberRepository.save(Member("payment@a.com"))
        val subject = "%064d".format(member.id)
        identityRepository.save(MemberSocialIdentity(member.id, subject))
        return member to subject
    }

    private fun otherSubject(): String = "f".repeat(32) + UUID.randomUUID().toString().replace("-", "")

    private fun adminBearer(): String = "Bearer ${jwtIssuer.issueAdminToken(ADMIN_EMAIL)}"

    private companion object {
        const val ADMIN_EMAIL = "admin@gamss.kr"
        const val MISSING_MEMBER_ID = 999_999_999L
    }
}
